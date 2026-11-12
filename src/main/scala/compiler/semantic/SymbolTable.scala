package compiler.semantic

import compiler.entity.TokenType.*
import compiler.entity.ast.Block
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.symbolTable.PrimitiveType.{booleanType, charType, doubleType, floatType, intType}
import compiler.entity.symbolTable.ReferenceType.stringType
import compiler.entity.symbolTable.Visibility.Public
import compiler.entity.symbolTable.VoidType.voidType
import compiler.entity.{Token, TokenType}
import compiler.generation.Instruction.{CALL, CODE, HALT, PUSH_LABEL}
import compiler.generation.{ArrayRoutines, FloatRoutines, HeapRoutines, InstanceOfRoutines, Instruction, LabelGenerator, LambdaRoutines, Peephole, ReachableCode, StringLiterals, StringRoutines}

import scala.annotation.tailrec
import scala.collection.mutable
import scala.compiletime.uninitialized

class SymbolTable {
  private val types = mutable.LinkedHashMap.empty[String, DefinedTypeST]
  private val predefinedNames = mutable.Set.empty[String]
  private val discardedTypes = mutable.Set.empty[String]
  private val errors = mutable.ListBuffer.empty[SemanticException]
  private val localScopes = mutable.Stack.empty[mutable.LinkedHashMap[String, LocalVariableST]]
  private val lambdaScopes = mutable.Stack.empty[mutable.LinkedHashMap[String, LocalVariableST]]
  private var forwardAttributes: Set[String] = Set.empty[String]
  private var superArguments: Boolean = false
  private var interfaceColors: Map[Selector, Int] = Map.empty
  var currentType: DefinedTypeST = uninitialized
  var currentUnit: UnitST = uninitialized
  var endToken: Token = uninitialized

  loadPredefined()

  private def loadPredefined(): Unit = {
    val objectST = predefinedClass("Object", Root)
    predefinedMethod(objectST, "debugPrint", voidType, true, param("i", intType))
    predefinedMethod(objectST, "toString", stringType, false)

    predefinedClass("String", Extends(ReferenceType.objectType))

    val systemST = predefinedClass("System", Extends(ReferenceType.objectType))
    predefinedMethod(systemST, "read", intType, true)
    predefinedMethod(systemST, "printB", voidType, true, param("b", booleanType))
    predefinedMethod(systemST, "printC", voidType, true, param("c", charType))
    predefinedMethod(systemST, "printI", voidType, true, param("i", intType))
    predefinedMethod(systemST, "printS", voidType, true, param("s", stringType))
    predefinedMethod(systemST, "printF", voidType, true, param("f", floatType))
    predefinedMethod(systemST, "printD", voidType, true, param("d", doubleType))
    predefinedMethod(systemST, "println", voidType, true)
    predefinedMethod(systemST, "printBln", voidType, true, param("b", booleanType))
    predefinedMethod(systemST, "printCln", voidType, true, param("c", charType))
    predefinedMethod(systemST, "printIln", voidType, true, param("i", intType))
    predefinedMethod(systemST, "printSln", voidType, true, param("s", stringType))
    predefinedMethod(systemST, "printFln", voidType, true, param("f", floatType))
    predefinedMethod(systemST, "printDln", voidType, true, param("d", doubleType))

    val elementType = GenericType(syntheticToken(GEN_IDENTIFIER, "T"))
    val miniIterableST = predefinedInterface("MiniIterable", elementType)
    predefinedMethod(miniIterableST, "start", voidType, false)
    predefinedMethod(miniIterableST, "next", elementType, false)
    predefinedMethod(miniIterableST, "hasNext", booleanType, false)
  }

  private def predefinedClass(name: String, inheritance: Inheritance): ClassST = {
    val classST = new ClassST(syntheticToken(CLASS_IDENTIFIER, name))
    classST.inheritance = inheritance
    registerPredefined(classST)
    classST
  }

  private def predefinedInterface(name: String, genericParam: GenericType): InterfaceST = {
    val interfaceST = new InterfaceST(syntheticToken(CLASS_IDENTIFIER, name))
    interfaceST.genericParam = Some(genericParam.token)
    registerPredefined(interfaceST)
    interfaceST
  }

  private def registerPredefined(definedType: DefinedTypeST): Unit = {
    types(definedType.name) = definedType
    predefinedNames += definedType.name
  }

  private def predefinedMethod(definedType: DefinedTypeST, name: String, returnType: ReturnType,
                               isStatic: Boolean, parameters: ParameterST*): Unit =
    definedType.insertMethod(new MethodST(syntheticToken(METVAR_IDENTIFIER, name), returnType, parameters.toList,
      definedType, isStatic = isStatic))

  private def param(name: String, paramType: Type): ParameterST =
    new ParameterST(syntheticToken(METVAR_IDENTIFIER, name), paramType)

  private def syntheticToken(tokenType: TokenType, lexeme: String): Token =
    Token(tokenType, lexeme, 0)

  def findType(name: String): Option[DefinedTypeST] = types.get(name)

