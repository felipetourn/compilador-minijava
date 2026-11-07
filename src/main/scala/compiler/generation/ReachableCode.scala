package compiler.generation

import compiler.generation.Instruction.*

import scala.annotation.tailrec

object ReachableCode:
  def select(blocks: List[List[Instruction]]): List[Instruction] = {
    val owners = blocks.zipWithIndex.flatMap((block, i) => definedLabels(block).map(_ -> i)).toMap
    val references = blocks.map(block => referencedLabels(block).flatMap(owners.get)).toVector
    val reached = reach(List(0), Set(0), references)
    blocks.zipWithIndex.collect { case (block, i) if reached(i) => block }.flatten
  }

  @tailrec
  private def reach(pending: List[Int], reached: Set[Int], references: Vector[Set[Int]]): Set[Int] = {
    pending match {
      case Nil => reached
      case block :: rest =>
        val found = references(block).diff(reached)
        reach(found.toList ++ rest, reached ++ found, references)
    }
  }

  private def definedLabels(block: List[Instruction]): List[String] = {
    block.collect {
      case LABEL(name) => name
      case DW(label, _) => label
    }
  }

  private def referencedLabels(block: List[Instruction]): Set[String] = {
    block.flatMap {
      case PUSH_LABEL(label) => List(label)
      case JUMP(label) => List(label)
      case BF(label) => List(label)
      case BT(label) => List(label)
      case DW(_, values) => values
      case _ => List.empty
    }.toSet
  }
