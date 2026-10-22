package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.{ClassST, ReferenceType}
import compiler.semantic.{SemanticException, SymbolTable}

trait SuperReference extends ASTNode {
  def superToken: Token

  protected def superclass(): ReferenceType = {
    if SymbolTable.instance.currentUnit.isStatic then
      throw new SemanticException(superToken, "super cannot be used in a static method")
    else if SymbolTable.instance.inSuperArguments then
      throw new SemanticException(superToken, "super cannot be used in the arguments of the call to super")
    else SymbolTable.instance.currentType match {
      case c: ClassST => c.superclass
      case other => throw new IllegalStateException(s"super used in interface ${other.name}")
    }
  }

  protected def superclassType(parent: ReferenceType): ClassST = {
    SymbolTable.instance.findType(parent.name) match {
      case Some(c: ClassST) => c
      case _ => throw new SemanticException(superToken, s"super cannot be used because ${parent.name} is not a valid superclass of ${SymbolTable.instance.currentType.name}")
    }
  }
}
