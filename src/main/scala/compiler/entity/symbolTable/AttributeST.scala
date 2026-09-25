package compiler.entity.symbolTable

import compiler.entity.Token

class AttributeST(
                   val token: Token,
                   val attributeType: Type,
                   val visibility: Visibility
                 ) extends MemberST {

}
