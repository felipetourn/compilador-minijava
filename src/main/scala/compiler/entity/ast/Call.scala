package compiler.entity.ast

import compiler.entity.symbolTable.*
import compiler.generation.Instruction
import compiler.generation.Instruction.*
import compiler.semantic.{SemanticException, SymbolTable}

import scala.annotation.tailrec

enum InferenceBound {
  case Exact(variable: String, boundType: Type)
  case Lower(variable: String, boundType: Type)
  case Upper(variable: String, boundType: Type)
}

trait Call extends ASTNode {
  def args: List[Expression]

  def typeArguments: List[Type] = List.empty

  private[ast] var destinationType: Option[Type] = None
  private[ast] var calledUnit: Option[UnitST] = None

  protected def checkArgs(unit: UnitST): Unit = {
    calledUnit = Some(unit)
    args.zip(unit.parameters).foreach { (arg, param) =>
      arg.checkAgainst(param.paramType, token, narrowing = false)(found => s"incompatible types in argument ${param.name} of ${unit.name}: $found does not conform to ${param.paramType.displayName}")
    }
  }

  protected def callsGenericMethod(method: Option[MethodST]): Boolean =
    typeArguments.isEmpty && method.exists(_.generics.nonEmpty)

  protected def checkMethodCall(m: MethodST): ReturnType = {
    val method =
      if m.generics.isEmpty then ignoreTypeArguments(m)
      else if typeArguments.nonEmpty then m.instantiateGenerics(explicitTypeArguments(m))
      else m.instantiateGenerics(inferTypeArguments(m.generics, m.parameters, m.returnType))
    checkArgs(method)
    method.returnType
  }

  private def ignoreTypeArguments(m: MethodST): MethodST = {
    typeArguments.foreach(SymbolTable.instance.checkType)
    m
  }

  private def explicitTypeArguments(m: MethodST): Map[String, Type] = {
    typeArguments.foreach(SymbolTable.instance.checkType)
    if m.generics.length != typeArguments.length then
      throw new SemanticException(token, s"method ${m.name} has ${m.generics.length} type parameters, but ${typeArguments.length} type arguments were given")
    m.generics.map(_.token.lexeme).zip(typeArguments).toMap
  }

  protected def inferTypeArguments(generics: List[GenericType], parameters: List[ParameterST], resultType: ReturnType): Map[String, Type] = {
    val variables = generics.map(_.token.lexeme).toSet
    val relevant = args.zip(parameters).filter((arg, param) => !arg.needsTarget && param.paramType.freeGenerics.exists(variables.contains))
    val (polyArgs, standaloneArgs) = relevant.partition((arg, _) => arg.usesTarget)
    val bounds = standaloneArgs.flatMap((arg, param) => argumentBounds(arg, param, variables)) ++ targetBounds(resultType, variables)
    lazy val polyBounds = polyArgs.flatMap((arg, param) => argumentBounds(arg, param, variables))
    generics.map { g =>
      val name = g.token.lexeme
      name -> resolve(name, bounds).orElse(resolve(name, polyBounds)).getOrElse(throw uninferable())
    }.toMap
  }

  private def argumentBounds(arg: Expression, param: ParameterST, variables: Set[String]): List[InferenceBound] = {
    arg.check() match {
      case argType: Type =>
        (param.paramType, argType) match {
          case (gt: GenericType, _: PrimitiveType) if variables.contains(gt.token.lexeme) => throw primitiveArgument(argType)
          case (gt: GenericType, _) if variables.contains(gt.token.lexeme) => List(InferenceBound.Lower(gt.token.lexeme, argType))
          case (pt: ReferenceType, at: ReferenceType) =>
            SymbolTable.instance.findSupertype(at, pt.name).toList.flatMap(st => unify(pt, st, variables))
          case (pt, at) => unify(pt, at, variables)
        }
      case _ => Nil
    }
  }

  private def targetBounds(resultType: ReturnType, variables: Set[String]): List[InferenceBound] = {
    (resultType, destinationType) match {
      case (_: GenericType, Some(_: PrimitiveType)) => Nil
      case (gt: GenericType, Some(dt)) if variables.contains(gt.token.lexeme) => List(InferenceBound.Upper(gt.token.lexeme, dt))
      case (rt: ReferenceType, Some(dt: ReferenceType)) =>
        SymbolTable.instance.findSupertype(rt, dt.name).toList.flatMap(st => unify(st, dt, variables))
      case (rt: Type, Some(dt)) => unify(rt, dt, variables)
      case _ => Nil
    }
  }

