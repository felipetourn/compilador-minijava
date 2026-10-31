package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.generation.Instruction
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec
import scala.collection.mutable

abstract class DefinedTypeST(val token: Token) extends EntityST {
  var genericParam: Option[Token] = None
  var modifier: TypeModifier = TypeModifier.NoModifier
  var permitted: List[ReferenceType] = List.empty[ReferenceType]
  private val methods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
  private val discardedMethods = mutable.Set.empty[(String, Int)]
  private val rejectedMethods = mutable.Set.empty[(String, Int)]
  private var consolidated: Boolean = false
  private var valid: Boolean = true
  private var inCycle: Boolean = false
  protected var declaredOffsets: Boolean = false

  def parentReferences: List[ReferenceType]

  def directSupertypes: List[ReferenceType]

  private def parentTypes(): List[DefinedTypeST] =
    parentReferences.flatMap(r => SymbolTable.instance.findType(r.name))

  def isValid: Boolean = valid

  def checkDeclaration(): Unit = {
    if !SymbolTable.instance.attempt(checkHeader()) then valid = false
    else SymbolTable.instance.attempt(checkModifiers())
    checkMembers()
  }

  private def checkModifiers(): Unit = {
    val supertypes = directSupertypes.map(r => (r, resolve(r)))
    supertypes.foreach { (reference, supertype) =>
      if supertype.modifier == TypeModifier.Final then
        throw new SemanticException(reference.token, s"$name cannot inherit from final class ${supertype.name}")
      else if supertype.modifier == TypeModifier.Sealed && supertype.permitted.nonEmpty && !supertype.permitted.exists(_.name == name) then
        throw new SemanticException(reference.token, s"$name is not permitted to inherit from sealed type ${supertype.name}")
    }
    val inheritsFromSealed = supertypes.exists((_, supertype) => supertype.modifier == TypeModifier.Sealed)
    if inheritsFromSealed && modifier == TypeModifier.NoModifier then
      throw new SemanticException(token, s"$name inherits from a sealed type, so it must be final, sealed or non-sealed")
    else if !inheritsFromSealed && modifier == TypeModifier.NonSealed then
      throw new SemanticException(token, s"$name cannot be non-sealed because it does not inherit from a sealed type")
    if modifier == TypeModifier.Sealed then checkPermitted()
  }

  private def checkPermitted(): Unit = {
    permitted.foldLeft(Set.empty[String]) { (seen, p) =>
      if seen.contains(p.name) then
        throw new SemanticException(p.token, s"type ${p.name} is repeated in the permits clause of $name")
      else if !resolve(p).directSupertypes.exists(_.name == name) then
        throw new SemanticException(p.token, s"permitted type ${p.name} does not directly inherit from sealed type $name")
      else
        seen + p.name
    }
    if permitted.isEmpty && !SymbolTable.instance.allTypes.exists(t => t.directSupertypes.exists(_.name == name)) then
      throw new SemanticException(token, s"sealed type $name must have at least one direct subtype")
  }

  protected def checkHeader(): Unit

  protected def checkMembers(): Unit =
    methods.filterInPlace { (key, m) =>
      val accepted = SymbolTable.instance.attempt(m.declaredTypes.foreach(t => checkType(t, m.genericNames, m.isStatic)))
      if !accepted then rejectedMethods += key
      accepted
    }

  @tailrec
  final private[compiler] def checkType(actualType: ReturnType, methodGenerics: Set[String] = Set.empty, isStatic: Boolean = false,
                                        allowRaw: Boolean = false): Unit = {
    actualType match {
      case _: VoidType => ()
      case _: PrimitiveType => ()
      case rt: ReferenceType =>
        val definedType = resolve(rt)
        rt.genericArg match {
          case Some(_) if definedType.genericParam.isEmpty =>
            throw new SemanticException(rt.token, s"type ${rt.name} is not generic and cannot take a type argument")
          case Some(arg) => checkType(arg, methodGenerics, isStatic)
          case None if definedType.genericParam.isDefined && !allowRaw =>
            throw new SemanticException(rt.token, s"type argument of ${rt.name} cannot be omitted")
          case None => ()
        }
      case gt: GenericType =>
        if methodGenerics.contains(gt.token.lexeme) then ()
        else if !genericParam.exists(p => p.lexeme == gt.token.lexeme) then
          throw new SemanticException(gt.token, s"type parameter ${gt.token.lexeme} is not declared in $name")
        else if isStatic then
          throw new SemanticException(gt.token, s"type parameter ${gt.token.lexeme} of $name cannot be used in a static method")
      case at: ArrayType => checkType(at.base, methodGenerics, isStatic)
    }
  }

  protected def resolve(reference: ReferenceType): DefinedTypeST =
    SymbolTable.instance.findType(reference.name).getOrElse(
      throw new SemanticException(reference.token, s"type ${reference.name} used in $name is not declared")
    )

