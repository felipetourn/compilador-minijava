package compiler.entity.symbolTable

import compiler.entity.*
import compiler.entity.symbolTable.{ReferenceType, Type}

sealed trait Type

case class ReferenceType(token: Token, genericArg: Option[Type]) extends Type {
  def name: String = token.lexeme
}

case class GenericType(token: Token) extends Type

case class PrimitiveType(token: Token) extends Type

case class ArrayType private (base: Type, dims: Int) extends Type

case class VoidType(token: Token)

type ReturnType = Type | VoidType

object ReferenceType {
  val objectType: ReferenceType = ReferenceType(Token(TokenType.CLASS_IDENTIFIER, "Object", 0), None)
}

object ArrayType {
  def withDims(t: Type, dims: Int): Type = (t, dims) match {
    case (_, 0) => t
    case (ArrayType(base, d), n) => new ArrayType(base, d + n)
    case (_, n) => new ArrayType(t, n)
  }
  }