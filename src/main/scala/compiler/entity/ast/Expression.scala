package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.TokenType.*
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.PrimitiveType.{booleanType, charType, intType}
import compiler.generation.Instruction.{ADD, BF, BT, CALL, CODE, DATA, DIV, DUP, DW, EQ, GE, GT, JUMP, LABEL, LE, LOAD, LOADFP, LOADREF, LOADSP, LT, MOD, MUL, NE, NEG, POP, PUSH, PUSH_LABEL, RET, RMEM, STORE, STOREFP, STOREREF, SUB, SWAP}
import compiler.generation.{ArrayRoutines, FloatRoutines, InstanceOfRoutines, Instruction, LabelGenerator, LambdaRoutines, StringLiterals, StringRoutines}
import compiler.semantic.{SemanticException, SymbolTable}

type ConstantValue = Int | Float | Double | Boolean

sealed abstract class Expression extends ASTNode {
  private[ast] var isCoercedToFloat: Boolean = false

  def check(): ExpressionType

  def isAssignable: Boolean = false

  def isCall: Boolean = false

  def needsTarget: Boolean = false

  def usesTarget: Boolean = needsTarget

  def constantValue: Option[ConstantValue] = None

  def leavesValue: Boolean = this match {
    case p: Primary => p.lastInChain match {
      case c: Call => c.calledUnit match {
        case Some(m: MethodST) => m.returnsValue
        case _ => true
      }
      case _ => true
    }
    case _ => true
  }

  protected def checkOperand(operand: Expression, expectedType: Type): Unit = {
    val operandType = operand.check()
    if !operandType.conformsTo(expectedType) then
      throw new SemanticException(token, s"operator ${token.lexeme} expects ${expectedType.displayName}, but found ${operandType.displayName}")
  }

  protected def numericType(operandType: ExpressionType): PrimitiveType = {
    operandType match {
      case pt: PrimitiveType if pt.isNumeric => pt
      case _ => throw new SemanticException(token, s"operator ${token.lexeme} expects a numeric type, but found ${operandType.displayName}")
    }
  }

  def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean = true)(mismatch: String => String): Unit = {
    val expressionType = check()
    if !expressionType.convertsTo(target) && !(narrowing && narrowsToChar(expressionType, target)) then
      throw new SemanticException(errorToken, mismatch(expressionType.displayName))
    isCoercedToFloat = target.isFloating && expressionType.convertsTo(intType)
  }

  private def narrowsToChar(expressionType: ExpressionType, target: Type): Boolean =
    target.sameType(charType) && fitsInChar(expressionType)

  private[ast] def fitsInChar(expressionType: ExpressionType): Boolean = {
    expressionType.conformsTo(intType) && constantValue.exists {
      case n: Int => n >= 0 && n <= Char.MaxValue
      case _ => false
    }
  }

  def generate(): List[Instruction] = throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")

  final def generateCoerced(): List[Instruction] =
    (isCoercedToFloat, constantValue) match {
      case (true, Some(n: Int)) => List(PUSH(java.lang.Float.floatToIntBits(n.toFloat)))
      case (true, _) => generate() ++ FloatRoutines.fromInt
      case _ => generate()
    }

  protected def constantCode: Option[List[Instruction]] =
    constantValue.map {
      case n: Int => List(PUSH(n))
      case f: Float => List(PUSH(java.lang.Float.floatToIntBits(f)))
      case d: Double => List(PUSH(java.lang.Float.floatToIntBits(d.toFloat)))
      case b: Boolean => List(PUSH(if b then 1 else 0))
    }

  def generateStore(): List[Instruction] = throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")
}

sealed abstract class CompoundExpression extends Expression

sealed abstract class Operand extends CompoundExpression

sealed abstract class Literal extends Operand

sealed abstract class Primary extends Operand, Chainable {
  final override def check(): ExpressionType = {
    continueChain(checkPrimary())
  }

  protected def checkPrimary(): ExpressionType

  protected def isPrimaryAssignable: Boolean = false

  protected def isPrimaryCall: Boolean = false

  protected def primaryUsesTarget: Boolean = false

  final override def generate(): List[Instruction] =
    generatePrimary() ++ chain.toList.flatMap(_.generate())

  protected def generatePrimary(): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")

  override def isAssignable: Boolean = decidedByChain(isPrimaryAssignable, _.isAssignable)

  override def isCall: Boolean = decidedByChain(isPrimaryCall, _.isCall)

  override def usesTarget: Boolean = {
    chain match {
      case None => primaryUsesTarget
      case Some(c) =>
        try {
          c.usesTargetAfter(checkPrimary())
        } catch {
          case _: SemanticException => false
        }
    }
  }

  override def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean)(mismatch: String => String): Unit = {
    lastInChain match {
      case call: Call =>
        call.destinationType = Some(target)
        try {
          super.checkAgainst(target, errorToken, narrowing)(mismatch)
        } finally {
          call.destinationType = None
        }
      case _ => super.checkAgainst(target, errorToken, narrowing)(mismatch)
    }
  }

  final override def generateStore(): List[Instruction] = {
    chain match {
      case None => generatePrimaryStore()
      case Some(c) => generatePrimary() ++ c.generateStore()
    }
  }

  protected def generatePrimaryStore(): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")

  final def generateIncrement(operation: Instruction): List[Instruction] = {
    chain match {
      case None => generatePrimaryIncrement(operation)
      case Some(c) => generatePrimary() ++ c.generateIncrement(operation)
    }
  }

  protected def generatePrimaryIncrement(operation: Instruction): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")
}

