package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.semantic.SemanticException

class InterfaceST(token: Token) extends DefinedTypeST(token) {
  var ancestors: List[ReferenceType] = List.empty[ReferenceType]

  override def parentReferences: List[ReferenceType] = ancestors

  override def directSupertypes: List[ReferenceType] = ancestors

  override protected def checkHeader(): Unit = {
    checkNotRepeated(ancestors)
    ancestors.foreach { a =>
      resolve(a) match {
        case _: InterfaceST => ()
        case _ => throw new SemanticException(a.token, s"interface $name can only extend an interface, but ${a.name} is a class")
      }
      checkType(a, allowRaw = true)
    }
    checkNotCircular()
  }
}
