package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec
import scala.collection.mutable

abstract class DefinedTypeST(val token: Token) extends EntityST {
  var genericParam: Option[Token] = None
  private val methods = mutable.LinkedHashMap.empty[(String, Int), MethodST]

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
            throw new SemanticException(rt.token, s"type ${rt.name} is not generic")
          case Some(arg) => checkType(symbolTable, arg)
          case None => ()
        }
      case gt: GenericType =>
        if !genericParam.exists(p => p.lexeme == gt.token.lexeme) then
          throw new SemanticException(gt.token, s"generic type ${gt.token.lexeme} not defined in $name")
      case at: ArrayType => checkType(symbolTable, at.base)
    }
  }

  protected def resolve(reference: ReferenceType, symbolTable: SymbolTable): DefinedTypeST =
    symbolTable.findType(reference.name).getOrElse(
      throw new SemanticException(reference.token, s"type ${reference.name} is not declared in $name")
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
}
