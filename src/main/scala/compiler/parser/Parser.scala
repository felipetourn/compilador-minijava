package compiler.parser

import compiler.entity.{Token, TokenType}
import compiler.lexer.Lexer

import scala.annotation.tailrec

class Parser(private val lexer: Lexer) {
  private var actualToken : Token = lexer.nextToken()

  def matchToken(expected: TokenType, message: String): Unit = {
    if (expected.equals(actualToken.tokenType)){
      actualToken = lexer.nextToken()
    } else{
      throw new SyntacticException(actualToken, message)
    }
  }

  def inicial(): Unit = {
    listaClases()
    matchToken(TokenType.EOF, "eof")
  }

  @tailrec
  private def listaClases(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_CLASS => clase(); listaClases()
      case TokenType.KW_INTERFACE => interfaz(); listaClases()
      case TokenType.EOF => ()
      case _ => handleError("\"class\", \"interface\" o fin de archivo")
    }

  private def clase(): Unit =
    matchToken(TokenType.KW_CLASS, "\"class\"")
    matchToken(TokenType.CLASS_IDENTIFIER, "un identificador de clase")
    genericidadOpcional()
    herenciaOpcional()
    matchToken(TokenType.OBRACE, "{")
    listaMiembros()
    matchToken(TokenType.CBRACE, "}")


  private def interfaz(): Unit =
    matchToken(TokenType.KW_INTERFACE, "\"interface\"")
    matchToken(TokenType.CLASS_IDENTIFIER, "un identificador de clase")
    genericidadOpcional()
    extensionOpcional()
    matchToken(TokenType.OBRACE, "{")
    listaMetodosInterfaz()
    matchToken(TokenType.CBRACE, "}")

  private def genericidadOpcional(): Unit =
    actualToken.tokenType match {
      case TokenType.LESS =>
        matchToken(TokenType.LESS, "<")
        matchToken(TokenType.GEN_IDENTIFIER, "un identificador de genericidad")
        matchToken(TokenType.GREATER, ">")
      case _ => ()
    }

  private def herenciaOpcional(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_EXTENDS => matchToken(TokenType.KW_EXTENDS, "\"extends\""); tipoReferencia()
      case TokenType.KW_IMPLEMENTS => matchToken(TokenType.KW_IMPLEMENTS, "\"extends\""); tipoReferencia()
      case _ => ()
    }

  private def extensionOpcional(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_EXTENDS => matchToken(TokenType.KW_EXTENDS, "\"extends\""); tipoReferencia()
      case _ => ()
    }

  private def listaMiembros(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_PUBLIC | TokenType.KW_PRIVATE => miembro()
      case TokenType.KW_STATIC | TokenType.KW_VOID | TokenType.GEN_IDENTIFIER
           | TokenType.CLASS_IDENTIFIER | TokenType.KW_BOOLEAN | TokenType.KW_CHAR
           | TokenType.KW_INT | TokenType.KW_FLOAT | TokenType.KW_DOUBLE => miembroSinVis()
      case _ => ()
    }

  private def listaMetodosInterfaz(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT | TokenType.KW_FLOAT
           | TokenType.KW_DOUBLE | TokenType.CLASS_IDENTIFIER | TokenType.GEN_IDENTIFIER
           | TokenType.KW_VOID => metodoInterfaz()
      case _ => ()
    }

  private def handleError(message: String): Nothing =
    throw SyntacticException(actualToken, message)
}
