package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec
import scala.collection.mutable

abstract class DefinedTypeST(val token: Token) extends EntityST {
  var genericParam: Option[Token] = None
  private val methods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
  private var consolidated: Boolean = false

  def parentReferences: List[ReferenceType]

  def parentTypes(symbolTable: SymbolTable): List[DefinedTypeST] =
    parentReferences.flatMap(r => symbolTable.findType(r.name))

  def checkDeclaration(symbolTable: SymbolTable): Unit = {
    methods.values.foreach { m =>
      m.declaredTypes.foreach(t => checkType(symbolTable, t, m.genericNames))
    }
  }

  @tailrec
  final protected def checkType(symbolTable: SymbolTable, actualType: ReturnType, methodGenerics: Set[String] = Set.empty): Unit = {
    actualType match {
      case _: VoidType => ()
      case _: PrimitiveType => ()
      case rt: ReferenceType =>
        val definedType = resolve(rt, symbolTable)
        rt.genericArg match {
          case Some(_) if definedType.genericParam.isEmpty =>
            throw new SemanticException(rt.token, s"type ${rt.name} is not generic and cannot take a type argument")
          case Some(arg) => checkType(symbolTable, arg, methodGenerics)
          case None => ()
        }
      case gt: GenericType =>
        if !genericParam.exists(p => p.lexeme == gt.token.lexeme) && !methodGenerics.contains(gt.token.lexeme) then
          throw new SemanticException(gt.token, s"type parameter ${gt.token.lexeme} is not declared in $name")
      case at: ArrayType => checkType(symbolTable, at.base, methodGenerics)
    }
  }

  protected def resolve(reference: ReferenceType, symbolTable: SymbolTable): DefinedTypeST =
    symbolTable.findType(reference.name).getOrElse(
      throw new SemanticException(reference.token, s"type ${reference.name} used in $name is not declared")
    )

  protected def checkNotCircular(symbolTable: SymbolTable): Unit = {
    @tailrec
    def reachesItself(pending: List[DefinedTypeST], visited: Set[String]): Boolean =
      pending match {
        case Nil => false
        case t :: _ if t.name == name => true
        case t :: rest if visited.contains(t.name) => reachesItself(rest, visited)
        case t :: rest => reachesItself(t.parentTypes(symbolTable) ++ rest, visited + t.name)
      }

    if reachesItself(parentTypes(symbolTable), Set.empty) then
      throw new SemanticException(token, s"cyclic inheritance involving $name")
  }

  protected def checkNotRepeated(references: List[ReferenceType]): Unit = {
    references.foldLeft(Set.empty[String]) { (seen, r) =>
      if seen.contains(r.name) then
        throw new SemanticException(r.token, s"interface ${r.name} is repeated in the declaration of $name")
      else
        seen + r.name
    }
  }

  def insertMethod(method: MethodST): Unit = {
    if methods.contains(method.key) then
      throw new SemanticException(method.token, s"method ${method.name} with ${method.arity} parameters is already declared")
    else {
      method.checkRepeatedGenerics()
      method.checkRepeatedParameters()
      methods(method.key) = method
    }
  }

  protected def inheritFrom(parents: List[(DefinedTypeST, Option[(String, Type)])]): Unit = {
    val consolidatedMethods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
    val origins = mutable.Map.empty[(String, Int), DefinedTypeST]
    parents.foreach { (parent, substitution) =>
      parent.methods.values.foreach { pm =>
        if pm.isInheritable then {
          val inherited = pm.instantiateMethod(substitution)
          methods.get(inherited.key) match {
            case None =>
              consolidatedMethods.get(inherited.key) match {
                case None =>
                  consolidatedMethods(inherited.key) = inherited
                  origins(inherited.key) = parent
                case Some(previous) if !previous.overrideEquivalent(inherited) =>
                  throw new SemanticException(token, s"interface $name inherits method ${inherited.name} with ${inherited.arity} parameters from ${origins(inherited.key).name} and ${parent.name} with different signatures")
                case Some(_) => ()
              }
            case Some(own) if inherited.isStatic => throw new SemanticException(own.token, s"method ${own.name} in $name cannot redefine static method ${own.name} inherited from ${parent.name}")
            case Some(own) if own.isStatic => throw new SemanticException(own.token, s"static method ${own.name} in $name cannot redefine instance method ${own.name} inherited from ${parent.name}")
            case Some(own) if !own.canRedefine(inherited) => throw new SemanticException(own.token, s"method ${own.name} in $name does not match the signature of method ${own.name} inherited from ${parent.name}")
            case Some(own) => consolidatedMethods(own.key) = own
          }
        }
      }
    }
    methods.foreach { (key, method) =>
      if !consolidatedMethods.contains(key) then consolidatedMethods(key) = method
    }
    methods.clear()
    methods ++= consolidatedMethods
  }

  protected def substitutionFor(definedType: DefinedTypeST, reference: ReferenceType): Option[(String, Type)] =
    (definedType.genericParam, reference.genericArg) match {
      case (Some(param), Some(arg)) => Some((param.lexeme, arg))
      case _ => None
    }

  protected def checkInterfaceImplementation(symbolTable: SymbolTable): Unit = {}

  protected def checkCompatibleInterfaces(interfaces: List[(DefinedTypeST, Option[(String, Type)])]): Unit = {
    val required = mutable.LinkedHashMap.empty[(String, Int), (MethodST, DefinedTypeST)]
    interfaces.foreach { (interface, substitution) =>
      interface.methods.values.foreach { im =>
        val method = im.instantiateMethod(substitution)
        required.get(method.key) match {
          case Some((previous, origin)) if !previous.overrideEquivalent(method) =>
            throw new SemanticException(token, s"class $name implements ${origin.name} and ${interface.name}, which declare method ${method.name} with ${method.arity} parameters with different signatures")
          case Some(_) => ()
          case None => required(method.key) = (method, interface)
        }
      }
    }
  }

  protected def checkImplements(interface: DefinedTypeST, substitution: Option[(String, Type)]): Unit = {
    interface.methods.values.foreach { im =>
      val required = im.instantiateMethod(substitution)
      methods.get(required.key) match {
        case None => throw new SemanticException(token, s"class $name does not implement method ${required.name} of interface ${interface.name}")
        case Some(own) if own.isStatic =>
          throw new SemanticException(errorTokenFor(own), s"static ${methodDescription(own)} cannot implement method ${required.name} of interface ${interface.name}")
        case Some(own) if !own.canRedefine(required) =>
          throw new SemanticException(errorTokenFor(own), s"${methodDescription(own)} does not match the signature of method ${required.name} in interface ${interface.name}")
        case Some(_) => ()
      }
    }
  }

  private def errorTokenFor(own: MethodST): Token = {
    if own.declaredIn == this then own.token else token
  }

  private def methodDescription(own: MethodST): String = {
    if own.declaredIn eq this then s"method ${own.name} in $name"
    else s"method ${own.name} inherited by $name from ${own.declaredIn.name}"
  }

  def consolidate(symbolTable: SymbolTable): Unit = {
    if !consolidated then {
      val parents = parentReferences.flatMap(r => symbolTable.findType(r.name).map(p => (p, substitutionFor(p, r))))
      parents.foreach((parent, _) => parent.consolidate(symbolTable))
      inheritFrom(parents)
      checkInterfaceImplementation(symbolTable)
      consolidated = true
    }
  }
}