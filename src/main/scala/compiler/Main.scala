package compiler

import compiler.entity.symbolTable.ClassST
import compiler.entity.{Token, TokenType}
import compiler.lexer.{Lexer, LexicalException}
import compiler.parser.{Parser, SyntacticException}
import compiler.semantic.{SemanticException, SymbolTable}
import sourcemanager.DetailedEfficientSourceManager

import java.io.PrintStream
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}

import scala.util.{Success, Try}

object Main:
  private val STACK_SIZE: Long = 512L * 1024 * 1024

  def main(args: Array[String]): Unit =
    var result: Try[Unit] = Success(())
    val compiler = Thread(null, () => result = Try(compile(args)), "compiler", STACK_SIZE)
    compiler.start()
    compiler.join()
    result.get

  private def compile(args: Array[String]): Unit =
    System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8))

    val onlyLexer = args.contains("-l")
    val printAST = args.contains("-ast")
    val files = args.filterNot(_.startsWith("-"))

    if files.length != 1 && files.length != 2 then
      System.out.println("Use: java -jar Compilador.jar [-l | -ast] <source-file> [<output-file>]")
      return

    try
      val manager = DetailedEfficientSourceManager()
      manager.open(files(0))
      val lexer = Lexer(manager)
      if onlyLexer then callLexer(lexer)
      else callParser(lexer, printAST, files.lift(1))
    catch
      case e: LexicalException => reportLexer(e)
      case e: java.io.FileNotFoundException => System.out.println(s"Can't open file: ${files(0)}")
      case e: java.io.IOException => System.out.println(s"Can't read: ${e.getMessage}")

  private def callParser(lexer: Lexer, printAST: Boolean, outputFile: Option[String]): Unit =
    SymbolTable.reset()
    val parser = Parser(lexer)
    try
      parser.inicial()
      val errors = parser.detectedErrors
      if errors.isEmpty then
        SymbolTable.instance.checkDeclarations()
        SymbolTable.instance.consolidate()
        SymbolTable.instance.checkStatements()
        if outputFile.isDefined then SymbolTable.instance.checkMain()
      reportParser(errors)
      reportSemantic(SymbolTable.instance.detectedErrors)
      if errors.isEmpty && SymbolTable.instance.detectedErrors.isEmpty then
        if printAST then reportAST()
        SymbolTable.instance.assignOffsets()
        outputFile.foreach(f => Files.writeString(Path.of(f), SymbolTable.instance.generate().map(_.asm).mkString("\n")))
        System.out.println("Compilacion exitosa")
        System.out.println("[SinErrores]")
    catch case e: SemanticException =>
      reportParser(parser.detectedErrors)
      reportSemantic(SymbolTable.instance.detectedErrors :+ e)

  private def reportParser(errors: List[SyntacticException]): Unit =
    errors.foreach { e =>
      System.out.println(e.getMessage)
      System.out.println(s"[Error:${e.actualToken.lexeme}|${e.actualToken.line}]")
    }

  private def reportSemantic(errors: List[SemanticException]): Unit =
    errors.foreach { e =>
      System.out.println(e.getMessage)
      System.out.println(s"[Error:${e.token.lexeme}|${e.token.line}]")
    }

  private def reportAST(): Unit =
    for
      definedType <- SymbolTable.instance.allTypes
    do
      definedType match
        case classST: ClassST =>
          for
            attribute <- classST.declaredAttributes
            initialization <- attribute.initialization
          do
            System.out.println(s"${definedType.name}.${attribute.name} =")
            System.out.println(describeNode(initialization, 1))
        case _ => ()
      for
        unit <- definedType.declaredUnits
        body <- unit.body
      do
        System.out.println(s"${definedType.name}.${unit.name}(${unit.arity}):")
        System.out.println(describeNode(body, 1))

  private def describeNode(value: Any, depth: Int): String =
    val indent = "  " * depth
    value match
      case token: Token => s"$indent${token.lexeme} (line ${token.line})"
      case None => s"${indent}None"
      case Some(inner) => describeNode(inner, depth)
      case Nil => s"$indent[]"
      case list: List[?] => list.map(describeNode(_, depth)).mkString("\n")
      case node: Product =>
        (s"$indent${node.productPrefix}" :: node.productIterator.map(describeNode(_, depth + 1)).toList).mkString("\n")
      case other => s"$indent$other"

  private def callLexer(lexer: Lexer): Unit =
    var errors = 0
    var keepGoing = true
    while keepGoing do
      try
        val t = lexer.nextToken()
        System.out.println(s"(${t.tokenType.display},${t.lexeme},${t.line})")
        if t.tokenType == TokenType.EOF then keepGoing = false
      catch case e: LexicalException =>
        errors += 1
        reportLexer(e)
    if errors == 0 then System.out.println("[SinErrores]")

  private def reportLexer(e: LexicalException): Unit =
    System.out.println(s"Lexic error in line ${e.line}: ${e.lexeme} => ${e.getMessage}")
    System.out.println(s"Detail: ${e.lineText}")
    System.out.println(" " * (7 + e.column) + "^")
    System.out.println(s"[Error:${e.lexeme}|${e.line}]")