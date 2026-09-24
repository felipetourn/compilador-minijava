package compiler.entity.symbolTable

import compiler.entity.Token

class MethodST(
                token: Token,
                val returnType: ReturnType,
                parameters: List[ParameterST],
                val isStatic: Boolean = false
              ) extends UnitST(token, parameters) {

  def key: (String, Int) = (name, arity)
}
