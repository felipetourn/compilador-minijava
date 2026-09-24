package compiler.entity.symbolTable

enum Inheritance {
  case Extends(parent: ReferenceType)
  case Implements(interface: ReferenceType)
  case Root
}