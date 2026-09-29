package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.symbolTable.Visibility.Public
import compiler.semantic.{SemanticException, SymbolTable}

import scala.collection.mutable

class ClassST(token: Token) extends DefinedTypeST(token) {
  var inheritance: Inheritance = Extends(ReferenceType.objectType)
  private val constructors = mutable.LinkedHashMap.empty[Int, ConstructorST]
  private val attributes = mutable.LinkedHashMap.empty[String, AttributeST]

  override def parentReference: Option[ReferenceType] = inheritance match {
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
        checkType(symbolTable, parent)
      case Implements(interface) =>
        resolve(interface, symbolTable) match {
          case _: InterfaceST => ()
          case _ => throw new SemanticException(interface.token, s"class $name can only implement an interface, but ${interface.name} is a class")
        }
        checkType(symbolTable, interface)
      case Root => ()
    }
    checkNotCircular(symbolTable)
    super.checkDeclaration(symbolTable)
    checkAttributes(symbolTable)
    checkConstructors(symbolTable)
    if constructors.isEmpty then addDefaultConstructor()
  }

  private def checkAttributes(symbolTable: SymbolTable): Unit =
    attributes.values.foreach { a => checkType(symbolTable, a.attributeType) }

  private def checkConstructors(symbolTable: SymbolTable): Unit =
    constructors.values.foreach { c => c.declaredTypes.foreach(ct => checkType(symbolTable, ct)) }

  private def addDefaultConstructor(): Unit = {
    val defaultConstructor = new ConstructorST(token, Nil, Public)
    constructors(defaultConstructor.arity) = defaultConstructor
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

  override protected def inheritFrom(parent: DefinedTypeST, substitution: Option[(String, Type)]): Unit = {
    super.inheritFrom(parent, substitution)
    val consolidatedAttributes = mutable.LinkedHashMap.empty[String, AttributeST]
    parent match {
      case superclass: ClassST =>
        superclass.attributes.foreach { (key, attr) =>
          if attr.isInheritable then {
            if attributes.contains(key) then throw new SemanticException(attributes(key).token, s"attribute $key in class $name is already declared in superclass ${superclass.name}")
            else consolidatedAttributes(key) = attr.instantiateAttribute(substitution)
          }
        }
      case _ => ()
    }
    attributes.foreach { (key, attr) =>
      if !consolidatedAttributes.contains(key) then consolidatedAttributes(key) = attr
    }
    attributes.clear()
    attributes ++= consolidatedAttributes
  }

  override protected def checkInterfaceImplementation(symbolTable: SymbolTable): Unit = {
    inheritance match {
      case Implements(ref) =>
        symbolTable.findType(ref.name).foreach { interface =>
          interface.consolidate(symbolTable)
          checkImplements(interface, substitutionFor(interface, ref))
        }
      case _ => ()
    }
  }
}
