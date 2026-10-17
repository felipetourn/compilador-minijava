package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.ExpressionType
import compiler.semantic.SemanticException

sealed abstract class Chained extends ASTNode, Chainable {
  final def check(receiverType: ExpressionType): ExpressionType = {
    continueChain(checkLink(receiverType))
  }

  final def isAssignable: Boolean = assignable(isLinkAssignable)

  protected def checkLink(receiverType: ExpressionType): ExpressionType

  protected def isLinkAssignable: Boolean
}

case class ChainedVar(token: Token) extends Chained {

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = throw new SemanticException(token, "not checked yet")

  override protected def isLinkAssignable: Boolean = true
}

case class ChainedMethod(token: Token, args: List[Expression]) extends Chained {

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = throw new SemanticException(token, "not checked yet")

  override protected def isLinkAssignable: Boolean = false
}

case class ArrayAccess(token: Token, index: Expression) extends Chained {

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = throw new SemanticException(token, "not checked yet")

  override protected def isLinkAssignable: Boolean = true
}
