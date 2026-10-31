package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.generation.Instruction
import compiler.generation.Instruction.{LOAD, STORE}

class ConstructorST(
                     token: Token,
                     parameters: List[ParameterST],
                     visibility: Visibility
                   ) extends UnitST(token, parameters, visibility) {
  override def label: String = s"lblConstructor_$arity@$name"

  override def returnSequence: List[Instruction] = List(LOAD(3), STORE(arity + 4)) ++ super.returnSequence

  def instantiateConstructor(substitution: Option[(String, Type)]): ConstructorST = {
    substitution match {
      case Some((param, arg)) =>
        val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.substituteType(Map(param -> arg))))
        new ConstructorST(token, newParams, visibility)
      case None => this
    }
  }
}
