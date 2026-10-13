package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.Type

sealed abstract class Statement extends ASTNode

case class Block(token: Token, statements: List[Statement]) extends Statement

case class EmptyStatement(token: Token) extends Statement

case class ReturnStatement(token: Token, expression: Option[Expression]) extends Statement

case class AssignmentStatement(token: Token, assignment: Assignment) extends Statement

case class CallStatement(token: Token, expression: Expression) extends Statement

case class Declarator(token: Token, initialization: Option[Expression]) extends ASTNode

sealed abstract class LocalDeclaration extends Statement {
  def declarators: List[Declarator]
}

case class VarLocalDeclaration(token: Token, id: Token, initialization: Expression) extends LocalDeclaration {
  def declarators: List[Declarator] = List(Declarator(id, Some(initialization)))
}

case class TypedLocalDeclaration(token: Token, declaredType: Type, declarators: List[Declarator]) extends LocalDeclaration

case class IfStatement(token: Token, condition: Expression, thenStatement: Statement, elseStatement: Option[Statement]) extends Statement

case class WhileStatement(token: Token, condition: Expression, body: Statement) extends Statement

sealed abstract class ForStatement extends Statement {
  def body: Statement
}

case class ClassicFor(token: Token, initialization: Option[Statement], condition: Option[Expression], update: Option[Expression], body: Statement) extends ForStatement

case class ForEach(token: Token, declaredType: Option[Type], id: Token, iterable: Expression, body: Statement) extends ForStatement
