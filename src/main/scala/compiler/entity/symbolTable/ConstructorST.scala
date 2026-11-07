package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.ast.SuperConstructorCall
import compiler.generation.Instruction
import compiler.generation.Instruction.{LOAD, STORE}
import compiler.generation.LabelGenerator.encodeName
import compiler.semantic.SymbolTable

class ConstructorST(
                     token: Token,
                     parameters: List[ParameterST],
                     visibility: Visibility
                   ) extends UnitST(token, parameters, visibility) {
  override def label: String = s"lblConstructor_$arity@${encodeName(name)}"

  override def returnSequence: List[Instruction] = List(LOAD(3), STORE(arity + 4)) ++ super.returnSequence

  def instantiateConstructor(substitution: Option[(String, Type)]): ConstructorST = {
    substitution match {
      case Some((param, arg)) =>
        val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.substituteType(Map(param -> arg))))
        new ConstructorST(token, newParams, visibility)
      case None => this
    }
  }

  override protected def prologue: List[Instruction] = {
    if callsSuper then List.empty
    else SymbolTable.instance.findType(name) match {
      case Some(c: ClassST) => c.initializeChainAttributes()
      case _ => throw new IllegalStateException(s"constructor $name does not belong to a class")
    }
  }

  private def callsSuper: Boolean = body.exists(_.statements.headOption.exists(_.isInstanceOf[SuperConstructorCall]))
}