  @tailrec
  private def unify(pattern: Type, actual: Type, variables: Set[String]): List[InferenceBound] = {
    (pattern, actual) match {
      case (gt: GenericType, _: PrimitiveType) if variables.contains(gt.token.lexeme) => throw primitiveArgument(actual)
      case (gt: GenericType, _) if variables.contains(gt.token.lexeme) => List(InferenceBound.Exact(gt.token.lexeme, actual))
      case (p: ReferenceType, a: ReferenceType) if p.name == a.name =>
        (p.genericArg, a.genericArg) match {
          case (Some(pArg), Some(aArg)) => unify(pArg, aArg, variables)
          case _ => Nil
        }
      case (p: ArrayType, a: ArrayType) if p.dims == a.dims => unify(p.base, a.base, variables)
      case _ => Nil
    }
  }

  private def resolve(variable: String, bounds: List[InferenceBound]): Option[Type] = {
    val exacts = bounds.collect { case InferenceBound.Exact(`variable`, t) => t }
    val lowers = bounds.collect { case InferenceBound.Lower(`variable`, t) => t }
    val uppers = bounds.collect { case InferenceBound.Upper(`variable`, t) => t }
    exacts match {
      case exact :: rest =>
        rest.find(e => !e.sameType(exact)).foreach(e => throw incompatibleBounds(exact, e))
        lowers.find(l => !l.conformsTo(exact)).foreach(l => throw incompatibleBounds(exact, l))
        Some(exact)
      case Nil if lowers.nonEmpty => lowers.find(l => lowers.forall(_.conformsTo(l))).orElse(Some(leastUpperBound(lowers, uppers)))
      case Nil if uppers.nonEmpty => uppers.find(u => uppers.forall(u.conformsTo)).orElse(uppers.headOption)
      case Nil => None
    }
  }

  private def leastUpperBound(lowers: List[Type], uppers: List[Type]): Type = {
    val common = supertypes(lowers.head).filter(c => lowers.forall(_.conformsTo(c)))
    val minimal = common.filter(c => common.forall(o => o.sameType(c) || !o.conformsTo(c)))
    minimal.find(m => uppers.forall(m.conformsTo)).orElse(minimal.headOption).getOrElse(ReferenceType.objectType)
  }

  private def supertypes(t: Type): List[Type] = {
    t match {
      case r: ReferenceType =>
        val parents = SymbolTable.instance.findType(r.name).filter(_.isValid).toList.flatMap(_.instantiatedSupertypes(r))
        (r :: parents.flatMap(supertypes)).foldLeft(List.empty[Type])((visited, s) => if visited.exists(_.sameType(s)) then visited else visited :+ s)
      case _ => List(t)
    }
  }

  private def primitiveArgument(t: Type): SemanticException =
    new SemanticException(token, s"cannot infer the type argument of ${token.lexeme}: ${t.displayName} cannot be a type argument")

  private def uninferable(): SemanticException =
    new SemanticException(token, s"cannot infer the type argument of ${token.lexeme}: no target type or argument determines it")

  private def incompatibleBounds(t1: Type, t2: Type): SemanticException =
    new SemanticException(token, s"cannot infer the type argument of ${token.lexeme}: ${t1.displayName} and ${t2.displayName} are incompatible")

  protected def generateStaticCall(m: MethodST): List[Instruction] =
    (if m.returnsValue then List(RMEM(1)) else List.empty) ++ args.flatMap(_.generateCoerced()) ++ List(PUSH_LABEL(m.label), CALL)

  protected def generateInstanceCall(m: MethodST, dynamic: Boolean): List[Instruction] = {
    val resultCell = if m.returnsValue then List(RMEM(1), SWAP) else List.empty
    val invocation = if dynamic then List(DUP, LOADREF(0), LOADREF(m.offset), CALL) else List(PUSH_LABEL(m.label), CALL)
    resultCell ++ swapArguments ++ invocation
  }

  protected def swapArguments: List[Instruction] = args.flatMap(_.generateCoerced() :+ SWAP)

  protected def generateConstructorCall(cst: ConstructorST): List[Instruction] =
    (DUP :: swapArguments) ++ List(PUSH_LABEL(cst.label), CALL)
}
