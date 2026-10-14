package compiler.entity.symbolTable

import compiler.entity.Token

class ParameterST(
                   val token: Token,
                   val paramType: Type
                 ) extends VariableST {

  override def variableType: Type = paramType
}
