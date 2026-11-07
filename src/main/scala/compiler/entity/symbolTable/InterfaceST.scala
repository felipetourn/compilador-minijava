package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.generation.Instruction
import compiler.semantic.{SemanticException, SymbolTable}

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

  override def findMethod(name: String, arity: Int): Option[MethodST] =
    super.findMethod(name, arity).orElse(
      SymbolTable.instance.findType("Object").flatMap(_.findMethod(name, arity)).filterNot(_.isStatic)
    )

  override def assignOffsets(): Unit =
    allMethods.filter(m => m.declaredIn == this && !m.isStatic).foreach(m => m.offset = SymbolTable.instance.interfaceOffset(m.key).getOrElse(0))

  override def generate(): List[List[Instruction]] = List.empty
}
