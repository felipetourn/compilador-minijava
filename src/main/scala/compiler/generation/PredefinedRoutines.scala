package compiler.generation

import compiler.generation.Instruction.*

object PredefinedRoutines:
  private val printString: List[Instruction] = List(LOAD(3), DUP, DEREF, POP, PUSH(2), ADD, SPRINT)    // carga el String, controla nulo con DEREF, saltea VT y longitud e imprime

  val bodies: Map[(String, String), List[Instruction]] = Map(
    ("Object", "debugPrint") -> List(LOAD(3), IPRINT, PRNLN),                                          // imprime el entero recibido y un salto de línea
    ("Object", "toString") -> (StringRoutines.creation("") :+ STORE(4)),                               // crea un String vacío y lo deja en la celda de retorno
    ("System", "read") -> List(READ, STORE(3)),                                                        // lee de la entrada y lo deja en la celda de retorno
    ("System", "printB") -> List(LOAD(3), BPRINT),                                                     // imprime el boolean recibido
    ("System", "printC") -> List(LOAD(3), CPRINT),                                                     // imprime el char recibido
    ("System", "printI") -> List(LOAD(3), IPRINT),                                                     // imprime el int recibido
    ("System", "printS") -> printString,                                                               // imprime el String recibido
    ("System", "println") -> List(PRNLN),                                                              // imprime un salto de línea
    ("System", "printBln") -> List(LOAD(3), BPRINT, PRNLN),                                            // imprime el boolean y un salto de línea
    ("System", "printCln") -> List(LOAD(3), CPRINT, PRNLN),                                            // imprime el char y un salto de línea
    ("System", "printIln") -> List(LOAD(3), IPRINT, PRNLN),                                            // imprime el int y un salto de línea
    ("System", "printSln") -> (printString :+ PRNLN)                                                   // imprime el String y un salto de línea
  )
