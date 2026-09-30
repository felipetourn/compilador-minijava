package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec
import scala.collection.mutable

abstract class DefinedTypeST(val token: Token) extends EntityST {
  var genericParam: Option[Token] = None
  private val methods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
  private var consolidated: Boolean = false

  def parentReference: Option[ReferenceType]

  def parentType(symbolTable: SymbolTable): Option[DefinedTypeST] =
    parentReference.flatMap(r => symbolTable.findType(r.name))

  def checkDeclaration(symbolTable: SymbolTable): Unit = {
    methods.values.foreach { m =>
      m.declaredTypes.foreach(t => checkType(symbolTable, t))
    }
  }

  @tailrec
  final protected def checkType(symbolTable: SymbolTable, actualType: ReturnType): Unit = {
    actualType match {
      case _: VoidType => ()
      case _: PrimitiveType => ()
      case rt: ReferenceType =>
        val definedType = resolve(rt, symbolTable)
        rt.genericArg match {
          case Some(_) if definedType.genericParam.isEmpty =>
            throw new SemanticException(rt.token, s"type ${rt.name} is not generic and cannot take a type argument")
          case Some(arg) => checkType(symbolTable, arg)
          case None => ()
        }
      case gt: GenericType =>
        if !genericParam.exists(p => p.lexeme == gt.token.lexeme) then
          throw new SemanticException(gt.token, s"type parameter ${gt.token.lexeme} is not declared in $name")
      case at: ArrayType => checkType(symbolTable, at.base)
    }
  }

  protected def resolve(reference: ReferenceType, symbolTable: SymbolTable): DefinedTypeST =
    symbolTable.findType(reference.name).getOrElse(
      throw new SemanticException(reference.token, s"type ${reference.name} used in $name is not declared")
    )

  protected def checkNotCircular(symbolTable: SymbolTable): Unit = {
    @tailrec
    def reachesItself(current: Option[DefinedTypeST], visited: Set[String]): Boolean =
      current match {
        case None => false
        case Some(t) if t.name == name => true
        case Some(t) if visited.contains(t.name) => false
        case Some(t) => reachesItself(t.parentType(symbolTable), visited + t.name)
      }

    if reachesItself(parentType(symbolTable), Set.empty) then
      throw new SemanticException(token, s"cyclic inheritance involving $name")
  }

  def insertMethod(method: MethodST): Unit = {
    if methods.contains(method.key) then
      throw new SemanticException(method.token, s"method ${method.name} with ${method.arity} parameters is already declared")
    else {
      method.checkRepeatedParameters()
      methods(method.key) = method
    }
  }

  protected def inheritFrom(parent: DefinedTypeST, substitution: Option[(String, Type)]): Unit = {
    val consolidatedMethods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
    parent.methods.values.foreach { pm =>
      if pm.isInheritable then {
        val inherited = pm.instantiateMethod(substitution)
        methods.get(inherited.key) match {
          case None => consolidatedMethods(inherited.key) = inherited
          case Some(own) if inherited.isStatic => throw new SemanticException(own.token, s"method ${own.name} in $name cannot redefine static method ${own.name} inherited from ${parent.name}")
          case Some(own) if own.isStatic => throw new SemanticException(own.token, s"static method ${own.name} in $name cannot redefine instance method ${own.name} inherited from ${parent.name}")
          case Some(own) if !own.sameSignature(inherited) => throw new SemanticException(own.token, s"method ${own.name} in $name does not match the signature of method ${own.name} inherited from ${parent.name}")
          case Some(own) => consolidatedMethods(own.key) = own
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

  protected def checkImplements(interface: DefinedTypeST, substitution: Option[(String, Type)]): Unit = {
    interface.methods.values.foreach { im =>
      val required = im.instantiateMethod(substitution)
      methods.get(required.key) match {
        case None => throw new SemanticException(token, s"class $name does not implement method ${required.name} of interface ${interface.name}")
        case Some(own) if own.isStatic =>
          throw new SemanticException(errorTokenFor(own), s"static ${methodDescription(own)} cannot implement method ${required.name} of interface ${interface.name}")
        case Some(own) if !own.sameSignature(required) =>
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
      parentType(symbolTable).foreach { parent =>
        parent.consolidate(symbolTable)
        inheritFrom(parent, parentReference.flatMap(r => substitutionFor(parent, r)))
      }
      checkInterfaceImplementation(symbolTable)
      consolidated = true
    }
  }
}