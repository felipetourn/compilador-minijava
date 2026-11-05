package compiler.entity.ast

import compiler.generation.Instruction
import compiler.generation.Instruction.{ADD, DUP, LOADREF, PUSH, STOREREF, SUB}

object PostfixIncrement:
  def onReference(offset: Int, operation: Instruction): List[Instruction] =
    List(DUP, DUP, LOADREF(offset), PUSH(1), operation, STOREREF(offset), LOADREF(offset), PUSH(1), inverse(operation))

  private def inverse(operation: Instruction): Instruction = operation match {
    case ADD => SUB
    case SUB => ADD
    case other => throw new IllegalStateException(s"postfix operation ${other.asm} cannot be inverted")
  }