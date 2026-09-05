package compiler

import compiler.lexer.{Lexer, LexicalException}
import compiler.parser.{Parser, SyntacticException}
import sourcemanager.DetailedEfficientSourceManager

import java.io.PrintStream
import java.nio.charset.StandardCharsets

object Main:
  def main(args: Array[String]): Unit =
    System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8))
    if args.length != 1 then
      System.out.println("Use: java -jar Compilador.jar <source-file>")
      return

    try
      val manager = DetailedEfficientSourceManager()
      manager.open(args(0))
      Parser(Lexer(manager)).inicial()
      System.out.println("Compilacion exitosa")
      System.out.println("[SinErrores]")
    catch
      case e: SyntacticException =>
        System.out.println(e.getMessage)
        System.out.println(s"[Error:${e.actualToken.lexeme}|${e.actualToken.line}]")
      case e: LexicalException =>
        System.out.println(s"Lexic error in line ${e.line}: ${e.lexeme} => ${e.getMessage}")
        System.out.println(s"Detail: ${e.lineText}")
        System.out.println(" " * (7 + e.column) + "^")
        System.out.println(s"[Error:${e.lexeme}|${e.line}]")
      case e: java.io.FileNotFoundException =>
        System.out.println(s"Can't open file: ${args(0)}")
      case e: java.io.IOException =>
        System.out.println(s"Can't read: ${e.getMessage}")