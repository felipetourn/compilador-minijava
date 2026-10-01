package compiler.entity.symbolTable

enum Inheritance {
  case Extends(parent: ReferenceType)
  case Implements(interfaces: List[ReferenceType])
  case Root
}