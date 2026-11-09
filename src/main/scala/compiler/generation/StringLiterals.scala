package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

import scala.collection.mutable

object StringLiterals:
  private var labels: Map[String, String] = Map.empty
  private val accumulated = mutable.ListBuffer.empty[List[Instruction]]

  def reset(): Unit = {
    labels = Map.empty
    accumulated.clear()
  }

  def label(text: String): String = labels.getOrElse(text, register(text))

  def routines: List[List[Instruction]] = accumulated.toList

  private def register(text: String): String = {
    val label = s"lblString_${labels.size + 1}"
    val values = List(ClassST.vtLabel("String"), text.length.toString) ++ text.map(_.toInt.toString) :+ "0"
    labels = labels + (text -> label)
    accumulated += List(DATA, DW(label, values), CODE)
    label
  }
