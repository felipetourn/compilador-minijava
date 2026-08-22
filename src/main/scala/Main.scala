import java.io.PrintStream
import java.nio.charset.StandardCharsets

object Main:
  def main(args: Array[String]): Unit =
    if args.length != 1 then
      System.out.println("Use: java -jar Compilador.jar <source-file>")
      return

    val lexer = Lexer()
    try
      lexer.open(args(0))
      var token = lexer.nextToken()
      while token.tokenType != TokenType.EOF do
        printToken(token)
        token = lexer.nextToken()
      printToken(token)
      System.out.println()
      System.out.println("[SinErrores]")
    catch
      case e: LexicalException =>
        System.out.println(s"Lexic error in line ${e.line}: ${e.lexeme} ${e.getMessage}")
        System.out.println()
        System.out.println(s"[Error:${e.lexeme}|${e.line}]")
      case e: java.io.FileNotFoundException =>
        System.out.println(s"Can't open file: ${args(0)}")
      case e: java.io.IOException =>
        System.out.println(s"Can't read: ${e.getMessage}")

  private def printToken(t: Token): Unit =
    System.out.println(s"(${t.tokenType.display},${t.lexeme},${t.line})")