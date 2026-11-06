package compiler.parser

import compiler.entity.ContextualKeyword.{Non, NonSealedDescription, Permits, Sealed}
import compiler.entity.TokenType.*
import compiler.entity.ast.*
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.{ContextualKeyword, Token, TokenType}
import compiler.lexer.Lexer
import compiler.parser.Firsts.*
import compiler.parser.SyntacticException.{inContext, qualifyContext}
import compiler.semantic.SymbolTable

import scala.annotation.tailrec
import scala.collection.mutable.ListBuffer

class Parser(private val lexer: Lexer) {
  private val errors = ListBuffer.empty[SyntacticException]
  private var actualToken: Token = lexer.nextToken()

  def detectedErrors: List[SyntacticException] = errors.toList

  def inicial(): Unit = {
    listaClases()
    SymbolTable.instance.endToken = acceptToken(EOF)
  }

  private def logError(e: SyntacticException): Unit = errors += e

  private def actualClass: ClassST =
    SymbolTable.instance.currentType match {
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
    SymbolTable.instance.currentType = actualClass
    tryProduction(() => {
      consumeToken(CLASS_IDENTIFIER)
      SymbolTable.instance.attempt(SymbolTable.instance.insertType(actualClass))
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
    SymbolTable.instance.currentType = actualInterface
    tryProduction(() => {
      consumeToken(CLASS_IDENTIFIER)
      SymbolTable.instance.attempt(SymbolTable.instance.insertType(actualInterface))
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
        SymbolTable.instance.currentType.genericParam = Some(genericToken)
        consumeToken(GREATER)
      case _ => SymbolTable.instance.currentType.genericParam = None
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
    SymbolTable.instance.attempt(actualClass.insertConstructor(constructor))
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
    val newAttribute = new AttributeST(attributeToken, attributeType, actualClass, visibility)
    SymbolTable.instance.attempt(actualClass.insertAttribute(newAttribute))
    newAttribute.initialization = inicOpcional()
    consumeToken(SEMICOLON)
  }

  private def restoMetodo(methodToken: Token, methodType: ReturnType, visibility: Visibility, generics: List[GenericType], isStatic: Boolean, isFinal: Boolean): Unit = {
    val params = argsFormales()
    val newMethod = new MethodST(methodToken, methodType, params, SymbolTable.instance.currentType, visibility, generics, isStatic, isFinal)
    SymbolTable.instance.attempt(SymbolTable.instance.currentType.insertMethod(newMethod))
    newMethod.body = Some(bloque())
  }

  private def metodoInterfaz(): Unit = inContext("an interface method") {
    val generics = genericosMetodoOpcional()
    val returnType = tipoMetodo()
    val methodToken = acceptToken(METVAR_IDENTIFIER)
    val params = argsFormales()
    SymbolTable.instance.attempt(SymbolTable.instance.currentType.insertMethod(new MethodST(methodToken, returnType, params, SymbolTable.instance.currentType, generics = generics)))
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
    val closeToken = acceptToken(CBRACE)
    Block(blockToken, statements, closeToken)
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
      case KW_VAR =>
        val localVar = varLocal()
        consumeToken(SEMICOLON)
        localVar
      case KW_RETURN =>
        val returnStatement = returnMet()
        consumeToken(SEMICOLON)
        returnStatement
      case KW_IF => ifMet()
      case KW_WHILE => whileMet()
      case OBRACE => bloque()
      case KW_FOR => forMet()
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        val typedLocalDeclaration = restoDeclLocal(statementToken, tipoPrimitivoOGenerico())
        consumeToken(SEMICOLON)
        typedLocalDeclaration
      case CLASS_IDENTIFIER =>
        val statement = restoSentIdClase(acceptToken(CLASS_IDENTIFIER))
        consumeToken(SEMICOLON)
        statement
      case KW_SUPER =>
        val superToken = acceptToken(KW_SUPER)
        val statement = restoSentSuper(superToken)
        consumeToken(SEMICOLON)
        statement
      case t if primerosDeExpresionSinIdClase.contains(t) =>
        val expression = expresionSinIdClase()
        consumeToken(SEMICOLON)
        sentenciaExpresion(expression)
      case _ => expect(primerosDeSentencia)
    }
  }

  private def sentenciaExpresion(expression: Expression): Statement =
    expression match {
      case assignment: Assignment => AssignmentStatement(assignment.token, assignment)
      case other => CallStatement(other.token, other)
    }

  private def restoDeclLocal(token: Token, baseType: Type): TypedLocalDeclaration = {
    val declaredType = ArrayType.withDims(baseType, dimensionesOpcionales())
    TypedLocalDeclaration(token, declaredType, listaDecl())
  }

  private def listaDecl(): List[Declarator] = inContext("a variable declaration") {
    if (actualToken.tokenType == METVAR_IDENTIFIER) {
      Declarator(acceptToken(METVAR_IDENTIFIER), inicOpcional()) :: restoListaDecl()
    } else {
      expect(Set(METVAR_IDENTIFIER))
    }
  }

  private def inicOpcional(): Option[Expression] =
    if matchOpcional(ASSIGN) then Some(expresionValor(allowThis = true)) else None

  private def restoListaDecl(): List[Declarator] =
    if matchOpcional(COMMA) then listaDecl() else Nil

  private def restoSentIdClase(classToken: Token): Statement =
    actualToken.tokenType match {
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        restoDeclLocal(classToken, ReferenceType(classToken, tipoGenericoOpcional()))
      case DOT =>
        consumeToken(DOT)
        val typeArguments = argumentosTipoOpcional()
        val token = acceptToken(METVAR_IDENTIFIER)
        val args = argsActuales(allowThis = true)
        sentenciaExpresion(colaExpresion(StaticMethodCall(token, classToken, typeArguments, args), allowThis = true))
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def restoSentSuper(superToken: Token): Statement =
    actualToken.tokenType match {
      case OPAREN => SuperConstructorCall(superToken, argsActuales(allowThis = true))
      case DOT => sentenciaExpresion(colaExpresion(restoAccesoSuper(superToken, allowThis = true), allowThis = true))
      case _ => expect(Set(OPAREN, DOT))
    }

  private def varLocal(): VarLocalDeclaration = inContext("a local variable declaration") {
    if (actualToken.tokenType == KW_VAR) {
      val varToken = acceptToken(KW_VAR)
      val idToken = acceptToken(METVAR_IDENTIFIER)
      consumeToken(ASSIGN)
      VarLocalDeclaration(varToken, idToken, expresionValor(allowThis = true))
    } else {
      expect(Set(KW_VAR))
    }
  }

  private def returnMet(): ReturnStatement = inContext("a return statement") {
    ReturnStatement(acceptToken(KW_RETURN), expresionOpcional())
  }

  private def expresionOpcional(): Option[Expression] =
    if (primerosDeExpresion.contains(actualToken.tokenType)) {
      Some(expresion(allowThis = true))
    } else {
      None
    }

  private def ifMet(): IfStatement = {
    val ifToken = acceptToken(KW_IF)
    consumeToken(OPAREN)
    val condition = qualifyContext("an if expression") {
      expresion(allowThis = true)
    }
    consumeToken(CPAREN)
    val thenStatement = qualifyContext("an if statement") {
      sentencia()
    }
    IfStatement(ifToken, condition, thenStatement, elseOpcional())
  }

  private def elseOpcional(): Option[Statement] =
    if matchOpcional(KW_ELSE) then
      qualifyContext("an else statement") {
        Some(sentencia())
      }
    else None

  private def whileMet(): WhileStatement = {
    val whileToken = acceptToken(KW_WHILE)
    consumeToken(OPAREN)
    val condition = qualifyContext("a while expression") {
      expresion(allowThis = true)
    }
    consumeToken(CPAREN)
    val body = qualifyContext("a while statement") {
      sentencia()
    }
    WhileStatement(whileToken, condition, body)
  }

  private def forMet(): ForStatement = {
    val forToken = acceptToken(KW_FOR)
    consumeToken(OPAREN)
    val header = qualifyContext("a for body") {
      forCuerpo()
    }
    consumeToken(CPAREN)
    val body = qualifyContext("a for statement") {
      sentencia()
    }
    header match {
      case ClassicHeader(init, cond, upd) => ClassicFor(forToken, init, cond, upd, body)
      case EachHeader(declType, id, iter) => ForEach(forToken, declType, id, iter, body)
    }
  }

  private def forCuerpo(): ForHeader =
    actualToken.tokenType match {
      case SEMICOLON =>
        consumeToken(SEMICOLON)
        restoForClasico(None)
      case KW_VAR =>
        val varToken = acceptToken(KW_VAR)
        val idToken = acceptToken(METVAR_IDENTIFIER)
        restoForVar(varToken, idToken)
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        val typeToken = actualToken
        val declType = tipoPrimitivoOGenerico()
        restoDeclFor(typeToken, declType)
      case CLASS_IDENTIFIER =>
        val classToken = acceptToken(CLASS_IDENTIFIER)
        restoForIdClase(classToken)
      case KW_SUPER =>
        val access = accesoSuper(allowThis = true)
        val expr = colaExpresion(access, allowThis = true)
        consumeToken(SEMICOLON)
        restoForClasico(Some(sentenciaExpresion(expr)))
      case t if primerosDeExpresionSinIdClase.contains(t) =>
        val init = sentenciaExpresion(expresionSinIdClase())
        consumeToken(SEMICOLON)
        restoForClasico(Some(init))
      case _ => expect(primerosDeForCuerpo)
    }

  private def restoForVar(varToken: Token, id: Token): ForHeader =
    actualToken.tokenType match {
      case ASSIGN =>
        consumeToken(ASSIGN)
        val init = expresionValor(allowThis = true)
        val localDeclaration = VarLocalDeclaration(varToken, id, init)
        consumeToken(SEMICOLON)
        restoForClasico(Some(localDeclaration))
      case COLON =>
        consumeToken(COLON)
        val iterable = expresion(allowThis = true)
        EachHeader(None, id, iterable)
      case _ => expect(Set(ASSIGN, COLON))
    }

  private def restoDeclFor(typeToken: Token, declaredType: Type): ForHeader = {
    val typeWithDims = ArrayType.withDims(declaredType, dimensionesOpcionales())
    val idToken = acceptToken(METVAR_IDENTIFIER)
    restoForDecl(typeToken, typeWithDims, idToken)
  }

  private def restoForDecl(typeToken: Token, declaredType: Type, id: Token): ForHeader =
    actualToken.tokenType match {
      case ASSIGN | SEMICOLON =>
        val declarator = List(Declarator(id, inicOpcional()))
        val typedLocalDeclaration = TypedLocalDeclaration(typeToken, declaredType, declarator)
        consumeToken(SEMICOLON)
        restoForClasico(Some(typedLocalDeclaration))
      case COLON =>
        consumeToken(COLON)
        val iterable = expresion(allowThis = true)
        EachHeader(Some(declaredType), id, iterable)
      case _ => expect(Set(ASSIGN, SEMICOLON, COLON))
    }

  private def restoForIdClase(classToken: Token): ForHeader =
    actualToken.tokenType match {
      case LESS | OBRACKET | METVAR_IDENTIFIER =>
        val refType = ReferenceType(classToken, tipoGenericoOpcional())
        restoDeclFor(classToken, refType)
      case DOT =>
        consumeToken(DOT)
        val typeArguments = argumentosTipoOpcional()
        val idToken = acceptToken(METVAR_IDENTIFIER)
        val args = argsActuales(allowThis = true)
        val init = sentenciaExpresion(colaExpresion(StaticMethodCall(idToken, classToken, typeArguments, args), allowThis = true))
        consumeToken(SEMICOLON)
        restoForClasico(Some(init))
      case _ => expect(Set(LESS, OBRACKET, METVAR_IDENTIFIER, DOT))
    }

  private def restoForClasico(initialization: Option[Statement]): ClassicHeader = {
    val condition = expresionOpcional()
    consumeToken(SEMICOLON)
    val update = expresionOpcional()
    ClassicHeader(initialization, condition, update)
  }

  private def expresionSinIdClase(): Expression = inContext("an expression") {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        colaExpresion(accesoOLlamada(idToken, allowThis = true), allowThis = true)
      case OPAREN =>
        colaExpresion(expresionParentizada(allowThis = true), allowThis = true)
      case t if primerosDeExpresionCompuestaSinIdNiParen.contains(t) =>
        restoExpresion(expresionCompuestaSinIdNiParen(allowThis = true), allowThis = true)
      case _ => expect(primerosDeExpresionSinIdClase)
    }
  }

  private def firstsOf(firsts: Set[TokenType], allowThis: Boolean): Set[TokenType] =
    if allowThis then firsts else firsts -- Set(KW_THIS, KW_SUPER)

  private def expressionContext(allowThis: Boolean): String =
    if allowThis then "an expression" else "a lambda body"

  private def expresion(allowThis: Boolean): Expression = inContext(expressionContext(allowThis)) {
    val expressionToken = actualToken
    expressionToken.tokenType match {
      case METVAR_IDENTIFIER =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        restoExpresionIdMetVar(idToken, allowThis)
      case OPAREN =>
        consumeToken(OPAREN)
        restoExpresionParen(expressionToken, allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        expresionSinIdMetVarNiParen(allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis))
    }
  }

  private def restoExpresionIdMetVar(idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ARROW => lambda(List(idToken))
      case _ => colaExpresion(accesoOLlamada(idToken, allowThis), allowThis)
    }

  private def accesoOLlamada(idToken: Token, allowThis: Boolean): Primary =
    argsActualesOpcional(allowThis) match {
      case Some(args) => MethodCall(idToken, args)
      case None => VarAccess(idToken)
    }

  private def restoExpresionParen(openParenToken: Token, allowThis: Boolean): Expression = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        consumeToken(CPAREN)
        lambda(Nil)
      case METVAR_IDENTIFIER =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        restoParenIdMetVar(openParenToken, idToken, allowThis)
      case OPAREN =>
        val innerParenToken = acceptToken(OPAREN)
        val expr = ParenthesizedExpression(openParenToken, restoExpresionParen(innerParenToken, allowThis))
        consumeToken(CPAREN)
        colaExpresion(expr, allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        val expr = ParenthesizedExpression(openParenToken, expresionSinIdMetVarNiParen(allowThis))
        consumeToken(CPAREN)
        colaExpresion(expr, allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CPAREN)
    }
  }

  private def restoParenIdMetVar(openParenToken: Token, idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case COMMA =>
        consumeToken(COMMA)
        val params = listaParams()
        consumeToken(CPAREN)
        lambda(idToken :: params)
      case CPAREN =>
        consumeToken(CPAREN)
        restoTrasParenId(openParenToken, idToken, allowThis)
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        val expr = ParenthesizedExpression(openParenToken, restoExpresionIdMetVarNoVacio(idToken, allowThis))
        consumeToken(CPAREN)
        colaExpresion(expr, allowThis)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoTrasParenId(openParenToken: Token, idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ARROW => lambda(List(idToken))
      case _ => colaExpresion(ParenthesizedExpression(openParenToken, VarAccess(idToken)), allowThis)
    }

  private def restoExpresionIdMetVarNoVacio(idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ARROW => lambda(List(idToken))
      case OPAREN =>
        val args = argsActuales(allowThis)
        colaExpresion(MethodCall(idToken, args), allowThis)
      case DOT | OBRACKET =>
        colaExpresion(VarAccess(idToken), allowThis)
      case t if postfijos.contains(t) =>
        val postfixExpression = PostfixExpression(acceptToken(t), VarAccess(idToken))
        restoExpresion(restoExpresionCompuestaOpcional(postfixExpression, allowThis), allowThis)
      case t if primerosDeOperacionBinaria.contains(t) =>
        val operation = operacionBinaria(VarAccess(idToken), allowThis)
        restoExpresion(restoExpresionCompuestaOpcional(operation, allowThis), allowThis)
      case ASSIGN =>
        Assignment(operadorAsignacion(), VarAccess(idToken), expresionValor(allowThis))
      case QUESTION =>
        val questionToken = acceptToken(QUESTION)
        val thenExpr = expresionValor(allowThis)
        consumeToken(COLON)
        val elseExpr = expresionValor(allowThis)
        TernaryExpression(questionToken, VarAccess(idToken), thenExpr, elseExpr)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio)
    }

  private def lambda(params: List[Token]): Lambda =
    Lambda(acceptToken(ARROW), params, expresion(allowThis = false))

  private def listaParams(): List[Token] = acceptToken(METVAR_IDENTIFIER) :: restoListaParams()

  private def restoListaParams(): List[Token] =
    if (actualToken.tokenType == COMMA) {
      consumeToken(COMMA)
      acceptToken(METVAR_IDENTIFIER) :: restoListaParams()
    } else Nil

  private def expresionSinIdMetVarNiParen(allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case CLASS_IDENTIFIER =>
        colaExpresion(llamadaMetodoEstatico(allowThis), allowThis)
      case KW_SUPER if allowThis => colaExpresion(accesoSuper(allowThis), allowThis)
      case t if firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis).contains(t) =>
        restoExpresion(expresionCompuestaSinIdNiParen(allowThis), allowThis)
      case _ => expect(firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis))
    }