case class StringLiteral(token: Token) extends Primary {
  override protected def checkPrimary(): ExpressionType = {
    ReferenceType.stringType
  }

  override protected def generatePrimary(): List[Instruction] =
    List(PUSH_LABEL(StringLiterals.label(token.value.slice(1, token.value.length - 1))), LOADREF(0))
}

case class ThisLiteral(token: Token) extends Primary {
  override protected def checkPrimary(): ExpressionType = {
    if SymbolTable.instance.currentUnit.isStatic then throw new SemanticException(token, "this cannot be used in a static method")
    else if SymbolTable.instance.inSuperArguments then throw new SemanticException(token, "this cannot be used in the arguments of the call to super")
    else ReferenceType(SymbolTable.instance.currentType.token, SymbolTable.instance.currentType.genericParam.map(GenericType(_)))
  }

  override protected def generatePrimary(): List[Instruction] = List(LOAD(3))
}

case class MethodCall(token: Token, args: List[Expression]) extends Primary with Call {

  override protected def isPrimaryCall: Boolean = true

  override protected def primaryUsesTarget: Boolean =
    callsGenericMethod(SymbolTable.instance.currentType.findMethod(token.lexeme, args.length))

  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.currentType.findMethod(token.lexeme, args.length) match {
      case Some(m) =>
        if SymbolTable.instance.currentUnit.isStatic && !m.isStatic then
          throw new SemanticException(token, s"instance method ${m.name} cannot be called from a static method")
        else if SymbolTable.instance.inLambda && !m.isStatic then
          throw new SemanticException(token, s"instance method ${m.name} cannot be called in a lambda")
        else if SymbolTable.instance.inSuperArguments && !m.isStatic then
          throw new SemanticException(token, s"instance method ${m.name} cannot be called in the arguments of the call to super")
        else checkMethodCall(m)
      case None => SymbolTable.instance.currentType.findPrivateMethod(token.lexeme, args.length) match {
        case Some(pm) => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${pm.declaredIn.name}")
        case None => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters is not declared in ${SymbolTable.instance.currentType.name}")
      }
    }
  }

  override protected def generatePrimary(): List[Instruction] = {
    calledUnit match {
      case Some(m: MethodST) =>
        if m.isStatic then generateStaticCall(m)
        else LOAD(3) :: generateInstanceCall(m, m.isInheritable)
      case _ => throw new IllegalStateException(s"call to ${token.lexeme} was not resolved")
    }
  }
}

case class StaticMethodCall(token: Token, classToken: Token, override val typeArguments: List[Type], args: List[Expression]) extends Primary with Call {

  override protected def isPrimaryCall: Boolean = true

  override protected def primaryUsesTarget: Boolean =
    callsGenericMethod(SymbolTable.instance.findType(classToken.lexeme).flatMap(_.findMethod(token.lexeme, args.length)))

  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.findType(classToken.lexeme) match {
      case None => throw new SemanticException(classToken, s"class ${classToken.lexeme} is not declared")
      case Some(_: InterfaceST) => throw new SemanticException(classToken, s"${classToken.lexeme} is not a class")
      case Some(t) =>
        t.findMethod(token.lexeme, args.length) match {
          case None => t.findPrivateMethod(token.lexeme, args.length) match {
            case Some(pm) => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${pm.declaredIn.name}")
            case None => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters is not declared in ${t.name}")
          }
          case Some(m) if !SymbolTable.instance.isAccessible(m.declaredIn, m.visibility) =>
            throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${m.declaredIn.name}")
          case Some(m) =>
            if !m.isStatic then throw new SemanticException(token, s"instance method ${m.name} cannot be called through class ${classToken.lexeme}")
            else checkMethodCall(m)
        }
    }
  }

  override protected def generatePrimary(): List[Instruction] = {
    calledUnit match {
      case Some(m: MethodST) => generateStaticCall(m)
      case _ => throw new IllegalStateException(s"call to ${token.lexeme} was not resolved")
    }
  }
}

case class SuperAccess(token: Token, superToken: Token) extends Primary with SuperReference {
  private val attributeLink = ChainedVar(token)

  override protected def isPrimaryAssignable: Boolean = true

  override protected def checkPrimary(): ExpressionType = {
    val parent = superclass()
    superclassType(parent)
    attributeLink.check(parent)
  }

  override protected def generatePrimary(): List[Instruction] = LOAD(3) :: attributeLink.generate()

  override protected def generatePrimaryStore(): List[Instruction] = LOAD(3) :: attributeLink.generateStore()

  override protected def generatePrimaryIncrement(operation: Instruction): List[Instruction] = LOAD(3) :: attributeLink.generateIncrement(operation)
}

