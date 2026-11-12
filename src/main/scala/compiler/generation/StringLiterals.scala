package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

import scala.collection.mutable

object StringLiterals:
  private var labels: Map[String, String] = Map.empty
  private val texts = mutable.ListBuffer.empty[(String, String)]

  def reset(): Unit = {
    labels = Map.empty
    texts.clear()
  }

  def label(text: String): String = labels.getOrElse(text, register(text))

  def routines: List[List[Instruction]] = texts.toList.map((label, _) => List(DATA, DW(label, List("0")), CODE))

  def reached(code: List[Instruction]): Set[String] = {
    val cells = labels.values.toSet
    code.collect { case DW(label, _) if cells.contains(label) => label }.toSet
  }

  def initialization(reachedLabels: Set[String]): List[Instruction] =
    texts.toList.collect { case (label, text) if reachedLabels.contains(label) => creation(label, text) }.flatten

  private def register(text: String): String = {
    val label = s"lblString_${labels.size + 1}"
    labels = labels + (text -> label)
    texts += (label -> text)
    label
  }

  private def creation(label: String, text: String): List[Instruction] = { // crea en el heap el String de un literal y guarda su referencia en la celda del literal
    val n = text.length // cantidad de caracteres, sin el terminador
    val allocation = List(PUSH_LABEL(label), RMEM(1), PUSH(n + 3), PUSH_LABEL(HeapRoutines.mallocLabel), CALL) // apila la celda del literal y reserva VT, longitud, n caracteres y terminador
    val header = List(DUP, PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), DUP, PUSH(n), STOREREF(1)) // desplazamiento 0: VT de String; desplazamiento 1: longitud n
    val characters = text.toList.zipWithIndex.flatMap((c, i) => List(DUP, PUSH(c.toInt), STOREREF(i + 2))) // caracter i en el desplazamiento i + 2
    val terminator = List(DUP, PUSH(0), STOREREF(n + 2)) // terminador 0 después del último caracter, para SPRINT
    (allocation ++ header ++ characters ++ terminator) :+ STOREREF(0) // guarda la referencia al String en la celda del literal
  }
