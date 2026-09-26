package compiler.parser

import compiler.entity.TokenType.*
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.{Token, TokenType}
import compiler.lexer.Lexer
import compiler.parser.Firsts.*
import compiler.parser.SyntacticException.{inContext, qualifyContext}
import compiler.semantic.SymbolTable

import scala.annotation.tailrec
import scala.collection.mutable.ListBuffer

class Parser(private val lexer: Lexer, private val symbolTable: SymbolTable) {
  private val errors = ListBuffer.empty[SyntacticException]
  private var actualToken: Token = lexer.nextToken()

  def detectedErrors: List[SyntacticException] = errors.toList

  def inicial(): Unit = {
    listaClases()
    matchToken(EOF)
  }

  private def logError(e: SyntacticException): Unit = errors += e

  private def actualClass: ClassST =
    symbolTable.currentType match {
      case classST: ClassST => classST
      case other => throw new IllegalStateException(s"${other.name} is not a class")
    }

  private def matchToken(expected: TokenType): Token =
    if actualToken.tokenType == expected then
      val matched = actualToken
      actualToken = lexer.nextToken()
      matched
    else
      handleError(expected.description)

  private def matchOpcional(t: TokenType): Boolean =
    if actualToken.tokenType == t then {
      matchToken(t)
      true
    } else false