case class SuperMethodCall(token: Token, superToken: Token, override val typeArguments: List[Type], args: List[Expression]) extends Primary with Call with SuperReference {

  override protected def isPrimaryCall: Boolean = true

  override protected def primaryUsesTarget: Boolean = {
    SymbolTable.instance.currentType match {
      case c: ClassST => callsGenericMethod(SymbolTable.instance.findType(c.superclass.name).flatMap(_.findMethod(token.lexeme, args.length)))
      case _ => false
    }
  }

  override protected def checkPrimary(): ExpressionType = {
    val parent = superclass()
    val parentType = superclassType(parent)
    parentType.findMethod(token.lexeme, args.length) match {
      case None => parentType.findPrivateMethod(token.lexeme, args.length) match {
        case Some(m) => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${m.declaredIn.name}")
        case None => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters is not declared in ${parentType.name}")
      }
      case Some(m) if !SymbolTable.instance.isAccessible(m.declaredIn, m.visibility) =>
        throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${m.declaredIn.name}")
      case Some(m) => checkMethodCall(m.instantiateMethod(parentType.substitutionFor(parentType, parent)))
    }
  }

  override protected def generatePrimary(): List[Instruction] = {
    calledUnit match {
      case Some(m: MethodST) =>
        if m.isStatic then generateStaticCall(m)
        else LOAD(3) :: generateInstanceCall(m, false)
      case _ => throw new IllegalStateException(s"call to ${token.lexeme} was not resolved")
    }
  }
}

case class ConstructorCall(createdType: ReferenceType, args: List[Expression]) extends Primary with ObjectCreation {

  override def token: Token = createdType.token

  override protected def isPrimaryCall: Boolean = true

  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.checkType(createdType)
    val c = createdClass()
    checkArgs(createdConstructor(c).instantiateConstructor(c.substitutionFor(c, createdType)))
    createdType
  }

  override protected def generatePrimary(): List[Instruction] = generateCreation()
}

case class PrimitiveLiteral(token: Token) extends Literal {
  override def check(): ExpressionType = {
    token.tokenType match {
      case INTEGER => PrimitiveType.intType
      case FLOAT =>
        checkFloatingRange(token.lexeme.toFloat.toDouble)
        PrimitiveType.floatType
      case DOUBLE =>
        checkFloatingRange(token.lexeme.toDouble)
        PrimitiveType.doubleType
      case CHAR => PrimitiveType.charType
      case KW_TRUE | KW_FALSE => PrimitiveType.booleanType
      case _ => throw new IllegalStateException(s"${token.tokenType}")
    }
  }

  override def constantValue: Option[ConstantValue] = {
    token.tokenType match {
      case INTEGER => token.lexeme.toIntOption
      case CHAR => token.value.slice(1, token.value.length - 1) match {
        case c if c.length == 1 => Some(c.head.toInt)
        case _ => None
      }
      case FLOAT => Some(token.lexeme.toFloat)
      case DOUBLE => Some(token.lexeme.toDouble)
      case KW_TRUE => Some(true)
      case KW_FALSE => Some(false)
      case _ => None
    }
  }

  private def checkFloatingRange(value: Double): Unit = {
    if value.isInfinite then throw new SemanticException(token, "floating-point number too large")
    if value == 0 && token.lexeme.takeWhile(c => c != 'e' && c != 'E').exists(c => c >= '1' && c <= '9') then
      throw new SemanticException(token, "floating-point number too small")
  }

  override def generate(): List[Instruction] =
    constantCode.getOrElse(throw new IllegalStateException(s"generation of literal ${token.lexeme} is not implemented"))
}

case class NullLiteral(token: Token) extends Literal {
  override def check(): ExpressionType = NullType(token)

  override def generate(): List[Instruction] = List(PUSH(0))
}

