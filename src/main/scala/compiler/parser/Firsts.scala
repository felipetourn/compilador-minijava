package compiler.parser

import compiler.entity.TokenType
import compiler.entity.TokenType.*

object Firsts {
  val tiposPrimitivos: Set[TokenType] =
    Set(KW_BOOLEAN, KW_CHAR, KW_INT, KW_FLOAT, KW_DOUBLE)

  val literales: Set[TokenType] =
    Set(KW_TRUE, KW_FALSE, INTEGER, CHAR, FLOAT, DOUBLE, KW_NULL)

  val operadoresUnarios: Set[TokenType] = Set(PLUS, MINUS, NOT)

  val operadoresBinarios: Set[TokenType] =
    Set(OR, AND, EQUAL_EQUAL, NOT_EQUAL, LESS, GREATER,
      LESS_EQUAL, GREATER_EQUAL, PLUS, MINUS, TIMES, DIVIDE, MODULE)

  val primerosDeOperacionBinaria: Set[TokenType] =
    operadoresBinarios + KW_INSTANCEOF

  val postfijos: Set[TokenType] =
    Set(INCREMENT, DECREMENT)

  private val visibilidades: Set[TokenType] = Set(KW_PUBLIC, KW_PRIVATE)

  val primerosDeDeclTipo: Set[TokenType] =
    Set(KW_FINAL, KW_CLASS, KW_INTERFACE)

  val primerosDeTipoPrimitivoOGenerico: Set[TokenType] =
    tiposPrimitivos + GEN_IDENTIFIER

  val primerosDeTipo: Set[TokenType] =
    primerosDeTipoPrimitivoOGenerico + CLASS_IDENTIFIER

  val primerosDeTipoMetodo: Set[TokenType] =
    primerosDeTipo + KW_VOID

  val primerosDeMetodoInterfaz: Set[TokenType] =
    primerosDeTipoMetodo + LESS

  val primerosDeMiembroSinVis: Set[TokenType] =
    Set(KW_STATIC, KW_FINAL, KW_VOID, LESS) ++ primerosDeTipo

  val primerosDeMiembro: Set[TokenType] =
    visibilidades ++ primerosDeMiembroSinVis

  val primerosDePrimario: Set[TokenType] =
    Set(KW_THIS, KW_SUPER, STRING, METVAR_IDENTIFIER, KW_NEW, CLASS_IDENTIFIER, OPAREN)

  private val primerosDePrimarioSinIdClaseNiSuper: Set[TokenType] =
    primerosDePrimario -- Set(CLASS_IDENTIFIER, KW_SUPER)

  val primerosDeExpresionCompuestaSinIdNiParen: Set[TokenType] =
    operadoresUnarios ++ literales ++ Set(KW_THIS, STRING, KW_NEW)

  val primerosDeExpresionSinIdMetVarNiParen: Set[TokenType] =
    primerosDeExpresionCompuestaSinIdNiParen ++ Set(CLASS_IDENTIFIER, KW_SUPER)

  val primerosDeExpresion: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimario

  val primerosDeExpresionSinIdClase: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimarioSinIdClaseNiSuper

  val primerosDeSentencia: Set[TokenType] =
    Set(SEMICOLON, KW_VAR, KW_RETURN, KW_IF, KW_WHILE, OBRACE, KW_FOR, KW_SUPER) ++
      tiposPrimitivos ++
      Set(GEN_IDENTIFIER, CLASS_IDENTIFIER) ++
      primerosDeExpresionSinIdClase

  val primerosDeForCuerpo: Set[TokenType] =
    Set(SEMICOLON, KW_VAR, GEN_IDENTIFIER, CLASS_IDENTIFIER, KW_SUPER) ++ tiposPrimitivos ++ primerosDeExpresionSinIdClase

  val primerosDeOperando: Set[TokenType] =
    literales ++ primerosDePrimario

  val primerosDeElemInic: Set[TokenType] =
    primerosDeExpresion + OBRACE

  val primerosDeRestoExpresionIdMetVarNoVacio: Set[TokenType] =
    Set(ARROW, OPAREN, DOT, OBRACKET, ASSIGN, QUESTION) ++ postfijos ++ primerosDeOperacionBinaria

  val primerosDeOperandoSinThis: Set[TokenType] =
    primerosDeOperando -- Set(KW_THIS, KW_SUPER)

  val primerosDeExpresionSinThis: Set[TokenType] =
    primerosDeExpresion -- Set(KW_THIS, KW_SUPER)

  val primerosDeExpresionCompuestaSinIdNiParenSinThis: Set[TokenType] =
    primerosDeExpresionCompuestaSinIdNiParen - KW_THIS

  val primerosDeExpresionSinIdMetVarNiParenSinThis: Set[TokenType] =
    primerosDeExpresionSinIdMetVarNiParen -- Set(KW_THIS, KW_SUPER)

  private val nombresDeConjuntos: Map[Set[TokenType], String] = Map(
    primerosDeExpresion -> "an expression",
    primerosDeExpresionSinIdClase -> "an expression",
    primerosDeOperando -> "an expression",
    primerosDeExpresionSinIdMetVarNiParen -> "an expression",
    primerosDeExpresionCompuestaSinIdNiParen -> "an expression",
    primerosDeExpresionSinThis -> "an expression",
    primerosDeOperandoSinThis -> "an expression",
    primerosDeExpresionSinIdMetVarNiParenSinThis -> "an expression",
    primerosDeExpresionCompuestaSinIdNiParenSinThis -> "an expression",
    primerosDeSentencia -> "a statement",
    primerosDeTipo -> "a type",
    operadoresBinarios -> "a binary operator",
    postfijos -> "a postfix operator",
    operadoresUnarios -> "a unary operator",
    tiposPrimitivos -> "a primitive type",
    literales -> "a literal"
  )

  private val nombresOrdenados: Seq[(Set[TokenType], String)] =
    nombresDeConjuntos.toSeq.sortBy(-_._1.size)

  def describe(types: Set[TokenType]): String =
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
}