package compiler.generation

import compiler.generation.Instruction.*

import scala.annotation.tailrec

object Peephole:
  def optimize(instructions: List[Instruction]): List[Instruction] = {
    @tailrec
    def loop(current: List[Instruction]): List[Instruction] = {
      val (simplified, changed) = simplify(current, List.empty)
      if changed then loop(simplified) else attachLabels(simplified, List.empty)
    }
    loop(instructions)
  }

  @tailrec
  private def simplify(remaining: List[Instruction], done: List[Instruction],
                       changed: Boolean = false): (List[Instruction], Boolean) = {
    remaining match {
      case Nil => (done.reverse, changed)
      case FMEM(0) :: rest => simplify(rest, done, true)
      case FMEM(a) :: FMEM(b) :: rest => simplify(FMEM(a + b) :: rest, done, true)
      case RMEM(a) :: RMEM(b) :: rest => simplify(RMEM(a + b) :: rest, done, true)
      case DUP :: STORE(offset) :: POP :: rest => simplify(STORE(offset) :: rest, done, true)
      case DUP :: LOAD(offset) :: SWAP :: STOREREF(field) :: POP :: rest => simplify(LOAD(offset) :: SWAP :: STOREREF(field) :: rest, done, true)
      case NOT :: BF(label) :: rest => simplify(BT(label) :: rest, done, true)
      case NOT :: BT(label) :: rest => simplify(BF(label) :: rest, done, true)
      case JUMP(target) :: LABEL(name) :: rest if target == name => simplify(LABEL(name) :: rest, done, true)
      case (jump@(JUMP(_) | RET(_) | HALT)) :: next :: rest if isExecutable(next) => simplify(jump :: rest, done, true)
      case instruction :: rest => simplify(rest, instruction :: done, changed)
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