case class VarAccess(token: Token) extends Primary {
  private[ast] var variable: Option[VariableST] = None

  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.findVariable(token.lexeme) match {
      case None => SymbolTable.instance.currentType.findPrivateAttribute(token.lexeme) match {
        case Some(a) => throw new SemanticException(token, s"attribute ${token.lexeme} has private access in ${a.declaredIn.name}")
        case None => throw new SemanticException(token, s"variable ${token.lexeme} is not declared")
      }
      case Some(_: AttributeST) if SymbolTable.instance.isForwardReference(token.lexeme) =>
        throw new SemanticException(token, s"illegal forward reference to attribute ${token.lexeme}")
      case Some(_: AttributeST) if SymbolTable.instance.currentUnit.isStatic =>
        throw new SemanticException(token, s"attribute ${token.lexeme} cannot be used in a static method")
      case Some(_: AttributeST) if SymbolTable.instance.inLambda =>
        throw new SemanticException(token, s"attribute ${token.lexeme} cannot be used in a lambda")
      case Some(_: AttributeST) if SymbolTable.instance.inSuperArguments =>
        throw new SemanticException(token, s"attribute ${token.lexeme} cannot be used in the arguments of the call to super")
      case Some(_) if SymbolTable.instance.isCaptured(token.lexeme) =>
        throw new SemanticException(token, s"variable ${token.lexeme} cannot be captured by a lambda")
      case Some(v) =>
        variable = Some(v)
        v.variableType
    }
  }

  override protected def isPrimaryAssignable: Boolean = true

  override protected def generatePrimary(): List[Instruction] = {
    variable match {
      case Some(a: AttributeST) => List(LOAD(3), LOADREF(a.offset))
      case Some(p: ParameterST) => List(LOAD(p.offset))
      case Some(l: LocalVariableST) => List(LOAD(l.offset))
      case _ => throw new IllegalStateException(s"variable ${token.lexeme} was not resolved")
    }
  }

  override protected def generatePrimaryStore(): List[Instruction] = {
    variable match {
      case Some(a: AttributeST) => List(LOAD(3), SWAP, STOREREF(a.offset))
      case Some(p: ParameterST) => List(STORE(p.offset))
      case Some(l: LocalVariableST) => List(STORE(l.offset))
      case _ => throw new IllegalStateException(s"variable ${token.lexeme} was not resolved")
    }
  }

  override protected def generatePrimaryIncrement(operation: Instruction): List[Instruction] = {
    variable match {
      case Some(a: AttributeST) => LOAD(3) :: PostfixIncrement.onReference(a.offset, operation)
      case Some(p: ParameterST) => List(LOAD(p.offset), DUP, PUSH(1), operation, STORE(p.offset))
      case Some(l: LocalVariableST) => List(LOAD(l.offset), DUP, PUSH(1), operation, STORE(l.offset))
      case _ => throw new IllegalStateException(s"variable ${token.lexeme} was not resolved")
    }
  }
}

case class ArrayInitializer(token: Token, baseType: Type, dims: Int, elements: List[Expression]) extends Primary with ArrayInitialization {

  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.checkType(baseType)
    val arrayType = ArrayType.withDims(baseType, dims)
    checkElements(arrayType)
    arrayType
  }

  override protected def generatePrimary(): List[Instruction] = generateElements()
}

case class NestedInitializer(token: Token, elements: List[Expression]) extends Expression with ArrayInitialization {

  override def check(): ExpressionType = {
    throw new IllegalStateException("nested array initializer checked without a target type")
  }

  override def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean)(mismatch: String => String): Unit = {
    target match {
      case _: ArrayType => checkElements(target)
      case _ => throw new SemanticException(errorToken, mismatch("array initializer"))
    }
  }

  override def generate(): List[Instruction] = generateElements()
}

case class ParenthesizedExpression(token: Token, expression: Expression) extends Primary {
  override protected def checkPrimary(): ExpressionType = {
    expression.check()
  }

  override def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean)(mismatch: String => String): Unit = {
    chain match {
      case None => expression.checkAgainst(target, errorToken, narrowing)(mismatch)
      case Some(_) => super.checkAgainst(target, errorToken, narrowing)(mismatch)
    }
  }

  override def isAssignable: Boolean = false

  override def isCall: Boolean = false

  override def needsTarget: Boolean = chain.isEmpty && expression.needsTarget

  override def constantValue: Option[ConstantValue] = if chain.isEmpty then expression.constantValue else None

  override protected def primaryUsesTarget: Boolean = expression.usesTarget

  override protected def generatePrimary(): List[Instruction] = expression.generateCoerced()
}

