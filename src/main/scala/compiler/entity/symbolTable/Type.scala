package compiler.entity.symbolTable

import compiler.entity.*
import compiler.entity.symbolTable.{ReferenceType, Type}

sealed trait Type

case class ReferenceType(token: Token, genericArg: Option[Type]) extends Type {
  def name: String = token.lexeme
}

case class GenericType(token: Token) extends Type

object ReferenceType {
  val objectType: ReferenceType = ReferenceType(Token(TokenType.CLASS_IDENTIFIER, "Object", 0), None)
}