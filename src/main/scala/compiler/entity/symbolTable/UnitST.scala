package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.ast.Block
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

  def assignOffsets(): Unit = {
    val base = if isStatic then 3 else 4
    parameters.zipWithIndex.foreach((p, i) => p.offset = arity + base - (i + 1))
  }
}