package compiler.entity.symbolTable

import compiler.entity.Token

class AttributeST(
                   val token: Token,
                   val attributeType: Type,
                   val visibility: Visibility
                 ) extends MemberST {

  def instantiateAttribute(substitution: Option[(String, Type)]): AttributeST = {
    substitution match {
      case None => this
      case Some((param, arg)) =>
        val newAttributeType = attributeType.substituteType(Map(param -> arg))
        new AttributeST(token, newAttributeType, visibility)
    }
  }
}
