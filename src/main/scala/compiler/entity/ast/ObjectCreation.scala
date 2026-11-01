package compiler.entity.ast

import compiler.entity.symbolTable.{ClassST, ConstructorST, InterfaceST}
import compiler.generation.Instruction.*
import compiler.generation.{HeapRoutines, Instruction}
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

  protected def generateCreation(): List[Instruction] = {
    val c = createdClass()
    val constructor = calledUnit match {
      case Some(cst: ConstructorST) => cst
      case _ => throw new IllegalStateException(s"constructor of ${token.lexeme} was not resolved")
    }
    val allocation = List(RMEM(1), PUSH(c.attributeCount + 1), PUSH_LABEL(HeapRoutines.mallocLabel), CALL)
    val virtualTable = List(DUP, PUSH_LABEL(c.vtLabel), STOREREF(0))
    val construction = (DUP :: swapArguments) ++ List(PUSH_LABEL(constructor.label), CALL)
    allocation ++ virtualTable ++ construction
  }
}
