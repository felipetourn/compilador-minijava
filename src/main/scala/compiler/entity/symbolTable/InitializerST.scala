package compiler.entity.symbolTable

import compiler.entity.Token

class InitializerST(token: Token) extends UnitST(token, Nil, Visibility.Public) {
  override def label: String = throw new IllegalStateException(s"initializer of attribute $name has no code of its own")
}
