package compiler.entity.ast

import compiler.entity.symbolTable.{ClassST, ConstructorST, InterfaceST}
import compiler.semantic.{SemanticException, SymbolTable}

trait ObjectCreation extends Call {
  protected def createdClass(): ClassST = {
    SymbolTable.instance.findType(token.lexeme) match {
      case None => throw new SemanticException(token, s"type ${token.lexeme} used in ${SymbolTable.instance.currentType.name} is not declared")
      case Some(_: InterfaceST) => throw new SemanticException(token, s"interface ${token.lexeme} cannot be instantiated")
      case Some(c: ClassST) => c
      case _ => throw new IllegalStateException(s"unexpected type ${token.lexeme} in object creation")
    }
  }

  protected def createdConstructor(c: ClassST): ConstructorST = {
    c.findConstructor(args.length) match {
      case None => throw new SemanticException(token, s"constructor ${token.lexeme} with ${args.length} parameters is not declared")
      case Some(cst) if !SymbolTable.instance.isAccessible(c, cst.visibility) =>
        throw new SemanticException(token, s"constructor ${token.lexeme} with ${args.length} parameters has private access in ${c.name}")
      case Some(cst) => cst
    }
  }
}
