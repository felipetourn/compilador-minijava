package compiler.parser

import compiler.entity.{Token, TokenType}

class SyntacticException( val actualToken: Token,
                          expected: String,
                          val context: Option[String] = None) extends RuntimeException:

  def withContext(name: String): SyntacticException =
    SyntacticException(actualToken, expected, Some(name))

  override def getMessage: String =
    val where = context.filterNot(_ == expected).fold("")(c => s" while parsing $c")
    s"Syntactic Error in line ${actualToken.line}$where: $expected was expected but \"${actualToken.lexeme}\" was found."
