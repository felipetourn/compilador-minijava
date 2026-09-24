package compiler.entity.symbolTable

import compiler.entity.Token

class ParameterST(
                   val token: Token,
                   val paramType: Type) {
  
  def name: String = token.lexeme
}
