package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.ast.Block
import compiler.generation.Instruction
import compiler.generation.Instruction.*
import compiler.semantic.SemanticException

abstract class UnitST(
                       val token: Token,
                       val parameters: List[ParameterST],
                       val visibility: Visibility
                     ) extends MemberST {
  def arity: Int = parameters.length

  var body: Option[Block] = None

  def isStatic: Boolean = false

  def genericNames: Set[String] = Set.empty

  def declaredTypes: List[ReturnType] = parameters.map(_.paramType)

  def checkRepeatedParameters(): Unit = {
    parameters.foldLeft(Set.empty[String]) { (visited, p) =>
      if visited.contains(p.name) then
        throw new SemanticException(p.token, s"parameter ${p.name} is repeated in $name")
      else
        visited + p.name
    }
  }

  def returnCellOffset: Int = arity + (if isStatic then 3 else 4)

  def assignOffsets(): Unit = {
    parameters.zipWithIndex.foreach((p, i) => p.offset = returnCellOffset - (i + 1))
  }

  def label: String

  def returnSequence: List[Instruction] = List(STOREFP, RET(if isStatic then arity else arity + 1))

  protected def prologue: List[Instruction] = List.empty

  protected def predefinedBody: List[Instruction] = List.empty

  def generate(): List[Instruction] =
    List(LABEL(label), LOADFP, LOADSP, STOREFP) ++ prologue ++ body.map(_.generate()).getOrElse(predefinedBody) ++ returnSequence
}