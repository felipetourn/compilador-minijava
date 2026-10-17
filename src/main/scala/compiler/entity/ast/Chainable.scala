package compiler.entity.ast

import compiler.entity.symbolTable.ExpressionType

trait Chainable {
  var chain: Option[Chained] = None

  protected def continueChain(receiverType: ExpressionType): ExpressionType = {
    chain match {
      case None => receiverType
      case Some(c) => c.check(receiverType)
    }
  }

  protected def assignable(ownAssignable: Boolean): Boolean = {
    chain match {
      case None => ownAssignable
      case Some(c) => c.isAssignable
    }
  }
}
