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
  private val discardedConstructors = mutable.Set.empty[Int]
  private val rejectedConstructors = mutable.Set.empty[Int]
  private val discardedAttributes = mutable.Set.empty[String]
  private var declaresConstructor: Boolean = false
  var attributeCount: Int = 0

  override def directSupertypes: List[ReferenceType] = inheritance match {
    case Extends(parent) => List(parent)
    case Implements(interfaces) => interfaces
    case Root => List.empty
  }

  override def declaredUnits: List[UnitST] = constructors.values.toList ++ super.declaredUnits

  def declaredAttributes: List[AttributeST] = attributes.values.filter(_.declaredIn == this).toList

  override def parentReferences: List[ReferenceType] = inheritance match {
    case Extends(parent) => List(parent)
    case Implements(_) => List(ReferenceType.objectType)
    case Root => List.empty
  }

  override protected def checkHeader(): Unit = {
    inheritance match {
      case Extends(parent) =>
        resolve(parent) match {
          case _: ClassST => ()
          case _ => throw new SemanticException(parent.token, s"class $name can only extend a class, but ${parent.name} is an interface")
        }
        checkType(parent, allowRaw = true)
      case Implements(interfaces) =>
        checkNotRepeated(interfaces)
        interfaces.foreach { interface =>
          resolve(interface) match {
            case _: InterfaceST => ()
            case _ => throw new SemanticException(interface.token, s"class $name can only implement an interface, but ${interface.name} is a class")
          }
          checkType(interface, allowRaw = true)
        }
      case Root => ()
    }
    checkNotCircular()
  }

  override protected def checkMembers(): Unit = {
    super.checkMembers()
    checkAttributes()
    checkConstructors()
    if !declaresConstructor then addDefaultConstructor()
  }

  private def checkAttributes(): Unit =
    attributes.filterInPlace { (_, a) => SymbolTable.instance.attempt(checkType(a.attributeType)) }

  private def checkConstructors(): Unit =
    constructors.filterInPlace { (_, c) => SymbolTable.instance.attempt(c.declaredTypes.foreach(ct => checkType(ct))) }

  private def addDefaultConstructor(): Unit = {
    val defaultConstructor = new ConstructorST(token, Nil, Public)
    constructors(defaultConstructor.arity) = defaultConstructor
  }

  def insertConstructor(constructor: ConstructorST): Unit = {
    declaresConstructor = true
    if constructor.name != name then
      throw new SemanticException(constructor.token, s"constructor name ${constructor.name} doesn't match class name $name")
    else if constructors.contains(constructor.arity) || discardedConstructors.contains(constructor.arity) || rejectedConstructors.contains(constructor.arity) then {
      constructors.remove(constructor.arity)
      discardedConstructors += constructor.arity
      throw new SemanticException(constructor.token, s"constructor ${constructor.name} with ${constructor.arity} parameters is already declared")
    } else {
      try constructor.checkRepeatedParameters()
      catch case e: SemanticException =>
        rejectedConstructors += constructor.arity
        throw e
      constructors(constructor.arity) = constructor
    }
  }

  def insertAttribute(attribute: AttributeST): Unit = {
    if attributes.contains(attribute.name) || discardedAttributes.contains(attribute.name) then {
      attributes.remove(attribute.name)
      discardedAttributes += attribute.name
      throw new SemanticException(attribute.token, s"attribute ${attribute.name} is already declared in class $name")
    } else attributes(attribute.name) = attribute
  }

  override protected def inheritFrom(parents: List[(DefinedTypeST, Option[(String, Type)])]): Unit = {
    super.inheritFrom(parents)
    val consolidatedAttributes = mutable.LinkedHashMap.empty[String, AttributeST]
    parents.foreach {
      case (superclass: ClassST, substitution) =>
        superclass.attributes.foreach { (key, attr) =>
          if attr.isInheritable then {
            if attributes.contains(key) then
              SymbolTable.instance.logError(new SemanticException(attributes(key).token, s"attribute $key in class $name is already declared in superclass ${superclass.name}"))
            consolidatedAttributes(key) = attr.instantiateAttribute(substitution)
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

  override protected def checkInterfaceImplementation(): Unit = {
    inheritance match {
      case Implements(refs) =>
        val interfaces = refs.flatMap(ref => SymbolTable.instance.findType(ref.name).map(i => (i, substitutionFor(i, ref))))
        interfaces.foreach((interface, _) => interface.consolidate())
        val validInterfaces = interfaces.filter((interface, _) => interface.isValid)
        val skipped = checkCompatibleInterfaces(validInterfaces)
        validInterfaces.foreach((interface, substitution) => checkImplements(interface, substitution, skipped))
      case _ => ()
    }
  }

  def findAttribute(name: String): Option[AttributeST] = attributes.get(name)

  override def findPrivateAttribute(name: String): Option[AttributeST] =
    if !isValid then None
    else parentReferences.view.flatMap(r => SymbolTable.instance.findType(r.name)).collect { case p: ClassST if p.isValid => p }
      .flatMap(p => p.attributes.get(name).filterNot(_.isInheritable).orElse(p.findPrivateAttribute(name))).headOption

  def findConstructor(arity: Int): Option[ConstructorST] = constructors.get(arity)

  def superclass: ReferenceType = inheritance match {
    case Extends(parent) => parent
    case Implements(_) => ReferenceType.objectType
    case Root => throw new IllegalStateException(s"class $name has no superclass")
  }

  override def assignOffsets(): Unit = {
    if !declaredOffsets then {
      declaredOffsets = true
      val parentCount = inheritance match {
        case Root => 0
        case _ => SymbolTable.instance.findType(superclass.name) match {
          case Some(parent: ClassST) =>
            parent.assignOffsets()
            parent.attributeCount
          case _ => throw new IllegalStateException(s"superclass ${superclass.name} of class $name is not a class")
        }
      }
      declaredAttributes.zipWithIndex.foreach((a, i) => a.offset = parentCount + i + 1)
      attributeCount = parentCount + declaredAttributes.length
    }
  }
}
