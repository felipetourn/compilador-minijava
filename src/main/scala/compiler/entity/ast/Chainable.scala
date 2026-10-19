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

  def lastInChain: Chainable = {
    chain match {
      case None => this
      case Some(c) => c.lastInChain
    }
  }

  protected def decidedByChain(ownProperty: Boolean, linkProperty: Chained => Boolean): Boolean = {
    chain match {
      case None => ownProperty
      case Some(c) => linkProperty(c)
    }
  }
}
