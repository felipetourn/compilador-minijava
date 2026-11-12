package compiler.entity.ast

import compiler.entity.symbolTable.{ArrayType, Type, displayName}
import compiler.generation.Instruction.{CALL, DUP, PUSH, PUSH_LABEL, RMEM, STOREREF}
import compiler.generation.{ArrayRoutines, Instruction}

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

  protected def generateElements(): List[Instruction] = {
    val creation = List(RMEM(1), PUSH(elements.length), PUSH_LABEL(ArrayRoutines.createLabel), CALL)
    creation ++ elements.zipWithIndex.flatMap((e, i) => (DUP :: e.generateCoerced()) :+ STOREREF(i + 2))
  }
}
