package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.SemanticException

abstract class UnitST(
                       val token: Token,
                       val parameters: List[ParameterST]
                     ) {
  def name: String = token.lexeme

  def arity: Int = parameters.length

  def checkRepeatedParameters(): Unit = {
    parameters.foldLeft(Set.empty[String]) { (visited, p) =>
      if visited.contains(p.name) then
        throw new SemanticException(p.token, s"parameter ${p.name} is repeated in $name")
      else
        visited + p.name
    }
  }
}