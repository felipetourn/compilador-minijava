package compiler.entity.symbolTable

import compiler.entity.Token

class ParameterST(
                   val token: Token,
                   val paramType: Type
                 ) extends VariableST {

  var offset: Int = 0

  override def variableType: Type = paramType
}
