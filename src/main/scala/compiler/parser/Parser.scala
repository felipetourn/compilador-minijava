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
      case t if operadoresUnarios.contains(t) => operadorUnario(); operandoSinLambda()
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
        argsActualesOpcional()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case OPAREN => expresionParentizadaSinLambda()
      case _ => expect(primerosDePrimarioSinIdClase)
    }

  private def restoIdMetVar(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActuales()
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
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
      expresionBasicaSinLambda()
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

  private def expresionBasica(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => operadorUnario(); operandoSinLambda()
      case _ => operando()
    }

  private def expresionBasicaSinLambda(): Unit = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      operadorUnario()
    }
    operandoSinLambda()
  }

  private def operadorUnario(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => matchToken(t)
      case _ => expect(operadoresUnarios)
    }

  private def operando(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimario.contains(t) => referencia(); postfijoOpcional()
      case _ => expect(primerosDeOperando)
    }

  private def operandoSinLambda(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimario.contains(t) => referenciaSinLambda(); postfijoOpcional()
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

  private def referenciaSinLambda(): Unit =
    primarioSinLambda()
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

  private def primarioSinLambda(): Unit =
    actualToken.tokenType match {
      case KW_THIS => matchToken(KW_THIS)
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcional()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case CLASS_IDENTIFIER => llamadaMetodoEstatico()
      case OPAREN => expresionParentizadaSinLambda()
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

  private def expresionParentizadaSinLambda(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresion()
    matchToken(CPAREN)
  }

  private def restoParentizado(): Unit =
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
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
        expresionSinThis()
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
    if matchOpcional(ARROW) then expresionSinThis()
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
      case t if operadoresUnarios.contains(t) => operadorUnario(); operandoSinLambda()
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

  private def expresionSinThis(): Unit = inContext("a lambda body") {
    expresionCompuestaSinThis()
    restoExpresionSinThis()
  }

  private def restoExpresionSinThis(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        operadorAsignacion()
        expresionSinThis()
      case QUESTION =>
        matchToken(QUESTION)
        expresionSinThis()
        matchToken(COLON)
        expresionSinThis()
      case _ => ()
    }

  private def expresionCompuestaSinThis(): Unit = {
    expresionBasicaSinThis()
    restoExpresionCompuestaOpcionalSinThis()
  }

  @tailrec
  private def restoExpresionCompuestaOpcionalSinThis(): Unit =
    if (operadoresBinarios.contains(actualToken.tokenType)) {
      operadorBinario()
      expresionBasicaSinLambdaSinThis()
      restoExpresionCompuestaOpcionalSinThis()
    }
    else {
      ()
    }

  private def expresionBasicaSinThis(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => operadorUnario(); operandoSinLambdaSinThis()
      case _ => operandoSinThis()
    }

  private def operandoSinThis(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimarioSinThis.contains(t) => referenciaSinThis(); postfijoOpcional()
      case _ => expect(primerosDeOperandoSinThis)
    }

  private def referenciaSinThis(): Unit =
    primarioSinThis()
    restoReferenciaSinThis()

  @tailrec
  private def restoReferenciaSinThis(): Unit =
    actualToken.tokenType match {
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcionalSinThis()
        restoReferenciaSinThis()
      case OBRACKET =>
        accesoArregloSinThis()
        restoReferenciaSinThis()
      case _ => ()
    }

  private def accesoArregloSinThis(): Unit =
    matchToken(OBRACKET)
    expresionSinThis()
    matchToken(CBRACKET)

  private def argsActualesOpcionalSinThis(): Unit =
    if actualToken.tokenType == OPAREN then argsActualesSinThis()

  private def argsActualesSinThis(): Unit = inContext("an actual argument list") {
    matchToken(OPAREN)
    listaExpsOpcionalSinThis()
    matchToken(CPAREN)
  }

  private def listaExpsOpcionalSinThis(): Unit =
    if primerosDeExpresionSinThis.contains(actualToken.tokenType) then listaExpsSinThis()
    else {
      ()
    }

  private def listaExpsSinThis(): Unit = {
    expresionSinThis()
    restoListaExpsSinThis()
  }

  private def restoListaExpsSinThis(): Unit =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      listaExpsSinThis()
    }
    else {
      ()
    }

  private def primarioSinThis(): Unit =
    actualToken.tokenType match {
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoIdMetVarSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
      case CLASS_IDENTIFIER => llamadaMetodoEstaticoSinThis()
      case OPAREN => expresionParentizadaSinThis()
      case _ => expect(primerosDePrimarioSinThis)
    }

  private def restoIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActualesSinThis()
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => ()
    }

  private def llamadaMetodoEstaticoSinThis(): Unit =
    matchToken(CLASS_IDENTIFIER)
    matchToken(DOT)
    matchToken(METVAR_IDENTIFIER)
    argsActualesSinThis()

  private def colaExpresionSinThis(): Unit = {
    restoReferenciaSinThis()
    postfijoOpcional()
    restoExpresionCompuestaOpcionalSinThis()
    restoExpresionSinThis()
  }

  private def creacionSinThis(): Unit = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) =>
        tipoPrimitivo()
        restoArregloSinThis()
      case GEN_IDENTIFIER =>
        matchToken(GEN_IDENTIFIER)
        restoArregloSinThis()
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoCreacionIdClaseSinThis()
      case _ => expect(tiposPrimitivos + GEN_IDENTIFIER + CLASS_IDENTIFIER)
    }
  }

  private def restoCreacionIdClaseSinThis(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        restoDiamanteSinThis()
      case OPAREN => argsActualesSinThis()
      case OBRACKET => restoArregloSinThis()
      case _ => expect(Set(LESS, OPAREN, OBRACKET))
    }

  private def restoDiamanteSinThis(): Unit =
    actualToken.tokenType match {
      case GREATER =>
        matchToken(GREATER)
        argsActualesSinThis()
      case CLASS_IDENTIFIER | GEN_IDENTIFIER =>
        instanciadoOParametrico()
        matchToken(GREATER)
        restoCreacionSinThis()
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER, GREATER))
    }

  private def restoCreacionSinThis(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActualesSinThis()
      case OBRACKET => restoArregloSinThis()
      case _ => expect(Set(OPAREN, OBRACKET))
    }

  private def restoArregloSinThis(): Unit =
    matchToken(TokenType.OBRACKET)
    restoCorcheteSinThis()

  private def restoCorcheteSinThis(): Unit =
    actualToken.tokenType match {
      case t if primerosDeExpresionSinThis.contains(t) =>
        expresionSinThis()
        matchToken(CBRACKET)
        restoDimensionesConTamanioSinThis()
      case CBRACKET =>
        matchToken(CBRACKET)
        restoDimensionesVacias()
        matchToken(OBRACE)
        listaInicOpcionalSinThis()
        matchToken(CBRACE)
      case _ => expect(primerosDeExpresionSinThis + CBRACKET)
    }

  private def dimensionesConTamanioSinThis(): Unit = {
    matchToken(OBRACKET)
    expresionSinThis()
    matchToken(CBRACKET)
    restoDimensionesConTamanioSinThis()
  }

  private def restoDimensionesConTamanioSinThis(): Unit =
    if actualToken.tokenType == OBRACKET then dimensionesConTamanioSinThis()
    else {
      ()
    }

  private def listaInicOpcionalSinThis(): Unit =
    if primerosDeElemInicSinThis.contains(actualToken.tokenType) then listaInicSinThis()
    else {
      ()
    }

  private def listaInicSinThis(): Unit =
    elemInicSinThis()
    restoListaInicSinThis()

  private def elemInicSinThis(): Unit =
    actualToken.tokenType match {
      case OBRACE =>
        matchToken(OBRACE)
        listaInicOpcionalSinThis()
        matchToken(CBRACE)
      case t if primerosDeExpresionSinThis.contains(t) => expresionSinThis()
      case _ => expect(primerosDeElemInicSinThis)
    }

  private def restoListaInicSinThis(): Unit =
    if matchOpcional(COMMA) then listaInicOpcionalSinThis()
    else {
      ()
    }

  private def expresionParentizadaSinThis(): Unit = inContext("a parenthesized expression or lambda") {
    matchToken(OPAREN)
    restoParentizadoSinThis()
  }

  private def restoParentizadoSinThis(): Unit =
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoParenIdMetVarSinThis()
      case t if primerosDeExpresionSinIdMetVarSinThis.contains(t) =>
        expresionSinIdMetVarSinThis()
        matchToken(CPAREN)
      case _ => expect(primerosDeExpresionSinThis + CPAREN)
    }

  private def restoParenIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case COMMA =>
        matchToken(COMMA)
        listaParams()
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case CPAREN =>
        matchToken(CPAREN)
        flechaOpcionalSinThis()
      case _ =>
        restoIdMetVarSinThis()
        colaExpresionSinThis()
        matchToken(CPAREN)
    }

  private def flechaOpcionalSinThis(): Unit =
    if matchOpcional(ARROW) then expresionSinThis()
    else {
      ()
    }

  private def expresionBasicaSinLambdaSinThis(): Unit = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      operadorUnario()
    }
    operandoSinLambdaSinThis()
  }

  private def operandoSinLambdaSinThis(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimarioSinThis.contains(t) => referenciaSinLambdaSinThis(); postfijoOpcional()
      case _ => expect(primerosDeOperandoSinThis)
    }

  private def referenciaSinLambdaSinThis(): Unit =
    primarioSinLambdaSinThis()
    restoReferenciaSinThis()

  private def primarioSinLambdaSinThis(): Unit =
    actualToken.tokenType match {
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcionalSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
      case CLASS_IDENTIFIER => llamadaMetodoEstaticoSinThis()
      case OPAREN => expresionParentizadaSinLambdaSinThis()
      case _ => expect(primerosDePrimarioSinThis)
    }

  private def expresionParentizadaSinLambdaSinThis(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresionSinThis()
    matchToken(CPAREN)
  }

  private def expresionSinIdMetVarSinThis(): Unit = inContext("an expression") {
    expresionCompuestaSinIdMetVarSinThis()
    restoExpresionSinThis()
  }

  private def expresionCompuestaSinIdMetVarSinThis(): Unit = {
    expresionBasicaSinIdMetVarSinThis()
    restoExpresionCompuestaOpcionalSinThis()
  }

  private def expresionBasicaSinIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => operadorUnario(); operandoSinLambdaSinThis()
      case t if primerosDeOperandoSinIdMetVarSinThis.contains(t) => operandoSinIdMetVarSinThis()
      case _ => expect(primerosDeExpresionSinIdMetVarSinThis)
    }

  private def operandoSinIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if primerosDePrimarioSinIdMetVarSinThis.contains(t) => referenciaSinIdMetVarSinThis(); postfijoOpcional()
      case _ => expect(primerosDeOperandoSinIdMetVarSinThis)
    }

  private def referenciaSinIdMetVarSinThis(): Unit = {
    primarioSinIdMetVarSinThis()
    restoReferenciaSinThis()
  }

  private def primarioSinIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case STRING => matchToken(STRING)
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
      case CLASS_IDENTIFIER => llamadaMetodoEstaticoSinThis()
      case OPAREN => expresionParentizadaSinThis()
      case _ => expect(primerosDePrimarioSinIdMetVarSinThis)
    }
}