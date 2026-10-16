package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.{LocalVariableST, NullType, PrimitiveType, Type, VoidType, conformsTo, displayName}
import compiler.semantic.{SemanticException, SymbolTable}

sealed abstract class Statement extends ASTNode {
  def check(symbolTable: SymbolTable): Unit

  def checkAsBody(symbolTable: SymbolTable): Unit = check(symbolTable)

  protected def checkCondition(condition: Expression, symbolTable: SymbolTable): Unit = {
    val conditionType = condition.check(symbolTable)
    if !conditionType.conformsTo(PrimitiveType.booleanType) then
      throw new SemanticException(token, s"condition of ${token.lexeme} must be boolean, but found ${conditionType.displayName}")
  }
}

case class Block(token: Token, statements: List[Statement]) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {
    symbolTable.openScope()
    statements.foreach(s => symbolTable.attempt(s.check(symbolTable)))
    symbolTable.closeScope()
  }
}

case class EmptyStatement(token: Token) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {}
}

case class ReturnStatement(token: Token, expression: Option[Expression]) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {}
}

case class AssignmentStatement(token: Token, assignment: Assignment) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {
    assignment.check(symbolTable)
  }
}

case class CallStatement(token: Token, expression: Expression) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {}
}

case class Declarator(token: Token, initialization: Option[Expression]) extends ASTNode

sealed abstract class LocalDeclaration extends Statement {
  def declarators: List[Declarator]

  override def checkAsBody(symbolTable: SymbolTable): Unit =
    throw new SemanticException(token, "local variable declaration must be inside a block")
}

case class VarLocalDeclaration(token: Token, id: Token, initialization: Expression) extends LocalDeclaration {
  def declarators: List[Declarator] = List(Declarator(id, Some(initialization)))

  override def check(symbolTable: SymbolTable): Unit = {
    initialization.check(symbolTable) match {
      case _: NullType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from null")
      case _: VoidType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from a void expression")
      case t: Type => symbolTable.declareLocalVariable(new LocalVariableST(id, t))
    }
  }
}

case class TypedLocalDeclaration(token: Token, declaredType: Type, declarators: List[Declarator]) extends LocalDeclaration {
  override def check(symbolTable: SymbolTable): Unit = {
    symbolTable.checkType(declaredType)
    declarators.foreach { d =>
      symbolTable.attempt {
        d.initialization.foreach { e =>
          val initializationType = e.check(symbolTable)
          if !initializationType.conformsTo(declaredType) then
            throw new SemanticException(d.token, s"incompatible types in initialization of ${d.token.lexeme}: ${initializationType.displayName} does not conform to ${declaredType.displayName}")
        }
        symbolTable.declareLocalVariable(new LocalVariableST(d.token, declaredType))
      }
    }
  }
}

case class IfStatement(token: Token, condition: Expression, thenStatement: Statement, elseStatement: Option[Statement]) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {
    symbolTable.attempt(checkCondition(condition, symbolTable))
    symbolTable.attempt(thenStatement.checkAsBody(symbolTable))
    elseStatement.foreach(s => symbolTable.attempt(s.checkAsBody(symbolTable)))
  }
}

case class WhileStatement(token: Token, condition: Expression, body: Statement) extends Statement {
  override def check(symbolTable: SymbolTable): Unit = {
    symbolTable.attempt(checkCondition(condition, symbolTable))
    symbolTable.attempt(body.checkAsBody(symbolTable))
  }
}

sealed abstract class ForStatement extends Statement {
  def body: Statement
}

case class ClassicFor(token: Token, initialization: Option[Statement], condition: Option[Expression], update: Option[Expression], body: Statement) extends ForStatement {
  override def check(symbolTable: SymbolTable): Unit = {}
}

case class ForEach(token: Token, declaredType: Option[Type], id: Token, iterable: Expression, body: Statement) extends ForStatement {
  override def check(symbolTable: SymbolTable): Unit = {}
}
