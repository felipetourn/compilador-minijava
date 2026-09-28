package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

class InterfaceST(token: Token) extends DefinedTypeST(token) {
  var ancestor: Option[ReferenceType] = None

  override def parentType(symbolTable: SymbolTable): Option[DefinedTypeST] =
    ancestor.flatMap(a => symbolTable.findType(a.name))

  override def checkDeclaration(symbolTable: SymbolTable): Unit = {
    ancestor.foreach { a =>
      resolve(a, symbolTable) match {
        case _: InterfaceST => ()
        case _ => throw new SemanticException(a.token, s"interface $name can only extend an interface, but ${a.name} is a class")
      }
      checkType(symbolTable, a)
    }
    checkNotCircular(symbolTable)
    super.checkDeclaration(symbolTable)
  }
}