  private def expect(expected: Set[TokenType]): Nothing =
    handleError(describe(expected))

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
      val classToken = matchToken(CLASS_IDENTIFIER)
      val actualClass = ClassST(classToken)
      symbolTable.currentType = actualClass
      symbolTable.insertType(actualClass)
      genericidadOpcional()
      actualClass.inheritance = herenciaOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMiembros()
    matchToken(CBRACE)
  }

  private def interfaz(): Unit = inContext("an interface declaration") {
    matchToken(KW_INTERFACE)
    tryProduction(() => {
      val interfaceToken = matchToken(CLASS_IDENTIFIER)
      val actualInterface = InterfaceST(interfaceToken)
      symbolTable.currentType = actualInterface
      symbolTable.insertType(actualInterface)
      genericidadOpcional()
      actualInterface.ancestor = extensionOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMetodosInterfaz()
    matchToken(CBRACE)
  }

  private def genericidadOpcional(): Unit =
    actualToken.tokenType match {
      case LESS =>
        matchToken(LESS)
        val genericToken = matchToken(GEN_IDENTIFIER)
        symbolTable.currentType.genericParam = Some(genericToken)
        matchToken(GREATER)
      case _ => symbolTable.currentType.genericParam = None
    }

  private def herenciaOpcional(): Inheritance =
    actualToken.tokenType match {
      case KW_EXTENDS =>
        matchToken(KW_EXTENDS)
        Extends(tipoReferencia())
      case KW_IMPLEMENTS =>
        matchToken(KW_IMPLEMENTS)
        Implements(tipoReferencia())
      case _ => Extends(ReferenceType.objectType)
    }

  private def extensionOpcional(): Option[ReferenceType] =
    actualToken.tokenType match {
      case KW_EXTENDS =>
        matchToken(KW_EXTENDS)
        Some(tipoReferencia())
      case _ => None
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
    miembroSinVis(visibilidad())
  }

  private def visibilidad(): Visibility =
    actualToken.tokenType match {
      case KW_PUBLIC =>
        matchToken(KW_PUBLIC)
        Visibility.Public
      case KW_PRIVATE =>
        matchToken(KW_PRIVATE)
        Visibility.Private
      case _ => Visibility.Public
    }

  private def miembroSinVis(visibility: Visibility): Unit =
    actualToken.tokenType match {
      case KW_STATIC =>
        inContext("a static method declaration") {
          matchToken(KW_STATIC)
          val returnType = tipoMetodo()
          val methodToken = matchToken(METVAR_IDENTIFIER)
          val params = argsFormales()
          actualClass.insertMethod(new MethodST(methodToken, returnType, params, visibility, true))
          bloque()
        }
      case KW_VOID =>
        inContext("a method declaration") {
          val returnType = VoidType(matchToken(KW_VOID))
          val methodToken = matchToken(METVAR_IDENTIFIER)
          val params = argsFormales()
          actualClass.insertMethod(new MethodST(methodToken, returnType, params, visibility))
          bloque()
        }
      case t if tiposPrimitivos.contains(t) =>
        inContext("a field declaration") {
          val memberType = ArrayType.withDims(tipoPrimitivo(), dimensionesOpcionales())
          val memberToken = matchToken(METVAR_IDENTIFIER)
          restoMiembro(memberToken, memberType, visibility)
        }
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoIdClase(tipoReferencia(), visibility)
      case GEN_IDENTIFIER =>
        inContext("a field declaration") {
          val memberType = ArrayType.withDims(GenericType(matchToken(GEN_IDENTIFIER)), dimensionesOpcionales())
          val memberToken = matchToken(METVAR_IDENTIFIER)
          restoMiembro(memberToken, memberType, visibility)
        }
      case _ => expect(primerosDeMiembroSinVis)
    }

  private def restoIdClase(referenceType: ReferenceType, visibility: Visibility): Unit =
    actualToken.tokenType match {
      case OPAREN => restoConstructor(referenceType.token, visibility)
      case OBRACKET | METVAR_IDENTIFIER =>
        inContext("a field declaration") {
          val memberType = ArrayType.withDims(referenceType, dimensionesOpcionales())
          val memberToken = matchToken(METVAR_IDENTIFIER)
          restoMiembro(memberToken, memberType, visibility)
        }
      case _ => expect(Set(OPAREN, OBRACKET, METVAR_IDENTIFIER))
    }

  private def restoConstructor(constructorToken: Token, visibility: Visibility): Unit = inContext("a constructor declaration") {
    val params = argsFormales()
    actualClass.insertConstructor(new ConstructorST(constructorToken, params, visibility))
    bloque()
  }

  private def restoAtributo(attributeToken: Token, attributeType: Type, visibility: Visibility): Unit = inContext("a field declaration") {
    actualClass.insertAttribute(new AttributeST(attributeToken, attributeType, visibility))
    inicOpcional()
    matchToken(SEMICOLON)
  }

  private def restoMetodo(methodToken: Token, methodType: Type, visibility: Visibility): Unit = inContext("a method declaration") {
    val params = argsFormales()
    actualClass.insertMethod(new MethodST(methodToken, methodType, params, visibility))
    bloque()
  }

  private def restoMiembro(memberToken: Token, memberType: Type, visibility: Visibility): Unit =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON => restoAtributo(memberToken, memberType, visibility)
      case OPAREN => restoMetodo(memberToken, memberType, visibility)
      case _ => expect(Set(ASSIGN, SEMICOLON, OPAREN))
    }

  private def metodoInterfaz(): Unit = inContext("an interface method") {
    val returnType = tipoMetodo()
    val methodToken = matchToken(METVAR_IDENTIFIER)
    val params = argsFormales()
    symbolTable.currentType.insertMethod(new MethodST(methodToken, returnType, params))
    matchToken(SEMICOLON)
  }

  private def tipoMetodo(): ReturnType =
    actualToken.tokenType match {
      case KW_VOID => VoidType(matchToken(KW_VOID))
      case t if primerosDeTipo.contains(t) => tipo()
      case _ => expect(primerosDeTipoMetodo)
    }

  private def tipo(): Type = inContext("a type") {
    ArrayType.withDims(tipoBase(), dimensionesOpcionales())
  }

  private def tipoBase(): Type =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => tipoPrimitivo()
      case CLASS_IDENTIFIER => tipoReferencia()
      case GEN_IDENTIFIER => GenericType(matchToken(GEN_IDENTIFIER))
      case _ => expect(primerosDeTipo)
    }


  private def dimensionesOpcionales(): Int =
    dimensionesOpcionalesRec(0)

  @tailrec
  private def dimensionesOpcionalesRec(count: Int): Int =
    if (actualToken.tokenType == OBRACKET) {
      matchToken(OBRACKET)
      matchToken(CBRACKET)
      dimensionesOpcionalesRec(count + 1)
    } else {
      count
    }

  private def tipoReferencia(): ReferenceType =
    if (actualToken.tokenType == CLASS_IDENTIFIER) {
      ReferenceType(matchToken(CLASS_IDENTIFIER), tipoGenericoOpcional())
    } else {
      expect(Set(CLASS_IDENTIFIER))
    }

  private def tipoPrimitivo(): PrimitiveType =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => PrimitiveType(matchToken(t))
      case _ => expect(tiposPrimitivos)
    }

  private def tipoGenericoOpcional(): Option[Type] =
    if (actualToken.tokenType == LESS) {
      matchToken(LESS)
      val argument = instanciadoOParametrico()
      matchToken(GREATER)
      Some(argument)
    } else {
      None
    }

  private def instanciadoOParametrico(): Type =
    actualToken.tokenType match {
      case GEN_IDENTIFIER => GenericType(matchToken(GEN_IDENTIFIER))
      case CLASS_IDENTIFIER => tipoReferencia()
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER))
    }

  private def argsFormales(): List[ParameterST] = inContext("a formal argument list") {
    matchToken(OPAREN)
    val params = listaArgsFormalesOpcionales()
    matchToken(CPAREN)
    params
  }

  private def listaArgsFormalesOpcionales(): List[ParameterST] =
    if (primerosDeTipo.contains(actualToken.tokenType)) {
      listaArgsFormales()
    } else {
      List.empty[ParameterST]
    }

  private def listaArgsFormales(): List[ParameterST] =
    argFormal() :: restoArgumentos()

  private def restoArgumentos(): List[ParameterST] =
    restoArgumentosRec(Nil).reverse

  @tailrec
  private def restoArgumentosRec(acc: List[ParameterST]): List[ParameterST] =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      restoArgumentosRec(argFormal() :: acc)
    } else {
      acc
    }

  private def argFormal(): ParameterST = {
    val paramType = tipo()
    val paramToken = matchToken(METVAR_IDENTIFIER)
    new ParameterST(paramToken, paramType)
  }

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

  private def colaExpresionNoVacia(): Unit =
    actualToken.tokenType match {
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcional()
        colaExpresion()
      case OBRACKET =>
        accesoArreglo()
        colaExpresion()
      case t if postfijos.contains(t) =>
        matchToken(t)
        restoExpresionCompuestaOpcional()
        restoExpresion()
      case t if operadoresBinarios.contains(t) =>
        operadorBinario()
        expresionBasica()
        restoExpresionCompuestaOpcional()
        restoExpresion()
      case ASSIGN =>
        operadorAsignacion()
        expresion()
      case QUESTION =>
        matchToken(QUESTION)
        expresion()
        matchToken(COLON)
        expresion()
      case _ => expect(primerosDeColaExpresionNoVacia)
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
        argsActualesOpcional()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
      case OPAREN => expresionParentizada()
      case _ => expect(primerosDePrimarioSinIdClase)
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
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoExpresionIdMetVar()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParen()
      case t if primerosDeExpresionSinIdMetVarNiParen.contains(t) => expresionSinIdMetVarNiParen()
      case _ => expect(primerosDeExpresion)
    }
  }

  private def restoExpresionIdMetVar(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ =>
        argsActualesOpcional()
        colaExpresion()
    }

  private def expresionSinIdMetVarNiParen(): Unit =
    actualToken.tokenType match {
      case KW_THIS =>
        matchToken(KW_THIS)
        colaExpresion()
      case STRING =>
        matchToken(STRING)
        colaExpresion()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
        colaExpresion()
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico()
        colaExpresion()
      case t if literales.contains(t) =>
        primitivo()
        restoExpresionCompuestaOpcional()
        restoExpresion()
      case t if operadoresUnarios.contains(t) =>
        operadorUnario()
        operando()
        restoExpresionCompuestaOpcional()
        restoExpresion()
      case _ => expect(primerosDeExpresionSinIdMetVarNiParen)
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
        argsActualesOpcional()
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

  private def expresionParentizada(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresion()
    matchToken(CPAREN)
  }

  private def restoExpresionParen(): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoParenIdMetVar()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParen()
        matchToken(CPAREN)
        colaExpresion()
      case t if primerosDeExpresionSinIdMetVarNiParen.contains(t) =>
        expresionSinIdMetVarNiParen()
        matchToken(CPAREN)
        colaExpresion()
      case _ => expect(primerosDeExpresion + CPAREN)
    }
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
        restoTrasParenId()
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
        matchToken(CPAREN)
        colaExpresion()
      case OPAREN =>
        argsActuales()
        colaExpresion()
        matchToken(CPAREN)
        colaExpresion()
      case t if primerosDeColaExpresionNoVacia.contains(t) =>
        colaExpresionNoVacia()
        matchToken(CPAREN)
        colaExpresion()
      case _ => expect(primerosDeColaExpresionNoVacia ++ Set(COMMA, CPAREN, ARROW, OPAREN))
    }

  private def restoTrasParenId(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaExpresion()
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

  private def colaExpresionSinThis(): Unit = {
    restoReferenciaSinThis()
    postfijoOpcional()
    restoExpresionCompuestaOpcionalSinThis()
    restoExpresionSinThis()
  }

  private def colaExpresionNoVaciaSinThis(): Unit =
    actualToken.tokenType match {
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcionalSinThis()
        colaExpresionSinThis()
      case OBRACKET =>
        accesoArregloSinThis()
        colaExpresionSinThis()
      case t if postfijos.contains(t) =>
        matchToken(t)
        restoExpresionCompuestaOpcionalSinThis()
        restoExpresionSinThis()
      case t if operadoresBinarios.contains(t) =>
        operadorBinario()
        expresionBasicaSinThis()
        restoExpresionCompuestaOpcionalSinThis()
        restoExpresionSinThis()
      case ASSIGN =>
        operadorAsignacion()
        expresionSinThis()
      case QUESTION =>
        matchToken(QUESTION)
        expresionSinThis()
        matchToken(COLON)
        expresionSinThis()
      case _ => expect(primerosDeColaExpresionNoVacia)
    }

  private def expresionSinThis(): Unit = inContext("a lambda body") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoExpresionIdMetVarSinThis()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParenSinThis()
      case t if primerosDeExpresionSinIdMetVarNiParenSinThis.contains(t) => expresionSinIdMetVarNiParenSinThis()
      case _ => expect(primerosDeExpresionSinThis)
    }
  }

  private def restoExpresionIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ =>
        argsActualesOpcionalSinThis()
        colaExpresionSinThis()
    }

  private def expresionSinIdMetVarNiParenSinThis(): Unit =
    actualToken.tokenType match {
      case STRING =>
        matchToken(STRING)
        colaExpresionSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
        colaExpresionSinThis()
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstaticoSinThis()
        colaExpresionSinThis()
      case t if literales.contains(t) =>
        primitivo()
        restoExpresionCompuestaOpcionalSinThis()
        restoExpresionSinThis()
      case t if operadoresUnarios.contains(t) =>
        operadorUnario()
        operandoSinThis()
        restoExpresionCompuestaOpcionalSinThis()
        restoExpresionSinThis()
      case _ => expect(primerosDeExpresionSinIdMetVarNiParenSinThis)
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

  @tailrec
  private def restoExpresionCompuestaOpcionalSinThis(): Unit =
    if (operadoresBinarios.contains(actualToken.tokenType)) {
      operadorBinario()
      expresionBasicaSinThis()
      restoExpresionCompuestaOpcionalSinThis()
    }
    else {
      ()
    }

  private def expresionBasicaSinThis(): Unit = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      operadorUnario()
    }
    operandoSinThis()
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

  private def primarioSinThis(): Unit =
    actualToken.tokenType match {
      case STRING => matchToken(STRING)
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcionalSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
      case CLASS_IDENTIFIER => llamadaMetodoEstaticoSinThis()
      case OPAREN => expresionParentizadaSinThis()
      case _ => expect(primerosDePrimarioSinThis)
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

  private def restoCreacionSinThis(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActualesSinThis()
      case OBRACKET => restoArregloSinThis()
      case _ => expect(Set(OPAREN, OBRACKET))
    }

  private def expresionParentizadaSinThis(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresionSinThis()
    matchToken(CPAREN)
  }

  private def restoExpresionParenSinThis(): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoParenIdMetVarSinThis()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParenSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case t if primerosDeExpresionSinIdMetVarNiParenSinThis.contains(t) =>
        expresionSinIdMetVarNiParenSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case _ => expect(primerosDeExpresionSinThis + CPAREN)
    }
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
        restoTrasParenIdSinThis()
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case OPAREN =>
        argsActualesSinThis()
        colaExpresionSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case t if primerosDeColaExpresionNoVacia.contains(t) =>
        colaExpresionNoVaciaSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case _ => expect(primerosDeColaExpresionNoVacia ++ Set(COMMA, CPAREN, ARROW, OPAREN))
    }

  private def restoTrasParenIdSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaExpresionSinThis()
    }

  private def llamadaMetodoEstaticoSinThis(): Unit =
    matchToken(CLASS_IDENTIFIER)
    matchToken(DOT)
    matchToken(METVAR_IDENTIFIER)
    argsActualesSinThis()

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
}