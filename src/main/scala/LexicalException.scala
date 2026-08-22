class LexicalException(
                        val lexeme: String,
                        val line: Int,
                        message: String
                      ) extends RuntimeException(message)
  