case class BinaryExpression(token: Token, left: CompoundExpression, right: CompoundExpression) extends CompoundExpression {
  private[ast] var isConcatenation: Boolean = false
  private[ast] var leftOperandType: Option[ExpressionType] = None
  private[ast] var rightOperandType: Option[ExpressionType] = None
  private[ast] var isFloatOperation: Boolean = false

  override def check(): ExpressionType = {
    token.tokenType match {
      case PLUS | MINUS | TIMES | DIVIDE | MODULE =>
        val leftType = left.check()
        val rightType = right.check()
        if token.tokenType == PLUS && (isString(leftType) || isString(rightType)) then {
          isConcatenation = true
          leftOperandType = Some(leftType)
          rightOperandType = Some(rightType)
          concatenation(leftType, rightType)
        } else promoteOperands(numericType(leftType), numericType(rightType))
      case LESS | LESS_EQUAL | GREATER | GREATER_EQUAL =>
        promoteOperands(numericType(left.check()), numericType(right.check()))
        booleanType
      case AND | OR =>
        checkOperand(left, booleanType)
        checkOperand(right, booleanType)
        booleanType
      case EQUAL_EQUAL | NOT_EQUAL =>
        val leftType = left.check()
        val rightType = right.check()
        (leftType, rightType) match {
          case (_: NullType, _: NullType) => booleanType
          case (lt: PrimitiveType, rt: PrimitiveType) if lt.isNumeric && rt.isNumeric =>
            promoteOperands(lt, rt)
            booleanType
          case (lt: Type, rt) if rt.conformsTo(lt) => booleanType
          case (lt, rt: Type) if lt.conformsTo(rt) => booleanType
          case _ =>
            throw new SemanticException(token, s"operator ${token.lexeme} cannot compare ${leftType.displayName} and ${rightType.displayName}")
        }
      case _ => throw new IllegalStateException(s"unexpected binary operator ${token.tokenType}")
    }
  }

  private def promoteOperands(leftType: PrimitiveType, rightType: PrimitiveType): PrimitiveType = {
    val promotedType = PrimitiveType.promote(leftType, rightType)
    isFloatOperation = promotedType.isFloating
    left.isCoercedToFloat = isFloatOperation && leftType.convertsTo(intType)
    right.isCoercedToFloat = isFloatOperation && rightType.convertsTo(intType)
    promotedType
  }

  private def floatOperation: List[Instruction] =
    token.tokenType match {
      case PLUS => FloatRoutines.addition
      case MINUS => FloatRoutines.negation ++ FloatRoutines.addition
      case TIMES => FloatRoutines.multiplication
      case DIVIDE => FloatRoutines.division
      case MODULE => FloatRoutines.remainder
      case LESS => FloatRoutines.comparison ++ List(PUSH(0), LT)
      case LESS_EQUAL => FloatRoutines.comparison ++ List(PUSH(0), LE)
      case GREATER => (SWAP :: FloatRoutines.comparison) ++ List(PUSH(0), LT)
      case GREATER_EQUAL => (SWAP :: FloatRoutines.comparison) ++ List(PUSH(0), LE)
      case EQUAL_EQUAL => FloatRoutines.comparison ++ List(PUSH(0), EQ)
      case NOT_EQUAL => FloatRoutines.comparison ++ List(PUSH(0), NE)
      case _ => throw new IllegalStateException(s"generation of float operator ${token.lexeme} is not implemented")
    }

  private def operation: Instruction =
    token.tokenType match {
      case PLUS if !isConcatenation => ADD
      case MINUS => SUB
      case TIMES => MUL
      case DIVIDE => DIV
      case MODULE => MOD
      case LESS => LT
      case LESS_EQUAL => LE
      case GREATER => GT
      case GREATER_EQUAL => GE
      case EQUAL_EQUAL => EQ
      case NOT_EQUAL => NE
      case _ => throw new IllegalStateException(s"generation of operator ${token.lexeme} is not implemented")
    }

  private def shortCircuit(jump: String => Instruction): List[Instruction] = {
    val end = LabelGenerator.newLabel("endlogic")
    left.generate() ++ List(DUP, jump(end), POP) ++ right.generate() ++ List(LABEL(end))
  }

  override def generate(): List[Instruction] = constantCode.getOrElse {
    (token.tokenType, left.constantValue) match {
      case (AND, Some(false)) | (OR, Some(true)) => left.generate()
      case (AND, Some(true)) | (OR, Some(false)) => right.generate()
      case (AND, _) => shortCircuit(BF(_))
      case (OR, _) => shortCircuit(BT(_))
      case _ if isConcatenation =>
        (RMEM(1) :: concatenationOperand(left, leftOperandType)) ++ concatenationOperand(right, rightOperandType) ++ List(PUSH_LABEL(StringRoutines.concatenationLabel), CALL)
      case _ if isFloatOperation => left.generateCoerced() ++ right.generateCoerced() ++ floatOperation
      case _ => left.generate() ++ right.generate() :+ operation
    }
  }

  private def concatenationOperand(operand: CompoundExpression, operandType: Option[ExpressionType]): List[Instruction] = {
    val handler = operandType match {
      case Some(t: Type) if t.sameType(charType) => StringRoutines.charOperand
      case Some(t: Type) if t.sameType(intType) => StringRoutines.intOperand
      case _ => StringRoutines.stringOperand
    }
    operand.generate() :+ PUSH_LABEL(handler)
  }

  private def isString(operandType: ExpressionType): Boolean = operandType match {
    case t: Type => t.sameType(ReferenceType.stringType)
    case _ => false
  }

  private def concatenation(leftType: ExpressionType, rightType: ExpressionType): Type = {
    List(leftType, rightType).find(t => !t.conformsTo(ReferenceType.stringType) && !t.conformsTo(intType) && !t.conformsTo(charType)) match {
      case Some(other) => throw new SemanticException(token, s"operator + cannot concatenate a String and ${other.displayName}")
      case None => ReferenceType.stringType
    }
  }

  override def constantValue: Option[ConstantValue] = {
    (left.constantValue, right.constantValue) match {
      case (Some(l: Boolean), Some(r: Boolean)) => token.tokenType match {
        case AND => Some(l && r)
        case OR => Some(l || r)
        case EQUAL_EQUAL => Some(l == r)
        case NOT_EQUAL => Some(l != r)
        case _ => None
      }
      case (Some(l), Some(r)) => (asDouble(l), asDouble(r)) match {
        case (Some(x), Some(y)) => token.tokenType match {
          case LESS => Some(x < y)
          case LESS_EQUAL => Some(x <= y)
          case GREATER => Some(x > y)
          case GREATER_EQUAL => Some(x >= y)
          case EQUAL_EQUAL => Some(x == y)
          case NOT_EQUAL => Some(x != y)
          case _ => arithmetic(l, r, x, y)
        }
        case _ => None
      }
      case _ => None
    }
  }

  private def asDouble(value: ConstantValue): Option[Double] = {
    value match {
      case n: Int => Some(n.toDouble)
      case f: Float => Some(f.toDouble)
      case d: Double => Some(d)
      case _: Boolean => None
    }
  }

  private def arithmetic(l: ConstantValue, r: ConstantValue, x: Double, y: Double): Option[ConstantValue] = {
    (l, r) match {
      case (a: Int, b: Int) => token.tokenType match {
        case PLUS => Some(a + b)
        case MINUS => Some(a - b)
        case TIMES => Some(a * b)
        case DIVIDE if b != 0 => Some(a / b)
        case MODULE if b != 0 => Some(a % b)
        case _ => None
      }
      case (_: Double, _) | (_, _: Double) => floating(x, y)
      case _ => floating(x.toFloat, y.toFloat)
    }
  }

  private def floating(a: Double, b: Double): Option[ConstantValue] = {
    token.tokenType match {
      case PLUS => Some(a + b)
      case MINUS => Some(a - b)
      case TIMES => Some(a * b)
      case DIVIDE => Some(a / b)
      case MODULE => Some(a % b)
      case _ => None
    }
  }

  private def floating(a: Float, b: Float): Option[ConstantValue] = {
    token.tokenType match {
      case PLUS => Some(a + b)
      case MINUS => Some(a - b)
      case TIMES => Some(a * b)
      case DIVIDE => Some(a / b)
      case MODULE => Some(a % b)
      case _ => None
    }
  }
}

