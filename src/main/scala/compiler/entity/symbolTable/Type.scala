package compiler.entity.symbolTable

import compiler.entity.*

import scala.annotation.tailrec

sealed trait Type

case class ReferenceType(token: Token, genericArg: Option[Type]) extends Type {
  def name: String = token.lexeme
}

case class GenericType(token: Token) extends Type

case class PrimitiveType(token: Token) extends Type

case class ArrayType private(base: Type, dims: Int) extends Type

extension (t: Type)
  def substituteType(paramName: String, newType: Type): Type = {
    t match {
      case pt: PrimitiveType => pt
      case rt: ReferenceType => ReferenceType(rt.token, rt.genericArg.map(a => a.substituteType(paramName, newType)))
      case gt: GenericType => if gt.token.lexeme == paramName then newType else gt
      case at: ArrayType => ArrayType.withDims(at.base.substituteType(paramName, newType), at.dims)
    }
  }

case class VoidType(token: Token)

type ReturnType = Type | VoidType

extension (t: ReturnType)
  @tailrec
  def sameType(other: ReturnType): Boolean = {
    (t, other) match {
      case (x: PrimitiveType, y: PrimitiveType) => x.token.lexeme == y.token.lexeme
      case (x: GenericType, y: GenericType) => x.token.lexeme == y.token.lexeme
      case (x: ReferenceType, y: ReferenceType) =>
        x.name == y.name &&
          ((x.genericArg, y.genericArg) match {
            case (None, None) => true
            case (Some(xGen), Some(yGen)) => xGen.sameType(yGen)
            case _ => false
          })
      case (_: VoidType, _: VoidType) => true
      case (x: ArrayType, y: ArrayType) => x.dims == y.dims && x.base.sameType(y.base)
      case _ => false
    }
  }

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