  def allTypes: Iterable[DefinedTypeST] = types.values

  def insertType(defined: DefinedTypeST): Unit =
    if predefinedNames.contains(defined.name) then
      throw new SemanticException(defined.token, s"type ${defined.name} is already declared")
    else if types.contains(defined.name) || discardedTypes.contains(defined.name) then {
      types.remove(defined.name)
      discardedTypes += defined.name
      throw new SemanticException(defined.token, s"type ${defined.name} is already declared")
    } else
      types(defined.name) = defined

  def detectedErrors: List[SemanticException] = errors.toList

  def logError(e: SemanticException): Unit = errors += e

  def attempt(check: => Unit): Boolean =
    try {
      check
      true
    } catch case e: SemanticException =>
      logError(e)
      false

  def checkDeclarations(): Unit =
    types.values.foreach(_.checkDeclaration())

  def consolidate(): Unit =
    types.values.foreach(t => t.consolidate())

  def openScope(): Unit =
    localScopes.push(mutable.LinkedHashMap.empty[String, LocalVariableST])

  def closeScope(): Int =
    localScopes.pop().size

  def localVariablesAlive: Int = localScopes.map(_.size).sum

  def declareLocalVariable(local: LocalVariableST): Unit = {
    if localScopes.exists(scope => scope.contains(local.name))
    then throw new SemanticException(local.token, s"local variable ${local.name} is already declared")
    else if currentUnit.parameters.exists(p => p.name == local.name)
    then throw new SemanticException(local.token, s"local variable ${local.name} is already declared as a parameter")
    else {
      local.offset = -localVariablesAlive
      localScopes.top(local.name) = local
    }
  }

  def findVariable(name: String): Option[VariableST] = {
    lambdaScopes.collectFirst { case scope if scope.contains(name) => scope(name) }
      .orElse(localScopes.collectFirst { case scope if scope.contains(name) => scope(name) })
      .orElse(currentUnit.parameters.find(p => p.name == name))
      .orElse(currentType match {
        case c: ClassST => c.findAttribute(name)
        case _ => None
      })
  }

  def isAccessible(owner: DefinedTypeST, visibility: Visibility): Boolean =
    visibility == Public || owner == currentType

  def checkStatements(): Unit = {
    types.values.foreach(t =>
      currentType = t
      currentType match {
        case c: ClassST => checkInitialization(c)
        case _ => ()
      }
      t.declaredUnits.foreach { du =>
        currentUnit = du
        du.body.foreach { b =>
          b.check()
          attempt(checkReturn(du, b))
        }
      })
  }

  private def checkReturn(unit: UnitST, body: Block): Unit = {
    unit match {
      case m: MethodST => m.returnType match {
        case _: Type if body.completesNormally => throw new SemanticException(body.closeToken, s"missing return statement in method ${m.name}")
        case _ => ()
      }
      case _ => ()
    }
  }

  private def checkInitialization(c: ClassST): Unit = {
    try {
      c.declaredAttributes.tails.foreach {
        case a :: rest =>
          a.initialization.foreach { e =>
            currentUnit = new InitializerST(a.token)
            forwardAttributes = (a :: rest).map(_.name).toSet
            attempt(e.checkAgainst(a.attributeType, a.token)(found => s"incompatible types in initialization of attribute ${a.name}: $found does not conform to ${a.attributeType.displayName}"))
          }
        case Nil => ()
      }
    } finally {
      forwardAttributes = Set.empty[String]
    }
  }

  def checkType(actualType: Type): Unit = {
    currentType.checkType(actualType, currentUnit.genericNames, currentUnit.isStatic)
  }

  def iteratedType(t: ExpressionType): Option[Type] = {
    t match {
      case rt: ReferenceType if rt.name == "MiniIterable" => rt.genericArg.orElse(findType(rt.name).flatMap(_.genericParam).map(GenericType(_)))
      case rt: ReferenceType =>
        findType(rt.name).filter(_.isValid).flatMap { definedType =>
          definedType.instantiatedSupertypes(rt).view.flatMap(iteratedType).headOption
        }
      case _ => None
    }
  }

  def findSupertype(rt: ReferenceType, name: String): Option[ReferenceType] = {
    if rt.name == name then Some(rt)
    else findType(rt.name).filter(_.isValid).flatMap { definedType =>
      definedType.instantiatedSupertypes(rt).view.collect { case st: ReferenceType => st }.flatMap(st => findSupertype(st, name)).headOption
    }
  }

  def functionalMethod(target: Type): Option[MethodST] = {
    target match {
      case rt: ReferenceType =>
        findType(rt.name).collect { case i: InterfaceST if i.isValid && i.modifier != TypeModifier.Sealed => i }.flatMap { interfaceST =>
          interfaceST.allMethods.filterNot(isObjectMethod).toList match {
            case List(m) if m.generics.isEmpty => Some(m.instantiateMethod(interfaceST.substitutionFor(interfaceST, rt)))
            case _ => None
          }
        }
      case _ => None
    }
  }

