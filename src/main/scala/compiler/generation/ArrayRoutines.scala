package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object ArrayRoutines:
  val createLabel: String = "array_create"
  val componentLabel: String = "array_component"
  private val createLoop: String = "array_create_loop"
  private val createEnd: String = "array_create_end"
  private val negativeSize: String = "array_negative_size"
  private val outOfBounds: String = "array_out_of_bounds"
  private val negativeSizeMessage: String = "array_negative_size_message"
  private val outOfBoundsMessage: String = "array_out_of_bounds_message"

  private val creation: List[Instruction] = List(
    LABEL(createLabel), LOADFP, LOADSP, STOREFP,
    LOAD(3), PUSH(0), LT, BT(negativeSize),
    RMEM(1), LOAD(3), PUSH(2), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL,
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("Object")), STOREREF(0),
    LOAD(0), LOAD(3), STOREREF(1),
    PUSH(0),
    LABEL(createLoop), LOAD(-1), LOAD(3), LT, BF(createEnd),
    LOAD(0), LOAD(-1), ADD, PUSH(0), STOREREF(2),
    LOAD(-1), PUSH(1), ADD, STORE(-1),
    JUMP(createLoop),
    LABEL(createEnd), LOAD(0), STORE(4),
    FMEM(2), STOREFP, RET(1)
  )

  private val component: List[Instruction] = List(
    LABEL(componentLabel), LOADFP, LOADSP, STOREFP,
    LOAD(4), LOADREF(1), LOAD(3), LE, BT(outOfBounds),
    LOAD(3), PUSH(0), LT, BT(outOfBounds),
    LOAD(4), LOAD(3), ADD, PUSH(2), ADD, STORE(5),
    STOREFP, RET(2)
  )

  private val errors: List[Instruction] = List(
    DATA,
    DW(negativeSizeMessage, List("\"Negative array size\"", "0")),
    DW(outOfBoundsMessage, List("\"Array index out of bounds\"", "0")),
    CODE,
    LABEL(negativeSize), PUSH_LABEL(negativeSizeMessage), SPRINT, PRNLN, HALT,
    LABEL(outOfBounds), PUSH_LABEL(outOfBoundsMessage), SPRINT, PRNLN, HALT
  )

  val instructions: List[Instruction] = creation ++ component ++ errors
