package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Visibility.Public

class MethodST(
                token: Token,
                val returnType: ReturnType,
                parameters: List[ParameterST],
                val isStatic: Boolean = false,
                visibility: Visibility = Public
              ) extends UnitST(token, parameters, visibility) {

  def key: (String, Int) = (name, arity)
}
