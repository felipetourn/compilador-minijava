package compiler.parser

import compiler.entity.TokenType.*
import compiler.entity.{Token, TokenType}
import compiler.lexer.Lexer
import compiler.parser.Firsts.*

import scala.annotation.tailrec
import scala.collection.mutable.ListBuffer

class Parser(private val lexer: Lexer) {
  private var actualToken: Token = lexer.nextToken()
  private val errors = ListBuffer.empty[SyntacticException]

  private def logError(e: SyntacticException): Unit = errors += e

  def detectedErrors: List[SyntacticException] = errors.toList

  private def matchToken(expected: TokenType): Unit =
    if actualToken.tokenType == expected then
      actualToken = lexer.nextToken()
    else
      handleError(expected.description)

  private def matchOpcional(t: TokenType): Boolean =
    if actualToken.tokenType == t then {
      matchToken(t)
      true
    } else false

  private def expect(expected: Set[TokenType]): Nothing =
    handleError(describe(expected))

  private def describe(types: Set[TokenType]): String =
    val (names, rest) = nombresOrdenados.foldLeft((List.empty[String], types)) {
      case ((acc, pendent), (set, name)) =>
        if set.subsetOf(pendent) then (acc :+ name, pendent -- set)
        else (acc, pendent)
    }
    val parts = names ++ rest.toSeq.map(_.description).sorted
    parts match
      case Seq(one) => one
      case init :+ last => s"${init.mkString(", ")} or $last"
      case _ => "a valid token"

  private def handleError(expected: String): Nothing =
    throw SyntacticException(actualToken, expected)

  private def tryProduction(production: () => Unit,
                            recoveryTokens: Set[TokenType],
                            consume: Set[TokenType] = Set.empty): Unit = {
    try production()
    catch case e: SyntacticException =>
      logError(e)
      synchronize(recoveryTokens)
      if consume.contains(actualToken.tokenType) then matchToken(actualToken.tokenType)
  }

  private def synchronize(recoveryTokens: Set[TokenType]): Unit =
    while !recoveryTokens.contains(actualToken.tokenType) && actualToken.tokenType != EOF do
      actualToken = lexer.nextToken()

  private def inContext[T](name: String)(production: => T): T =
    try production
    catch case e: SyntacticException if e.context.isEmpty =>
      throw e.withContext(name)

  private def qualifyContext[T](name: String)(production: => T): T =
    try production
    catch case e: SyntacticException =>
      throw e.withContext(name)

  def inicial(): Unit = {
    listaClases()
    matchToken(EOF)
  }

  @tailrec
  private def listaClases(): Unit =
    actualToken.tokenType match {
      case KW_CLASS =>
        tryProduction(() => clase(), Set(KW_CLASS, KW_INTERFACE))
        listaClases()
      case KW_INTERFACE =>
        tryProduction(() => interfaz(), Set(KW_CLASS, KW_INTERFACE))
        listaClases()
      case EOF => ()
      case _ =>
        logError(SyntacticException(actualToken, describe(Set(KW_CLASS, KW_INTERFACE, EOF))))
        synchronize(Set(KW_CLASS, KW_INTERFACE))
        listaClases()
    }

