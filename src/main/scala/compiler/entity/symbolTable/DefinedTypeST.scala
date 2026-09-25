package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec
import scala.collection.mutable

abstract class DefinedTypeST(val token: Token) {
  var genericParam: Option[Token] = None
  private val methods = mutable.LinkedHashMap.empty[(String, Int), MethodST]

  def name: String = token.lexeme

  def parentType(symbolTable: SymbolTable): Option[DefinedTypeST]

  def checkDeclaration(symbolTable: SymbolTable): Unit

  protected def resolve(reference: ReferenceType, symbolTable: SymbolTable): DefinedTypeST =
    symbolTable.findType(reference.name).getOrElse(
      throw new SemanticException(reference.token, s"type ${reference.name} is not declared")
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
