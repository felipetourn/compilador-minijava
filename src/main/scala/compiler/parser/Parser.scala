package compiler.parser

import compiler.entity.ContextualKeyword.{Non, NonSealedDescription, Permits, Sealed}
import compiler.entity.TokenType.*
import compiler.entity.ast.{Block, EmptyStatement, ReturnStatement, Statement}
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.{ContextualKeyword, Token, TokenType}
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
    consumeToken(EOF)
  }

  private def logError(e: SyntacticException): Unit = errors += e

  private def actualClass: ClassST =
    symbolTable.currentType match {
      case classST: ClassST => classST
      case other => throw new IllegalStateException(s"${other.name} is not a class")
    }

  private def consumeToken(expected: TokenType): Unit =
    if actualToken.tokenType == expected then
      actualToken = lexer.nextToken()
    else
      handleError(expected.description)

  private def acceptToken(expected: TokenType): Token =
    val matched = actualToken
    consumeToken(expected)
    matched

  private def matchOpcional(t: TokenType): Boolean =
    if actualToken.tokenType == t then {
      consumeToken(t)
      true
    } else false

  private def expect(expected: Set[TokenType]): Nothing =
    handleError(describe(expected))

  private def handleError(expected: String): Nothing =
    throw SyntacticException(actualToken, expected)

  private def tryProduction[T](production: () => T,
                               recoveryTokens: Set[TokenType],
                               consumeOnRecovery: Set[TokenType] = Set.empty): Option[T] = {
    try Some(production())
    catch case e: SyntacticException =>
      logError(e)
      synchronize(recoveryTokens)
      if consumeOnRecovery.contains(actualToken.tokenType) then consumeToken(actualToken.tokenType)
      None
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
      case METVAR_IDENTIFIER => isContextual(Sealed) || isContextual(Non)
      case t => primerosDeDeclTipo.contains(t)
    }

  private def declTipoDescription: String =
    (List(KW_FINAL, KW_CLASS, KW_INTERFACE).map(_.description) ++ List(Sealed.description, NonSealedDescription)).mkString(", ")

  private def isContextual(kw: ContextualKeyword): Boolean =
    actualToken.tokenType == METVAR_IDENTIFIER && actualToken.lexeme == kw.lexeme

  private def isAdjacentTo(previous: Token): Boolean =
    actualToken.line == previous.line
      && actualToken.column == previous.column + previous.lexeme.length

  private def acceptContextual(kw: ContextualKeyword, previous: Option[Token] = None): Token =
    if isContextual(kw) && previous.forall(isAdjacentTo) then acceptToken(METVAR_IDENTIFIER)
    else handleError(if previous.isDefined then NonSealedDescription else kw.description)

  private def acceptAdjacentTo(previous: Token, expected: TokenType): Token =
    if isAdjacentTo(previous) then acceptToken(expected)
    else handleError(NonSealedDescription)

  private def declTipo(): Unit =
    actualToken.tokenType match {
      case KW_FINAL =>
        consumeToken(KW_FINAL)
        clase(TypeModifier.Final)
      case KW_CLASS => clase(TypeModifier.NoModifier)
      case KW_INTERFACE => interfaz(TypeModifier.NoModifier)
      case _ if isContextual(Sealed) =>
        consumeToken(METVAR_IDENTIFIER)
        claseOInterfazSellada()
      case _ =>
        nonSealed()
        claseOInterfaz(TypeModifier.NonSealed)
    }

  private def nonSealed(): Unit = {
    val nonToken = acceptContextual(Non)
    val minusToken = acceptAdjacentTo(nonToken, MINUS)
    acceptContextual(Sealed, Some(minusToken))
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
    consumeToken(KW_CLASS)
    val actualClass = ClassST(actualToken)
    actualClass.modifier = modifier
    symbolTable.currentType = actualClass
    tryProduction(() => {
      consumeToken(CLASS_IDENTIFIER)
      symbolTable.attempt(symbolTable.insertType(actualClass))
      genericidadOpcional()
      actualClass.inheritance = herenciaOpcional()
      if modifier == TypeModifier.Sealed then actualClass.permitted = permitsOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    consumeToken(OBRACE)
    listaMiembros()
    consumeToken(CBRACE)
  }

  private def interfaz(modifier: TypeModifier): Unit = inContext("an interface declaration") {
    declaracionInterfaz(modifier)
  }

  private def interfazSellada(): Unit = inContext("a sealed interface declaration") {
    declaracionInterfaz(TypeModifier.Sealed)
  }

  private def declaracionInterfaz(modifier: TypeModifier): Unit = {
    consumeToken(KW_INTERFACE)
    val actualInterface = InterfaceST(actualToken)
    actualInterface.modifier = modifier
    symbolTable.currentType = actualInterface
    tryProduction(() => {
      consumeToken(CLASS_IDENTIFIER)
      symbolTable.attempt(symbolTable.insertType(actualInterface))
      genericidadOpcional()
      actualInterface.ancestors = extensionOpcional()
      if modifier == TypeModifier.Sealed then actualInterface.permitted = permitsOpcional()
    }, Set(OBRACE, KW_CLASS, KW_INTERFACE))
    consumeToken(OBRACE)
    listaMetodosInterfaz()
    consumeToken(CBRACE)
  }

  private def permitsOpcional(): List[ReferenceType] =
    if isContextual(Permits) then {
      consumeToken(METVAR_IDENTIFIER)
      listaPermitidos()
    } else Nil

  private def listaPermitidos(): List[ReferenceType] =
    ReferenceType(acceptToken(CLASS_IDENTIFIER), None) :: restoPermitidos()

  private def restoPermitidos(): List[ReferenceType] =
    if matchOpcional(COMMA) then listaPermitidos() else Nil

  private def genericidadOpcional(): Unit =
    actualToken.tokenType match {
      case LESS =>
        consumeToken(LESS)
        val genericToken = acceptToken(GEN_IDENTIFIER)
        symbolTable.currentType.genericParam = Some(genericToken)
        consumeToken(GREATER)
      case _ => symbolTable.currentType.genericParam = None
    }

  private def herenciaOpcional(): Inheritance =
    actualToken.tokenType match {
      case KW_EXTENDS =>
        consumeToken(KW_EXTENDS)
        Extends(tipoReferencia())
      case KW_IMPLEMENTS =>
        consumeToken(KW_IMPLEMENTS)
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
        consumeToken(KW_PUBLIC)
        Visibility.Public
      case KW_PRIVATE =>
        consumeToken(KW_PRIVATE)
        Visibility.Private
      case _ => Visibility.Public
    }

  private def miembroSinVis(visibility: Visibility): Unit =
    actualToken.tokenType match {
      case KW_STATIC =>
        inContext("a static method declaration") {
          consumeToken(KW_STATIC)
          val isFinal = finalOpcional()
          val generics = genericosMetodoOpcional()
          val returnType = tipoMetodo()
          val methodToken = acceptToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, true, isFinal)
        }
      case KW_FINAL =>
        inContext("a final method declaration") {
          consumeToken(KW_FINAL)
          val isStatic = estaticoOpcional()
          val generics = genericosMetodoOpcional()
          val returnType = tipoMetodo()
          val methodToken = acceptToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, isStatic, true)
        }
      case LESS =>
        inContext("a method declaration") {
          val generics = genericosMetodo()
          val returnType = tipoMetodo()
          val methodToken = acceptToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, generics, false, false)
        }
      case KW_VOID =>
        inContext("a method declaration") {
          val returnType = VoidType(acceptToken(KW_VOID))
          val methodToken = acceptToken(METVAR_IDENTIFIER)
          restoMetodo(methodToken, returnType, visibility, Nil, false, false)
        }
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        inContext("a field declaration") {
          restoDeclMiembro(tipoPrimitivoOGenerico(), visibility)
        }
      case CLASS_IDENTIFIER => restoIdClase(acceptToken(CLASS_IDENTIFIER), visibility)
      case _ => expect(primerosDeMiembroSinVis)
    }

  private def finalOpcional(): Boolean =
    actualToken.tokenType match {
      case KW_FINAL => consumeToken(KW_FINAL); true
      case _ => false
    }

  private def estaticoOpcional(): Boolean =
    actualToken.tokenType match {
      case KW_STATIC => consumeToken(KW_STATIC); true
      case _ => false
    }

  private def genericosMetodoOpcional(): List[GenericType] = {
    actualToken.tokenType match {
      case LESS => genericosMetodo()
      case _ => Nil
    }
  }

  private def genericosMetodo(): List[GenericType] = {
    consumeToken(LESS)
    val listGen = listaIdGen()
    consumeToken(GREATER)
    listGen
  }

  private def listaIdGen(): List[GenericType] = {
    GenericType(acceptToken(GEN_IDENTIFIER)) :: restoListaIdGen()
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
    val memberToken = acceptToken(METVAR_IDENTIFIER)
    restoMiembro(memberToken, memberType, visibility)
  }

  private def restoConstructor(constructorToken: Token, visibility: Visibility): Unit = inContext("a constructor declaration") {
    val params = argsFormales()
    val constructor = new ConstructorST(constructorToken, params, visibility)
    symbolTable.attempt(actualClass.insertConstructor(constructor))
    constructor.body = Some(bloque())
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
    consumeToken(SEMICOLON)
  }

  private def restoMetodo(methodToken: Token, methodType: ReturnType, visibility: Visibility, generics: List[GenericType], isStatic: Boolean, isFinal: Boolean): Unit = {
    val params = argsFormales()
    val newMethod = new MethodST(methodToken, methodType, params, symbolTable.currentType, visibility, generics, isStatic, isFinal)
    symbolTable.attempt(symbolTable.currentType.insertMethod(newMethod))
    newMethod.body = Some(bloque())
  }

  private def metodoInterfaz(): Unit = inContext("an interface method") {
    val generics = genericosMetodoOpcional()
    val returnType = tipoMetodo()
    val methodToken = acceptToken(METVAR_IDENTIFIER)
    val params = argsFormales()
    symbolTable.attempt(symbolTable.currentType.insertMethod(new MethodST(methodToken, returnType, params, symbolTable.currentType, generics = generics)))
    consumeToken(SEMICOLON)
  }

  private def tipoMetodo(): ReturnType =
    actualToken.tokenType match {
      case t if primerosDeTipo.contains(t) => tipo()
      case KW_VOID => VoidType(acceptToken(KW_VOID))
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
      case GEN_IDENTIFIER => GenericType(acceptToken(GEN_IDENTIFIER))
      case _ => expect(primerosDeTipoPrimitivoOGenerico)
    }

  private def dimensionesOpcionales(): Int =
    if (matchOpcional(OBRACKET)) {
      consumeToken(CBRACKET)
      dimensionesOpcionales() + 1
    } else {
      0
    }

  private def tipoReferencia(): ReferenceType =
    if (actualToken.tokenType == CLASS_IDENTIFIER) {
      ReferenceType(acceptToken(CLASS_IDENTIFIER), tipoGenericoOpcional())
    } else {
      expect(Set(CLASS_IDENTIFIER))
    }

  private def tipoPrimitivo(): PrimitiveType =
    actualToken.tokenType match {
      case t if tiposPrimitivos.contains(t) => PrimitiveType(acceptToken(t))
      case _ => expect(tiposPrimitivos)
    }

  private def tipoGenericoOpcional(): Option[Type] =
    if (actualToken.tokenType == LESS) {
      consumeToken(LESS)
      val argument = instanciadoOParametrico()
      consumeToken(GREATER)
      Some(argument)
    } else {
      None
    }

  private def instanciadoOParametrico(): Type =
    actualToken.tokenType match {
      case GEN_IDENTIFIER => GenericType(acceptToken(GEN_IDENTIFIER))
      case CLASS_IDENTIFIER => tipoReferencia()
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER))
    }

  private def argsFormales(): List[ParameterST] = inContext("a formal argument list") {
    consumeToken(OPAREN)
    val params = listaArgsFormalesOpcional()
    consumeToken(CPAREN)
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
      consumeToken(COMMA)
      listaArgsFormales()
    } else {
      List.empty[ParameterST]
    }

  private def argFormal(): ParameterST = {
    val paramType = tipo()
    val paramToken = acceptToken(METVAR_IDENTIFIER)
    new ParameterST(paramToken, paramType)
  }

  private def bloque(): Block = {
    val blockToken = acceptToken(OBRACE)
    val statements = listaSentencias()
    consumeToken(CBRACE)
    Block(blockToken, statements)
  }

  private def listaSentencias(): List[Statement] =
    if (primerosDeSentencia.contains(actualToken.tokenType)) {
      val statement = tryProduction(() => sentencia(), Set(SEMICOLON, CBRACE), Set(SEMICOLON))
      statement.toList ++ listaSentencias()
    } else {
      Nil
    }

  private def sentencia(): Statement = inContext("a statement") {
    val statementToken = actualToken
    actualToken.tokenType match {
      case SEMICOLON => consumeToken(SEMICOLON); EmptyStatement(statementToken)
      case KW_VAR => varLocal(); consumeToken(SEMICOLON); EmptyStatement(statementToken)
      case KW_RETURN =>
        val returnStatement = returnMet()
        consumeToken(SEMICOLON)
        returnStatement
      case KW_IF => ifMet(); EmptyStatement(statementToken)
      case KW_WHILE => whileMet(); EmptyStatement(statementToken)
      case OBRACE => bloque()
      case KW_FOR => forMet(); EmptyStatement(statementToken)
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
        restoDeclLocal()
        consumeToken(SEMICOLON)
        EmptyStatement(statementToken)
      case CLASS_IDENTIFIER =>
        consumeToken(CLASS_IDENTIFIER)
        restoSentIdClase()
        consumeToken(SEMICOLON)
        EmptyStatement(statementToken)
      case t if primerosDeExpresionSinIdClase.contains(t) =>
        expresionSinIdClase()
        consumeToken(SEMICOLON)
        EmptyStatement(statementToken)
      case _ => expect(primerosDeSentencia)
    }
  }

  private def restoDeclLocal(): Unit = {
    dimensionesOpcionales()
    listaDecl()
  }

  private def listaDecl(): Unit = inContext("a variable declaration") {
    if (actualToken.tokenType == METVAR_IDENTIFIER) {
      consumeToken(METVAR_IDENTIFIER)
      inicOpcional()
      restoListaDecl()
    } else {
      expect(Set(METVAR_IDENTIFIER))
    }
  }

  private def inicOpcional(): Unit =
    if matchOpcional(ASSIGN) then expresionValor(allowThis = true)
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
        consumeToken(DOT)
        consumeToken(METVAR_IDENTIFIER)
        argsActuales(allowThis = true)
        colaExpresion(allowThis = true)
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def varLocal(): Unit = inContext("a local variable declaration") {
    if (actualToken.tokenType == KW_VAR) {
      consumeToken(KW_VAR)
      consumeToken(METVAR_IDENTIFIER)
      consumeToken(ASSIGN)
      expresionValor(allowThis = true)
    } else {
      expect(Set(KW_VAR))
    }
  }

  private def returnMet(): ReturnStatement = inContext("a return statement") {
    //ReturnStatement(acceptToken(KW_RETURN), expresionOpcional())
    val returnToken = acceptToken(KW_RETURN)
    expresionOpcional()
    ReturnStatement(returnToken, None)
    //TODO agregarle expresion opcional al statement
  }

  private def expresionOpcional(): Unit =
    if (primerosDeExpresion.contains(actualToken.tokenType)) {
      Some(expresion(allowThis = true))
    } else {
      None
    }

  private def ifMet(): Unit =
    consumeToken(KW_IF)
    consumeToken(OPAREN)
    qualifyContext("an if expression") {
      expresion(allowThis = true)
    }
    consumeToken(CPAREN)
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
    consumeToken(KW_WHILE)
    consumeToken(OPAREN)
    qualifyContext("a while expression") {
      expresion(allowThis = true)
    }
    consumeToken(CPAREN)
    qualifyContext("a while statement") {
      sentencia()
    }

  private def forMet(): Unit =
    consumeToken(KW_FOR)
    consumeToken(OPAREN)
    qualifyContext("a for body") {
      forCuerpo()
    }
    consumeToken(CPAREN)
    qualifyContext("a for statement") {
      sentencia()
    }

  private def forCuerpo(): Unit =
    actualToken.tokenType match {
      case SEMICOLON =>
        consumeToken(SEMICOLON)
        restoForClasico()
      case KW_VAR =>
        consumeToken(KW_VAR)
        consumeToken(METVAR_IDENTIFIER)
        restoForVar()
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
        restoDeclFor()
      case CLASS_IDENTIFIER =>
        consumeToken(CLASS_IDENTIFIER)
        restoForIdClase()
      case t if primerosDeExpresionSinIdClase.contains(t) =>
        expresionSinIdClase()
        consumeToken(SEMICOLON)
        restoForClasico()
      case _ => expect(primerosDeForCuerpo)
    }

  private def restoForVar(): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        consumeToken(ASSIGN)
        expresionValor(allowThis = true)
        consumeToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        consumeToken(COLON)
        expresion(allowThis = true)
      case _ => expect(Set(ASSIGN, COLON))
    }

  private def restoDeclFor(): Unit = {
    dimensionesOpcionales()
    consumeToken(METVAR_IDENTIFIER)
    restoForDecl()
  }

  private def restoForDecl(): Unit =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON =>
        inicOpcional()
        consumeToken(SEMICOLON)
        restoForClasico()
      case COLON =>
        consumeToken(COLON)
        expresion(allowThis = true)
      case _ => expect(Set(ASSIGN, SEMICOLON, COLON))
    }

  private def restoForIdClase(): Unit =
    actualToken.tokenType match {
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        tipoGenericoOpcional()
        restoDeclFor()
      case DOT =>
        consumeToken(DOT)
        consumeToken(METVAR_IDENTIFIER)
        argsActuales(allowThis = true)
        colaExpresion(allowThis = true)
        consumeToken(SEMICOLON)
        restoForClasico()
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def restoForClasico(): Unit = {
    expresionOpcional()
    consumeToken(SEMICOLON)
    expresionOpcional()
  }

  private def expresionSinIdClase(): Unit = inContext("an expression") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        argsActualesOpcional(allowThis = true)
        colaExpresion(allowThis = true)
      case OPAREN =>
        expresionParentizada(allowThis = true)
        colaExpresion(allowThis = true)
      case t if primerosDeExpresionCompuestaSinIdNiParen.contains(t) =>
        expresionCompuestaSinIdNiParen(allowThis = true)
        restoExpresion(allowThis = true)
      case _ => expect(primerosDeExpresionSinIdClase)
    }
  }

  private def firstsOf(firsts: Set[TokenType], allowThis: Boolean): Set[TokenType] =
    if allowThis then firsts else firsts - KW_THIS

  private def expressionContext(allowThis: Boolean): String =
    if allowThis then "an expression" else "a lambda body"

  private def expresion(allowThis: Boolean): Unit = inContext(expressionContext(allowThis)) {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        restoExpresionIdMetVar(allowThis)
      case OPAREN =>
        consumeToken(OPAREN)
        restoExpresionParen(allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        expresionSinIdMetVarNiParen(allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis))
    }
  }

  private def restoExpresionIdMetVar(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ARROW =>
        consumeToken(ARROW)
        expresion(allowThis = false)
      case _ =>
        argsActualesOpcional(allowThis)
        colaExpresion(allowThis)
    }

  private def restoExpresionParen(allowThis: Boolean): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        consumeToken(CPAREN)
        consumeToken(ARROW)
        expresion(allowThis = false)
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        restoParenIdMetVar(allowThis)
      case OPAREN =>
        consumeToken(OPAREN)
        restoExpresionParen(allowThis)
        consumeToken(CPAREN)
        colaExpresion(allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        expresionSinIdMetVarNiParen(allowThis)
        consumeToken(CPAREN)
        colaExpresion(allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CPAREN)
    }
  }

  private def restoParenIdMetVar(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case COMMA =>
        consumeToken(COMMA)
        listaParams()
        consumeToken(CPAREN)
        consumeToken(ARROW)
        expresion(allowThis = false)
      case CPAREN =>
        consumeToken(CPAREN)
        restoTrasParenId(allowThis)
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacio(allowThis)
        consumeToken(CPAREN)
        colaExpresion(allowThis)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoTrasParenId(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ARROW =>
        consumeToken(ARROW)
        expresion(allowThis = false)
      case _ => colaExpresion(allowThis)
    }

  private def restoExpresionIdMetVarNoVacio(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ARROW =>
        consumeToken(ARROW)
        expresion(allowThis = false)
      case OPAREN =>
        argsActuales(allowThis)
        colaExpresion(allowThis)
      case DOT =>
        consumeToken(DOT)
        consumeToken(METVAR_IDENTIFIER)
        argsActualesOpcional(allowThis)
        colaExpresion(allowThis)
      case OBRACKET =>
        accesoArreglo(allowThis)
        colaExpresion(allowThis)
      case t if postfijos.contains(t) =>
        consumeToken(t)
        restoExpresionCompuestaOpcional(allowThis)
        restoExpresion(allowThis)
      case t if operadoresBinarios.contains(t) =>
        operadorBinario()
        expresionBasica(allowThis)
        restoExpresionCompuestaOpcional(allowThis)
        restoExpresion(allowThis)
      case ASSIGN =>
        operadorAsignacion()
        expresionValor(allowThis)
      case QUESTION =>
        consumeToken(QUESTION)
        expresionValor(allowThis)
        consumeToken(COLON)
        expresionValor(allowThis)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio)
    }

  private def listaParams(): Unit =
    consumeToken(METVAR_IDENTIFIER)
    restoListaParams()

  @tailrec
  private def restoListaParams(): Unit =
    if (actualToken.tokenType == COMMA) {
      consumeToken(COMMA)
      consumeToken(METVAR_IDENTIFIER)
      restoListaParams()
    } else {
      ()
    }

  private def expresionSinIdMetVarNiParen(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico(allowThis)
        colaExpresion(allowThis)
      case t if firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis).contains(t) =>
        expresionCompuestaSinIdNiParen(allowThis)
        restoExpresion(allowThis)
      case _ => expect(firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis))
    }

  private def expresionCompuestaSinIdNiParen(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case KW_THIS if allowThis =>
        consumeToken(KW_THIS)
        colaOperando(allowThis)
      case STRING =>
        consumeToken(STRING)
        colaOperando(allowThis)
      case KW_NEW =>
        consumeToken(KW_NEW)
        creacion(allowThis)
        colaOperando(allowThis)
      case t if literales.contains(t) =>
        primitivo()
        restoExpresionCompuestaOpcional(allowThis)
      case t if operadoresUnarios.contains(t) =>
        operadorUnario()
        operando(allowThis)
        restoExpresionCompuestaOpcional(allowThis)
      case _ => expect(firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis))
    }

  private def colaExpresion(allowThis: Boolean): Unit = {
    colaOperando(allowThis)
    restoExpresion(allowThis)
  }

  private def colaOperando(allowThis: Boolean): Unit = {
    restoReferencia(allowThis)
    postfijoOpcional()
    restoExpresionCompuestaOpcional(allowThis)
  }

  private def restoExpresion(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ASSIGN =>
        operadorAsignacion()
        expresionValor(allowThis)
      case _ => ternarioOpcional(allowThis)
    }

  private def operadorAsignacion(): Unit = consumeToken(ASSIGN)

  private def ternarioOpcional(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case QUESTION =>
        consumeToken(QUESTION)
        expresionValor(allowThis)
        consumeToken(COLON)
        expresionValor(allowThis)
      case _ => ()
    }

  private def expresionValor(allowThis: Boolean): Unit = inContext(expressionContext(allowThis)) {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        restoValorIdMetVar(allowThis)
      case OPAREN =>
        consumeToken(OPAREN)
        restoValorParen(allowThis)
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico(allowThis)
        colaValor(allowThis)
      case t if firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis).contains(t) =>
        expresionCompuestaSinIdNiParen(allowThis)
        ternarioOpcional(allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis))
    }
  }

  private def restoValorIdMetVar(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ARROW =>
        consumeToken(ARROW)
        expresion(allowThis = false)
      case _ =>
        argsActualesOpcional(allowThis)
        colaValor(allowThis)
    }

  private def restoValorParen(allowThis: Boolean): Unit = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        consumeToken(CPAREN)
        consumeToken(ARROW)
        expresion(allowThis = false)
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        restoValorParenIdMetVar(allowThis)
      case OPAREN =>
        consumeToken(OPAREN)
        restoExpresionParen(allowThis)
        consumeToken(CPAREN)
        colaValor(allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        expresionSinIdMetVarNiParen(allowThis)
        consumeToken(CPAREN)
        colaValor(allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CPAREN)
    }
  }

  private def restoValorParenIdMetVar(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case COMMA =>
        consumeToken(COMMA)
        listaParams()
        consumeToken(CPAREN)
        consumeToken(ARROW)
        expresion(allowThis = false)
      case CPAREN =>
        consumeToken(CPAREN)
        restoValorTrasParenId(allowThis)
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        restoExpresionIdMetVarNoVacio(allowThis)
        consumeToken(CPAREN)
        colaValor(allowThis)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoValorTrasParenId(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case ARROW =>
        consumeToken(ARROW)
        expresion(allowThis = false)
      case _ => colaValor(allowThis)
    }

  private def colaValor(allowThis: Boolean): Unit = {
    colaOperando(allowThis)
    ternarioOpcional(allowThis)
  }

  @tailrec
  private def restoExpresionCompuestaOpcional(allowThis: Boolean): Unit =
    if (operadoresBinarios.contains(actualToken.tokenType)) {
      operadorBinario()
      expresionBasica(allowThis)
      restoExpresionCompuestaOpcional(allowThis)
    }
    else {
      ()
    }

  private def operadorBinario(): Unit =
    actualToken.tokenType match {
      case t if operadoresBinarios.contains(t) => consumeToken(t)
      case _ => expect(operadoresBinarios)
    }

  private def expresionBasica(allowThis: Boolean): Unit = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      operadorUnario()
    }
    operando(allowThis)
  }

  private def operadorUnario(): Unit =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => consumeToken(t)
      case _ => expect(operadoresUnarios)
    }

  private def operando(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if firstsOf(primerosDePrimario, allowThis).contains(t) => referencia(allowThis); postfijoOpcional()
      case _ => expect(firstsOf(primerosDeOperando, allowThis))
    }

  private def postfijoOpcional(): Unit =
    actualToken.tokenType match
      case t if postfijos.contains(t) => consumeToken(t)
      case _ => ()

  private def primitivo(): Unit =
    actualToken.tokenType match {
      case t if literales.contains(t) => consumeToken(t)
      case _ => expect(literales)
    }

  private def referencia(allowThis: Boolean): Unit =
    primario(allowThis)
    restoReferencia(allowThis)

  @tailrec
  private def restoReferencia(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case DOT =>
        consumeToken(DOT)
        consumeToken(METVAR_IDENTIFIER)
        argsActualesOpcional(allowThis)
        restoReferencia(allowThis)
      case OBRACKET =>
        accesoArreglo(allowThis)
        restoReferencia(allowThis)
      case _ => ()
    }

  private def accesoArreglo(allowThis: Boolean): Unit =
    consumeToken(OBRACKET)
    expresion(allowThis)
    consumeToken(CBRACKET)

  private def argsActualesOpcional(allowThis: Boolean): Unit =
    if actualToken.tokenType == OPAREN then argsActuales(allowThis)

  private def argsActuales(allowThis: Boolean): Unit = inContext("an actual argument list") {
    consumeToken(OPAREN)
    listaExpsOpcional(allowThis)
    consumeToken(CPAREN)
  }

  private def listaExpsOpcional(allowThis: Boolean): Unit =
    if firstsOf(primerosDeExpresion, allowThis).contains(actualToken.tokenType) then listaExps(allowThis)
    else {
      ()
    }

  private def listaExps(allowThis: Boolean): Unit = {
    expresion(allowThis)
    restoListaExps(allowThis)
  }

  private def restoListaExps(allowThis: Boolean): Unit =
    if (actualToken.tokenType == COMMA) {
      consumeToken(COMMA)
      listaExps(allowThis)
    }
    else {
      ()
    }

  private def primario(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case KW_THIS if allowThis => consumeToken(KW_THIS)
      case STRING => consumeToken(STRING)
      case METVAR_IDENTIFIER =>
        consumeToken(METVAR_IDENTIFIER)
        argsActualesOpcional(allowThis)
      case KW_NEW =>
        consumeToken(KW_NEW)
        creacion(allowThis)
      case CLASS_IDENTIFIER => llamadaMetodoEstatico(allowThis)
      case OPAREN => expresionParentizada(allowThis)
      case _ => expect(firstsOf(primerosDePrimario, allowThis))
    }

  private def expresionParentizada(allowThis: Boolean): Unit = inContext("a parenthesized expression") {
    consumeToken(OPAREN)
    expresion(allowThis)
    consumeToken(CPAREN)
  }

  private def llamadaMetodoEstatico(allowThis: Boolean): Unit =
    consumeToken(CLASS_IDENTIFIER)
    consumeToken(DOT)
    consumeToken(METVAR_IDENTIFIER)
    argsActuales(allowThis)

  private def creacion(allowThis: Boolean): Unit = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        tipoPrimitivoOGenerico()
        restoArreglo(allowThis)
      case CLASS_IDENTIFIER =>
        consumeToken(CLASS_IDENTIFIER)
        restoCreacionIdClase(allowThis)
      case _ => expect(tiposPrimitivos + GEN_IDENTIFIER + CLASS_IDENTIFIER)
    }
  }

  private def restoCreacionIdClase(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case LESS =>
        consumeToken(LESS)
        restoDiamante(allowThis)
      case OPAREN | OBRACKET => restoCreacion(allowThis)
      case _ => expect(Set(LESS, OPAREN, OBRACKET))
    }

  private def restoDiamante(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case GREATER =>
        consumeToken(GREATER)
        argsActuales(allowThis)
      case CLASS_IDENTIFIER | GEN_IDENTIFIER =>
        instanciadoOParametrico()
        consumeToken(GREATER)
        restoCreacion(allowThis)
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER, GREATER))
    }

  private def restoCreacion(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case OPAREN => argsActuales(allowThis)
      case OBRACKET => restoArreglo(allowThis)
      case _ => expect(Set(OPAREN, OBRACKET))
    }

  private def restoArreglo(allowThis: Boolean): Unit =
    consumeToken(TokenType.OBRACKET)
    restoCorchete(allowThis)

  private def restoCorchete(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case t if firstsOf(primerosDeExpresion, allowThis).contains(t) =>
        expresion(allowThis)
        consumeToken(CBRACKET)
        restoDimensionesConTamanio(allowThis)
      case CBRACKET =>
        consumeToken(CBRACKET)
        restoDimensionesVacias()
        consumeToken(OBRACE)
        listaInicOpcional(allowThis)
        consumeToken(CBRACE)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CBRACKET)
    }

  @tailrec
  private def restoDimensionesConTamanio(allowThis: Boolean): Unit =
    if (matchOpcional(OBRACKET)) {
      expresion(allowThis)
      consumeToken(CBRACKET)
      restoDimensionesConTamanio(allowThis)
    } else {
      ()
    }

  @tailrec
  private def restoDimensionesVacias(): Unit =
    if (matchOpcional(OBRACKET)) {
      consumeToken(CBRACKET)
      restoDimensionesVacias()
    } else {
      ()
    }

  private def listaInicOpcional(allowThis: Boolean): Unit =
    if firstsOf(primerosDeElemInic, allowThis).contains(actualToken.tokenType) then listaInic(allowThis)
    else {
      ()
    }

  private def listaInic(allowThis: Boolean): Unit =
    elemInic(allowThis)
    restoListaInic(allowThis)

  private def elemInic(allowThis: Boolean): Unit =
    actualToken.tokenType match {
      case t if firstsOf(primerosDeExpresion, allowThis).contains(t) => expresion(allowThis)
      case OBRACE =>
        consumeToken(OBRACE)
        listaInicOpcional(allowThis)
        consumeToken(CBRACE)
      case _ => expect(firstsOf(primerosDeElemInic, allowThis))
    }

  private def restoListaInic(allowThis: Boolean): Unit =
    if matchOpcional(COMMA) then listaInicOpcional(allowThis)
    else {
      ()
    }
}