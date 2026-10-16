package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.TokenType.{CHAR, DOUBLE, FLOAT, INTEGER, KW_FALSE, KW_TRUE}
import compiler.entity.symbolTable.{AttributeST, ExpressionType, NullType, PrimitiveType, Type, conformsTo, displayName}
import compiler.semantic.{SemanticException, SymbolTable}

sealed abstract class Expression extends ASTNode {
  def check(symbolTable: SymbolTable): ExpressionType
  def isAssignable: Boolean = false
}

sealed abstract class CompoundExpression extends Expression

sealed abstract class Operand extends CompoundExpression

sealed abstract class Literal extends Operand

sealed abstract class Primary extends Operand {
  var chain: Option[Chained] = None
}

case class PrimitiveLiteral(token: Token) extends Literal {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    token.tokenType match {
      case INTEGER => PrimitiveType.intType
      case FLOAT => PrimitiveType.floatType
      case DOUBLE => PrimitiveType.doubleType
      case CHAR => PrimitiveType.charType
      case KW_TRUE | KW_FALSE => PrimitiveType.booleanType
      case _ => throw new IllegalStateException(s"${token.tokenType}")
    }
  }
}

case class NullLiteral(token: Token) extends Literal {
  override def check(symbolTable: SymbolTable): ExpressionType = NullType(token)
}

case class VarAccess(token: Token) extends Primary {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    // TODO chequear el encadenado
    symbolTable.findVariable(token.lexeme) match {
      case None => throw new SemanticException(token, s"variable ${token.lexeme} is not declared")
      case Some(_: AttributeST) if symbolTable.currentUnit.isStatic =>
        throw new SemanticException(token, s"attribute ${token.lexeme} cannot be used in a static method")
      case Some(v) => v.variableType
    }
  }

  override def isAssignable: Boolean = {
    chain.isEmpty
    //TODO agregar chequeo encadenados
  }
}

case class BinaryExpression(token: Token, left: CompoundExpression, right: CompoundExpression) extends CompoundExpression {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    //TODO implementar
    throw new SemanticException(token, "expression not checked yet")
  }
}

case class UnaryExpression(token: Token, operand: CompoundExpression) extends CompoundExpression {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    //TODO implementar
    throw new SemanticException(token, "expression not checked yet")
  }
}

case class PostfixExpression(token: Token, operand: Primary) extends CompoundExpression {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    //TODO implementar
    throw new SemanticException(token, "expression not checked yet")
  }
}

case class Assignment(token: Token, left: CompoundExpression, right: Expression) extends Expression {
  override def check(symbolTable: SymbolTable): ExpressionType = {
    if !left.isAssignable then throw new SemanticException(token, "left side of the assignment is not assignable")
    left.check(symbolTable) match {
      case leftType: Type =>
        val rightType = right.check(symbolTable)
        if !rightType.conformsTo(leftType) then
          throw new SemanticException(token, s"incompatible types in assignment: ${rightType.displayName} does not conform to ${leftType.displayName}")
        leftType
      case other => throw new IllegalStateException(s"assignable expression of type $other")
    }
  }
}

case class PendingExpression(token: Token) extends Primary {
  // TODO borrar al terminar 1b
  override def check(symbolTable: SymbolTable): ExpressionType = {
    //TODO implementar
    throw new SemanticException(token, "expression not checked yet")
  }
}
