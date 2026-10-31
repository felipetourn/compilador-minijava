package compiler.generation

import compiler.generation.Instruction.*

object HeapRoutines:
  val initLabel: String = "simple_heap_init"
  val mallocLabel: String = "simple_malloc"

  val instructions: List[Instruction] = List(
    LABEL(initLabel), RET(0),
    LABEL(mallocLabel), LOADFP, LOADSP, STOREFP,
    LOADHL, DUP, PUSH(1), ADD, STORE(4),
    LOAD(3), ADD, STOREHL,
    STOREFP, RET(1)
  )
