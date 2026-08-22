object Main:
  def main(args: Array[String]): Unit =
    if args.length != 1 then
      println("Uso: java -jar Compilador.jar <archivo-fuente>")
      return

    val lexer = Lexer()
    try
      lexer.open(args(0))
      var token = lexer.nextToken()
      while token.tokenType != TokenType.EOF do
        printToken(token)
        token = lexer.nextToken()
      printToken(token)
      println()
      println("[SinErrores]")
    catch
      case e: LexicalException =>
        println(s"Error Léxico en linea ${e.line}: ${e.lexeme} ${e.getMessage}")
        println()
        println(s"[Error:${e.lexeme}|${e.line}]")
      case e: java.io.FileNotFoundException =>
        println(s"No se pudo abrir el archivo: ${args(0)}")
      case e: java.io.IOException =>
        println(s"Error de lectura: ${e.getMessage}")

  private def printToken(t: Token): Unit =
    println(s"(${t.tokenType.display},${t.lexeme},${t.line})")