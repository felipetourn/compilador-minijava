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

  val postfijos: Set[TokenType] =
    Set(INCREMENT, DECREMENT)

  private val visibilidades: Set[TokenType] = Set(KW_PUBLIC, KW_PRIVATE)

  val primerosDeTipo: Set[TokenType] =
    tiposPrimitivos ++ Set(CLASS_IDENTIFIER, GEN_IDENTIFIER)

  val primerosDeTipoMetodo: Set[TokenType] =
    primerosDeTipo + KW_VOID

  val primerosDeMiembroSinVis: Set[TokenType] =
    Set(KW_STATIC, KW_VOID) ++ primerosDeTipo

  val primerosDeMiembro: Set[TokenType] =
    visibilidades ++ primerosDeMiembroSinVis

  val primerosDePrimario: Set[TokenType] =
    Set(KW_THIS, STRING, METVAR_IDENTIFIER, KW_NEW, CLASS_IDENTIFIER, OPAREN)

  val primerosDePrimarioSinIdClase: Set[TokenType] =
    primerosDePrimario - CLASS_IDENTIFIER

  val primerosDePrimarioSinIdMetVar: Set[TokenType] =
    primerosDePrimario - METVAR_IDENTIFIER

  val primerosDeOperandoSinIdMetVar: Set[TokenType] =
    literales ++ primerosDePrimarioSinIdMetVar

  val primerosDeExpresionSinIdMetVar: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimarioSinIdMetVar

  val primerosDeExpresion: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimario

  val primerosDeExpresionSinIdClase: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimarioSinIdClase

  val primerosDeSentencia: Set[TokenType] =
    Set(SEMICOLON, KW_VAR, KW_RETURN, KW_IF, KW_WHILE, OBRACE, KW_FOR) ++
      tiposPrimitivos ++
      Set(GEN_IDENTIFIER, CLASS_IDENTIFIER) ++
      primerosDeExpresionSinIdClase

  val primerosDeForCuerpo: Set[TokenType] =
    Set(SEMICOLON, KW_VAR, GEN_IDENTIFIER, CLASS_IDENTIFIER) ++ tiposPrimitivos ++ primerosDeExpresionSinIdClase

  val primerosDeOperando: Set[TokenType] =
    literales ++ primerosDePrimario

  val primerosDeOperandoSinIdClase: Set[TokenType] =
    literales ++ primerosDePrimarioSinIdClase

  val primerosDeElemInic: Set[TokenType] =
    primerosDeExpresion + OBRACE

  val primerosDePrimarioSinThis: Set[TokenType] =
    primerosDePrimario - KW_THIS

  val primerosDePrimarioSinIdMetVarSinThis: Set[TokenType] =
    primerosDePrimarioSinIdMetVar - KW_THIS

  val primerosDeOperandoSinThis: Set[TokenType] =
    literales ++ primerosDePrimarioSinThis

  val primerosDeOperandoSinIdMetVarSinThis: Set[TokenType] =
    literales ++ primerosDePrimarioSinIdMetVarSinThis

  val primerosDeExpresionSinThis: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimarioSinThis

  val primerosDeExpresionSinIdMetVarSinThis: Set[TokenType] =
    operadoresUnarios ++ literales ++ primerosDePrimarioSinIdMetVarSinThis

  val primerosDeElemInicSinThis: Set[TokenType] =
    primerosDeExpresionSinThis + OBRACE

  val nombresDeConjuntos: Map[Set[TokenType], String] = Map(
    primerosDeExpresion -> "an expression",
    primerosDeExpresionSinIdClase -> "an expression",
    primerosDeOperando -> "an expression",
    primerosDeOperandoSinIdClase -> "an expression",
    primerosDeExpresionSinIdMetVar -> "an expression",
    primerosDeOperandoSinIdMetVar -> "an expression",
    primerosDeExpresionSinThis -> "an expression",
    primerosDeOperandoSinThis -> "an expression",
    primerosDeExpresionSinIdMetVarSinThis -> "an expression",
    primerosDeOperandoSinIdMetVarSinThis -> "an expression",
    primerosDeSentencia -> "a statement",
    primerosDeTipo -> "a type"
  )

  val nombresOrdenados: Seq[(Set[TokenType], String)] =
    nombresDeConjuntos.toSeq.sortBy(-_._1.size)
}