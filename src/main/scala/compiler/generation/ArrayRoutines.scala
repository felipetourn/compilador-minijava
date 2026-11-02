package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object ArrayRoutines:
  val createLabel: String = "array_create"
  val componentLabel: String = "array_component"
  val createWithDims: String = "array_create_with_dims"
  private val createLoop: String = "array_create_loop"
  private val createEnd: String = "array_create_end"
  private val createLevel: String = "array_create_level"
  private val levelLoop: String = "array_level_loop"
  private val levelEnd: String = "array_level_end"
  private val dimsLoop: String = "array_dims_loop"
  private val dimsEnd: String = "array_dims_end"
  private val negativeSize: String = "array_negative_size"
  private val outOfBounds: String = "array_out_of_bounds"
  private val negativeSizeMessage: String = "array_negative_size_message"
  private val outOfBoundsMessage: String = "array_out_of_bounds_message"

  private val creation: List[Instruction] = List(
    LABEL(createLabel), LOADFP, LOADSP, STOREFP,                                   // array_create(n): arma el marco, n en 3, retorno en 4
    LOAD(3), PUSH(0), LT, BT(negativeSize),                                        // si n < 0 salta al error de tamaño negativo
    RMEM(1), LOAD(3), PUSH(2), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL,    // reserva n + 2 celdas; la referencia queda en la local 0
    LOAD(0), PUSH_LABEL(ClassST.vtLabel("Object")), STOREREF(0),                   // desplazamiento 0: VT de Object
    LOAD(0), LOAD(3), STOREREF(1),                                                 // desplazamiento 1: longitud n
    PUSH(0),                                                                       // contador i en la local -1
    LABEL(createLoop), LOAD(-1), LOAD(3), LT, BF(createEnd),                       // mientras i < n
    LOAD(0), LOAD(-1), ADD, PUSH(0), STOREREF(2),                                  // componente i en 0
    LOAD(-1), PUSH(1), ADD, STORE(-1),                                             // i++
    JUMP(createLoop),                                                              // vuelve al chequeo del ciclo
    LABEL(createEnd), LOAD(0), STORE(4),                                           // copia la referencia a la celda de retorno
    FMEM(2), STOREFP, RET(1)                                                       // libera las 2 locales, restaura fp y saca el parámetro
  )

  private val component: List[Instruction] = List(
    LABEL(componentLabel), LOADFP, LOADSP, STOREFP,                                // array_component(a, i): a en 4, i en 3, retorno en 5
    LOAD(4), LOADREF(1), LOAD(3), LE, BT(outOfBounds),                             // si a.length <= i fuera de rango (LOADREF detecta a nulo)
    LOAD(3), PUSH(0), LT, BT(outOfBounds),                                         // si i < 0 fuera de rango
    LOAD(4), LOAD(3), ADD, PUSH(2), ADD, STORE(5),                                 // devuelve la dirección de la componente: a + i + 2
    STOREFP, RET(2)                                                                // restaura fp y saca los 2 parámetros
  )

  private val errors: List[Instruction] = List(
    DATA,                                                                          // mensajes de error en .DATA
    DW(negativeSizeMessage, List("\"Negative array size\"", "0")),                 // mensaje de tamaño negativo
    DW(outOfBoundsMessage, List("\"Array index out of bounds\"", "0")),            // mensaje de índice fuera de rango
    CODE,                                                                          // vuelve a .CODE
    LABEL(negativeSize), PUSH_LABEL(negativeSizeMessage), SPRINT, PRNLN, HALT,     // imprime el error de tamaño negativo y corta la ejecución
    LABEL(outOfBounds), PUSH_LABEL(outOfBoundsMessage), SPRINT, PRNLN, HALT        // imprime el error de rango y corta la ejecución
  )

  private val levelsCreation: List[Instruction] = List(
    LABEL(createLevel), LOADFP, LOADSP, STOREFP,                                   // array_create_level(tamaños, nivel): tamaños en 4, nivel en 3, retorno en 5
    RMEM(1), LOAD(4), LOAD(3), ADD, LOADREF(2),                                    // apila tamaños[nivel] (nivel siempre en rango)
    PUSH_LABEL(createLabel), CALL,                                                 // crea el arreglo del nivel; queda en la local 0
    PUSH(0),                                                                       // contador i en la local -1, antes del salto para que FMEM(2) valga en los dos caminos
    LOAD(3), PUSH(1), ADD, LOAD(4), LOADREF(1), EQ, BT(levelEnd),                  // si nivel + 1 == cantidad de dimensiones es la última: componentes en 0
    LABEL(levelLoop), LOAD(-1), LOAD(0), LOADREF(1), LT, BF(levelEnd),             // mientras i < longitud del arreglo del nivel
    LOAD(0), LOAD(-1), ADD,                                                        // dirección base de la componente i
    RMEM(1), LOAD(4), LOAD(3), PUSH(1), ADD, PUSH_LABEL(createLevel), CALL,        // crea recursivamente el subarreglo del nivel + 1
    STOREREF(2),                                                                   // guarda el subarreglo en la componente i
    LOAD(-1), PUSH(1), ADD, STORE(-1),                                             // i++
    JUMP(levelLoop),                                                               // vuelve al chequeo del ciclo
    LABEL(levelEnd), LOAD(0), STORE(5),                                            // copia el arreglo del nivel a la celda de retorno
    FMEM(2), STOREFP, RET(2)                                                       // libera las 2 locales, restaura fp y saca los 2 parámetros
  )

  private val dimsCreation: List[Instruction] = List(
    LABEL(createWithDims), LOADFP, LOADSP, STOREFP,                                // array_create_with_dims(tamaños): tamaños en 3, retorno en 4
    PUSH(0),                                                                       // contador i en la local 0
    LABEL(dimsLoop), LOAD(0), LOAD(3), LOADREF(1), LT, BF(dimsEnd),                // mientras i < cantidad de dimensiones
    LOAD(3), LOAD(0), ADD, LOADREF(2), PUSH(0), LT, BT(negativeSize),              // si tamaños[i] < 0 error, antes de crear cualquier nivel
    LOAD(0), PUSH(1), ADD, STORE(0),                                               // i++
    JUMP(dimsLoop),                                                                // vuelve al chequeo del ciclo
    LABEL(dimsEnd), RMEM(1), LOAD(3), PUSH(0), PUSH_LABEL(createLevel), CALL,      // construye tod.o desde el nivel 0
    STORE(4),                                                                      // deja el arreglo en la celda de retorno
    FMEM(1), STOREFP, RET(1)                                                       // libera el contador, restaura fp y saca el parámetro
  )

  val instructions: List[Instruction] = creation ++ component ++ errors ++ levelsCreation ++ dimsCreation
