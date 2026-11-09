package compiler.generation

import scala.collection.mutable

object LambdaRoutines:
  private val accumulated = mutable.ListBuffer.empty[List[Instruction]]

  def reset(): Unit = accumulated.clear()

  def add(code: List[Instruction]): Unit = accumulated += code

  def routines: List[List[Instruction]] = accumulated.toList
