package compiler.generation

import compiler.generation.Instruction.*

object HeapRoutines:
  val initLabel: String = "simple_heap_init"
  val mallocLabel: String = "simple_malloc"

  private val init: List[Instruction] = List(
    LABEL(initLabel), RET(0) // simple_heap_init: el heap simple no necesita inicialización
  )

  private val malloc: List[Instruction] = List(
    LABEL(mallocLabel), LOADFP, LOADSP, STOREFP, // simple_malloc(n): arma el marco, n en 3, retorno en 4
    LOADHL, DUP, PUSH(1), ADD, STORE(4), // devuelve hl + 1, la primera celda libre del bloque
    LOAD(3), ADD, STOREHL, // avanza hl en n celdas para reservar el bloque
    STOREFP, RET(1) // restaura fp y saca el parámetro
  )

  val routines: List[List[Instruction]] = List(init, malloc)
