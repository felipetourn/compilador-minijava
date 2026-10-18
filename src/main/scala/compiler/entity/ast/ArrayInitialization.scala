package compiler.entity.ast

import compiler.entity.symbolTable.{ArrayType, Type, displayName}

trait ArrayInitialization extends ASTNode {
  def elements: List[Expression]

  protected def checkElements(arrayType: Type): Unit = {
    arrayType match {
      case at: ArrayType =>
        val componentType = ArrayType.withDims(at.base, at.dims - 1)
        elements.foreach { e =>
          e.checkAgainst(componentType, token)(found => s"incompatible types in array initializer: $found does not conform to ${componentType.displayName}")
        }
      case other => throw new IllegalStateException(s"array initializer of non-array type $other")
    }
  }
}
