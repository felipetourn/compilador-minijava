package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.{LocalVariableST, NullType, PrimitiveType, Type, VoidType, conformsTo, displayName}
import compiler.semantic.{SemanticException, SymbolTable}

sealed abstract class Statement extends ASTNode {
  def check(): Unit

  def checkAsBody(): Unit = check()

  protected def checkCondition(condition: Expression): Unit = {
    val conditionType = condition.check()
    if !conditionType.conformsTo(PrimitiveType.booleanType) then
      throw new SemanticException(token, s"condition of ${token.lexeme} must be boolean, but found ${conditionType.displayName}")
  }
}

case class Block(token: Token, statements: List[Statement]) extends Statement {
  override def check(): Unit = {
    SymbolTable.instance.openScope()
    statements.foreach(s => SymbolTable.instance.attempt(s.check()))
    SymbolTable.instance.closeScope()
  }
}

case class EmptyStatement(token: Token) extends Statement {
  override def check(): Unit = {}
}

case class ReturnStatement(token: Token, expression: Option[Expression]) extends Statement {
  override def check(): Unit = {}
}

case class AssignmentStatement(token: Token, assignment: Assignment) extends Statement {
  override def check(): Unit = {
    assignment.check()
  }
}

case class CallStatement(token: Token, expression: Expression) extends Statement {
  override def check(): Unit = {}
}

case class Declarator(token: Token, initialization: Option[Expression]) extends ASTNode

sealed abstract class LocalDeclaration extends Statement {
  def declarators: List[Declarator]

  override def checkAsBody(): Unit =
    throw new SemanticException(token, "local variable declaration must be inside a block")
}

case class VarLocalDeclaration(token: Token, id: Token, initialization: Expression) extends LocalDeclaration {
  def declarators: List[Declarator] = List(Declarator(id, Some(initialization)))

  override def check(): Unit = {
    initialization.check() match {
      case _: NullType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from null")
      case _: VoidType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from a void expression")
      case t: Type => SymbolTable.instance.declareLocalVariable(new LocalVariableST(id, t))
    }
  }
}

case class TypedLocalDeclaration(token: Token, declaredType: Type, declarators: List[Declarator]) extends LocalDeclaration {
  override def check(): Unit = {
    SymbolTable.instance.checkType(declaredType)
    declarators.foreach { d =>
      SymbolTable.instance.attempt {
        d.initialization.foreach { e =>
          val initializationType = e.check()
          if !initializationType.conformsTo(declaredType) then
            throw new SemanticException(d.token, s"incompatible types in initialization of ${d.token.lexeme}: ${initializationType.displayName} does not conform to ${declaredType.displayName}")
        }
        SymbolTable.instance.declareLocalVariable(new LocalVariableST(d.token, declaredType))
      }
    }
  }
}

case class IfStatement(token: Token, condition: Expression, thenStatement: Statement, elseStatement: Option[Statement]) extends Statement {
  override def check(): Unit = {
    SymbolTable.instance.attempt(checkCondition(condition))
    SymbolTable.instance.attempt(thenStatement.checkAsBody())
    elseStatement.foreach(s => SymbolTable.instance.attempt(s.checkAsBody()))
  }
}

case class WhileStatement(token: Token, condition: Expression, body: Statement) extends Statement {
  override def check(): Unit = {
    SymbolTable.instance.attempt(checkCondition(condition))
    SymbolTable.instance.attempt(body.checkAsBody())
  }
}

sealed abstract class ForStatement extends Statement {
  def body: Statement
}

case class ClassicFor(token: Token, initialization: Option[Statement], condition: Option[Expression], update: Option[Expression], body: Statement) extends ForStatement {
  override def check(): Unit = {}
}

case class ForEach(token: Token, declaredType: Option[Type], id: Token, iterable: Expression, body: Statement) extends ForStatement {
  override def check(): Unit = {}
}
