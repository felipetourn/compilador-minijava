package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object StringRoutines:
  val fromNameLabel: String = "string_from_name"
  val intToStringLabel: String = "int_to_string"
  val charToStringLabel: String = "char_to_string"
  val concatenationLabel: String = "string_concat"
  private val fromNameLoop: String = "string_from_name_loop"
  private val fromNameEnd: String = "string_from_name_end"
  private val intToStringNegated: String = "int_to_string_negated"
  private val intToStringCount: String = "int_to_string_count"
  private val intToStringCounted: String = "int_to_string_counted"
  private val intToStringAllocation: String = "int_to_string_allocation"
  private val intToStringDigit: String = "int_to_string_digit"
  private val intToStringEnd: String = "int_to_string_end"
  private val concatenationLeftReady: String = "string_concat_left_ready"
  private val concatenationRightReady: String = "string_concat_right_ready"
  private val concatenationLeftLoop: String = "string_concat_left_loop"
  private val concatenationLeftEnd: String = "string_concat_left_end"
  private val concatenationRightLoop: String = "string_concat_right_loop"
  private val concatenationRightEnd: String = "string_concat_right_end"

  private val fromName: List[Instruction] = List(
    LABEL(fromNameLabel), LOADFP, LOADSP, STOREFP, // string_from_name(nombre): nombre en 3 (longitud y caracteres en .DATA), retorno en 4
    RMEM(1), LOAD(3), LOADREF(0), PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, // reserva longitud + 3 celdas; el String queda en la local 0
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), // desplazamiento 0: VT de String
    LOAD(0), LOAD(3), LOADREF(0), STOREREF(1), // desplazamiento 1: longitud
    PUSH(0), // contador i en la local -1
    LABEL(fromNameLoop), LOAD(-1), LOAD(3), LOADREF(0), LT, BF(fromNameEnd), // mientras i < longitud
    LOAD(0), LOAD(-1), ADD, LOAD(3), LOAD(-1), ADD, LOADREF(1), STOREREF(2), // caracter i del nombre (saltea la longitud) al desplazamiento i + 2 del String
    LOAD(-1), PUSH(1), ADD, STORE(-1), // i++
    JUMP(fromNameLoop), // vuelve al chequeo del ciclo
    LABEL(fromNameEnd), LOAD(0), LOAD(3), LOADREF(0), ADD, PUSH(0), STOREREF(2), // terminador 0 en el desplazamiento longitud + 2, para SPRINT
    LOAD(0), STORE(4), // deja el String en la celda de retorno
    FMEM(2), STOREFP, RET(1) // libera las 2 locales, restaura fp y saca el parámetro
  )

  private val intToString: List[Instruction] = List(
    LABEL(intToStringLabel), LOADFP, LOADSP, STOREFP, // int_to_string(n): n en 3, retorno en 4
    LOAD(3), // m = n en la local 0
    LOAD(3), PUSH(0), GT, BF(intToStringNegated), LOAD(0), NEG, STORE(0), // si n > 0, m = -n: se trabaja en negativo porque -2147483648 no tiene opuesto
    LABEL(intToStringNegated), PUSH(1), // cantidad de caracteres en la local -1, arranca en 1
    LOAD(0), PUSH(10), DIV, // t = m / 10 en la local -2
    LABEL(intToStringCount), LOAD(-2), PUSH(0), NE, BF(intToStringCounted), // mientras t != 0
    LOAD(-1), PUSH(1), ADD, STORE(-1), LOAD(-2), PUSH(10), DIV, STORE(-2), JUMP(intToStringCount), // un dígito más y t = t / 10
    LABEL(intToStringCounted), LOAD(3), PUSH(0), LT, BF(intToStringAllocation), LOAD(-1), PUSH(1), ADD, STORE(-1), // si n < 0, un caracter mas para el signo
    LABEL(intToStringAllocation), RMEM(1), LOAD(-1), PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, // reserva longitud + 3 celdas; el String queda en la local -3
    LOAD(-3), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), // desplazamiento 0: VT de String
    LOAD(-3), LOAD(-1), STOREREF(1), // desplazamiento 1: longitud
    LOAD(-3), LOAD(-1), ADD, PUSH(0), STOREREF(2), // terminador 0 en el desplazamiento longitud + 2
    LOAD(-1), PUSH(1), SUB, STORE(-2), // t pasa a ser el índice del último caracter
    LABEL(intToStringDigit), LOAD(-3), LOAD(-2), ADD, LOAD(0), PUSH(10), MOD, NEG, PUSH(48), ADD, STOREREF(2), // caracter t = '0' - (m % 10)
    LOAD(0), PUSH(10), DIV, STORE(0), LOAD(-2), PUSH(1), SUB, STORE(-2), // m = m / 10 y t--
    LOAD(0), PUSH(0), NE, BT(intToStringDigit), // repite mientras m != 0 (al menos una vez, para que 0 de "0")
    LOAD(3), PUSH(0), LT, BF(intToStringEnd), LOAD(-3), PUSH(45), STOREREF(2), // si n < 0, '-' en el primer caracter
    LABEL(intToStringEnd), LOAD(-3), STORE(4), // deja el String en la celda de retorno
    FMEM(4), STOREFP, RET(1) // libera las 4 locales, restaura fp y saca el parámetro
  )

  private val charToString: List[Instruction] = List(
    LABEL(charToStringLabel), LOADFP, LOADSP, STOREFP, // char_to_string(c): c en 3, retorno en 4
    RMEM(1), PUSH(4), PUSH_LABEL(HeapRoutines.mallocLabel), CALL, // reserva VT, longitud, el caracter y el terminador; el String queda en la local 0
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), // desplazamiento 0: VT de String
    LOAD(0), PUSH(1), STOREREF(1), // desplazamiento 1: longitud 1
    LOAD(0), LOAD(3), STOREREF(2), // desplazamiento 2: el caracter
    LOAD(0), PUSH(0), STOREREF(3), // terminador 0
    LOAD(0), STORE(4), // deja el String en la celda de retorno
    FMEM(1), STOREFP, RET(1) // libera la local, restaura fp y saca el parámetro
  )

  private val concatenation: List[Instruction] = List(
    LABEL(concatenationLabel), LOADFP, LOADSP, STOREFP, // string_concat(a, b): a en 4, b en 3, retorno en 5
    LOAD(4), PUSH(0), EQ, BF(concatenationLeftReady) // si a es null se reemplaza por "null", como en Java
  ) ++ creation("null") ++ List(
    STORE(4), LABEL(concatenationLeftReady), LOAD(3), PUSH(0), EQ, BF(concatenationRightReady) // a queda listo; lo mismo para b
  ) ++ creation("null") ++ List(
    STORE(3), LABEL(concatenationRightReady), // b queda listo
    RMEM(1), LOAD(4), LOADREF(1), LOAD(3), LOADREF(1), ADD, PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, // reserva las dos longitudes + 3 celdas; el String queda en la local 0
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), // desplazamiento 0: VT de String
    LOAD(0), LOAD(4), LOADREF(1), LOAD(3), LOADREF(1), ADD, STOREREF(1), // desplazamiento 1: suma de las longitudes
    PUSH(0), // contador i en la local -1
    LABEL(concatenationLeftLoop), LOAD(-1), LOAD(4), LOADREF(1), LT, BF(concatenationLeftEnd), // mientras i < longitud de a
    LOAD(0), LOAD(-1), ADD, LOAD(4), LOAD(-1), ADD, LOADREF(2), STOREREF(2), // caracter i de a al desplazamiento i + 2
    LOAD(-1), PUSH(1), ADD, STORE(-1), JUMP(concatenationLeftLoop), // i++
    LABEL(concatenationLeftEnd), PUSH(0), STORE(-1), // reinicia i
    LABEL(concatenationRightLoop), LOAD(-1), LOAD(3), LOADREF(1), LT, BF(concatenationRightEnd), // mientras i < longitud de b
    LOAD(0), LOAD(4), LOADREF(1), ADD, LOAD(-1), ADD, LOAD(3), LOAD(-1), ADD, LOADREF(2), STOREREF(2), // caracter i de b al desplazamiento longitud de a + i + 2
    LOAD(-1), PUSH(1), ADD, STORE(-1), JUMP(concatenationRightLoop), // i++
    LABEL(concatenationRightEnd), LOAD(0), LOAD(0), LOADREF(1), ADD, PUSH(0), STOREREF(2), // terminador 0 en el desplazamiento longitud + 2
    LOAD(0), STORE(5), // deja el String en la celda de retorno
    FMEM(2), STOREFP, RET(2) // libera las 2 locales, restaura fp y saca los 2 parámetros
  )

  val routines: List[List[Instruction]] = List(fromName, intToString, charToString, concatenation)

  def creation(text: String): List[Instruction] = { // crea en el heap un String con text y deja su referencia en el tope
    val n = text.length // cantidad de caracteres, sin el terminador
    val allocation = List(RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL) // reserva VT, longitud, n caracteres y terminador
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1)) // desplazamiento 0: VT de String; desplazamiento 1: longitud n
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2))) // caracter i en el desplazamiento i + 2
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2)) // terminador 0 después del último caracter, para SPRINT
    allocation ++ header ++ characters ++ terminator // la referencia al String queda en el tope
  }
