package compiler.entity.ast

import compiler.entity.symbolTable.{UnitST, conformsTo, displayName}
import compiler.semantic.SemanticException

trait Call extends ASTNode {
  def args: List[Expression]

  protected def checkArgs(unit: UnitST): Unit = {
    // TODO métodos genéricos (logro E3): instanciar los parámetros de tipo propios del método antes de chequear los argumentos, sin romper MiniJava base; si es ambiguo seguir a Java y marcarlo como duda
    args.zip(unit.parameters).foreach { (arg, param) =>
      val argType = arg.check()
      if !argType.conformsTo(param.paramType) then
        throw new SemanticException(token, s"incompatible types in argument ${param.name} of ${unit.name}: ${argType.displayName} does not conform to ${param.paramType.displayName}")
    }
  }
}
