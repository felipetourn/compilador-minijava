package compiler.entity

case class Token(tokenType: TokenType, lexeme: String, line: Int, value: String = "")