  protected def checkNotCircular(): Unit = {
    if !inCycle then {
      val cycle = reachableTypes().filter(t => t.reachableTypes().contains(this))
      if cycle.nonEmpty then {
        cycle.foreach { t =>
          t.inCycle = true
          t.valid = false
        }
        throw new SemanticException(token, s"cyclic inheritance involving $name")
      }
    }
  }

  private def reachableTypes(): Set[DefinedTypeST] = {
    @tailrec
    def visit(pending: List[DefinedTypeST], visited: Set[DefinedTypeST]): Set[DefinedTypeST] =
      pending match {
        case Nil => visited
        case t :: rest if visited.contains(t) => visit(rest, visited)
        case t :: rest => visit(t.parentTypes() ++ rest, visited + t)
      }

    visit(parentTypes(), Set.empty)
  }

  protected def checkNotRepeated(references: List[ReferenceType]): Unit = {
    references.foldLeft(Set.empty[String]) { (seen, r) =>
      if seen.contains(r.name) then
        throw new SemanticException(r.token, s"interface ${r.name} is repeated in the declaration of $name")
      else
        seen + r.name
    }
  }

  def declaredUnits: List[UnitST] = methods.values.filter(_.declaredIn == this).toList

  def insertMethod(method: MethodST): Unit = {
    if methods.contains(method.key) || discardedMethods.contains(method.key) || rejectedMethods.contains(method.key) then {
      methods.remove(method.key)
      discardedMethods += method.key
      throw new SemanticException(method.token, s"method ${method.name} with ${method.arity} parameters is already declared")
    } else {
      try {
        method.checkRepeatedGenerics()
        method.checkRepeatedParameters()
      } catch case e: SemanticException =>
        rejectedMethods += method.key
        throw e
      methods(method.key) = method
    }
  }

  protected def inheritFrom(parents: List[(DefinedTypeST, Option[(String, Type)])]): Unit = {
    val consolidatedMethods = mutable.LinkedHashMap.empty[(String, Int), MethodST]
    val origins = mutable.Map.empty[(String, Int), DefinedTypeST]
    val rejected = mutable.Set.empty[(String, Int)]
    parents.foreach { (parent, substitution) =>
      parent.methods.values.foreach { pm =>
        if pm.isInheritable then {
          val inherited = pm.instantiateMethod(substitution)
          methods.get(inherited.key) match {
            case None =>
              consolidatedMethods.get(inherited.key) match {
                case None =>
                  consolidatedMethods(inherited.key) = inherited
                  origins(inherited.key) = parent
                case Some(previous) if !previous.overrideEquivalent(inherited) =>
                  SymbolTable.instance.logError(new SemanticException(token, s"interface $name inherits method ${inherited.name} with ${inherited.arity} parameters from ${origins(inherited.key).name} and ${parent.name} with different signatures"))
                case Some(_) => ()
              }
            case Some(own) if rejected.contains(own.key) => ()
            case Some(own) =>
              if SymbolTable.instance.attempt(checkRedefinition(own, inherited, parent)) then
                consolidatedMethods(own.key) = own
              else {
                rejected += own.key
                consolidatedMethods(own.key) = inherited
              }
          }
        }
      }
    }
    methods.foreach { (key, method) =>
      if !consolidatedMethods.contains(key) then consolidatedMethods(key) = method
    }
    methods.clear()
    methods ++= consolidatedMethods
  }

  private def checkRedefinition(own: MethodST, inherited: MethodST, parent: DefinedTypeST): Unit = {
    if inherited.isFinal then
      throw new SemanticException(own.token, s"method ${own.name} in $name cannot redefine final method ${own.name} inherited from ${parent.name}")
    else if inherited.isStatic then
      throw new SemanticException(own.token, s"method ${own.name} in $name cannot redefine static method ${own.name} inherited from ${parent.name}")
    else if own.isStatic then
      throw new SemanticException(own.token, s"static method ${own.name} in $name cannot redefine instance method ${own.name} inherited from ${parent.name}")
    else if !own.canRedefine(inherited) then
      throw new SemanticException(own.token, s"method ${own.name} in $name does not match the signature of method ${own.name} inherited from ${parent.name}")
    else if own.visibility == Visibility.Private then
      throw new SemanticException(own.token, s"method ${own.name} in $name cannot reduce the visibility of method ${own.name} inherited from ${parent.name}")
  }

  private[compiler] def substitutionFor(definedType: DefinedTypeST, reference: ReferenceType): Option[(String, Type)] =
    (definedType.genericParam, reference.genericArg) match {
      case (Some(param), Some(arg)) => Some((param.lexeme, arg))
      case _ => None
    }

  def instantiatedSupertypes(reference: ReferenceType): List[Type] = {
    val substitution = substitutionFor(this, reference).toList.toMap
    directSupertypes.map(_.substituteType(substitution))
  }