case class InstanceOf(token: Token, left: CompoundExpression, typeToken: Token) extends CompoundExpression {
  private[ast] var knownSubtype: Boolean = false

  override def check(): ExpressionType = {
    val leftType = left.check() match {
      case t@(_: PrimitiveType | _: VoidType) =>
        throw new SemanticException(token, s"operator instanceof expects a reference, but found ${t.displayName}")
      case t => t
    }
    val testedType = SymbolTable.instance.findType(typeToken.lexeme) match {
      case Some(t) =>
        if t.genericParam.isDefined then
          throw new SemanticException(typeToken, s"type ${typeToken.lexeme} is generic and cannot be used in instanceof")
        else t
      case None => throw new SemanticException(typeToken, s"type ${typeToken.lexeme} used in ${SymbolTable.instance.currentType.name} is not declared")
    }
    leftType match {
      case _: ArrayType if testedType.name != "Object" =>
        throw new SemanticException(token, s"incompatible types in instanceof: ${leftType.displayName} cannot be converted to ${typeToken.lexeme}")
      case t: ReferenceType if SymbolTable.instance.findType(t.name).exists(_.isDisjointFrom(testedType)) =>
        throw new SemanticException(token, s"incompatible types in instanceof: ${leftType.displayName} cannot be converted to ${typeToken.lexeme}")
      case _ => ()
    }
    knownSubtype = testedType.name == "Object" || (leftType match {
      case rt: ReferenceType => SymbolTable.instance.findSupertype(rt, testedType.name).isDefined
      case _ => false
    })
    booleanType
  }

  override def generate(): List[Instruction] =
    if knownSubtype then left.generate() ++ List(PUSH(0), NE)
    else (RMEM(1) :: left.generate()) ++ List(PUSH_LABEL(InstanceOfRoutines.label(typeToken.lexeme)), CALL)
}

case class UnaryExpression(token: Token, operand: CompoundExpression) extends CompoundExpression {
  private[ast] var isFloating: Boolean = false

  override def check(): ExpressionType = {
    token.tokenType match {
      case PLUS | MINUS =>
        val operandType = PrimitiveType.promote(numericType(operand.check()), intType)
        isFloating = operandType.isFloating
        operandType
      case NOT =>
        checkOperand(operand, booleanType)
        booleanType
      case _ => throw new IllegalStateException(s"unexpected unary operator ${token.tokenType}")
    }
  }

  override def constantValue: Option[ConstantValue] = {
    (token.tokenType, operand.constantValue) match {
      case (PLUS, Some(_: Boolean)) => None
      case (PLUS, value) => value
      case (MINUS, Some(n: Int)) => Some(-n)
      case (MINUS, Some(f: Float)) => Some(-f)
      case (MINUS, Some(d: Double)) => Some(-d)
      case (NOT, Some(b: Boolean)) => Some(!b)
      case _ => None
    }
  }

  override def generate(): List[Instruction] = {
    val operation = token.tokenType match {
      case PLUS => List.empty
      case MINUS if isFloating => FloatRoutines.negation
      case MINUS => List(NEG)
      case NOT => List(Instruction.NOT)
      case _ => throw new IllegalStateException(s"generation of unary operator ${token.lexeme} is not implemented")
    }
    constantCode.getOrElse(operand.generate() ++ operation)
  }
}

case class PostfixExpression(token: Token, operand: Primary) extends CompoundExpression {
  override def check(): ExpressionType = {
    checkOperand(operand, intType)
    if !operand.isAssignable then throw new SemanticException(token, s"operator ${token.lexeme} requires an assignable operand")
    intType
  }

  override def isCall: Boolean = true

  override def generate(): List[Instruction] = {
    val operation = token.tokenType match {
      case INCREMENT => ADD
      case DECREMENT => SUB
      case _ => throw new IllegalStateException(s"generation of postfix operator ${token.lexeme} is not implemented")
    }
    operand.generateIncrement(operation)
  }
}

