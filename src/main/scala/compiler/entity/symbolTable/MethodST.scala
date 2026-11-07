package compiler.entity.symbolTable

import compiler.entity.Token
import compiler.entity.symbolTable.Visibility.Public
import compiler.generation.LabelGenerator.encodeName
import compiler.generation.{Instruction, PredefinedRoutines}
import compiler.semantic.SemanticException

class MethodST(
                token: Token,
                val returnType: ReturnType,
                parameters: List[ParameterST],
                val declaredIn: DefinedTypeST,
                visibility: Visibility = Public,
                val generics: List[GenericType] = List.empty[GenericType],
                override val isStatic: Boolean = false,
                val isFinal: Boolean = false,
                originalMethod: Option[MethodST] = None
              ) extends UnitST(token, parameters, visibility) {

  private var assignedOffset: Int = 0

  def key: Selector = (name, arity)

  def returnsValue: Boolean = returnType match {
    case _: VoidType => false
    case _: Type => true
  }

  override def label: String = s"lblMet${encodeName(name)}_$arity@${encodeName(declaredIn.name)}"

  override protected def predefinedBody: List[Instruction] = PredefinedRoutines.bodies.getOrElse((declaredIn.name, name), List.empty)

  override def declaredTypes: List[ReturnType] = returnType :: super.declaredTypes

  override def genericNames: Set[String] = generics.map(_.token.lexeme).toSet

  def original: MethodST = originalMethod.getOrElse(this)

  def offset: Int = original.assignedOffset

  def offset_=(value: Int): Unit = original.assignedOffset = value

  def checkRepeatedGenerics(): Unit = {
    generics.foldLeft(Set.empty[String]) { (visited, g) =>
      if visited.contains(g.token.lexeme) then
        throw new SemanticException(g.token, s"type parameter ${g.token.lexeme} is repeated in $name")
      else
        visited + g.token.lexeme
    }
  }

  def instantiateMethod(substitution: Option[(String, Type)]): MethodST = {
    substitution match {
      case Some((param, arg)) if !genericNames.contains(param) => avoiding(arg.freeGenerics).substitute(Map(param -> arg))
      case _ => this
    }
  }

  def instantiateGenerics(arguments: Map[String, Type]): MethodST = {
    val instantiated = substitute(arguments)
    new MethodST(token, instantiated.returnType, instantiated.parameters, declaredIn, visibility, Nil, isStatic, isFinal, Some(original))
  }

  private def avoiding(names: Set[String]): MethodST = {
    if generics.forall(g => !names.contains(g.token.lexeme)) then this
    else {
      val fresh = generics.map(g => if names.contains(g.token.lexeme) then GenericType(g.token.copy(lexeme = s"${g.token.lexeme}'")) else g)
      val renamed = substitute(generics.map(_.token.lexeme).zip(fresh).toMap)
      new MethodST(token, renamed.returnType, renamed.parameters, declaredIn, visibility, fresh, isStatic, isFinal, Some(original))
    }
  }

  private def substitute(substitution: Map[String, Type]): MethodST = {
    val newReturnType = returnType match {
      case t: Type => t.substituteType(substitution)
      case v: VoidType => v
    }
    val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.substituteType(substitution)))
    new MethodST(token, newReturnType, newParams, declaredIn, visibility, generics, isStatic, isFinal, Some(original))
  }

  private def erased: MethodST = {
    val newReturnType = returnType match {
      case t: Type => t.erasure
      case v: VoidType => v
    }
    val newParams = parameters.map(p => new ParameterST(p.token, p.paramType.erasure))
    new MethodST(token, newReturnType, newParams, declaredIn, visibility, Nil, isStatic, isFinal, Some(original))
  }

  private def sameSignature(other: MethodST): Boolean = {
    other.generics.length == generics.length && {
      val renamed = other.substitute(other.generics.map(_.token.lexeme).zip(generics).toMap)
      renamed.returnType.sameType(returnType) && renamed.arity == arity &&
        renamed.parameters.zip(parameters).forall((p1, p2) => p1.paramType.sameType(p2.paramType))
    }
  }

  def canRedefine(inherited: MethodST): Boolean =
    sameSignature(inherited) || (generics.isEmpty && inherited.generics.nonEmpty && sameSignature(inherited.erased))

  def overrideEquivalent(other: MethodST): Boolean =
    canRedefine(other) || other.canRedefine(this)
}
