import entity.{Token, TokenType}
import lexer.{Lexer, LexicalException}
import sourcemanager.DetailedEfficientSourceManager

import java.io.PrintStream
import java.nio.charset.StandardCharsets

object Main:
  def main(args: Array[String]): Unit =
    System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8))
    if args.length != 1 then
      System.out.println("Use: java -jar Compilador.jar <source-file>")
      return

    var errorCount = 0
    try
      val manager = DetailedEfficientSourceManager()
      manager.open(args(0))
      val lexer = Lexer(manager)

      var keepGoing = true
      while keepGoing do
        try
          val token = lexer.nextToken()
          printToken(token)
          if token.tokenType == TokenType.EOF then keepGoing = false
        catch
          case e: LexicalException =>
            errorCount += 1
            System.out.println(s"Lexic error in line ${e.line}: ${e.lexeme} ${e.getMessage}")
            System.out.println(s"Detail: ${e.lineText}")
            System.out.println(" " * (7 + e.column) + "^")
            System.out.println(s"[Error:${e.lexeme}|${e.line}]")
      System.out.println()
      if errorCount == 0 then System.out.println("[SinErrores]")
    catch
      case e: java.io.FileNotFoundException =>
        System.out.println(s"Can't open file: ${args(0)}")
      case e: java.io.IOException =>
        System.out.println(s"Can't read: ${e.getMessage}")

  private def printToken(t: Token): Unit =
    System.out.println(s"(${t.tokenType.display},${t.lexeme},${t.line})")
    System.out.println(s"    value=[${t.value}]")