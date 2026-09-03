package compiler.lexer

import compiler.entity.{Keywords, Token, TokenType}
import sourcemanager.{DetailedSourceManager, SourceManager}

import scala.annotation.tailrec

class Lexer(private val sourceManager: DetailedSourceManager) {
  private var lexeme: String = ""
  private var tokenValue = ""
  private var tokenLine = 1
  private var tokenColumn = 1
  private var actualCharacter: Char = sourceManager.getNextChar
  private var pendingChar: Char = '\u0000'
  private var hasPending = false

  private val MAX_INT_DIGITS = 9

  def nextToken(): Token = {
    lexeme = ""
    tokenValue = ""
    handleStart()
  }

  private def updateLexeme(): Unit =
    lexeme += actualCharacter
    tokenValue += actualCharacter

  private def updateLexemeOnly(): Unit =
    lexeme += actualCharacter

  private def updateActualCharacter(): Char = {
    if hasPending then
      actualCharacter = pendingChar
      hasPending = false
    else
      actualCharacter = sourceManager.getNextChar
    actualCharacter
  }

  @tailrec
  private def handleStart(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE =>
        tokenLine = sourceManager.getLineNumber
        tokenColumn = sourceManager.getColumnNumber
        lexeme = "$"
        handleFinish(TokenType.EOF);
      case c if c.isWhitespace =>
        updateActualCharacter()
        handleStart()
      case _ =>
        tokenLine = sourceManager.getLineNumber
        tokenColumn = sourceManager.getColumnNumber
        handleTokenStart()

  private def handleTokenStart(): Token =
    actualCharacter match
      case c if isAsciiDigit(c) => updateLexeme(); updateActualCharacter(); handleNumber(1);
      case c if isAsciiUpper(c) => updateLexeme(); updateActualCharacter(); handleUpperStart();
      case c if isAsciiLower(c) => updateLexeme(); updateActualCharacter(); handleMetVarIdentifier();
      case '/' => updateLexeme(); updateActualCharacter(); handleSlash();
      case '"' => updateLexeme(); updateActualCharacter(); handleString();
      case '\'' => updateLexeme(); updateActualCharacter(); handleChar();
      case '(' => singleCharToken(TokenType.OPAREN);
      case ')' => singleCharToken(TokenType.CPAREN);
      case '{' => singleCharToken(TokenType.OBRACE);
      case '}' => singleCharToken(TokenType.CBRACE);
      case '[' => singleCharToken(TokenType.OBRACKET);
      case ']' => singleCharToken(TokenType.CBRACKET);
      case ';' => singleCharToken(TokenType.SEMICOLON);
      case ',' => singleCharToken(TokenType.COMMA);
      case '.' => singleCharToken(TokenType.DOT);
      case ':' => singleCharToken(TokenType.COLON);
      case '*' => singleCharToken(TokenType.TIMES);
      case '%' => singleCharToken(TokenType.MODULE);
      case '?' => singleCharToken(TokenType.QUESTION);
      case '=' => updateLexeme(); updateActualCharacter(); handleEquals();
      case '!' => updateLexeme(); updateActualCharacter(); handleNot();
      case '<' => updateLexeme(); updateActualCharacter(); handleLess();
      case '>' => updateLexeme(); updateActualCharacter(); handleGreater();
      case '+' => updateLexeme(); updateActualCharacter(); handlePlus();
      case '-' => updateLexeme(); updateActualCharacter(); handleMinus();
      case '&' => updateLexeme(); updateActualCharacter(); handleAmpersand();
      case '|' => updateLexeme(); updateActualCharacter(); handlePipe();
      case _ => updateLexeme(); updateActualCharacter(); handleError("Invalid symbol");

  @tailrec
  private def handleNumber(digits: Int): Token =
    actualCharacter match
      case c if isAsciiDigit(c) => updateLexeme(); updateActualCharacter(); handleNumber(digits + 1);
      case '.' => updateLexeme(); updateActualCharacter(); handleFloatDot();
      case 'e' | 'E' => updateLexeme(); updateActualCharacter(); handleExponentStart();
      case 'f' | 'F' => handleSuffix(true, false)
      case 'd' | 'D' => handleSuffix(false, false)
      case _ => if (digits > MAX_INT_DIGITS) handleError("Integer literal exceeds the 9 digit limit") else handleFinish(TokenType.INTEGER);

  private def handleFloatDot(): Token =
    if (isAsciiDigit(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleFloatDigits()
    } else {
      handleFloatDigits()
    }

  @tailrec
  private def handleFloatDigits(): Token =
    actualCharacter match
      case c if isAsciiDigit(c) => updateLexeme(); updateActualCharacter(); handleFloatDigits()
      case 'e' | 'E' => updateLexeme(); updateActualCharacter(); handleExponentStart();
      case 'f' | 'F' => handleSuffix(true)
      case 'd' | 'D' => handleSuffix(false)
      case _ => handleFinish(TokenType.DOUBLE)

  private def handleSuffix(isFloatSuffix: Boolean, wasDecimal: Boolean = true): Token =
    val suffix = actualCharacter
    updateActualCharacter()
    if (isIdPart(actualCharacter)) {
      pendingChar = actualCharacter
      hasPending = true
      actualCharacter = suffix
      handleFinish(if wasDecimal then TokenType.DOUBLE else TokenType.INTEGER)
    } else {
      lexeme += suffix
      tokenValue += suffix
      handleFinish(if isFloatSuffix then TokenType.FLOAT else TokenType.DOUBLE)
    }

  private def handleExponentStart(): Token =
    if (actualCharacter == '+' || actualCharacter == '-') {
      updateLexeme()
      updateActualCharacter()
      handleExponentRequiredDigit()
    } else {
      handleExponentRequiredDigit()
    }

  private def handleExponentRequiredDigit(): Token =
    if (isAsciiDigit(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleExponentDigits()
    } else {
      handleError("A digit was expected after the exponent")
    }

  @tailrec
  private def handleExponentDigits(): Token =
    if (isAsciiDigit(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleExponentDigits()
    } else if (actualCharacter == 'f' || actualCharacter == 'F') {
      handleSuffix(true)
    } else if (actualCharacter == 'd' || actualCharacter == 'D') {
      handleSuffix(false)
    } else {
      handleFinish(TokenType.DOUBLE)
    }

  private def handleUpperStart(): Token =
    if (isIdPart(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleClassIdentifier()
    } else {
      handleFinish(TokenType.GEN_IDENTIFIER)
    }

  @tailrec
  private def handleClassIdentifier(): Token =
    if (isIdPart(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleClassIdentifier()
    } else {
      handleFinish(TokenType.CLASS_IDENTIFIER)
    }

  @tailrec
  private def handleMetVarIdentifier(): Token =
    if (isIdPart(actualCharacter)) {
      updateLexeme()
      updateActualCharacter()
      handleMetVarIdentifier()
    } else {
      Keywords.get(lexeme) match
        case Some(kw) => handleFinish(kw)
        case None => handleFinish(TokenType.METVAR_IDENTIFIER)
    }

  private def handleSlash(): Token =
    actualCharacter match
      case '/' => updateActualCharacter(); handleLineComment();
      case '*' => updateActualCharacter(); handleMultilineComment();
      case _ => handleFinish(TokenType.DIVIDE);

  @tailrec
  private def handleLineComment(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => lexeme = ""; handleStart();
      case '\n' => updateActualCharacter(); lexeme = ""; handleStart();
      case _ => updateActualCharacter(); handleLineComment();

  @tailrec
  private def handleMultilineComment(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => handleError("Open multiline comment");
      case '*' => updateActualCharacter(); handleMultilineCommentStar()
      case _ => updateActualCharacter(); handleMultilineComment()

  @tailrec
  private def handleMultilineCommentStar(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => handleError("Open multiline comment");
      case '/' => updateActualCharacter(); lexeme = ""; handleStart();
      case '*' => updateActualCharacter(); handleMultilineCommentStar()
      case _ => updateActualCharacter(); handleMultilineComment();


  @tailrec
  private def handleString(): Token =
    actualCharacter match
      case '"' => singleCharToken(TokenType.STRING);
      case SourceManager.END_OF_FILE => handleError("Open string at the end of the file");
      case '\n' => handleError("Open string at the end of the line");
      case '\\' => updateLexemeOnly(); updateActualCharacter(); handleStringEscape();
      case _ => updateLexeme(); updateActualCharacter(); handleString();

  private def handleStringEscape(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => handleError("Incomplete string escape at the end of the file");
      case '\n' => handleError("Incomplete string escape at the end of the line");
      case 'u' => updateLexemeOnly(); updateActualCharacter(); handleUnicodeU(handleString);
      case _ =>
        lexeme += actualCharacter
        tokenValue += interpretEscape(actualCharacter)
        updateActualCharacter()
        handleString()

  private def handleChar(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => handleError("Open character at the end of the file");
      case '\n' => handleError("Open character at the end of the line")
      case '\'' => updateLexeme(); updateActualCharacter(); handleError("Empty character")
      case '\\' => updateLexemeOnly(); updateActualCharacter(); handleCharEscape()
      case c if Character.isHighSurrogate(c) =>
        updateLexeme()
        updateActualCharacter()
        if Character.isLowSurrogate(actualCharacter) then
          updateLexeme()
          updateActualCharacter()
          handleCharClose()
        else handleError("Invalid surrogate pair")
      case _ => updateLexeme(); updateActualCharacter(); handleCharClose()

  private def handleCharEscape(): Token =
    actualCharacter match
      case SourceManager.END_OF_FILE => handleError("Incomplete character escape at the end of the file")
      case '\n' => handleError("Incomplete character escape at the end of the line")
      case 'u' => updateLexemeOnly(); updateActualCharacter(); handleUnicodeU(handleCharClose);
      case _ =>
        lexeme += actualCharacter
        tokenValue += interpretEscape(actualCharacter)
        updateActualCharacter()
        handleCharClose()

  private def handleCharClose(): Token =
    actualCharacter match
      case '\'' => singleCharToken(TokenType.CHAR)
      case _ => updateActualCharacter(); handleError("Closing single quote")

  private def interpretEscape(c: Char): Char =
    c match
      case 'n' => '\n'
      case 't' => '\t'
      case 'r' => '\r'
      case 'b' => '\b'
      case 'f' => '\f'
      case '0' => '\u0000'
      case other => other

  @tailrec
  private def handleUnicodeU(continuation: () => Token): Token =
    if actualCharacter == 'u' then
      updateLexemeOnly()
      updateActualCharacter()
      handleUnicodeU(continuation)
    else
      handleUnicodeEscape(0, 0, continuation)

  @tailrec
  private def handleUnicodeEscape(digits: Int, value: Int, continuation: () => Token): Token =
    if digits == 4 then {
      tokenValue += value.toChar
      continuation()
    } else {
      val d = hexValue(actualCharacter)
      if d < 0 then handleError("Invalid unicode escape sequence")
      else {
        updateLexemeOnly()
        updateActualCharacter()
        handleUnicodeEscape(digits + 1, value * 16 + d, continuation)
      }
    }

  private def hexValue(c: Char): Int =
    if c >= '0' && c <= '9' then c - '0'
    else if c >= 'a' && c <= 'f' then c - 'a' + 10
    else if c >= 'A' && c <= 'F' then c - 'A' + 10
    else -1

  private def handleEquals(): Token =
    actualCharacter match
      case '=' => singleCharToken(TokenType.EQUAL_EQUAL);
      case _ => handleFinish(TokenType.ASSIGN);

  private def handleNot(): Token =
    actualCharacter match
      case '=' => singleCharToken(TokenType.NOT_EQUAL);
      case _ => handleFinish(TokenType.NOT);

  private def handleLess(): Token =
    actualCharacter match
      case '=' => singleCharToken(TokenType.LESS_EQUAL);
      case _ => handleFinish(TokenType.LESS);

  private def handleGreater(): Token =
    actualCharacter match
      case '=' => singleCharToken(TokenType.GREATER_EQUAL);
      case _ => handleFinish(TokenType.GREATER);

  private def handlePlus(): Token =
    actualCharacter match
      case '+' => singleCharToken(TokenType.INCREMENT);
      case _ => handleFinish(TokenType.PLUS);

  private def handleMinus(): Token =
    actualCharacter match
      case '>' => updateLexeme(); updateActualCharacter(); handleFinish(TokenType.ARROW)
      case '-' => updateLexeme(); updateActualCharacter(); handleFinish(TokenType.DECREMENT)
      case _   => handleFinish(TokenType.MINUS)

  private def handleAmpersand(): Token =
    actualCharacter match
      case '&' => singleCharToken(TokenType.AND)
      case _ => updateActualCharacter(); handleError("Another & expected")

  private def handlePipe(): Token =
    actualCharacter match
      case '|' => singleCharToken(TokenType.OR)
      case _ => updateActualCharacter(); handleError("Another | expected")

  private def handleError(message: String): Nothing =
    throw LexicalException(lexeme, tokenLine, tokenColumn, sourceManager.getCurrentLineText, message)

  private def handleFinish(tokenType: TokenType): Token =
    Token(tokenType, lexeme, tokenLine, tokenValue)

  private def singleCharToken(t: TokenType): Token =
    updateLexeme()
    updateActualCharacter()
    handleFinish(t)

  private def isAsciiLetter(c: Char): Boolean =
    (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')

  private def isAsciiDigit(c: Char): Boolean =
    c >= '0' && c <= '9'

  private def isAsciiUpper(c: Char): Boolean =
    c >= 'A' && c <= 'Z'

  private def isAsciiLower(c: Char): Boolean =
    c >= 'a' && c <= 'z'

  private def isIdPart(c: Char): Boolean =
    isAsciiLetter(c) || isAsciiDigit(c) || c == '_'
}