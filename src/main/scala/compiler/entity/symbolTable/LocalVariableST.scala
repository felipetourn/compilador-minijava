package compiler.entity.symbolTable

import compiler.entity.Token

class LocalVariableST(
                       val token: Token,
                       val variableType: Type
                     ) extends VariableST {

  var offset: Int = 0
}
