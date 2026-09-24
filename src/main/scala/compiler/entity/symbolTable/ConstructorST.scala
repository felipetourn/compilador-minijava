package compiler.entity.symbolTable

import compiler.entity.Token

class ConstructorST(
                     token: Token,
                     parameters: List[ParameterST]
                   ) extends UnitST(token, parameters) {

}
