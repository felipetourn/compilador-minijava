package compiler.entity.ast

import compiler.entity.symbolTable.ExpressionType

sealed abstract class Chained extends ASTNode, Chainable {
  final def check(receiverType: ExpressionType): ExpressionType = {
    continueChain(checkLink(receiverType))
  }

  final def isAssignable: Boolean = assignable(isLinkAssignable)

  protected def checkLink(receiverType: ExpressionType): ExpressionType

  protected def isLinkAssignable: Boolean
}
