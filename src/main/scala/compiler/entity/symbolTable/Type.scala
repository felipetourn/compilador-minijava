package compiler.entity.symbolTable

import compiler.entity.*
import compiler.semantic.SymbolTable

import scala.annotation.tailrec

sealed trait Type

case class ReferenceType(token: Token, genericArg: Option[Type]) extends Type {
  def name: String = token.lexeme
}

case class GenericType(token: Token) extends Type

case class PrimitiveType(token: Token) extends Type

object PrimitiveType {
  val intType: PrimitiveType = PrimitiveType(Token(TokenType.KW_INT, "int", 0))
  val floatType: PrimitiveType = PrimitiveType(Token(TokenType.KW_FLOAT, "float", 0))
  val doubleType: PrimitiveType = PrimitiveType(Token(TokenType.KW_DOUBLE, "double", 0))
  val charType: PrimitiveType = PrimitiveType(Token(TokenType.KW_CHAR, "char", 0))
  val booleanType: PrimitiveType = PrimitiveType(Token(TokenType.KW_BOOLEAN, "boolean", 0))

  val numericTypes: List[PrimitiveType] = List(charType, intType, floatType, doubleType)

  def promote(left: PrimitiveType, right: PrimitiveType): PrimitiveType =
    List(doubleType, floatType).find(p => p.sameType(left) || p.sameType(right)).getOrElse(intType)
}

case class ArrayType private(base: Type, dims: Int) extends Type

extension (t: Type)
  def substituteType(substitution: Map[String, Type]): Type = {
    t match {
      case pt: PrimitiveType => pt
      case rt: ReferenceType => ReferenceType(rt.token, rt.genericArg.map(a => a.substituteType(substitution)))
      case gt: GenericType => substitution.getOrElse(gt.token.lexeme, gt)
      case at: ArrayType => ArrayType.withDims(at.base.substituteType(substitution), at.dims)
    }
  }

  def freeGenerics: Set[String] = {
    t match {
      case _: PrimitiveType => Set.empty
      case rt: ReferenceType => rt.genericArg.map(_.freeGenerics).getOrElse(Set.empty)
      case gt: GenericType => Set(gt.token.lexeme)
      case at: ArrayType => at.base.freeGenerics
    }
  }

  def erasure: Type = {
    t match {
      case pt: PrimitiveType => pt
      case rt: ReferenceType => ReferenceType(rt.token, None)
      case _: GenericType => ReferenceType.objectType
      case at: ArrayType => ArrayType.withDims(at.base.erasure, at.dims)
    }
  }

  def isNumeric: Boolean = {
    t match {
      case pt: PrimitiveType => PrimitiveType.numericTypes.exists(_.sameType(pt))
      case _ => false
    }
  }

  def isFloating: Boolean = {
    t match {
      case pt: PrimitiveType => pt.sameType(PrimitiveType.floatType) || pt.sameType(PrimitiveType.doubleType)
      case _ => false
    }
  }

case class VoidType(token: Token)

object VoidType {
  val voidType: VoidType = VoidType(Token(TokenType.KW_VOID, "void", 0))
}

type ReturnType = Type | VoidType

case class NullType(token: Token)

type ExpressionType = ReturnType | NullType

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

extension (t: ExpressionType)
  def conformsTo(targetType: Type): Boolean = {
    (t, targetType) match {
      case (_: VoidType, _) => false
      case (_: NullType, _: PrimitiveType) => false
      case (_: NullType, _) => true
      case (source: Type, _) if source.sameType(targetType) => true
      case (_: (ReferenceType | ArrayType), target: ReferenceType) if target.sameType(ReferenceType.objectType) => true
      case (source: ReferenceType, target: ReferenceType) =>
        SymbolTable.instance.findType(source.name)
          .filter(_.isValid)
          .exists(_.instantiatedSupertypes(source).exists(_.conformsTo(target)))
      case _ => false
    }
  }

  def convertsTo(target: Type): Boolean = {
    (t, target) match {
      case (source: PrimitiveType, destination: PrimitiveType)
        if source.isNumeric && destination.isNumeric && !destination.sameType(PrimitiveType.charType) =>
        PrimitiveType.numericTypes.indexWhere(_.sameType(source)) <= PrimitiveType.numericTypes.indexWhere(_.sameType(destination))
      case _ => t.conformsTo(target)
    }
  }

  def displayName: String = {
    t match {
      case pt: PrimitiveType => pt.token.lexeme
      case gt: GenericType => gt.token.lexeme
      case rt: ReferenceType => rt.name + rt.genericArg.map(a => s"<${a.displayName}>").getOrElse("")
      case at: ArrayType => at.base.displayName + "[]" * at.dims
      case _: VoidType => "void"
      case _: NullType => "null"
    }
  }

object ReferenceType {
  val objectType: ReferenceType = ReferenceType(Token(TokenType.CLASS_IDENTIFIER, "Object", 0), None)
  val stringType: ReferenceType = ReferenceType(Token(TokenType.CLASS_IDENTIFIER, "String", 0), None)
}

object ArrayType {
  def withDims(t: Type, dims: Int): Type = (t, dims) match {
    case (_, 0) => t
    case (ArrayType(base, d), n) => new ArrayType(base, d + n)
    case (_, n) => new ArrayType(t, n)
  }
}