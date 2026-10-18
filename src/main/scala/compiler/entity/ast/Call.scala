package compiler.entity.ast

import compiler.entity.symbolTable.{UnitST, displayName}

trait Call extends ASTNode {
  def args: List[Expression]

  protected def checkArgs(unit: UnitST): Unit = {
    // TODO métodos genéricos (logro E3): instanciar los parámetros de tipo propios del método antes de chequear los argumentos, sin romper MiniJava base; si es ambiguo seguir a Java y marcarlo como duda
    args.zip(unit.parameters).foreach { (arg, param) =>
      arg.checkAgainst(param.paramType, token)(found => s"incompatible types in argument ${param.name} of ${unit.name}: $found does not conform to ${param.paramType.displayName}")
    }
  }
}
