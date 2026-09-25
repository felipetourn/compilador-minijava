package compiler.entity.symbolTable

import compiler.entity.Token

class ConstructorST(
                     token: Token,
                     parameters: List[ParameterST],
                     visibility: Visibility
                   ) extends UnitST(token, parameters, visibility) {

}
