package compiler.generation

import compiler.generation.Instruction.*

object PredefinedRoutines:
  private val printString: List[Instruction] = List(LOAD(3), DUP, DEREF, POP, PUSH(2), ADD, SPRINT)

  val bodies: Map[(String, String), List[Instruction]] = Map(
    ("Object", "debugPrint") -> List(LOAD(3), IPRINT, PRNLN),
    ("Object", "toString") -> (StringRoutines.creation("") :+ STORE(4)),
    ("System", "read") -> List(READ, STORE(3)),
    ("System", "printB") -> List(LOAD(3), BPRINT),
    ("System", "printC") -> List(LOAD(3), CPRINT),
    ("System", "printI") -> List(LOAD(3), IPRINT),
    ("System", "printS") -> printString,
    ("System", "println") -> List(PRNLN),
    ("System", "printBln") -> List(LOAD(3), BPRINT, PRNLN),
    ("System", "printCln") -> List(LOAD(3), CPRINT, PRNLN),
    ("System", "printIln") -> List(LOAD(3), IPRINT, PRNLN),
    ("System", "printSln") -> (printString :+ PRNLN)
  )