  private def isObjectMethod(method: MethodST): Boolean =
    findType("Object").flatMap(_.findMethod(method.name, method.arity)).exists(o => !o.isStatic && method.canRedefine(o))

  def openLambdaScope(parameters: List[LocalVariableST]): Unit = {
    parameters.foldLeft(Set.empty[String]) { (visited, p) =>
      if visited.contains(p.name)
      then throw new SemanticException(p.token, s"parameter ${p.name} is repeated in lambda")
      else if localScopes.exists(scope => scope.contains(p.name)) || lambdaScopes.exists(scope => scope.contains(p.name))
      then throw new SemanticException(p.token, s"lambda parameter ${p.name} is already declared")
      else if currentUnit.parameters.exists(param => param.name == p.name)
      then throw new SemanticException(p.token, s"lambda parameter ${p.name} is already declared as a parameter")
      else visited + p.name
    }
    lambdaScopes.push(mutable.LinkedHashMap.from(parameters.map(p => p.name -> p)))
  }

  def closeLambdaScope(): Unit = {
    lambdaScopes.pop()
  }

  def inLambda: Boolean = lambdaScopes.nonEmpty

  def isCaptured(name: String): Boolean = inLambda && !lambdaScopes.top.contains(name)

  def isForwardReference(name: String): Boolean = forwardAttributes.contains(name)

  def checkSuperArguments(check: => Unit): Unit = {
    superArguments = true
    try {
      check
    } finally {
      superArguments = false
    }
  }

  def inSuperArguments: Boolean = superArguments

  def assignOffsets(): Unit = {
    assignInterfaceColors()
    types.values.foreach(t => t.assignOffsets())
  }

  def generate(): List[Instruction] = {
    LabelGenerator.reset()
    LambdaRoutines.reset()
    StringLiterals.reset()
    InstanceOfRoutines.reset()
    val main = types.values.view.flatMap(_.findMethod("main", 0)).find(_.isStatic)
      .getOrElse(throw new IllegalStateException("program has no static method main"))
    val units = types.values.toList.flatMap(_.generate())
    val blocks = HeapRoutines.routines ++ ArrayRoutines.routines ++ StringRoutines.routines ++ FloatRoutines.routines ++ units ++ LambdaRoutines.routines ++ InstanceOfRoutines.routines ++ StringLiterals.routines
    Peephole.optimize(selectReachable(main.label, blocks, Set.empty))
  }

  @tailrec
  private def selectReachable(mainLabel: String, blocks: List[List[Instruction]], literals: Set[String]): List[Instruction] = {
    val entry = List(CODE, PUSH_LABEL(HeapRoutines.initLabel), CALL) ++ StringLiterals.initialization(literals) ++ List(PUSH_LABEL(mainLabel), CALL, HALT)
    val selected = ReachableCode.select(entry :: blocks)
    val reached = StringLiterals.reached(selected)
    if reached == literals then selected else selectReachable(mainLabel, blocks, reached)
  }

  def checkMain(): Unit = {
    val mainMethods = types.values.toList.flatMap(_.declaredUnits.collect { case m: MethodST if m.name == "main" => m })
    val entryPoints = mainMethods.filter(m => m.isStatic && !m.returnsValue && m.arity == 0)
    entryPoints match {
      case Nil => mainMethods.headOption match {
        case Some(m) => logError(new SemanticException(m.token, "method main must be declared as static void main()"))
        case None => logError(new SemanticException(endToken, "program has no static void main() method"))
      }
      case first :: repeated =>
        repeated.foreach(m => logError(new SemanticException(m.token, s"method main is already declared in class ${first.declaredIn.name}")))
    }
  }

  def interfaceSelectors(interface: InterfaceST): List[Selector] =
    interface.allMethods.filter(m => !m.isStatic && !isObjectMethod(m)).map(_.key).toList

  def implementedSelectors(c: ClassST): List[Selector] = c.inheritance match {
    case Implements(refs) => refs.flatMap(r => findType(r.name)).collect { case i: InterfaceST => i }.flatMap(interfaceSelectors).distinct
    case _ => List.empty
  }

  def interfaceOffset(selector: Selector): Option[Int] = interfaceColors.get(selector)

  private def assignInterfaceColors(): Unit = {
    val conflictGroups = types.values.toList.collect { case i: InterfaceST => interfaceSelectors(i) } ++
      types.values.toList.collect { case c: ClassST => implementedSelectors(c) }
    val neighbors = conflictGroups.flatMap(g => g.map(s => s -> g.filterNot(_ == s).toSet)).groupMapReduce(_._1)(_._2)(_ ++ _)
    interfaceColors = conflictGroups.flatten.distinct.foldLeft(Map.empty[Selector, Int]) { (colors, s) =>
      val used = neighbors(s).flatMap(colors.get)
      colors + (s -> Iterator.from(1).dropWhile(used.contains).next())
    }
  }
}

object SymbolTable {
  private var current: SymbolTable = uninitialized

  def instance: SymbolTable = current

  def reset(): Unit = current = new SymbolTable()
}
