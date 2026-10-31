package compiler.entity.symbolTable

import compiler.entity.Token

class ConstructorST(
                     token: Token,
                     parameters: List[ParameterST],
                     visibility: Visibility
                   ) extends UnitST(token, parameters, visibility) {
  def label: String = s"lblConstructor_$arity@$name"

  def instantiateConstructor(substitution: Option[(String, Type)]): ConstructorST = {
    substitution match {
      case Some((param, arg)) =>
        val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.substituteType(Map(param -> arg))))
        new ConstructorST(token, newParams, visibility)
      case None => this
    }
  }
}
