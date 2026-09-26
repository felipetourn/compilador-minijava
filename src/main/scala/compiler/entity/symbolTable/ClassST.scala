package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Inheritance.*
import compiler.semantic.{SemanticException, SymbolTable}

import scala.collection.mutable

class ClassST(token: Token) extends DefinedTypeST(token) {
  private val constructors = mutable.LinkedHashMap.empty[Int, ConstructorST]
  private val attributes = mutable.LinkedHashMap.empty[String, AttributeST]
  var inheritance: Inheritance = Extends(ReferenceType.objectType)

  override def parentType(symbolTable: SymbolTable): Option[DefinedTypeST] =
    superclass.flatMap(s => symbolTable.findType(s.name))

  def superclass: Option[ReferenceType] = inheritance match {
    case Extends(parent) => Some(parent)
    case Implements(_) => Some(ReferenceType.objectType)
    case Root => None
  }

  override def checkDeclaration(symbolTable: SymbolTable): Unit = {
    inheritance match {
      case Extends(parent) =>
        resolve(parent, symbolTable) match {
          case _: ClassST => ()
          case _ => throw new SemanticException(parent.token, s"class $name can only extend a class, but ${parent.name} is an interface")
        }
      case Implements(interface) =>
        resolve(interface, symbolTable) match {
          case _: InterfaceST => ()
          case _ => throw new SemanticException(interface.token, s"class $name can only implement an interface, but ${interface.name} is a class")
        }
      case Root => ()
    }
    checkNotCircular(symbolTable)
  }

  def insertConstructor(constructor: ConstructorST): Unit = {
    if constructor.name != name then
      throw new SemanticException(constructor.token, s"constructor name ${constructor.name} doesn't match class name $name")
    else if constructors.contains(constructor.arity) then
      throw new SemanticException(constructor.token, s"constructor ${constructor.name} with ${constructor.arity} parameters is already declared")
    else {
      constructor.checkRepeatedParameters()
      constructors(constructor.arity) = constructor
    }
  }

  def insertAttribute(attribute: AttributeST): Unit = {
    if attributes.contains(attribute.name) then
      throw new SemanticException(attribute.token, s"attribute ${attribute.name} is already declared in class $name")
    else attributes(attribute.name) = attribute
  }
}