case class Assignment(token: Token, left: CompoundExpression, right: Expression) extends Expression {
  override def check(): ExpressionType = {
    val leftType = left.check()
    if !left.isAssignable then throw new SemanticException(token, "left side of the assignment is not assignable")
    leftType match {
      case lt: Type =>
        right.checkAgainst(lt, token)(found => s"incompatible types in assignment: $found does not conform to ${lt.displayName}")
        lt
      case other => throw new IllegalStateException(s"assignable expression of type $other")
    }
  }

  override def generate(): List[Instruction] = (right.generateCoerced() :+ DUP) ++ left.generateStore()
}

case class ArrayCreation(token: Token, baseType: Type, sizes: List[Expression]) extends Primary {
  override protected def checkPrimary(): ExpressionType = {
    SymbolTable.instance.checkType(baseType)
    sizes.foreach { s =>
      val sizeType = s.check()
      if !sizeType.convertsTo(intType) then
        throw new SemanticException(token, s"array size must be int, but found ${sizeType.displayName}")
    }
    ArrayType.withDims(baseType, sizes.length)
  }

  override protected def generatePrimary(): List[Instruction] = {
    sizes match {
      case List(size) => (RMEM(1) :: size.generate()) ++ List(PUSH_LABEL(ArrayRoutines.createLabel), CALL)
      case _ =>
        val sizesArray = List(RMEM(1), RMEM(1), PUSH(sizes.length), PUSH_LABEL(ArrayRoutines.createLabel), CALL)
        val sizesStore = sizes.zipWithIndex.flatMap((s, i) => (DUP :: s.generate()) :+ STOREREF(i + 2))
        sizesArray ++ sizesStore ++ List(PUSH_LABEL(ArrayRoutines.createWithDims), CALL)
    }
  }
}

case class DiamondCreation(token: Token, args: List[Expression]) extends Primary with ObjectCreation {

  override protected def isPrimaryCall: Boolean = true

  override protected def primaryUsesTarget: Boolean = true

  override protected def checkPrimary(): ExpressionType = {
    val c = createdClass()
    val alpha = c.genericParam match {
      case None => throw new SemanticException(token, s"type ${token.lexeme} is not generic and cannot be instantiated with <>")
      case Some(gp) => GenericType(gp.copy(lexeme = s"${gp.lexeme}'"))
    }
    val constructor = createdConstructor(c)
    val pattern = ReferenceType(token, Some(alpha))
    val inferred = inferTypeArguments(List(alpha), constructor.instantiateConstructor(c.substitutionFor(c, pattern)).parameters, pattern)
    val createdType = ReferenceType(token, Some(inferred(alpha.token.lexeme)))
    checkArgs(constructor.instantiateConstructor(c.substitutionFor(c, createdType)))
    createdType
  }

  override protected def generatePrimary(): List[Instruction] = generateCreation()
}

case class TernaryExpression(token: Token, condition: Expression, thenExpression: Expression, elseExpression: Expression) extends Expression {
  private[ast] var branchesType: Option[PrimitiveType] = None

  override def check(): ExpressionType = {
    checkTernaryCondition()
    val thenType = thenExpression.check()
    val elseType = elseExpression.check()
    (thenType, elseType) match {
      case (_: VoidType, _) | (_, _: VoidType) =>
        throw new SemanticException(token, "branches of ternary operator cannot be void")
      case (_: NullType, _: NullType) => thenType
      case (t: PrimitiveType, e: PrimitiveType) if t.isNumeric && e.isNumeric => numericBranches(t, e)
      case (_, target: Type) if thenType.conformsTo(target) => target
      case (target: Type, _) if elseType.conformsTo(target) => target
      case _ =>
        throw new SemanticException(token, s"incompatible types in ternary operator: ${thenType.displayName} and ${elseType.displayName}")
    }
  }

  override def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean)(mismatch: String => String): Unit = {
    if usesTarget then {
      checkTernaryCondition()
      thenExpression.checkAgainst(target, errorToken, narrowing)(mismatch)
      elseExpression.checkAgainst(target, errorToken, narrowing)(mismatch)
    } else super.checkAgainst(target, errorToken, narrowing)(mismatch)
  }

  override def needsTarget: Boolean = thenExpression.needsTarget || elseExpression.needsTarget

  private def numericBranches(thenType: PrimitiveType, elseType: PrimitiveType): PrimitiveType = {
    val resultType =
      if thenType.sameType(elseType) then thenType
      else if thenType.sameType(charType) && elseExpression.fitsInChar(elseType) then charType
      else if elseType.sameType(charType) && thenExpression.fitsInChar(thenType) then charType
      else PrimitiveType.promote(thenType, elseType)
    thenExpression.isCoercedToFloat = resultType.isFloating && thenType.convertsTo(intType)
    elseExpression.isCoercedToFloat = resultType.isFloating && elseType.convertsTo(intType)
    branchesType = Some(resultType)
    resultType
  }

  override def usesTarget: Boolean = thenExpression.usesTarget || elseExpression.usesTarget

  override def constantValue: Option[ConstantValue] = {
    (condition.constantValue, thenExpression.constantValue, elseExpression.constantValue) match {
      case (Some(c: Boolean), Some(t), Some(e)) => Some(promoted(if c then t else e))
      case _ => None
    }
  }

  private def promoted(value: ConstantValue): ConstantValue =
    (value, branchesType) match {
      case (n: Int, Some(t)) if t.sameType(PrimitiveType.doubleType) => n.toDouble
      case (f: Float, Some(t)) if t.sameType(PrimitiveType.doubleType) => f.toDouble
      case (n: Int, Some(t)) if t.isFloating => n.toFloat
      case _ => value
    }

  private def checkTernaryCondition(): Unit = {
    val conditionType = condition.check()
    if !conditionType.conformsTo(booleanType) then
      throw new SemanticException(token, s"condition of ternary operator must be boolean, but found ${conditionType.displayName}")
  }

  override def generate(): List[Instruction] = {
    condition.constantValue match {
      case Some(true) => thenExpression.generateCoerced()
      case Some(false) => elseExpression.generateCoerced()
      case _ =>
        val elseStart = LabelGenerator.newLabel("ternaryelse")
        val end = LabelGenerator.newLabel("endternary")
        condition.generate() ++ List(BF(elseStart)) ++ thenExpression.generateCoerced() ++ List(JUMP(end), LABEL(elseStart)) ++
          elseExpression.generateCoerced() ++ List(LABEL(end))
    }
  }
}

