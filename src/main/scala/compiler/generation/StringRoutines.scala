package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object StringRoutines:
  def creation(text: String): List[Instruction] = {                                                           // crea en el heap un String con text y deja su referencia en el tope
    val n = text.length                                                                                       // cantidad de caracteres, sin el terminador
    val allocation = List(RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL)                   // reserva VT, longitud, n caracteres y terminador
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1))     // desplazamiento 0: VT de String; desplazamiento 1: longitud n
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2)))    // caracter i en el desplazamiento i + 2
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2))                                                      // terminador 0 después del último caracter, para SPRINT
    allocation ++ header ++ characters ++ terminator                                                          // la referencia al String queda en el tope
  }
