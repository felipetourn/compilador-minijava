package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object StringRoutines:
  val fromNameLabel: String = "string_from_name"
  val concatenationLabel: String = "string_concat"
  val stringOperand: String = "string_concat_string"
  val intOperand: String = "string_concat_int"
  val charOperand: String = "string_concat_char"
  private val fromNameLoop: String = "string_from_name_loop"
  private val fromNameEnd: String = "string_from_name_end"
  private val stringOperandEnd: String = "string_concat_string_end"
  private val stringOperandWrite: String = "string_concat_string_write"
  private val stringOperandCopy: String = "string_concat_string_copy"
  private val intOperandCount: String = "string_concat_int_count"
  private val intOperandSign: String = "string_concat_int_sign"
  private val intOperandEnd: String = "string_concat_int_end"
  private val intOperandWrite: String = "string_concat_int_write"
  private val intOperandNegated: String = "string_concat_int_negated"
  private val intOperandDigit: String = "string_concat_int_digit"
  private val charOperandWrite: String = "string_concat_char_write"
  private val leftLength: Int = 0
  private val rightLength: Int = -1
  private val result: Int = -2
  private val value: Int = -3
  private val writing: Int = -4
  private val address: Int = -5
  private val length: Int = -6
  private val digits: Int = -7
  private val index: Int = -8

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

  private def operand(valueOffset: Int, handlerOffset: Int, write: Boolean): List[Instruction] = // llama a la subrutina del tipo del operando para medirlo o escribirlo
    List(LOAD(valueOffset), STORE(value), PUSH(if write then 1 else 0), STORE(writing), LOAD(handlerOffset), CALL)

  private val concatenation: List[Instruction] = List(
    LABEL(concatenationLabel), LOADFP, LOADSP, STOREFP, // string_concat(a, subrutina de a, b, subrutina de b): a en 6, b en 4, subrutinas según el tipo (String, int o char) en 5 y 3, retorno en 7
    RMEM(9) // longitudes, resultado y el operando actual en las locales 0 a -8
  ) ++ operand(6, 5, false) ++ List(LOAD(length), STORE(leftLength)) ++ operand(4, 3, false) ++ List(LOAD(length), STORE(rightLength), // largo del texto de cada operando
    RMEM(1), LOAD(leftLength), LOAD(rightLength), ADD, PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, STORE(result), // reserva las dos longitudes + 3 celdas
    LOAD(result), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), // desplazamiento 0: VT de String
    LOAD(result), LOAD(leftLength), LOAD(rightLength), ADD, STOREREF(1), // desplazamiento 1: suma de las longitudes
    LOAD(result), LOAD(leftLength), ADD, LOAD(rightLength), ADD, PUSH(0), STOREREF(2), // terminador 0 en el desplazamiento longitud + 2
    LOAD(result), PUSH(2), ADD, STORE(address), LOAD(leftLength), STORE(length) // a se escribe desde el desplazamiento 2
  ) ++ operand(6, 5, true) ++ List(
    LOAD(result), PUSH(2), ADD, LOAD(leftLength), ADD, STORE(address), LOAD(rightLength), STORE(length) // b a continuación
  ) ++ operand(4, 3, true) ++ List(
    LOAD(result), STORE(7), // deja el String en la celda de retorno
    FMEM(9), STOREFP, RET(4) // libera las locales, restaura fp y saca los 4 parámetros
  )

  private val stringHandler: List[Instruction] = List( // subrutinas sin marco que usan las locales de string_concat; cada una deja el largo en length o escribe en address
    LABEL(stringOperand), LOAD(writing), BT(stringOperandWrite), PUSH(4), STORE(length), LOAD(value), PUSH(0), EQ, BT(stringOperandEnd), LOAD(value), LOADREF(1), STORE(length), // String: su longitud, o 4 si es null ("null", como en Java)
    LABEL(stringOperandEnd), RET(0),
    LABEL(stringOperandWrite), PUSH(0), STORE(index), LOAD(value), PUSH(0), EQ, BF(stringOperandCopy), // null se escribe como "null"
    LOAD(address), PUSH('n'.toInt), STOREREF(0), LOAD(address), PUSH('u'.toInt), STOREREF(1), LOAD(address), PUSH('l'.toInt), STOREREF(2), LOAD(address), PUSH('l'.toInt), STOREREF(3), RET(0),
    LABEL(stringOperandCopy), LOAD(index), LOAD(length), LT, BF(stringOperandEnd), // si no, copia caracter por caracter
    LOAD(address), LOAD(index), ADD, LOAD(value), LOAD(index), ADD, LOADREF(2), STOREREF(0), LOAD(index), PUSH(1), ADD, STORE(index), JUMP(stringOperandCopy)
  )

  private val intHandler: List[Instruction] = List(
    LABEL(intOperand), LOAD(writing), BT(intOperandWrite), PUSH(1), STORE(length), LOAD(value), PUSH(10), DIV, STORE(digits), // int: un dígito más por cada división por 10 que no da 0
    LABEL(intOperandCount), LOAD(digits), PUSH(0), NE, BF(intOperandSign), LOAD(length), PUSH(1), ADD, STORE(length), LOAD(digits), PUSH(10), DIV, STORE(digits), JUMP(intOperandCount),
    LABEL(intOperandSign), LOAD(value), PUSH(0), LT, BF(intOperandEnd), LOAD(length), PUSH(1), ADD, STORE(length), // y uno para el signo si es negativo
    LABEL(intOperandEnd), RET(0),
    LABEL(intOperandWrite), LOAD(value), STORE(digits), LOAD(value), PUSH(0), GT, BF(intOperandNegated), LOAD(value), NEG, STORE(digits), // se escribe en negativo, así -2147483648 no necesita caso especial
    LABEL(intOperandNegated), LOAD(length), PUSH(1), SUB, STORE(index), // de derecha a izquierda desde el último caracter
    LABEL(intOperandDigit), LOAD(address), LOAD(index), ADD, LOAD(digits), PUSH(10), MOD, NEG, PUSH(48), ADD, STOREREF(0), // caracter index = '0' - (m % 10)
    LOAD(digits), PUSH(10), DIV, STORE(digits), LOAD(index), PUSH(1), SUB, STORE(index), LOAD(digits), PUSH(0), NE, BT(intOperandDigit), // m = m / 10 hasta que llegue a 0 (al menos un dígito)
    LOAD(value), PUSH(0), LT, BF(intOperandEnd), LOAD(address), PUSH(45), STOREREF(0), RET(0) // si es negativo, '-' en el primer caracter
  )

  private val charHandler: List[Instruction] = List(
    LABEL(charOperand), LOAD(writing), BT(charOperandWrite), PUSH(1), STORE(length), RET(0), // char: un caracter
    LABEL(charOperandWrite), LOAD(address), LOAD(value), STOREREF(0), RET(0)
  )

  val routines: List[List[Instruction]] = List(fromName, concatenation, stringHandler, intHandler, charHandler)

  def creation(text: String): List[Instruction] = { // crea en el heap un String con text y deja su referencia en el tope
    val n = text.length // cantidad de caracteres, sin el terminador
    val allocation = List(RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL) // reserva VT, longitud, n caracteres y terminador
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1)) // desplazamiento 0: VT de String; desplazamiento 1: longitud n
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2))) // caracter i en el desplazamiento i + 2
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2)) // terminador 0 después del último caracter, para SPRINT
    allocation ++ header ++ characters ++ terminator // la referencia al String queda en el tope
  }