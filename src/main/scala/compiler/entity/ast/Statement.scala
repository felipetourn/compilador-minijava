package compiler.entity.ast

import compiler.entity.Token

sealed abstract class Statement extends ASTNode {

}

case class Block(token: Token, statements: List[Statement]) extends Statement {

}

case class EmptyStatement(token: Token) extends Statement {

}

case class ReturnStatement(token: Token, expression: Option[Expression]) extends Statement {

}