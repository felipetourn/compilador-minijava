package compiler.entity

object Keywords:
  private val keywordMap: Map[String, TokenType] = Map(
    "class" -> TokenType.KW_CLASS,
    "extends" -> TokenType.KW_EXTENDS,
    "interface" -> TokenType.KW_INTERFACE,
    "implements" -> TokenType.KW_IMPLEMENTS,
    "boolean" -> TokenType.KW_BOOLEAN,
    "char" -> TokenType.KW_CHAR,
    "int" -> TokenType.KW_INT,
    "float" -> TokenType.KW_FLOAT,
    "double" -> TokenType.KW_DOUBLE,
    "void" -> TokenType.KW_VOID,
    "static" -> TokenType.KW_STATIC,
    "final" -> TokenType.KW_FINAL,
    "public" -> TokenType.KW_PUBLIC,
    "private" -> TokenType.KW_PRIVATE,
    "if" -> TokenType.KW_IF,
    "else" -> TokenType.KW_ELSE,
    "while" -> TokenType.KW_WHILE,
    "return" -> TokenType.KW_RETURN,
    "for" -> TokenType.KW_FOR,
    "var" -> TokenType.KW_VAR,
    "this" -> TokenType.KW_THIS,
    "new" -> TokenType.KW_NEW,
    "null" -> TokenType.KW_NULL,
    "true" -> TokenType.KW_TRUE,
    "false" -> TokenType.KW_FALSE,
    "instanceof" -> TokenType.KW_INSTANCEOF,
    "super" -> TokenType.KW_SUPER,
  )

  def get(lexeme: String): Option[TokenType] =
    keywordMap.get(lexeme)