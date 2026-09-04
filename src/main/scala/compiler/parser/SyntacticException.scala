package compiler.parser

import compiler.entity.{Token, TokenType}

class SyntacticException(val actualToken: Token, expected: String) extends RuntimeException:
  override def getMessage: String =
    s"Syntactic Error in line ${actualToken.line}: $expected was expected but \"${actualToken.lexeme}\" was found."
