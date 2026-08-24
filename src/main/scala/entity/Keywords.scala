package entity

import entity.TokenType

object Keywords:
  private val keywordMap: Map[String, TokenType] = Map(
    "class" -> TokenType.KW_CLASS,
    "extends" -> TokenType.KW_EXTENDS,
    "interface" -> TokenType.KW_INTERFACE,
    "implements" -> TokenType.KW_IMPLEMENTS,
    "static" -> TokenType.KW_STATIC,
    "boolean" -> TokenType.KW_BOOLEAN,
    "char" -> TokenType.KW_CHAR,
    "int" -> TokenType.KW_INT,
    "float" -> TokenType.KW_FLOAT,
    "double" -> TokenType.KW_DOUBLE,
    "void" -> TokenType.KW_VOID,
    "public" -> TokenType.KW_PUBLIC,
    "if" -> TokenType.KW_IF,
    "else" -> TokenType.KW_ELSE,
    "while" -> TokenType.KW_WHILE,
    "return" -> TokenType.KW_RETURN,
    "var" -> TokenType.KW_VAR,
    "this" -> TokenType.KW_THIS,
    "new" -> TokenType.KW_NEW,
    "null" -> TokenType.KW_NULL,
    "true" -> TokenType.KW_TRUE,
    "false" -> TokenType.KW_FALSE,
  )

  def get(lexeme: String): Option[TokenType] =
    keywordMap.get(lexeme)