case class Lambda(token: Token, parameters: List[Token], body: Expression) extends Expression {
  private[ast] var functionalMethod: Option[MethodST] = None
  private[ast] var lambdaParameters: List[LocalVariableST] = List.empty
  private[ast] var functionalType: Option[Type] = None
  private val runtimeName: String = "Lambda"

  override def needsTarget: Boolean = true

  override def check(): ExpressionType = {
    throw new SemanticException(token, "lambda expression requires a functional interface as target type")
  }

  override def checkAgainst(target: Type, errorToken: Token, narrowing: Boolean)(mismatch: String => String): Unit = {
    SymbolTable.instance.functionalMethod(target) match {
      case Some(m) if m.arity == parameters.length =>
        val lambdaParams = parameters.zip(m.parameters).map((parameterToken, parameterST) =>
          new LocalVariableST(parameterToken, parameterST.paramType)
        )
        lambdaParams.zipWithIndex.foreach((p, i) => p.offset = m.arity + 3 - i)
        functionalMethod = Some(m)
        functionalType = Some(target)
        lambdaParameters = lambdaParams
        SymbolTable.instance.openLambdaScope(lambdaParams)
        try {
          checkBody(m)
        } finally {
          SymbolTable.instance.closeLambdaScope()
        }
      case _ => throw new SemanticException(errorToken, mismatch(s"lambda with ${parameters.length} parameters"))
    }
  }

  private def checkBody(m: MethodST): Unit = {
    m.returnType match {
      case t: Type => body.checkAgainst(t, token)(found => s"incompatible types in lambda body: $found does not conform to ${t.displayName}")
      case _: VoidType =>
        body.check()
        body match {
          case _: Assignment => ()
          case b if b.isCall => ()
          case _ => throw new SemanticException(token, s"body of lambda must be a method call, an object creation, an assignment or ++/-- because ${m.name} is void")
        }
    }
  }

  override def generate(): List[Instruction] = {
    val m = functionalMethod.getOrElse(throw new IllegalStateException("lambda was not checked against a functional interface"))
    val base = "$_" + LabelGenerator.newLabel("lambda")
    val routineLabel = s"lblMet$base"
    val objectLabel = s"lblObj$base"
    val bodyCode =
      if m.returnsValue then body.generateCoerced() :+ STORE(m.arity + 4)
      else if body.leavesValue then body.generate() :+ POP
      else body.generate()
    val routine = List(LABEL(routineLabel), LOADFP, LOADSP, STOREFP) ++ bodyCode ++ List(STOREFP, RET(m.arity + 1))
    val virtualTable = List.tabulate(m.offset + 1)(i => if i == 0 then objectToStringLabel else if i == m.offset then routineLabel else "0")
    val data = List(DATA, DW(ClassST.nameLabel(base), List(runtimeName.length.toString, s"\"$runtimeName\"")),
      DW(ClassST.namePointerLabel(base), List(ClassST.nameLabel(base))), DW(ClassST.vtLabel(base), virtualTable), DW(objectLabel, List(ClassST.vtLabel(base))), CODE)
    LambdaRoutines.add(data ++ routine)
    functionalType.foreach(t => InstanceOfRoutines.addLambda(t, ClassST.vtLabel(base)))
    List(PUSH_LABEL(objectLabel))
  }

  private def objectToStringLabel: String =
    SymbolTable.instance.findType("Object").flatMap(_.findMethod("toString", 0)).map(_.label)
      .getOrElse(throw new IllegalStateException("method toString of Object is not declared"))
}
