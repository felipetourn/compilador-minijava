package compiler.lexer

class LexicalException(
                        val lexeme: String,
                        val line: Int,
                        val column: Int,
                        val lineText: String,
                        message: String
                      ) extends RuntimeException(message)