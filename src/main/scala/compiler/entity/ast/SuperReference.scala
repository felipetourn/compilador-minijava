package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.{ClassST, ReferenceType}
import compiler.semantic.{SemanticException, SymbolTable}

trait SuperReference extends ASTNode {
  def superToken: Token

  protected def superclass(): ReferenceType = {
    if SymbolTable.instance.currentUnit.isStatic then
      throw new SemanticException(superToken, "super cannot be used in a static method")
    else SymbolTable.instance.currentType match {
      case c: ClassST => c.superclass
      case other => throw new IllegalStateException(s"super used in interface ${other.name}")
    }
  }
}
