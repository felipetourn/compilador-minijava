package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.ast.Expression

class AttributeST(
                   val token: Token,
                   val attributeType: Type,
                   val declaredIn: ClassST,
                   val visibility: Visibility,
                   originalAttribute: Option[AttributeST] = None
                 ) extends MemberST, VariableST {
  var initialization: Option[Expression] = None
  private var assignedOffset: Int = 0

  def original: AttributeST = originalAttribute.getOrElse(this)

  def offset: Int = original.assignedOffset

  def offset_=(value: Int): Unit = original.assignedOffset = value

  def instantiateAttribute(substitution: Option[(String, Type)]): AttributeST = {
    substitution match {
      case None => this
      case Some((param, arg)) =>
        val newAttributeType = attributeType.substituteType(Map(param -> arg))
        new AttributeST(token, newAttributeType, declaredIn, visibility, Some(original))
    }
  }

  override def variableType: Type = attributeType
}
