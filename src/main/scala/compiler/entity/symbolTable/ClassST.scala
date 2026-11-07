package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.symbolTable.Visibility.Public
import compiler.generation.Instruction
import compiler.generation.Instruction.{CODE, DATA, DW, LOAD, STOREREF}
import compiler.generation.LabelGenerator.encodeName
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
  var methodCount: Int = 0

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

  def vtLabel: String = ClassST.vtLabel(name)

  def superclass: ReferenceType = inheritance match {
    case Extends(parent) => parent
    case Implements(_) => ReferenceType.objectType
    case Root => throw new IllegalStateException(s"class $name has no superclass")
  }

  private def parentClass: Option[ClassST] = inheritance match {
    case Root => None
    case _ => SymbolTable.instance.findType(superclass.name) match {
      case Some(p: ClassST) => Some(p)
      case _ => throw new IllegalStateException(s"superclass ${superclass.name} of class $name is not a class")
    }
  }

  override def assignOffsets(): Unit = {
    if !declaredOffsets then {
      declaredOffsets = true
      val parent = parentClass
      parent.foreach(_.assignOffsets())
      val parentAttributeCount = parent.map(_.attributeCount).getOrElse(0)
      declaredAttributes.zipWithIndex.foreach((a, i) => a.offset = parentAttributeCount + i + 1)
      attributeCount = parentAttributeCount + declaredAttributes.length
      val dynamicMethods = allMethods.filter(m => m.declaredIn == this && !m.isStatic && m.isInheritable).toList

      def redefinedMethod(m: MethodST): Option[MethodST] =
        parent.flatMap(_.findMethod(m.name, m.arity)).filter(pm => !pm.isStatic && pm.isInheritable)

      def interfaceOffset(m: MethodST): Int =
        SymbolTable.instance.interfaceOffset(m.key).getOrElse(throw new IllegalStateException(s"method ${m.name} of class $name implements an interface method without offset"))

      val implementedSelectors = SymbolTable.instance.implementedSelectors(this).toSet
      val (redefinitions, ownMethods) = dynamicMethods.partition(m => redefinedMethod(m).isDefined)
      val (implementations, newMethods) = ownMethods.partition(m => implementedSelectors.contains(m.key))
      redefinitions.foreach(m => redefinedMethod(m).foreach(pm => m.offset = pm.offset))
      implementations.foreach(m => m.offset = interfaceOffset(m))
      val firstNewOffset = (parent.map(_.methodCount).getOrElse(0) :: implementations.map(_.offset + 1)).max
      newMethods.zipWithIndex.foreach((m, i) => m.offset = firstNewOffset + i)
      methodCount = firstNewOffset + newMethods.length
      declaredUnits.foreach(_.assignOffsets())
    }
  }

  override def generate(): List[List[Instruction]] = {
    val labels = allMethods.filter(m => !m.isStatic && m.isInheritable).map(m => m.offset -> m.label).toMap
    val virtualTable = List.tabulate(methodCount)(i => labels.getOrElse(i, "0"))
    val className = DW(ClassST.nameLabel(name), List(name.length.toString, s"\"$name\""))
    val namePointer = DW(ClassST.namePointerLabel(name), List(ClassST.nameLabel(name)))
    List(DATA, className, namePointer, DW(vtLabel, virtualTable), CODE) :: declaredUnits.map(_.generate())
  }

  def initializeAttributes(): List[Instruction] = {
    declaredAttributes.flatMap { a =>
      a.initialization.toList.flatMap { init =>
        (LOAD(3) :: init.generateCoerced()) :+ STOREREF(a.offset)
      }
    }
  }

  def initializeChainAttributes(): List[Instruction] = {
    val parentAttributes = parentClass match {
      case None => Nil
      case Some(p) => p.initializeChainAttributes()
    }
    parentAttributes ++ initializeAttributes()
  }
}

object ClassST {
  def vtLabel(name: String): String = s"lblVT${encodeName(name)}"

  def nameLabel(name: String): String = s"lblName${encodeName(name)}"

  def namePointerLabel(name: String): String = s"lblVTName${encodeName(name)}"
}