  protected def checkInterfaceImplementation(): Unit = {}

  protected def checkCompatibleInterfaces(interfaces: List[(DefinedTypeST, Option[(String, Type)])]): mutable.Set[(String, Int)] = {
    val required = mutable.LinkedHashMap.empty[(String, Int), (MethodST, DefinedTypeST)]
    val conflicts = mutable.Set.empty[(String, Int)]
    interfaces.foreach { (interface, substitution) =>
      interface.methods.values.foreach { im =>
        val method = im.instantiateMethod(substitution)
        required.get(method.key) match {
          case Some((previous, origin)) if !conflicts.contains(method.key) && !previous.overrideEquivalent(method) =>
            conflicts += method.key
            SymbolTable.instance.logError(new SemanticException(token, s"class $name implements ${origin.name} and ${interface.name}, which declare method ${method.name} with ${method.arity} parameters with different signatures"))
          case Some(_) => ()
          case None => required(method.key) = (method, interface)
        }
      }
    }
    conflicts
  }

  protected def checkImplements(interface: DefinedTypeST, substitution: Option[(String, Type)],
                                skipped: mutable.Set[(String, Int)]): Unit = {
    interface.methods.values.foreach { im =>
      val required = im.instantiateMethod(substitution)
      if !skipped.contains(required.key) && !SymbolTable.instance.attempt(checkImplementation(required, interface)) then
        skipped += required.key
    }
  }

  private def checkImplementation(required: MethodST, interface: DefinedTypeST): Unit = {
    methods.get(required.key) match {
      case None if rejectedMethods.contains(required.key) => ()
      case None => throw new SemanticException(token,
        s"class $name does not implement method ${required.name} of interface ${interface.name}")
      case Some(own) if own.isStatic =>
        throw new SemanticException(errorTokenFor(own),
          s"static ${methodDescription(own)} cannot implement method ${required.name} of interface ${interface.name}")
      case Some(own) if !own.isInheritable =>
        throw new SemanticException(errorTokenFor(own),
          s"private ${methodDescription(own)} cannot implement method ${required.name} of interface ${interface.name}")
      case Some(own) if !own.canRedefine(required) =>
        throw new SemanticException(errorTokenFor(own),
          s"${methodDescription(own)} does not match the signature of method ${required.name} in interface ${interface.name}")
      case Some(_) => ()
    }
  }

  private def errorTokenFor(own: MethodST): Token = {
    if own.declaredIn == this then own.token else token
  }

  private def methodDescription(own: MethodST): String = {
    if own.declaredIn eq this then s"method ${own.name} in $name"
    else s"method ${own.name} inherited by $name from ${own.declaredIn.name}"
  }

  def consolidate(): Unit = {
    if !consolidated then {
      consolidated = true
      val parents = parentReferences.flatMap(r => SymbolTable.instance.findType(r.name).map(p => (p, substitutionFor(p, r))))
      parents.foreach((parent, _) => parent.consolidate())
      if valid && parents.forall((parent, _) => parent.isValid) then {
        inheritFrom(parents)
        checkInterfaceImplementation()
      } else valid = false
    }
  }

  def findMethod(name: String, arity: Int): Option[MethodST] = methods.get((name, arity))

  def findPrivateAttribute(name: String): Option[AttributeST] = None

  def findPrivateMethod(name: String, arity: Int): Option[MethodST] =
    if !valid then None
    else parentTypes().view.filter(_.isValid)
      .flatMap(p => p.methods.get((name, arity)).filterNot(_.isInheritable).orElse(p.findPrivateMethod(name, arity))).headOption

  def allMethods: Iterable[MethodST] = methods.values

  private def isSubtypeOf(other: DefinedTypeST): Boolean =
    other.name == "Object" || SymbolTable.instance.findSupertype(ReferenceType(token, None), other.name).isDefined

  def isDisjointFrom(other: DefinedTypeST): Boolean = {
    if isSubtypeOf(other) || other.isSubtypeOf(this) then false
    else (this, other) match {
      case (_: ClassST, _: ClassST) => true
      case _ => excludes(other) || other.excludes(this)
    }
  }

  private def excludes(other: DefinedTypeST): Boolean = {
    modifier match {
      case TypeModifier.Final => true
      case TypeModifier.Sealed => permittedSubtypes.forall(_.isDisjointFrom(other))
      case _ => false
    }
  }

  private def permittedSubtypes: List[DefinedTypeST] = {
    val subtypes =
      if permitted.nonEmpty then permitted.flatMap(p => SymbolTable.instance.findType(p.name))
      else SymbolTable.instance.allTypes.filter(t => t.directSupertypes.exists(_.name == name)).toList
    subtypes.filter(_.isValid)
  }

  def assignOffsets(): Unit

  def generate(): List[Instruction]
}