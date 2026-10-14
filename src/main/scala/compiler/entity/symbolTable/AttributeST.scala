package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.ast.Expression

class AttributeST(
                   val token: Token,
                   val attributeType: Type,
                   val declaredIn: ClassST,
                   val visibility: Visibility
                 ) extends MemberST, VariableST {
  var initialization: Option[Expression] = None

  def instantiateAttribute(substitution: Option[(String, Type)]): AttributeST = {
    substitution match {
      case None => this
      case Some((param, arg)) =>
        val newAttributeType = attributeType.substituteType(Map(param -> arg))
        new AttributeST(token, newAttributeType, declaredIn, visibility)
    }
  }

  override def variableType: Type = attributeType
}
