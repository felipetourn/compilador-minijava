package compiler.parser

import compiler.entity.{Token, TokenType}

class SyntacticException(
                          val actualToken: Token,
                          //val tokenType: TokenType,
                          //val lexeme: String,
                          //val line: Int,
                          //val column: Int,
                          //val lineText: String,
                          message: String
                        ) extends RuntimeException(message)