  private def clase(): Unit = inContext("a class declaration") {
    matchToken(KW_CLASS)
    tryProduction(() => {
      matchToken(CLASS_IDENTIFIER)
      genericidadOpcional()
      herenciaOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMiembros()
    matchToken(CBRACE)
  }

  private def interfaz(): Unit = inContext("an interface declaration") {
    matchToken(KW_INTERFACE)
    tryProduction(() => {
      matchToken(CLASS_IDENTIFIER)
      genericidadOpcional()
      extensionOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMetodosInterfaz()
    matchToken(CBRACE)
  }

  private def genericidadOpcional(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        matchToken(GEN_IDENTIFIER)
        matchToken(GREATER)
      case _ => ()
    }

  private def herenciaOpcional(): Unit =
    actualToken.tokenType match {
      case t@(KW_EXTENDS | KW_IMPLEMENTS) =>
        matchToken(t)
        tipoReferencia()
      case _ => ()
    }

  private def extensionOpcional(): Unit =
    actualToken.tokenType match {
      case KW_EXTENDS =>
        matchToken(KW_EXTENDS)
        tipoReferencia()
      case _ => ()
    }

  @tailrec
  private def listaMiembros(): Unit =
    if primerosDeMiembro.contains(actualToken.tokenType) then {
      tryProduction(() => miembro(), Set(SEMICOLON, CBRACE), Set(SEMICOLON))
      listaMiembros()
    } else {
      ()
    }

  @tailrec
  private def listaMetodosInterfaz(): Unit =
    if primerosDeTipoMetodo.contains(actualToken.tokenType) then {
      metodoInterfaz()
      listaMetodosInterfaz()
    } else {
      ()
    }

  private def miembro(): Unit = inContext("a class member") {
    visibilidad()
    miembroSinVis()
  }

  private def visibilidad(): Unit =
    actualToken.tokenType match {
      case t@(KW_PUBLIC | KW_PRIVATE) => matchToken(t)
      case _ => ()
    }

  private def miembroSinVis(): Unit =
    actualToken.tokenType match {
      case KW_STATIC =>
        inContext("a static method declaration") {
          matchToken(KW_STATIC)
          tipoMetodo()
          matchToken(METVAR_IDENTIFIER)
          argsFormales()
          bloque()
        }
      case KW_VOID =>
        inContext("a method declaration") {
          matchToken(KW_VOID)
          matchToken(METVAR_IDENTIFIER)
          argsFormales()
          bloque()
        }
      case t if tiposPrimitivos.contains(t) =>
        inContext("a field declaration") {
          tipoPrimitivo()
          dimensionesOpcionales()
          matchToken(METVAR_IDENTIFIER)
          restoMiembro()
        }
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        tipoGenericoOpcional()
        restoIdClase()
      case GEN_IDENTIFIER =>
        inContext("a field declaration") {
          matchToken(GEN_IDENTIFIER)
          dimensionesOpcionales()
          matchToken(METVAR_IDENTIFIER)
          restoMiembro()
        }
      case _ => expect(primerosDeMiembroSinVis)
    }

  private def restoIdClase(): Unit =
    actualToken.tokenType match {
      case OPAREN => restoConstructor()
      case OBRACKET | METVAR_IDENTIFIER =>
        inContext("a field declaration") {
          dimensionesOpcionales()
          matchToken(METVAR_IDENTIFIER)
          restoMiembro()
        }
      case _ => expect(Set(OPAREN, OBRACKET, METVAR_IDENTIFIER))
    }

  private def restoConstructor(): Unit = inContext("a constructor declaration") {
    argsFormales()
    bloque()
  }

  private def restoAtributo(): Unit = inContext("a field declaration") {
    inicOpcional()
    matchToken(SEMICOLON)
  }

  private def restoMetodo(): Unit = inContext("a method declaration") {
    argsFormales()
    bloque()
  }

  private def restoMiembro(): Unit =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON => restoAtributo()
      case OPAREN => restoMetodo()
      case _ => expect(Set(ASSIGN, SEMICOLON, OPAREN))
    }

  private def metodoInterfaz(): Unit = inContext("an interface method") {
    tipoMetodo()
    matchToken(METVAR_IDENTIFIER)
    argsFormales()
    matchToken(SEMICOLON)
  }

  private def tipoMetodo(): Unit =
    actualToken.tokenType match {
      case KW_VOID => matchToken(KW_VOID)
      case t if primerosDeTipo.contains(t) => tipo()
      case _ => expect(primerosDeTipoMetodo)
    }

  private def tipo(): Unit = inContext("a type") {
    tipoBase()
    dimensionesOpcionales()
  }

  private def tipoBase(): Unit =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => tipoPrimitivo()
      case CLASS_IDENTIFIER => tipoReferencia()
      case GEN_IDENTIFIER => matchToken(GEN_IDENTIFIER)
      case _ => expect(primerosDeTipo)
    }

  @tailrec
  private def dimensionesOpcionales(): Unit =
    if (actualToken.tokenType == OBRACKET) {
      matchToken(OBRACKET)
      matchToken(CBRACKET)
      dimensionesOpcionales()
    } else {
      ()
    }

  private def tipoReferencia(): Unit =
    if (actualToken.tokenType == CLASS_IDENTIFIER) {
      matchToken(CLASS_IDENTIFIER)
      tipoGenericoOpcional()
    } else {
      expect(Set(CLASS_IDENTIFIER))
    }

  private def tipoPrimitivo(): Unit =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => matchToken(t)
      case _ => expect(tiposPrimitivos)
    }

  private def tipoGenericoOpcional(): Unit =
    if (actualToken.tokenType == LESS) {
      matchToken(LESS)
      instanciadoOParametrico()
      matchToken(GREATER)
    } else {
      ()
    }

  private def instanciadoOParametrico(): Unit =
    actualToken.tokenType match {
      case GEN_IDENTIFIER => matchToken(GEN_IDENTIFIER)
      case CLASS_IDENTIFIER => matchToken(CLASS_IDENTIFIER); tipoGenericoOpcional()
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER))
    }

  private def argsFormales(): Unit = inContext("a formal argument list") {
    matchToken(OPAREN)
    listaArgsFormalesOpcionales()
    matchToken(CPAREN)
  }

  private def listaArgsFormalesOpcionales(): Unit =
    if (primerosDeTipo.contains(actualToken.tokenType)) {
      listaArgsFormales()
    } else {
      ()
    }

  private def listaArgsFormales(): Unit =
    argFormal()
    restoArgumentos()

  @tailrec
  private def restoArgumentos(): Unit =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      argFormal()
      restoArgumentos()
    } else {
      ()
    }

  private def argFormal(): Unit =
    tipo()
    matchToken(METVAR_IDENTIFIER)

  private def bloque(): Unit = {
    matchToken(OBRACE)
    listaSentencias()
    matchToken(CBRACE)
  }

  @tailrec
  private def listaSentencias(): Unit =
    if (primerosDeSentencia.contains(actualToken.tokenType)) {
      tryProduction(() => sentencia(), Set(SEMICOLON, CBRACE), Set(SEMICOLON))
      listaSentencias()
    } else {
      ()
    }

  private def sentencia(): Unit = inContext("a statement") {
    actualToken.tokenType match {
      case SEMICOLON => matchToken(SEMICOLON)
      case KW_VAR => varLocal(); matchToken(SEMICOLON)
      case KW_RETURN => returnMet(); matchToken(SEMICOLON)
      case KW_IF => ifMet()
      case KW_WHILE => whileMet()
      case OBRACE => bloque()
      case KW_FOR => forMet()
      case t if tiposPrimitivos.contains(t) =>
        tipoPrimitivo()
        dimensionesOpcionales()
        listaDecl()
        matchToken(SEMICOLON)
      case GEN_IDENTIFIER =>
        matchToken(GEN_IDENTIFIER)
        dimensionesOpcionales()
        listaDecl()
        matchToken(SEMICOLON)
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoSentIdClase()
      case t if primerosDeExpresionSinIdClase.contains(t) => expresionSinIdClase(); matchToken(SEMICOLON)
      case _ => expect(primerosDeSentencia)
    }
  }

  private def listaDecl(): Unit = inContext("a variable declaration") {
    if (actualToken.tokenType == METVAR_IDENTIFIER) {
      matchToken(METVAR_IDENTIFIER)
      inicOpcional()
      restoListaDecl()
    } else {
      expect(Set(METVAR_IDENTIFIER))
    }
  }

  private def inicOpcional(): Unit =
    if matchOpcional(ASSIGN) then expresion()
    else {
      ()
    }

  private def restoListaDecl(): Unit =
    if matchOpcional(COMMA) then listaDecl()
    else {
      ()
    }

  private def restoSentIdClase(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        instanciadoOParametrico()
        matchToken(GREATER)
        dimensionesOpcionales()
        listaDecl()
        matchToken(SEMICOLON)
      case OBRACKET | METVAR_IDENTIFIER =>
        dimensionesOpcionales()
        listaDecl()
        matchToken(SEMICOLON)
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActuales()
        colaExpresion()
        matchToken(SEMICOLON)
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def colaExpresion(): Unit = {
    restoReferencia()
    postfijoOpcional()
    restoExpresionCompuestaOpcional()
    restoExpresion()
  }

  private def expresionSinIdClase(): Unit = inContext("an expression") {
    expresionCompuestaSinIdClase()
    restoExpresion()
  }

  private def expresionCompuestaSinIdClase(): Unit = {
    expresionBasicaSinIdClase()
    restoExpresionCompuestaOpcional()
  }

  private def expresionBasicaSinIdClase(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => operadorUnario(); operando()
      case t if primerosDeOperandoSinIdClase.contains(t) => operandoSinIdClase()
      case _ => expect(primerosDeExpresionSinIdClase)
    }

  private def operandoSinIdClase(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimarioSinIdClase.contains(t) => referenciaSinIdClase(); postfijoOpcional()
      case _ => expect(primerosDeOperandoSinIdClase)
    }

  private def referenciaSinIdClase(): Unit = {
    primarioSinIdClase()
    restoReferencia()
  }

  private def primarioSinIdClase(): Unit =
    actualToken.tokenType match {
      case KW_THIS => matchToken(KW_THIS)
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoIdMetVar()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case OPAREN => expresionParentizada()
      case _ => expect(primerosDePrimarioSinIdClase)
    }

  private def restoIdMetVar(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActuales()
      case ARROW =>
        matchToken(ARROW)
        expresion()
      case _ => ()
    }

  private def varLocal(): Unit = inContext("a local variable declaration") {
    if (actualToken.tokenType == KW_VAR) {
      matchToken(KW_VAR)
      matchToken(METVAR_IDENTIFIER)
      matchToken(ASSIGN)
      expresion()
    } else {
      expect(Set(KW_VAR))
    }
  }

  private def returnMet(): Unit = inContext("a return statement") {
    matchToken(KW_RETURN)
    expresionOpcional()
  }

  private def expresionOpcional(): Unit =
    if (primerosDeExpresion.contains(actualToken.tokenType)) {
      expresion()
    } else {
      ()
    }

  private def ifMet(): Unit =
    matchToken(KW_IF)
    matchToken(OPAREN)
    qualifyContext("an if expression") {
      expresion()
    }
    matchToken(CPAREN)
    qualifyContext("an if statement") {
      sentencia()
    }
    elseOpcional()

  private def elseOpcional(): Unit =
    if matchOpcional(KW_ELSE) then
      qualifyContext("an else statement") {
        sentencia()
      }
    else {
      ()
    }

  private def whileMet(): Unit =
    matchToken(KW_WHILE)
    matchToken(OPAREN)
    qualifyContext("a while expression") {
      expresion()
    }
    matchToken(CPAREN)
    qualifyContext("a while statement") {
      sentencia()
    }

  private def forMet(): Unit =
    matchToken(KW_FOR)
    matchToken(OPAREN)
    qualifyContext("a for body") {
      forCuerpo()
    }
    matchToken(CPAREN)
    qualifyContext("a for statement") {
      sentencia()
    }

  private def forCuerpo(): Unit =
    actualToken.tokenType match {
      case SEMICOLON =>
        matchToken(SEMICOLON)
        restoForClasico()
      case KW_VAR =>
        matchToken(KW_VAR)
        matchToken(METVAR_IDENTIFIER)
        restoForVar()
      case t if tiposPrimitivos.contains(t) =>
        tipoPrimitivo()
        dimensionesOpcionales()
        matchToken(METVAR_IDENTIFIER)
        restoForDecl()
      case GEN_IDENTIFIER =>
        matchToken(GEN_IDENTIFIER)
        dimensionesOpcionales()
        matchToken(METVAR_IDENTIFIER)
        restoForDecl()
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoForIdClase()
      case t if primerosDeExpresionSinIdClase.contains(t) =>
        expresionSinIdClase()
        matchToken(SEMICOLON)
        restoForClasico()
      case _ => expect(primerosDeForCuerpo)
    }

  private def restoForVar(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        matchToken(ASSIGN)
        expresion()
        matchToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        matchToken(COLON)
        expresion()
      case _ => expect(Set(ASSIGN, COLON))
    }

  private def restoForDecl(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        matchToken(ASSIGN)
        expresion()
        matchToken(SEMICOLON)
        restoForClasico()
      case SEMICOLON =>
        matchToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        matchToken(COLON)
        expresion()
      case _ => expect(Set(ASSIGN, SEMICOLON, COLON))
    }

  private def restoForIdClase(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        instanciadoOParametrico()
        matchToken(GREATER)
        dimensionesOpcionales()
        matchToken(METVAR_IDENTIFIER)
        restoForDecl()
      case OBRACKET | METVAR_IDENTIFIER =>
        dimensionesOpcionales()
        matchToken(METVAR_IDENTIFIER)
        restoForDecl()
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActuales()
        colaExpresion()
        matchToken(SEMICOLON)
        restoForClasico()
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def restoForClasico(): Unit = {
    expresionOpcional()
    matchToken(SEMICOLON)
    expresionOpcional()
  }

  private def expresion(): Unit = inContext("an expression") {
    expresionCompuesta()
    restoExpresion()
  }

  private def restoExpresion(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        operadorAsignacion()
        expresion()
      case QUESTION =>
        matchToken(QUESTION)
        expresion()
        matchToken(COLON)
        expresion()
      case _ => ()
    }

  private def operadorAsignacion(): Unit = matchToken(ASSIGN)

  private def expresionCompuesta(): Unit = {
    expresionBasica()
    restoExpresionCompuestaOpcional()
  }

  @tailrec
  private def restoExpresionCompuestaOpcional(): Unit =
    if (operadoresBinarios.contains(actualToken.tokenType)) {
      operadorBinario()
      expresionBasica()
      restoExpresionCompuestaOpcional()
    }
    else {
      ()
    }

  private def operadorBinario(): Unit =
    actualToken.tokenType match {
      case t if operadoresBinarios.contains(t) => matchToken(t)
      case _ => expect(operadoresBinarios)
    }

  private def expresionBasica(): Unit = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      operadorUnario()
    }
    operando()
  }

  private def operadorUnario(): Unit =
    actualToken.tokenType match
      case t if operadoresUnarios.contains(t) => matchToken(t)
      case _ => expect(operadoresUnarios)

  private def operando(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimario.contains(t) => referencia(); postfijoOpcional()
      case _ => expect(primerosDeOperando)
    }

  private def postfijoOpcional(): Unit =
    actualToken.tokenType match
      case t if postfijos.contains(t) => matchToken(t)
      case _ => ()

  private def primitivo(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => matchToken(t)
      case _ => expect(literales)
    }

  private def referencia(): Unit =
    primario()
    restoReferencia()

  @tailrec
  private def restoReferencia(): Unit =
    actualToken.tokenType match {
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcional()
        restoReferencia()
      case OBRACKET =>
        accesoArreglo()
        restoReferencia()
      case _ => ()
    }

  private def accesoArreglo(): Unit =
    matchToken(OBRACKET)
    expresion()
    matchToken(CBRACKET)

  private def argsActualesOpcional(): Unit =
    if actualToken.tokenType == OPAREN then argsActuales()

  private def primario(): Unit =
    actualToken.tokenType match {
      case KW_THIS => matchToken(KW_THIS)
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoIdMetVar()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case CLASS_IDENTIFIER => llamadaMetodoEstatico()
      case OPAREN => expresionParentizada()
      case _ => expect(primerosDePrimario)
    }

  private def creacion(): Unit = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) =>
        tipoPrimitivo()
        restoArreglo()
      case GEN_IDENTIFIER =>
        matchToken(GEN_IDENTIFIER)
        restoArreglo()
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoCreacionIdClase()
      case _ => expect(tiposPrimitivos + GEN_IDENTIFIER + CLASS_IDENTIFIER)
    }
  }

  private def restoCreacionIdClase(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        restoDiamante()
      case OPAREN => argsActuales()
      case OBRACKET => restoArreglo()
      case _ => expect(Set(LESS, OPAREN, OBRACKET))
    }

  private def restoDiamante(): Unit =
    actualToken.tokenType match {
      case GREATER =>
        matchToken(GREATER)
        argsActuales()
      case CLASS_IDENTIFIER | GEN_IDENTIFIER =>
        instanciadoOParametrico()
        matchToken(GREATER)
        restoCreacion()
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER, GREATER))
    }

  private def restoArreglo(): Unit =
    matchToken(TokenType.OBRACKET)
    restoCorchete()

  private def restoCorchete(): Unit =
    actualToken.tokenType match {
      case t if primerosDeExpresion.contains(t) =>
        expresion()
        matchToken(CBRACKET)
        restoDimensionesConTamanio()
      case CBRACKET =>
        matchToken(CBRACKET)
        restoDimensionesVacias()
        matchToken(OBRACE)
        listaInicOpcional()
        matchToken(CBRACE)
      case _ => expect(primerosDeExpresion + CBRACKET)
    }

  @tailrec
  private def restoDimensionesVacias(): Unit =
    if (matchOpcional(OBRACKET)) {
      matchToken(CBRACKET)
      restoDimensionesVacias()
    } else {
      ()
    }

  private def listaInicOpcional(): Unit =
    if primerosDeElemInic.contains(actualToken.tokenType) then listaInic()
    else {
      ()
    }

  private def listaInic(): Unit =
    elemInic()
    restoListaInic()

  private def elemInic(): Unit =
    actualToken.tokenType match {
      case OBRACE =>
        matchToken(OBRACE)
        listaInicOpcional()
        matchToken(CBRACE)
      case t if primerosDeExpresion.contains(t) => expresion()
      case _ => expect(primerosDeElemInic)
    }

  private def restoListaInic(): Unit =
    if matchOpcional(COMMA) then listaInicOpcional()
    else {
      ()
    }

  private def restoCreacion(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActuales()
      case OBRACKET => restoArreglo()
      case _ => expect(Set(OPAREN, OBRACKET))
    }

  private def expresionParentizada(): Unit = inContext("a parenthesized expression or lambda") {
    matchToken(OPAREN)
    restoParentizado()
  }

  private def restoParentizado(): Unit =
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresion()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoParenIdMetVar()
      case t if primerosDeExpresionSinIdMetVar.contains(t) =>
        expresionSinIdMetVar()
        matchToken(CPAREN)
      case _ => expect(primerosDeExpresion + CPAREN)
    }

  private def restoParenIdMetVar(): Unit =
    actualToken.tokenType match {
      case COMMA =>
        matchToken(COMMA)
        listaParams()
        matchToken(CPAREN)
        matchToken(ARROW)
        expresion()
      case CPAREN =>
        matchToken(CPAREN)
        flechaOpcional()
      case _ =>
        restoIdMetVar()
        colaExpresion()
        matchToken(CPAREN)
    }

  private def listaParams(): Unit =
    matchToken(METVAR_IDENTIFIER)
    restoListaParams()

  @tailrec
  private def restoListaParams(): Unit =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      matchToken(METVAR_IDENTIFIER)
      restoListaParams()
    } else {
      ()
    }

  private def flechaOpcional(): Unit =
    if matchOpcional(ARROW) then expresion()
    else {
      ()
    }

  private def expresionSinIdMetVar(): Unit = inContext("an expression") {
    expresionCompuestaSinIdMetVar()
    restoExpresion()
  }

  private def expresionCompuestaSinIdMetVar(): Unit = {
    expresionBasicaSinIdMetVar()
    restoExpresionCompuestaOpcional()
  }

  private def expresionBasicaSinIdMetVar(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => operadorUnario(); operando()
      case t if primerosDeOperandoSinIdMetVar.contains(t) => operandoSinIdMetVar()
      case _ => expect(primerosDeExpresionSinIdMetVar)
    }

  private def operandoSinIdMetVar(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimarioSinIdMetVar.contains(t) => referenciaSinIdMetVar(); postfijoOpcional()
      case _ => expect(primerosDeOperandoSinIdMetVar)
    }

  private def referenciaSinIdMetVar(): Unit = {
    primarioSinIdMetVar()
    restoReferencia()
  }

  private def primarioSinIdMetVar(): Unit =
    actualToken.tokenType match {
      case KW_THIS => matchToken(KW_THIS)
      case STRING => matchToken(STRING)
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case CLASS_IDENTIFIER => llamadaMetodoEstatico()
      case OPAREN => expresionParentizada()
      case _ => expect(primerosDePrimarioSinIdMetVar)
    }

  private def llamadaMetodoEstatico(): Unit =
    matchToken(CLASS_IDENTIFIER)
    matchToken(DOT)
    matchToken(METVAR_IDENTIFIER)
    argsActuales()

  private def dimensionesConTamanio(): Unit = {
    matchToken(OBRACKET)
    expresion()
    matchToken(CBRACKET)
    restoDimensionesConTamanio()
  }

  private def restoDimensionesConTamanio(): Unit =
    if actualToken.tokenType == OBRACKET then dimensionesConTamanio()
    else {
      ()
    }

  private def argsActuales(): Unit = inContext("an actual argument list") {
    matchToken(OPAREN)
    listaExpsOpcional()
    matchToken(CPAREN)
  }

  private def listaExpsOpcional(): Unit =
    if primerosDeExpresion.contains(actualToken.tokenType) then listaExps()
    else {
      ()
    }

  private def listaExps(): Unit = {
    expresion()
    restoListaExps()
  }

  private def restoListaExps(): Unit =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      listaExps()
    }
    else {
      ()
    }
}