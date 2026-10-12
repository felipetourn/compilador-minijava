package compiler.entity.ast

import compiler.entity.Token

sealed abstract class Expression extends ASTNode

sealed abstract class CompoundExpression extends Expression

sealed abstract class Operand extends CompoundExpression

sealed abstract class Literal extends Operand

sealed abstract class Primary extends Operand {
  var chain: Option[Chained] = None
}

case class PrimitiveLiteral(token: Token) extends Literal

case class NullLiteral(token: Token) extends Literal

case class VarAccess(token: Token) extends Primary

case class BinaryExpression(token: Token, left: CompoundExpression, right: CompoundExpression) extends CompoundExpression

case class UnaryExpression(token: Token, operand: CompoundExpression) extends CompoundExpression

case class PostfixExpression(token: Token, operand: Primary) extends CompoundExpression

case class Assignment(token: Token, left: CompoundExpression, right: Expression) extends Expression

case class PendingExpression(token: Token) extends Primary // TODO borrar al terminar 1b
