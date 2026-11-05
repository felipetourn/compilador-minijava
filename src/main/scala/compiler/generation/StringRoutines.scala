package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object StringRoutines:
  val fromNameLabel: String = "string_from_name"
  private val fromNameLoop: String = "string_from_name_loop"
  private val fromNameEnd: String = "string_from_name_end"

  val instructions: List[Instruction] = List(
    LABEL(fromNameLabel), LOADFP, LOADSP, STOREFP,                                             // string_from_name(nombre): nombre en 3 (longitud y caracteres en .DATA), retorno en 4
    RMEM(1), LOAD(3), LOADREF(0), PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL,    // reserva longitud + 3 celdas; el String queda en la local 0
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0),                               // desplazamiento 0: VT de String
    LOAD(0), LOAD(3), LOADREF(0), STOREREF(1),                                                 // desplazamiento 1: longitud
    PUSH(0),                                                                                   // contador i en la local -1
    LABEL(fromNameLoop), LOAD(-1), LOAD(3), LOADREF(0), LT, BF(fromNameEnd),                   // mientras i < longitud
    LOAD(0), LOAD(-1), ADD, LOAD(3), LOAD(-1), ADD, LOADREF(1), STOREREF(2),                   // caracter i del nombre (saltea la longitud) al desplazamiento i + 2 del String
    LOAD(-1), PUSH(1), ADD, STORE(-1),                                                         // i++
    JUMP(fromNameLoop),                                                                        // vuelve al chequeo del ciclo
    LABEL(fromNameEnd), LOAD(0), LOAD(3), LOADREF(0), ADD, PUSH(0), STOREREF(2),               // terminador 0 en el desplazamiento longitud + 2, para SPRINT
    LOAD(0), STORE(4),                                                                         // deja el String en la celda de retorno
    FMEM(2), STOREFP, RET(1)                                                                   // libera las 2 locales, restaura fp y saca el parámetro
  )

  def creation(text: String): List[Instruction] = { // crea en el heap un String con text y deja su referencia en el tope
    val n = text.length // cantidad de caracteres, sin el terminador
    val allocation = List(RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL) // reserva VT, longitud, n caracteres y terminador
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1)) // desplazamiento 0: VT de String; desplazamiento 1: longitud n
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2))) // caracter i en el desplazamiento i + 2
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2)) // terminador 0 después del último caracter, para SPRINT
    allocation ++ header ++ characters ++ terminator // la referencia al String queda en el tope
  }
