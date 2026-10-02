package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Visibility.Public

class MethodST(
                token: Token,
                val returnType: ReturnType,
                parameters: List[ParameterST],
                val declaredIn: DefinedTypeST,
                visibility: Visibility = Public,
                val generics: List[GenericType] = List.empty[GenericType],
                val isStatic: Boolean = false
              ) extends UnitST(token, parameters, visibility) {

  def key: (String, Int) = (name, arity)

  override def declaredTypes: List[ReturnType] = returnType :: super.declaredTypes

  def instantiateMethod(substitution: Option[(String, Type)]): MethodST = {
    substitution match {
      case None => this
      case Some((param, arg)) =>
        val newReturnType = returnType match {
          case t: Type => t.substituteType(param, arg)
          case v: VoidType => v
        }
        val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.substituteType(param, arg)))
        new MethodST(token, newReturnType, newParams, declaredIn, visibility, generics, isStatic)
    }
  }

  def sameSignature(other: MethodST): Boolean = {
    other.returnType.sameType(returnType) && other.arity == arity &&
      other.parameters.zip(parameters).forall((p1, p2) => p1.paramType.sameType(p2.paramType))
  }
}
