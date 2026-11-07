package compiler.generation

import compiler.generation.Instruction.*

import scala.annotation.tailrec

object Peephole:
  @tailrec
  def optimize(instructions: List[Instruction]): List[Instruction] = {
    val simplified = simplify(instructions, List.empty)
    if simplified == instructions then attachLabels(simplified, List.empty) else optimize(simplified)
  }

  @tailrec
  private def simplify(remaining: List[Instruction], done: List[Instruction]): List[Instruction] = {
    remaining match {
      case Nil => done.reverse
      case FMEM(0) :: rest => simplify(rest, done)
      case FMEM(a) :: FMEM(b) :: rest => simplify(FMEM(a + b) :: rest, done)
      case RMEM(a) :: RMEM(b) :: rest => simplify(RMEM(a + b) :: rest, done)
      case DUP :: STORE(offset) :: POP :: rest => simplify(STORE(offset) :: rest, done)
      case DUP :: LOAD(offset) :: SWAP :: STOREREF(field) :: POP :: rest => simplify(LOAD(offset) :: SWAP :: STOREREF(field) :: rest, done)
      case NOT :: BF(label) :: rest => simplify(BT(label) :: rest, done)
      case NOT :: BT(label) :: rest => simplify(BF(label) :: rest, done)
      case JUMP(target) :: LABEL(name) :: rest if target == name => simplify(LABEL(name) :: rest, done)
      case (jump@(JUMP(_) | RET(_) | HALT)) :: next :: rest if isExecutable(next) => simplify(jump :: rest, done)
      case instruction :: rest => simplify(rest, instruction :: done)
    }
  }

  @tailrec
  private def attachLabels(remaining: List[Instruction], done: List[Instruction]): List[Instruction] = {
    remaining match {
      case Nil => done.reverse
      case LABEL(name) :: next :: rest if isExecutable(next) => attachLabels(rest, LABELED(name, next) :: done)
      case instruction :: rest => attachLabels(rest, instruction :: done)
    }
  }

  private def isExecutable(instruction: Instruction): Boolean = {
    instruction match {
      case LABEL(_) | LABELED(_, _) | CODE | DATA | DW(_, _) => false
      case _ => true
    }
  }
