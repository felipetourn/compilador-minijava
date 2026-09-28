package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Visibility.Public

class MethodST(
                token: Token,
                val returnType: ReturnType,
                parameters: List[ParameterST],
                visibility: Visibility = Public,
                val isStatic: Boolean = false
              ) extends UnitST(token, parameters, visibility) {

  def key: (String, Int) = (name, arity)
  override def declaredTypes: List[ReturnType] = returnType :: super.declaredTypes
}
