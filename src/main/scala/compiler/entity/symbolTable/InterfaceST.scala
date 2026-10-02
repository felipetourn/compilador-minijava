package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.{SemanticException, SymbolTable}

class InterfaceST(token: Token) extends DefinedTypeST(token) {
  var ancestors: List[ReferenceType] = List.empty[ReferenceType]

  override def parentReferences: List[ReferenceType] = ancestors

  override def directSupertypes: List[ReferenceType] = ancestors

  override protected def checkHeader(symbolTable: SymbolTable): Unit = {
    checkNotRepeated(ancestors)
    ancestors.foreach { a =>
      resolve(a, symbolTable) match {
        case _: InterfaceST => ()
        case _ => throw new SemanticException(a.token, s"interface $name can only extend an interface, but ${a.name} is a class")
      }
      checkType(symbolTable, a)
    }
    checkNotCircular(symbolTable)
  }
}
