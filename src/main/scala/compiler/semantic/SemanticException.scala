package compiler.semantic

import compiler.entity.Token

class SemanticException(val token: Token, message: String) extends RuntimeException {
  override def getMessage: String =
    s"Semantic Error in line ${token.line}: $message"
}