  private def expresionCompuestaSinIdNiParen(allowThis: Boolean): CompoundExpression = {
    val expresionToken = actualToken
    actualToken.tokenType match {
      case KW_THIS if allowThis =>
        consumeToken(KW_THIS)
        colaOperando(ThisLiteral(expresionToken), allowThis)
      case STRING =>
        consumeToken(STRING)
        colaOperando(StringLiteral(expresionToken), allowThis)
      case KW_NEW =>
        consumeToken(KW_NEW)
        colaOperando(creacion(allowThis), allowThis)
      case t if literales.contains(t) =>
        val literal = primitivo()
        restoExpresionCompuestaOpcional(literal, allowThis)
      case t if operadoresUnarios.contains(t) =>
        val operator = operadorUnario()
        val right = operando(allowThis)
        restoExpresionCompuestaOpcional(UnaryExpression(operator, right), allowThis)
      case _ => expect(firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis))
    }
  }

  private def colaExpresion(base: Primary, allowThis: Boolean): Expression = {
    val operand = colaOperando(base, allowThis)
    restoExpresion(operand, allowThis)
  }

  private def colaOperando(base: Primary, allowThis: Boolean): CompoundExpression = {
    val reference = encadenadoOpcional(base, allowThis)
    val operand = postfijoOpcional().map(op => PostfixExpression(op, reference)).getOrElse(reference)
    restoExpresionCompuestaOpcional(operand, allowThis)
  }

  private def restoExpresion(left: CompoundExpression, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ASSIGN => Assignment(operadorAsignacion(), left, expresionValor(allowThis))
      case _ => ternarioOpcional(left, allowThis)
    }

  private def operadorAsignacion(): Token = acceptToken(ASSIGN)

  private def ternarioOpcional(condition: CompoundExpression, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case QUESTION =>
        val questionToken = acceptToken(QUESTION)
        val thenExpr = expresionValor(allowThis)
        consumeToken(COLON)
        val elseExpr = expresionValor(allowThis)
        TernaryExpression(questionToken, condition, thenExpr, elseExpr)
      case _ => condition
    }

  private def expresionValor(allowThis: Boolean): Expression = inContext(expressionContext(allowThis)) {
    actualToken.tokenType match {
      case METVAR_IDENTIFIER =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        restoValorIdMetVar(idToken, allowThis)
      case OPAREN =>
        val openParenToken = acceptToken(OPAREN)
        restoValorParen(openParenToken, allowThis)
      case CLASS_IDENTIFIER =>
        colaValor(llamadaMetodoEstatico(allowThis), allowThis)
      case KW_SUPER if allowThis => colaValor(accesoSuper(allowThis), allowThis)
      case t if firstsOf(primerosDeExpresionCompuestaSinIdNiParen, allowThis).contains(t) =>
        ternarioOpcional(expresionCompuestaSinIdNiParen(allowThis), allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis))
    }
  }

  private def restoValorIdMetVar(idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ARROW => lambda(List(idToken))
      case _ =>
        colaValor(accesoOLlamada(idToken, allowThis), allowThis)
    }

  private def restoValorParen(openParenToken: Token, allowThis: Boolean): Expression = inContext("a parenthesized expression or lambda") {
    actualToken.tokenType match {
      case CPAREN =>
        consumeToken(CPAREN)
        lambda(Nil)
      case METVAR_IDENTIFIER =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        restoValorParenIdMetVar(openParenToken, idToken, allowThis)
      case OPAREN =>
        val innerParenToken = acceptToken(OPAREN)
        val expr = ParenthesizedExpression(openParenToken, restoExpresionParen(innerParenToken, allowThis))
        consumeToken(CPAREN)
        colaValor(expr, allowThis)
      case t if firstsOf(primerosDeExpresionSinIdMetVarNiParen, allowThis).contains(t) =>
        val expr = ParenthesizedExpression(openParenToken, expresionSinIdMetVarNiParen(allowThis))
        consumeToken(CPAREN)
        colaValor(expr, allowThis)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CPAREN)
    }
  }

  private def restoValorParenIdMetVar(openParenToken: Token, idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case COMMA =>
        consumeToken(COMMA)
        val params = listaParams()
        consumeToken(CPAREN)
        lambda(idToken :: params)
      case CPAREN =>
        consumeToken(CPAREN)
        restoValorTrasParenId(openParenToken, idToken, allowThis)
      case t if primerosDeRestoExpresionIdMetVarNoVacio.contains(t) =>
        val expr = ParenthesizedExpression(openParenToken, restoExpresionIdMetVarNoVacio(idToken, allowThis))
        consumeToken(CPAREN)
        colaValor(expr, allowThis)
      case _ => expect(primerosDeRestoExpresionIdMetVarNoVacio ++ Set(COMMA, CPAREN))
    }

  private def restoValorTrasParenId(openParenToken: Token, idToken: Token, allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case ARROW => lambda(List(idToken))
      case _ => colaValor(ParenthesizedExpression(openParenToken, VarAccess(idToken)), allowThis)
    }

  private def colaValor(base: Primary, allowThis: Boolean): Expression =
    ternarioOpcional(colaOperando(base, allowThis), allowThis)

  @tailrec
  private def restoExpresionCompuestaOpcional(left: CompoundExpression, allowThis: Boolean): CompoundExpression =
    if (primerosDeOperacionBinaria.contains(actualToken.tokenType)) {
      restoExpresionCompuestaOpcional(operacionBinaria(left, allowThis), allowThis)
    } else left

  private def operacionBinaria(left: CompoundExpression, allowThis: Boolean): CompoundExpression =
    actualToken.tokenType match {
      case KW_INSTANCEOF =>
        val instanceofToken = acceptToken(KW_INSTANCEOF)
        InstanceOf(instanceofToken, left, acceptToken(CLASS_IDENTIFIER))
      case _ =>
        val operator = operadorBinario()
        BinaryExpression(operator, left, expresionBasica(allowThis))
    }

  private def operadorBinario(): Token =
    actualToken.tokenType match {
      case t if operadoresBinarios.contains(t) => acceptToken(t)
      case _ => expect(operadoresBinarios)
    }

  private def expresionBasica(allowThis: Boolean): CompoundExpression = {
    if (operadoresUnarios.contains(actualToken.tokenType)) {
      val op = operadorUnario()
      UnaryExpression(op, operando(allowThis))
    } else operando(allowThis)
  }

  private def operadorUnario(): Token =
    actualToken.tokenType match {
      case t if operadoresUnarios.contains(t) => acceptToken(t)
      case _ => expect(operadoresUnarios)
    }

  private def operando(allowThis: Boolean): CompoundExpression =
    actualToken.tokenType match {
      case t if literales.contains(t) => primitivo()
      case t if firstsOf(primerosDePrimario, allowThis).contains(t) =>
        val reference = referencia(allowThis)
        postfijoOpcional().map(op => PostfixExpression(op, reference)).getOrElse(reference)
      case _ => expect(firstsOf(primerosDeOperando, allowThis))
    }

  private def postfijoOpcional(): Option[Token] =
    actualToken.tokenType match
      case t if postfijos.contains(t) => Some(acceptToken(t))
      case _ => None

  private def primitivo(): Literal =
    actualToken.tokenType match {
      case t if literales.contains(t) =>
        if t == KW_NULL then NullLiteral(acceptToken(t)) else PrimitiveLiteral(acceptToken(t))
      case _ => expect(literales)
    }

  private def referencia(allowThis: Boolean): Primary =
    encadenadoOpcional(primario(allowThis), allowThis)

  private def encadenadoOpcional(base: Primary, allowThis: Boolean): Primary =
    base.chain = restoReferencia(allowThis)
    base

  private def restoReferencia(allowThis: Boolean): Option[Chained] =
    actualToken.tokenType match {
      case DOT =>
        consumeToken(DOT)
        val link = actualToken.tokenType match {
          case LESS =>
            val typeArguments = argumentosTipo()
            ChainedMethod(acceptToken(METVAR_IDENTIFIER), typeArguments, argsActuales(allowThis))
          case _ =>
            val idToken = acceptToken(METVAR_IDENTIFIER)
            argsActualesOpcional(allowThis) match {
              case Some(args) => ChainedMethod(idToken, Nil, args)
              case None => ChainedVar(idToken)
            }
        }
        link.chain = restoReferencia(allowThis)
        Some(link)
      case OBRACKET =>
        val link = accesoArreglo(allowThis)
        link.chain = restoReferencia(allowThis)
        Some(link)
      case _ => None
    }

  private def accesoArreglo(allowThis: Boolean): ArrayAccess =
    val arrayAccess = ArrayAccess(acceptToken(OBRACKET), expresion(allowThis))
    consumeToken(CBRACKET)
    arrayAccess

  private def argumentosTipoOpcional(): List[Type] =
    if actualToken.tokenType == LESS then argumentosTipo() else Nil

  private def argumentosTipo(): List[Type] = inContext("a type argument list") {
    consumeToken(LESS)
    val typeArguments = listaArgumentosTipo()
    consumeToken(GREATER)
    typeArguments
  }

  private def listaArgumentosTipo(): List[Type] =
    instanciadoOParametrico() :: (if matchOpcional(COMMA) then listaArgumentosTipo() else Nil)

  private def argsActualesOpcional(allowThis: Boolean): Option[List[Expression]] =
    if actualToken.tokenType == OPAREN then Some(argsActuales(allowThis)) else None

  private def argsActuales(allowThis: Boolean): List[Expression] = inContext("an actual argument list") {
    consumeToken(OPAREN)
    val args = listaExpsOpcional(allowThis)
    consumeToken(CPAREN)
    args
  }

  private def listaExpsOpcional(allowThis: Boolean): List[Expression] =
    if firstsOf(primerosDeExpresion, allowThis).contains(actualToken.tokenType) then listaExps(allowThis)
    else Nil

  private def listaExps(allowThis: Boolean): List[Expression] = {
    val expression = expresion(allowThis)
    expression :: restoListaExps(allowThis)
  }

  private def restoListaExps(allowThis: Boolean): List[Expression] =
    if (actualToken.tokenType == COMMA) {
      consumeToken(COMMA)
      listaExps(allowThis)
    }
    else Nil

  private def primario(allowThis: Boolean): Primary = {
    val primaryToken = actualToken
    actualToken.tokenType match {
      case KW_THIS if allowThis =>
        consumeToken(KW_THIS)
        ThisLiteral(primaryToken)
      case KW_SUPER if allowThis => accesoSuper(allowThis)
      case STRING =>
        consumeToken(STRING)
        StringLiteral(primaryToken)
      case METVAR_IDENTIFIER =>
        accesoOLlamada(acceptToken(METVAR_IDENTIFIER), allowThis)
      case KW_NEW =>
        consumeToken(KW_NEW)
        creacion(allowThis)
      case CLASS_IDENTIFIER =>
        llamadaMetodoEstatico(allowThis)
      case OPAREN =>
        expresionParentizada(allowThis)
      case _ => expect(firstsOf(primerosDePrimario, allowThis))
    }
  }

  private def expresionParentizada(allowThis: Boolean): ParenthesizedExpression = inContext("a parenthesized expression") {
    val expr = ParenthesizedExpression(acceptToken(OPAREN), expresion(allowThis))
    consumeToken(CPAREN)
    expr
  }

  private def llamadaMetodoEstatico(allowThis: Boolean): StaticMethodCall =
    val classToken = acceptToken(CLASS_IDENTIFIER)
    consumeToken(DOT)
    val typeArguments = argumentosTipoOpcional()
    val token = acceptToken(METVAR_IDENTIFIER)
    val args = argsActuales(allowThis)
    StaticMethodCall(token, classToken, typeArguments, args)

  private def accesoSuper(allowThis: Boolean): Primary =
    restoAccesoSuper(acceptToken(KW_SUPER), allowThis)

  private def restoAccesoSuper(superToken: Token, allowThis: Boolean): Primary = {
    consumeToken(DOT)
    actualToken.tokenType match {
      case LESS =>
        val typeArguments = argumentosTipo()
        SuperMethodCall(acceptToken(METVAR_IDENTIFIER), superToken, typeArguments, argsActuales(allowThis))
      case _ =>
        val idToken = acceptToken(METVAR_IDENTIFIER)
        argsActualesOpcional(allowThis) match {
          case Some(args) => SuperMethodCall(idToken, superToken, Nil, args)
          case None => SuperAccess(idToken, superToken)
        }
    }
  }

  private def creacion(allowThis: Boolean): Primary = inContext("an object or array creation") {
    actualToken.tokenType match {
      case t if primerosDeTipoPrimitivoOGenerico.contains(t) =>
        val typeToken = actualToken
        val baseType = tipoPrimitivoOGenerico()
        restoArreglo(typeToken, baseType, allowThis)
      case CLASS_IDENTIFIER =>
        restoCreacionIdClase(acceptToken(CLASS_IDENTIFIER), allowThis)
      case _ => expect(tiposPrimitivos + GEN_IDENTIFIER + CLASS_IDENTIFIER)
    }
  }

  private def restoCreacionIdClase(classToken: Token, allowThis: Boolean): Primary =
    actualToken.tokenType match {
      case LESS =>
        consumeToken(LESS)
        restoDiamante(classToken, allowThis)
      case OPAREN | OBRACKET => restoCreacion(classToken, None, allowThis)
      case _ => expect(Set(LESS, OPAREN, OBRACKET))
    }

  private def restoDiamante(classToken: Token, allowThis: Boolean): Primary =
    actualToken.tokenType match {
      case GREATER =>
        consumeToken(GREATER)
        val args = argsActuales(allowThis)
        DiamondCreation(classToken, args)
      case CLASS_IDENTIFIER | GEN_IDENTIFIER =>
        val genericArg = instanciadoOParametrico()
        consumeToken(GREATER)
        restoCreacion(classToken, Some(genericArg), allowThis)
      case _ => expect(Set(CLASS_IDENTIFIER, GEN_IDENTIFIER, GREATER))
    }

  private def restoCreacion(classToken: Token, genericArg: Option[Type], allowThis: Boolean): Primary =
    actualToken.tokenType match {
      case OPAREN =>
        val args = argsActuales(allowThis)
        ConstructorCall(ReferenceType(classToken, genericArg), args)
      case OBRACKET => restoArreglo(classToken, ReferenceType(classToken, genericArg), allowThis)
      case _ => expect(Set(OPAREN, OBRACKET))
    }

  private def restoArreglo(typeToken: Token, baseType: Type, allowThis: Boolean): Primary =
    consumeToken(TokenType.OBRACKET)
    restoCorchete(typeToken, baseType, allowThis)

  private def restoCorchete(typeToken: Token, baseType: Type, allowThis: Boolean): Primary =
    actualToken.tokenType match {
      case t if firstsOf(primerosDeExpresion, allowThis).contains(t) =>
        val first = expresion(allowThis)
        consumeToken(CBRACKET)
        val rest = restoDimensionesConTamanio(allowThis)
        ArrayCreation(typeToken, baseType, first :: rest)
      case CBRACKET =>
        consumeToken(CBRACKET)
        val dims = restoDimensionesVacias() + 1
        consumeToken(OBRACE)
        val elements = listaInicOpcional(allowThis)
        consumeToken(CBRACE)
        ArrayInitializer(typeToken, baseType, dims, elements)
      case _ => expect(firstsOf(primerosDeExpresion, allowThis) + CBRACKET)
    }

  private def restoDimensionesConTamanio(allowThis: Boolean): List[Expression] =
    if (matchOpcional(OBRACKET)) {
      val expr = expresion(allowThis)
      consumeToken(CBRACKET)
      expr :: restoDimensionesConTamanio(allowThis)
    } else {
      Nil
    }

  private def restoDimensionesVacias(): Int =
    if (matchOpcional(OBRACKET)) {
      consumeToken(CBRACKET)
      restoDimensionesVacias() + 1
    } else 0

  private def listaInicOpcional(allowThis: Boolean): List[Expression] =
    if firstsOf(primerosDeElemInic, allowThis).contains(actualToken.tokenType) then listaInic(allowThis)
    else Nil

  private def listaInic(allowThis: Boolean): List[Expression] =
    elemInic(allowThis) :: restoListaInic(allowThis)

  private def elemInic(allowThis: Boolean): Expression =
    actualToken.tokenType match {
      case t if firstsOf(primerosDeExpresion, allowThis).contains(t) => expresion(allowThis)
      case OBRACE =>
        val openBraceToken = acceptToken(OBRACE)
        val elems = listaInicOpcional(allowThis)
        consumeToken(CBRACE)
        NestedInitializer(openBraceToken, elems)
      case _ => expect(firstsOf(primerosDeElemInic, allowThis))
    }

  private def restoListaInic(allowThis: Boolean): List[Expression] =
    if matchOpcional(COMMA) then listaInicOpcional(allowThis)
    else Nil
}