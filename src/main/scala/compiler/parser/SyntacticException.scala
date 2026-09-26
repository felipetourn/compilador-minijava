package compiler.parser

import compiler.entity.{Token, TokenType}

class SyntacticException(val actualToken: Token,
                         expected: String,
                         val context: Option[String] = None) extends RuntimeException:

  def withContext(name: String): SyntacticException =
    SyntacticException(actualToken, expected, Some(name))

  private def found: String =
    if actualToken.tokenType == TokenType.EOF then "end of file"
    else s"\"${actualToken.lexeme}\""

  override def getMessage: String =
    val where = context.filterNot(_ == expected).fold("")(c => s" while parsing $c")
    s"Syntactic Error in line ${actualToken.line}$where: $expected was expected but $found was found."

object SyntacticException:

  def inContext[T](name: String)(production: => T): T =
    try production
    catch case e: SyntacticException if e.context.isEmpty =>
      throw e.withContext(name)

  def qualifyContext[T](name: String)(production: => T): T =
    try production
    catch case e: SyntacticException =>
      throw e.withContext(name)
