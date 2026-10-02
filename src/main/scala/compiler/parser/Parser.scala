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
  private val sealedLexeme = "sealed"
  private val nonLexeme = "non"
  private val permitsLexeme = "permits"
  private val sealedDescription = s"\"$sealedLexeme\""
  private val nonSealedDescription = "\"non-sealed\""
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
      case EOF => ()
      case _ if startsDeclTipo =>
        tryProduction(() => declTipo(), Set(KW_CLASS, KW_INTERFACE))
        listaClases()
      case _ =>
        logError(SyntacticException(actualToken, s"$declTipoDescription or ${EOF.description}"))
        synchronize(Set(KW_CLASS, KW_INTERFACE))
        listaClases()
    }

  private def startsDeclTipo: Boolean =
    actualToken.tokenType match {
      case METVAR_IDENTIFIER => isContextual(sealedLexeme) || isContextual(nonLexeme)
      case t => primerosDeDeclTipo.contains(t)
    }

  private def declTipoDescription: String =
    (List(KW_FINAL, KW_CLASS, KW_INTERFACE).map(_.description) ++ List(sealedDescription, nonSealedDescription)).mkString(", ")

  private def isContextual(lexeme: String): Boolean =
    actualToken.tokenType == METVAR_IDENTIFIER && actualToken.lexeme == lexeme

  private def matchContextual(lexeme: String, description: String): Token =
    if isContextual(lexeme) then matchToken(METVAR_IDENTIFIER) else handleError(description)

  private def matchAdjacent(previous: Token, expected: Boolean): Token =
    if expected && actualToken.line == previous.line && actualToken.column == previous.column + previous.lexeme.length then
      matchToken(actualToken.tokenType)
    else handleError(nonSealedDescription)

  private def declTipo(): Unit =
    actualToken.tokenType match {
      case KW_FINAL =>
        matchToken(KW_FINAL)
        clase(TypeModifier.Final)
      case KW_CLASS => clase(TypeModifier.NoModifier)
      case KW_INTERFACE => interfaz(TypeModifier.NoModifier)
      case _ if isContextual(sealedLexeme) =>
        matchToken(METVAR_IDENTIFIER)
        claseOInterfazSellada()
      case _ =>
        nonSealed()
        claseOInterfaz(TypeModifier.NonSealed)
    }

  private def nonSealed(): Unit = {
    val nonToken = matchContextual(nonLexeme, nonSealedDescription)
    val minusToken = matchAdjacent(nonToken, actualToken.tokenType == MINUS)
    matchAdjacent(minusToken, isContextual(sealedLexeme))
  }

  private def claseOInterfaz(modifier: TypeModifier): Unit =
    actualToken.tokenType match {
      case KW_CLASS => clase(modifier)
      case KW_INTERFACE => interfaz(modifier)
      case _ => expect(Set(KW_CLASS, KW_INTERFACE))
    }

  private def claseOInterfazSellada(): Unit =
    actualToken.tokenType match {
      case KW_CLASS => claseSellada()
      case KW_INTERFACE => interfazSellada()
      case _ => expect(Set(KW_CLASS, KW_INTERFACE))
    }

  private def clase(modifier: TypeModifier): Unit = inContext("a class declaration") {
    declaracionClase(modifier)
  }

  private def claseSellada(): Unit = inContext("a sealed class declaration") {
    declaracionClase(TypeModifier.Sealed)
  }

  private def declaracionClase(modifier: TypeModifier): Unit = {
    matchToken(KW_CLASS)
    tryProduction(() => {
      val classToken = matchToken(CLASS_IDENTIFIER)
      val actualClass = ClassST(classToken)
      actualClass.modifier = modifier
      symbolTable.currentType = actualClass
      symbolTable.attempt(symbolTable.insertType(actualClass))
      genericidadOpcional()
      actualClass.inheritance = herenciaOpcional()
      if modifier == TypeModifier.Sealed then actualClass.permitted = permitsOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMiembros()
    matchToken(CBRACE)
  }

  private def interfaz(modifier: TypeModifier): Unit = inContext("an interface declaration") {
    declaracionInterfaz(modifier)
  }

  private def interfazSellada(): Unit = inContext("a sealed interface declaration") {
    declaracionInterfaz(TypeModifier.Sealed)
  }

  private def declaracionInterfaz(modifier: TypeModifier): Unit = {
    matchToken(KW_INTERFACE)
    tryProduction(() => {
      val interfaceToken = matchToken(CLASS_IDENTIFIER)
      val actualInterface = InterfaceST(interfaceToken)
      actualInterface.modifier = modifier
      symbolTable.currentType = actualInterface
      symbolTable.attempt(symbolTable.insertType(actualInterface))
      genericidadOpcional()
      actualInterface.ancestors = extensionOpcional()
      if modifier == TypeModifier.Sealed then actualInterface.permitted = permitsOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    matchToken(OBRACE)
    listaMetodosInterfaz()
    matchToken(CBRACE)
  }

  private def permitsOpcional(): List[ReferenceType] =
    if isContextual(permitsLexeme) then {
      matchToken(METVAR_IDENTIFIER)
      listaPermitidos()
    } else Nil

  private def listaPermitidos(): List[ReferenceType] =
    ReferenceType(matchToken(CLASS_IDENTIFIER), None) :: restoPermitidos()

  private def restoPermitidos(): List[ReferenceType] =
    if matchOpcional(COMMA) then listaPermitidos() else Nil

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
        Implements(listaInterfaces())
      case _ => Extends(ReferenceType.objectType)
    }

  private def extensionOpcional(): List[ReferenceType] =
    if matchOpcional(KW_EXTENDS) then listaInterfaces() else List.empty[ReferenceType]

  private def listaInterfaces(): List[ReferenceType] =
    tipoReferencia() :: restoInterfaces()

  private def restoInterfaces(): List[ReferenceType] =
    if matchOpcional(COMMA) then listaInterfaces() else List.empty[ReferenceType]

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
    if primerosDeMetodoInterfaz.contains(actualToken.tokenType) then {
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
          val isFinal = finalOpcional()
          val generics = genericosMetodoOpcional()
          val returnType = tipoMetodo()
          val methodToken = matchToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, true, isFinal)
        }
      case KW_FINAL =>
        inContext("a final method declaration") {
          matchToken(KW_FINAL)
          val isStatic = estaticoOpcional()
          val generics = genericosMetodoOpcional()
          val returnType = tipoMetodo()
          val methodToken = matchToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, isStatic, true)
        }
      case LESS =>
        inContext("a method declaration") {
          val generics = genericosMetodo()
          val returnType = tipoMetodo()
          val methodToken = matchToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, false, false)
        }
      case KW_VOID =>
        inContext("a method declaration") {
          val returnType = VoidType(matchToken(KW_VOID))
          val methodToken = matchToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, Nil, false, false)
        }
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        inContext("a field declaration") {
          restoDeclMiembro(tipoPrimitivoOGenerico(), visibility)
        }
      case CLASS_IDENTIFIER => restoIdClase(matchToken(CLASS_IDENTIFIER), visibility)
      case _ => expect(primerosDeMiembroSinVis)
    }

  private def finalOpcional(): Boolean =
    actualToken.tokenType match {
      case KW_FINAL => matchToken(KW_FINAL); true
      case _ => false
    }

  private def estaticoOpcional(): Boolean =
    actualToken.tokenType match {
      case KW_STATIC => matchToken(KW_STATIC); true
      case _ => false
    }

  private def genericosMetodoOpcional(): List[GenericType] = {
    actualToken.tokenType match {
      case LESS => genericosMetodo()
      case _ => Nil
    }
  }

  private def genericosMetodo(): List[GenericType] = {
    matchToken(LESS)
    val listGen = listaIdGen()
    matchToken(GREATER)
    listGen
  }

  private def listaIdGen(): List[GenericType] = {
    GenericType(matchToken(GEN_IDENTIFIER)) :: restoListaIdGen()
  }

  private def restoListaIdGen(): List[GenericType] =
    if matchOpcional(COMMA) then listaIdGen() else Nil

  private def restoIdClase(classToken: Token, visibility: Visibility): Unit =
    actualToken.tokenType match {
      case OPAREN => restoConstructor(classToken, visibility)
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        inContext("a field declaration") {
          restoDeclMiembro(ReferenceType(classToken, tipoGenericoOpcional()), visibility)
        }
      case _ => expect(Set(OPAREN, LESS, OBRACKET, METVAR_IDENTIFIER))
    }

  private def restoDeclMiembro(baseType: Type, visibility: Visibility): Unit = {
    val memberType = ArrayType.withDims(baseType, dimensionesOpcionales())
    val memberToken = matchToken(METVAR_IDENTIFIER)
    restoMiembro(memberToken, memberType, visibility)
  }

  private def restoConstructor(constructorToken: Token, visibility: Visibility): Unit = inContext("a constructor declaration") {
    val params = argsFormales()
    symbolTable.attempt(actualClass.insertConstructor(new ConstructorST(constructorToken, params, visibility)))
    bloque()
  }

  private def restoMiembro(memberToken: Token, memberType: Type, visibility: Visibility): Unit =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON => restoAtributo(memberToken, memberType, visibility)
      case OPAREN =>
        inContext("a method declaration") {
          restoMetodo(memberToken, memberType, visibility, Nil, false, false)
        }
      case _ => expect(Set(ASSIGN, SEMICOLON, OPAREN))
    }

  private def restoAtributo(attributeToken: Token, attributeType: Type, visibility: Visibility): Unit = inContext("a field declaration") {
    symbolTable.attempt(actualClass.insertAttribute(new AttributeST(attributeToken, attributeType, visibility)))
    inicOpcional()
    matchToken(SEMICOLON)
  }

  private def restoMetodo(methodToken: Token, methodType: ReturnType, visibility: Visibility, generics: List[GenericType], isStatic: Boolean, isFinal: Boolean): Unit = {
    val params = argsFormales()
    symbolTable.attempt(symbolTable.currentType.insertMethod(new MethodST(methodToken, methodType, params, symbolTable.currentType, visibility, generics, isStatic, isFinal)))
    bloque()
  }

  private def metodoInterfaz(): Unit = inContext("an interface method") {
    val generics = genericosMetodoOpcional()
    val returnType = tipoMetodo()
    val methodToken = matchToken(METVAR_IDENTIFIER)
    val params = argsFormales()
    symbolTable.attempt(symbolTable.currentType.insertMethod(new MethodST(methodToken, returnType, params, symbolTable.currentType, generics = generics)))
    matchToken(SEMICOLON)
  }

  private def tipoMetodo(): ReturnType =
    actualToken.tokenType match {
      case t if primerosDeTipo.contains(t) => tipo()
      case KW_VOID => VoidType(matchToken(KW_VOID))
      case _ => expect(primerosDeTipoMetodo)
    }

  private def tipo(): Type = inContext("a type") {
    ArrayType.withDims(tipoBase(), dimensionesOpcionales())
  }

  private def tipoBase(): Type =
    actualToken.tokenType match {
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) => tipoPrimitivoOGenerico()
      case CLASS_IDENTIFIER => tipoReferencia()
      case _ => expect(primerosDeTipo)
    }

  private def tipoPrimitivoOGenerico(): Type =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => tipoPrimitivo()
      case GEN_IDENTIFIER => GenericType(matchToken(GEN_IDENTIFIER))
      case _ => expect(primerosDeTipoPrimitivoOGenerico)
    }

  private def dimensionesOpcionales(): Int =
    if (matchOpcional(OBRACKET)) {
      matchToken(CBRACKET)
      dimensionesOpcionales() + 1
    } else {
      0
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
    val params = listaArgsFormalesOpcional()
    matchToken(CPAREN)
    params
  }

  private def listaArgsFormalesOpcional(): List[ParameterST] =
    if (primerosDeTipo.contains(actualToken.tokenType)) {
      listaArgsFormales()
    } else {
      List.empty[ParameterST]
    }

  private def listaArgsFormales(): List[ParameterST] =
    argFormal() :: restoArgumentos()

  private def restoArgumentos(): List[ParameterST] =
    if (actualToken.tokenType == COMMA) {
      matchToken(COMMA)
      listaArgsFormales()
    } else {
      List.empty[ParameterST]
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
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
        restoDeclLocal()
        matchToken(SEMICOLON)
      case CLASS_IDENTIFIER =>
        matchToken(CLASS_IDENTIFIER)
        restoSentIdClase()
        matchToken(SEMICOLON)
      case t if primerosDeExpresionSinIdClase.contains(t) => expresionSinIdClase(); matchToken(SEMICOLON)
      case _ => expect(primerosDeSentencia)
    }
  }

  private def restoDeclLocal(): Unit = {
    dimensionesOpcionales()
    listaDecl()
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
    if matchOpcional(ASSIGN) then expresionValor()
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
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        tipoGenericoOpcional()
        restoDeclLocal()
      case DOT =>
        matchToken(DOT)
        matchToken(METVAR_IDENTIFIER)
        argsActuales()
        colaExpresion()
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def varLocal(): Unit = inContext("a local variable declaration") {
    if (actualToken.tokenType == KW_VAR) {
      matchToken(KW_VAR)
      matchToken(METVAR_IDENTIFIER)
      matchToken(ASSIGN)
      expresionValor()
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
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
        restoDeclFor()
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
        expresionValor()
        matchToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        matchToken(COLON)
        expresion()
      case _ => expect(Set(ASSIGN, COLON))
    }

  private def restoDeclFor(): Unit = {
    dimensionesOpcionales()
    matchToken(METVAR_IDENTIFIER)
    restoForDecl()
  }

  private def restoForDecl(): Unit =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON =>
        inicOpcional()
        matchToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        matchToken(COLON)
        expresion()
      case _ => expect(Set(ASSIGN, SEMICOLON, COLON))
    }

  private def restoForIdClase(): Unit =
    actualToken.tokenType match {
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        tipoGenericoOpcional()
        restoDeclFor()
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

  private def expresionSinIdClase(): Unit = inContext("an expression") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        argsActualesOpcional()
        colaExpresion()
      case OPAREN =>
        expresionParentizada()
        colaExpresion()
      case t if primerosDeExpresionCompuestaSinIdNiParen.contains(t) =>
        expresionCompuestaSinIdNiParen()
        restoExpresion()
      case _ => expect(primerosDeExpresionSinIdClase)
    }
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
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacio()
        matchToken(CPAREN)
        colaExpresion()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoTrasParenId(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaExpresion()
    }

  private def restoExpresionIdMetVarNoVacio(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case OPAREN =>
        argsActuales()
        colaExpresion()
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
        expresionValor()
      case QUESTION =>
        matchToken(QUESTION)
        expresionValor()
        matchToken(COLON)
        expresionValor()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio)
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

  private def expresionSinIdMetVarNiParen(): Unit =
    actualToken.tokenType match {
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico()
        colaExpresion()
      case t if primerosDeExpresionCompuestaSinIdNiParen.contains(t) =>
        expresionCompuestaSinIdNiParen()
        restoExpresion()
      case _ => expect(primerosDeExpresionSinIdMetVarNiParen)
    }

  private def expresionCompuestaSinIdNiParen(): Unit =
    actualToken.tokenType match {
      case KW_THIS =>
        matchToken(KW_THIS)
        colaOperando()
      case STRING =>
        matchToken(STRING)
        colaOperando()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacion()
        colaOperando()
      case t if literales.contains(t) =>
        primitivo()
        restoExpresionCompuestaOpcional()
      case t if operadoresUnarios.contains(t) =>
        operadorUnario()
        operando()
        restoExpresionCompuestaOpcional()
      case _ => expect(primerosDeExpresionCompuestaSinIdNiParen)
    }

  private def colaExpresion(): Unit = {
    colaOperando()
    restoExpresion()
  }

  private def colaOperando(): Unit = {
    restoReferencia()
    postfijoOpcional()
    restoExpresionCompuestaOpcional()
  }

  private def restoExpresion(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        operadorAsignacion()
        expresionValor()
      case _ => ternarioOpcional()
    }

  private def operadorAsignacion(): Unit = matchToken(ASSIGN)

  private def ternarioOpcional(): Unit =
    actualToken.tokenType match {
      case QUESTION =>
        matchToken(QUESTION)
        expresionValor()
        matchToken(COLON)
        expresionValor()
      case _ => ()
    }

  private def expresionValor(): Unit = inContext("an expression") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoValorIdMetVar()
      case OPAREN =>
        matchToken(OPAREN)
        restoValorParen()
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico()
        colaValor()
      case t if primerosDeExpresionCompuestaSinIdNiParen.contains(t) =>
        expresionCompuestaSinIdNiParen()
        ternarioOpcional()
      case _ => expect(primerosDeExpresion)
    }
  }

  private def restoValorIdMetVar(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ =>
        argsActualesOpcional()
        colaValor()
    }

  private def restoValorParen(): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoValorParenIdMetVar()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParen()
        matchToken(CPAREN)
        colaValor()
      case t if primerosDeExpresionSinIdMetVarNiParen.contains(t) =>
        expresionSinIdMetVarNiParen()
        matchToken(CPAREN)
        colaValor()
      case _ => expect(primerosDeExpresion + CPAREN)
    }
  }

  private def restoValorParenIdMetVar(): Unit =
    actualToken.tokenType match {
      case COMMA =>
        matchToken(COMMA)
        listaParams()
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case CPAREN =>
        matchToken(CPAREN)
        restoValorTrasParenId()
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacio()
        matchToken(CPAREN)
        colaValor()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoValorTrasParenId(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaValor()
    }

  private def colaValor(): Unit = {
    colaOperando()
    ternarioOpcional()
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

  private def expresionParentizada(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresion()
    matchToken(CPAREN)
  }

  private def llamadaMetodoEstatico(): Unit =
    matchToken(CLASS_IDENTIFIER)
    matchToken(DOT)
    matchToken(METVAR_IDENTIFIER)
    argsActuales()

  private def creacion(): Unit = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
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
      case OPAREN | OBRACKET => restoCreacion()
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

  private def restoCreacion(): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActuales()
      case OBRACKET => restoArreglo()
      case _ => expect(Set(OPAREN, OBRACKET))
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
  private def restoDimensionesConTamanio(): Unit =
    if (matchOpcional(OBRACKET)) {
      expresion()
      matchToken(CBRACKET)
      restoDimensionesConTamanio()
    } else {
      ()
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
      case t if primerosDeExpresion.contains(t) => expresion()
      case OBRACE =>
        matchToken(OBRACE)
        listaInicOpcional()
        matchToken(CBRACE)
      case _ => expect(primerosDeElemInic)
    }

  private def restoListaInic(): Unit =
    if matchOpcional(COMMA) then listaInicOpcional()
    else {
      ()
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
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacioSinThis()
        matchToken(CPAREN)
        colaExpresionSinThis()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoTrasParenIdSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaExpresionSinThis()
    }

  private def restoExpresionIdMetVarNoVacioSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case OPAREN =>
        argsActualesSinThis()
        colaExpresionSinThis()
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
        expresionValorSinThis()
      case QUESTION =>
        matchToken(QUESTION)
        expresionValorSinThis()
        matchToken(COLON)
        expresionValorSinThis()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio)
    }

  private def expresionSinIdMetVarNiParenSinThis(): Unit =
    actualToken.tokenType match {
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstaticoSinThis()
        colaExpresionSinThis()
      case t if primerosDeExpresionCompuestaSinIdNiParenSinThis.contains(t) =>
        expresionCompuestaSinIdNiParenSinThis()
        restoExpresionSinThis()
      case _ => expect(primerosDeExpresionSinIdMetVarNiParenSinThis)
    }

  private def expresionCompuestaSinIdNiParenSinThis(): Unit =
    actualToken.tokenType match {
      case STRING =>
        matchToken(STRING)
        colaOperandoSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
        colaOperandoSinThis()
      case t if literales.contains(t) =>
        primitivo()
        restoExpresionCompuestaOpcionalSinThis()
      case t if operadoresUnarios.contains(t) =>
        operadorUnario()
        operandoSinThis()
        restoExpresionCompuestaOpcionalSinThis()
      case _ => expect(primerosDeExpresionCompuestaSinIdNiParenSinThis)
    }

  private def colaExpresionSinThis(): Unit = {
    colaOperandoSinThis()
    restoExpresionSinThis()
  }

  private def colaOperandoSinThis(): Unit = {
    restoReferenciaSinThis()
    postfijoOpcional()
    restoExpresionCompuestaOpcionalSinThis()
  }

  private def restoExpresionSinThis(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        operadorAsignacion()
        expresionValorSinThis()
      case _ => ternarioOpcionalSinThis()
    }

  private def ternarioOpcionalSinThis(): Unit =
    actualToken.tokenType match {
      case QUESTION =>
        matchToken(QUESTION)
        expresionValorSinThis()
        matchToken(COLON)
        expresionValorSinThis()
      case _ => ()
    }

  private def expresionValorSinThis(): Unit = inContext("a lambda body") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoValorIdMetVarSinThis()
      case OPAREN =>
        matchToken(OPAREN)
        restoValorParenSinThis()
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstaticoSinThis()
        colaValorSinThis()
      case t if primerosDeExpresionCompuestaSinIdNiParenSinThis.contains(t) =>
        expresionCompuestaSinIdNiParenSinThis()
        ternarioOpcionalSinThis()
      case _ => expect(primerosDeExpresionSinThis)
    }
  }

  private def restoValorIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ =>
        argsActualesOpcionalSinThis()
        colaValorSinThis()
    }

  private def restoValorParenSinThis(): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case METVAR_IDENTIFIER =>
        matchToken(METVAR_IDENTIFIER)
        restoValorParenIdMetVarSinThis()
      case OPAREN =>
        matchToken(OPAREN)
        restoExpresionParenSinThis()
        matchToken(CPAREN)
        colaValorSinThis()
      case t if primerosDeExpresionSinIdMetVarNiParenSinThis.contains(t) =>
        expresionSinIdMetVarNiParenSinThis()
        matchToken(CPAREN)
        colaValorSinThis()
      case _ => expect(primerosDeExpresionSinThis + CPAREN)
    }
  }

  private def restoValorParenIdMetVarSinThis(): Unit =
    actualToken.tokenType match {
      case COMMA =>
        matchToken(COMMA)
        listaParams()
        matchToken(CPAREN)
        matchToken(ARROW)
        expresionSinThis()
      case CPAREN =>
        matchToken(CPAREN)
        restoValorTrasParenIdSinThis()
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacioSinThis()
        matchToken(CPAREN)
        colaValorSinThis()
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoValorTrasParenIdSinThis(): Unit =
    actualToken.tokenType match {
      case ARROW =>
        matchToken(ARROW)
        expresionSinThis()
      case _ => colaValorSinThis()
    }

  private def colaValorSinThis(): Unit = {
    colaOperandoSinThis()
    ternarioOpcionalSinThis()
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
        argsActualesOpcionalSinThis()
      case KW_NEW =>
        matchToken(KW_NEW)
        creacionSinThis()
      case CLASS_IDENTIFIER => llamadaMetodoEstaticoSinThis()
      case OPAREN => expresionParentizadaSinThis()
      case _ => expect(primerosDePrimarioSinThis)
    }

  private def expresionParentizadaSinThis(): Unit = inContext("a parenthesized expression") {
    matchToken(OPAREN)
    expresionSinThis()
    matchToken(CPAREN)
  }

  private def llamadaMetodoEstaticoSinThis(): Unit =
    matchToken(CLASS_IDENTIFIER)
    matchToken(DOT)
    matchToken(METVAR_IDENTIFIER)
    argsActualesSinThis()

  private def creacionSinThis(): Unit = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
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
      case OPAREN | OBRACKET => restoCreacionSinThis()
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

  @tailrec
  private def restoDimensionesConTamanioSinThis(): Unit =
    if (matchOpcional(OBRACKET)) {
      expresionSinThis()
      matchToken(CBRACKET)
      restoDimensionesConTamanioSinThis()
    } else {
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
      case t if primerosDeExpresionSinThis.contains(t) => expresionSinThis()
      case OBRACE =>
        matchToken(OBRACE)
        listaInicOpcionalSinThis()
        matchToken(CBRACE)
      case _ => expect(primerosDeElemInicSinThis)
    }

  private def restoListaInicSinThis(): Unit =
    if matchOpcional(COMMA) then listaInicOpcionalSinThis()
    else {
      ()
    }
}