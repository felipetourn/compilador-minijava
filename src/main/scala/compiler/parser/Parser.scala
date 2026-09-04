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
      case _ => handleError("\"class\", \"interface\" or end of file")
    }

  private def clase(): Unit =
    matchToken(TokenType.KW_CLASS, "\"class\"")
    matchToken(TokenType.CLASS_IDENTIFIER, "a class identifier")
    genericidadOpcional()
    herenciaOpcional()
    matchToken(TokenType.OBRACE, "{")
    listaMiembros()
    matchToken(TokenType.CBRACE, "}")


  private def interfaz(): Unit =
    matchToken(TokenType.KW_INTERFACE, "\"interface\"")
    matchToken(TokenType.CLASS_IDENTIFIER, "a class identifier")
    genericidadOpcional()
    extensionOpcional()
    matchToken(TokenType.OBRACE, "{")
    listaMetodosInterfaz()
    matchToken(TokenType.CBRACE, "}")

  private def genericidadOpcional(): Unit =
    actualToken.tokenType match {
      case TokenType.LESS =>
        matchToken(TokenType.LESS, "<")
        matchToken(TokenType.GEN_IDENTIFIER, "a generic identifier")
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

  @tailrec
  private def listaMiembros(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_PUBLIC | TokenType.KW_PRIVATE | TokenType.KW_STATIC
           | TokenType.KW_VOID | TokenType.GEN_IDENTIFIER | TokenType.CLASS_IDENTIFIER
           | TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT | TokenType.KW_FLOAT
           | TokenType.KW_DOUBLE => miembro(); listaMiembros()
      case _ => ()
    }

  @tailrec
  private def listaMetodosInterfaz(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT | TokenType.KW_FLOAT
           | TokenType.KW_DOUBLE | TokenType.CLASS_IDENTIFIER | TokenType.GEN_IDENTIFIER
           | TokenType.KW_VOID => metodoInterfaz(); listaMetodosInterfaz()
      case _ => ()
    }

  private def miembro(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_PUBLIC | TokenType.KW_PRIVATE => visibilidad(); miembroSinVis()
      case TokenType.KW_STATIC | TokenType.KW_VOID | TokenType.KW_BOOLEAN
           | TokenType.KW_CHAR | TokenType.KW_INT | TokenType.KW_FLOAT
           | TokenType.KW_DOUBLE | TokenType.GEN_IDENTIFIER
           | TokenType.CLASS_IDENTIFIER => miembroSinVis()
      case _ => handleError("\"static\", \"void\", \"boolean\", \"char\", \"int\", \"float\", \"double\"" +
        "a generic identifier or a class identifier")
    }

  private def visibilidad(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_PUBLIC => matchToken(TokenType.KW_PUBLIC, "\"public\"")
      case TokenType.KW_PRIVATE => matchToken(TokenType.KW_PRIVATE, "\"private\"")
      case _ => ()
    }

  private def miembroSinVis(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_STATIC =>
        matchToken(TokenType.KW_STATIC,"\"static\"")
        tipoMetodo()
        matchToken(TokenType.METVAR_IDENTIFIER,"methor or variable identifier")
        argsFormales()
        bloque()
      case TokenType.KW_VOID =>
        matchToken(TokenType.KW_VOID,"\"void\"")
        matchToken(TokenType.METVAR_IDENTIFIER,"method or variable identifier")
        argsFormales()
        bloque()
      case TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT
           | TokenType.KW_FLOAT | TokenType.KW_DOUBLE =>
        tipoPrimitivo()
        dimensionesOpcionales()
        matchToken(TokenType.METVAR_IDENTIFIER,"method or variable identifier")
        restoMiembro()
      case TokenType.CLASS_IDENTIFIER =>
        matchToken(TokenType.CLASS_IDENTIFIER,"class identifier")
        tipoGenericoOpcional()
        restoIdClase()
      case TokenType.GEN_IDENTIFIER =>
        matchToken(TokenType.METVAR_IDENTIFIER,"method or variable identifier")
        dimensionesOpcionales()
        restoMiembro()
      case _ => handleError("\"static\", \"void\", \"boolean\", \"char\", \"int\", \"float\", \"double\"" +
        "a class identifier or a generic identifier")
    }

  private def restoIdClase(): Unit =
    actualToken.tokenType match {
      case TokenType.OPAREN => argsFormales(); bloque()
      case TokenType.OBRACKET =>
        dimensionesOpcionales()
        matchToken(TokenType.METVAR_IDENTIFIER,"method or variable identifier")
        restoMiembro()
      case _ => handleError("( or [")
    }

  private def restoMiembro(): Unit =
    actualToken.tokenType match {
      case TokenType.SEMICOLON => matchToken(TokenType.SEMICOLON, "\";\"")
      case TokenType.OPAREN => argsFormales(); bloque()
      case _ => handleError("( or ;")
    }

  private def metodoInterfaz(): Unit =
    tipoMetodo()
    matchToken(TokenType.METVAR_IDENTIFIER,"method or variable identifier")
    argsFormales()
    matchToken(TokenType.SEMICOLON, "\";\"")

  private def tipoMetodo(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_VOID => matchToken(TokenType.KW_VOID,"\"void\"")
      case TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT
           | TokenType.KW_FLOAT | TokenType.KW_DOUBLE | TokenType.CLASS_IDENTIFIER
           | TokenType.GEN_IDENTIFIER => tipo()
      case _ => handleError("\"void\", \"boolean\", \"char\", \"int\", \"float\", \"double\"" +
        "a class identifier or a generic identifier")
    }

  private def tipo(): Unit =
    tipoBase()
    dimensionesOpcionales()

  private def tipoBase(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_BOOLEAN | TokenType.KW_CHAR | TokenType.KW_INT
                | TokenType.KW_FLOAT | TokenType.KW_DOUBLE => tipoPrimitivo()
      case TokenType.CLASS_IDENTIFIER => tipoReferencia()
      case TokenType.GEN_IDENTIFIER => matchToken(TokenType.GEN_IDENTIFIER, "a generic identifier")
      case _ => handleError("\"boolean\", \"char\", \"int\", \"float\", \"double\"" +
        "a class identifier or a generic identifier")
    }

  @tailrec
  private def dimensionesOpcionales(): Unit =
    if (actualToken.tokenType.equals(TokenType.OBRACKET)){
      matchToken(TokenType.OBRACKET, "\"[\"")
      matchToken(TokenType.CBRACKET, "\"]\"")
      dimensionesOpcionales()
    }

  private def tipoReferencia(): Unit =
    if (actualToken.tokenType.equals(TokenType.CLASS_IDENTIFIER)) {
      matchToken(TokenType.CLASS_IDENTIFIER, "a class identifier")
      tipoGenericoOpcional()
    } else{
      handleError("a class identifier")
    }

  private def tipoPrimitivo(): Unit =
    actualToken.tokenType match {
      case TokenType.KW_BOOLEAN => matchToken(TokenType.KW_BOOLEAN, "\"boolean\"")
      case TokenType.KW_CHAR => matchToken(TokenType.KW_CHAR, "\"char\"")
      case TokenType.KW_INT => matchToken(TokenType.KW_INT, "\"int\"")
      case TokenType.KW_FLOAT => matchToken(TokenType.KW_FLOAT, "\"float\"")
      case TokenType.KW_DOUBLE => matchToken(TokenType.KW_DOUBLE, "\"double\"")
      case _ => handleError("\"boolean\", \"char\", \"int\", \"float\", \"double\"")
    }

  private def tipoGenericoOpcional(): Unit =
    if (actualToken.tokenType.equals(TokenType.LESS)) {
      matchToken(TokenType.LESS, "\"<\"")
      instanciadoOParametrico()
      matchToken(TokenType.LESS, "\">\"")
    }

  private def instanciadoOParametrico(): Unit =
    actualToken.tokenType match {
      case TokenType.CLASS_IDENTIFIER => matchToken(TokenType.CLASS_IDENTIFIER, "a class identifier")
      case TokenType.GEN_IDENTIFIER => matchToken(TokenType.GEN_IDENTIFIER, "a generic identifier")
      case _ => handleError("a class identifier or a generic identifier")
    }

  private def argsFormales(): Unit =
    matchToken(TokenType.OPAREN, "\"(\"")
    listaArgsFormalesOpcionales()
    matchToken(TokenType.CPAREN, "\")\"")

  private def listaArgsFormalesOpcionales(): Unit =
    if (actualToken.tokenType.equals(TokenType.KW_BOOLEAN) | equals(TokenType.KW_CHAR)
      | equals(TokenType.KW_INT) | equals(TokenType.KW_FLOAT) | equals(TokenType.KW_DOUBLE)
      | equals(TokenType.CLASS_IDENTIFIER) | equals(TokenType.GEN_IDENTIFIER)){
        listaArgsFormales()
    }

  private def listaArgsFormales(): Unit =
    argFormal()
    restoArgumentos()

  @tailrec
  private def restoArgumentos(): Unit =
    if (actualToken.tokenType.equals(TokenType.COMMA)){
      matchToken(TokenType.COMMA, "\",\"")
      argFormal()
      restoArgumentos()
    }

  private def argFormal(): Unit =
    tipo()
    matchToken(TokenType.METVAR_IDENTIFIER, "a methor or variable identifier")

  private def bloque(): Unit =
    matchToken(TokenType.OBRACE, "\"{\"")
    listaSentencias()
    matchToken(TokenType.CBRACE, "\"}\"")

  @tailrec
  private def listaSentencias(): Unit =
    if (actualToken.tokenType.equals(TokenType.SEMICOLON)){
      sentencia()
      listaSentencias()
    }

  private def handleError(message: String): Nothing =
    throw SyntacticException(actualToken, message)
}
