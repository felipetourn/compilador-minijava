package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object StringRoutines:
  def creation(text: String): List[Instruction] = {
    val n = text.length
    val allocation = List(RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL)
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1))
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2)))
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2))
    allocation ++ header ++ characters ++ terminator
  }
