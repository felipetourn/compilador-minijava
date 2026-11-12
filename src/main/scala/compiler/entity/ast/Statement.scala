package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.*
import compiler.generation.Instruction.{BF, BT, CALL, DUP, FMEM, JUMP, LABEL, LOAD, LOADREF, POP, PUSH, RMEM, STORE}
import compiler.generation.{Instruction, LabelGenerator}
import compiler.semantic.{SemanticException, SymbolTable}

import scala.compiletime.uninitialized

sealed abstract class Statement extends ASTNode {
  def check(): Unit

  def checkAsBody(): Unit = check()

  def completesNormally: Boolean = true

  protected def unreachable(statement: Statement): SemanticException =
    new SemanticException(statement.token, "unreachable statement")

  protected def checkCondition(condition: Expression): Unit = {
    val conditionType = condition.check()
    if !conditionType.conformsTo(PrimitiveType.booleanType) then
      throw new SemanticException(token, s"condition of ${token.lexeme} must be boolean, but found ${conditionType.displayName}")
  }

  def generate(): List[Instruction] = throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")
}

case class Block(token: Token, statements: List[Statement], closeToken: Token) extends Statement {
  private[ast] var declaredLocals: Int = 0

  override def check(): Unit = {
    SymbolTable.instance.openScope()
    val unreachableStatement = firstUnreachable
    statements.foreach { s =>
      if unreachableStatement.exists(_ eq s) then SymbolTable.instance.logError(unreachable(s))
      SymbolTable.instance.attempt(s.check())
    }
    declaredLocals = SymbolTable.instance.closeScope()
  }

  override def completesNormally: Boolean = statements.forall(_.completesNormally)

  private def firstUnreachable: Option[Statement] =
    statements.zip(statements.scanLeft(true)(_ && _.completesNormally)).collectFirst { case (s, false) => s }

  override def generate(): List[Instruction] =
    statements.flatMap(_.generate()) :+ FMEM(declaredLocals)
}

case class EmptyStatement(token: Token) extends Statement {
  override def check(): Unit = {}

  override def generate(): List[Instruction] = List.empty
}

case class ReturnStatement(token: Token, expression: Option[Expression]) extends Statement {
  private[ast] var aliveLocals: Int = 0
  private[ast] var unit: UnitST = uninitialized

  override def check(): Unit = {
    aliveLocals = SymbolTable.instance.localVariablesAlive
    unit = SymbolTable.instance.currentUnit
    (unit, expression) match {
      case (c: ConstructorST, Some(_)) => throw new SemanticException(token, s"constructor ${c.name} cannot return a value")
      case (_: ConstructorST, None) => ()
      case (m: MethodST, None) => m.returnType match {
        case _: VoidType => ()
        case t: Type => throw new SemanticException(token, s"method ${m.name} must return a value of type ${t.displayName}")
      }
      case (m: MethodST, Some(e)) => m.returnType match {
        case _: VoidType => throw new SemanticException(token, s"void method ${m.name} cannot return a value")
        case t: Type =>
          e.checkAgainst(t, token)(found => s"incompatible types in return: $found does not conform to ${t.displayName}")
      }
      case (other, _) => throw new IllegalStateException(s"unexpected unit ${other.name} in return statement")
    }
  }

  override def completesNormally: Boolean = false

  override def generate(): List[Instruction] = {
    val value = expression match {
      case Some(e) => e.generateCoerced() :+ STORE(unit.returnCellOffset)
      case None => List.empty
    }
    value ++ (FMEM(aliveLocals) :: unit.returnSequence)
  }
}

case class AssignmentStatement(token: Token, assignment: Assignment) extends Statement {
  override def check(): Unit = {
    assignment.check()
  }

  override def generate(): List[Instruction] = assignment.generate() :+ POP
}

case class CallStatement(token: Token, expression: Expression) extends Statement {
  override def check(): Unit = {
    expression.check()
    if !expression.isCall then
      throw new SemanticException(token, "only method calls, object creations and ++/-- can be used as statements")
  }

  override def generate(): List[Instruction] = {
    val code = expression.generate()
    if expression.leavesValue then code :+ POP else code
  }
}

case class SuperConstructorCall(token: Token, args: List[Expression]) extends Statement with Call with SuperReference {
  private[ast] var currentClass: Option[ClassST] = None

  override def superToken: Token = token

  override def check(): Unit = {
    SymbolTable.instance.currentUnit match {
      case c: ConstructorST if c.body.exists(_.statements.headOption.exists(_ eq this)) =>
        val parent = superclass()
        val parentType = superclassType(parent)
        parentType.findConstructor(args.length) match {
          case None => throw new SemanticException(token, s"constructor ${parentType.name} with ${args.length} parameters is not declared")
          case Some(cst) if !SymbolTable.instance.isAccessible(parentType, cst.visibility) =>
            throw new SemanticException(token, s"constructor ${parentType.name} with ${args.length} parameters has private access in ${parentType.name}")
          case Some(cst) =>
            currentClass = Some(SymbolTable.instance.currentType).collect { case c: ClassST => c }
            SymbolTable.instance.checkSuperArguments(checkArgs(cst.instantiateConstructor(parentType.substitutionFor(parentType, parent))))
        }
      case _ => throw new SemanticException(token, "call to super must be the first statement in a constructor")
    }
  }

  override def generate(): List[Instruction] = {
    val (constructor, actualClass) = (calledUnit, currentClass) match {
      case (Some(cst: ConstructorST), Some(c)) => (cst, c)
      case _ => throw new IllegalStateException("call to super was not resolved")
    }
    (LOAD(3) :: generateConstructorCall(constructor)) ++ (POP :: actualClass.initializeAttributes())
  }
}

case class Declarator(token: Token, initialization: Option[Expression]) extends ASTNode {
  private[ast] var localVariable: Option[LocalVariableST] = None
}

sealed abstract class LocalDeclaration extends Statement {
  def declarators: List[Declarator]

  override def checkAsBody(): Unit =
    throw new SemanticException(token, "local variable declaration must be inside a block")
}

case class VarLocalDeclaration(token: Token, id: Token, initialization: Expression) extends LocalDeclaration {
  private[ast] var localVariable: Option[LocalVariableST] = None

  def declarators: List[Declarator] = List(Declarator(id, Some(initialization)))

  override def check(): Unit = {
    initialization.check() match {
      case _: NullType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from null")
      case _: VoidType => throw new SemanticException(id, s"cannot infer the type of ${id.lexeme} from a void expression")
      case t: Type =>
        val local = new LocalVariableST(id, t)
        SymbolTable.instance.declareLocalVariable(local)
        localVariable = Some(local)
    }
  }

  override def generate(): List[Instruction] = initialization.generate()
}

case class TypedLocalDeclaration(token: Token, declaredType: Type, declarators: List[Declarator]) extends LocalDeclaration {
  override def check(): Unit = {
    SymbolTable.instance.checkType(declaredType)
    declarators.foreach { d =>
      d.initialization.foreach { e =>
        SymbolTable.instance.attempt {
          e.checkAgainst(declaredType, d.token)(found => s"incompatible types in initialization of ${d.token.lexeme}: $found does not conform to ${declaredType.displayName}")
        }
      }
      val local = new LocalVariableST(d.token, declaredType)
      SymbolTable.instance.attempt(SymbolTable.instance.declareLocalVariable(local))
      d.localVariable = Some(local)
    }
  }

  override def generate(): List[Instruction] = declarators.flatMap(d => d.initialization.map(_.generateCoerced()).getOrElse(List(PUSH(0))))
}

case class IfStatement(token: Token, condition: Expression, thenStatement: Statement, elseStatement: Option[Statement]) extends Statement {
  override def check(): Unit = {
    SymbolTable.instance.attempt(checkCondition(condition))
    SymbolTable.instance.attempt(thenStatement.checkAsBody())
    elseStatement.foreach(s => SymbolTable.instance.attempt(s.checkAsBody()))
  }

  override def completesNormally: Boolean = elseStatement.forall(s => thenStatement.completesNormally || s.completesNormally)

  override def generate(): List[Instruction] = {
    (condition.constantValue, elseStatement) match {
      case (Some(true), _) => thenStatement.generate()
      case (Some(false), _) => elseStatement.toList.flatMap(_.generate())
      case (_, None) =>
        val end = LabelGenerator.newLabel("endif")
        condition.generate() ++ List(BF(end)) ++ thenStatement.generate() ++ List(LABEL(end))
      case (_, Some(s)) =>
        val elseStart = LabelGenerator.newLabel("else")
        val end = LabelGenerator.newLabel("endif")
        condition.generate() ++ List(BF(elseStart)) ++ thenStatement.generate() ++ List(JUMP(end), LABEL(elseStart)) ++
          s.generate() ++ List(LABEL(end))
    }
  }
}

case class WhileStatement(token: Token, condition: Expression, body: Statement) extends Statement {
  override def check(): Unit = {
    SymbolTable.instance.attempt(checkCondition(condition))
    if condition.constantValue.contains(false) then SymbolTable.instance.logError(unreachable(body))
    SymbolTable.instance.attempt(body.checkAsBody())
  }

  override def completesNormally: Boolean = !condition.constantValue.contains(true)

  override def generate(): List[Instruction] = {
    val start = LabelGenerator.newLabel("while")
    if condition.constantValue.contains(true) then (LABEL(start) :: body.generate()) :+ JUMP(start)
    else {
      val test = LabelGenerator.newLabel("whiletest")
      (JUMP(test) :: LABEL(start) :: body.generate()) ++ (LABEL(test) :: condition.generate()) :+ BT(start)
    }
  }
}

sealed abstract class ForStatement extends Statement {
  def body: Statement
}

case class ClassicFor(token: Token, initialization: Option[Statement], condition: Option[Expression], update: Option[Expression], body: Statement) extends ForStatement {
  private[ast] var declaredLocals: Int = 0

  override def check(): Unit = {
    SymbolTable.instance.openScope()
    initialization.foreach(i => SymbolTable.instance.attempt(checkInitialization(i)))
    condition.foreach(c => SymbolTable.instance.attempt(checkCondition(c)))
    update.foreach(u => SymbolTable.instance.attempt(checkUpdate(u)))
    if condition.exists(_.constantValue.contains(false)) then SymbolTable.instance.logError(unreachable(body))
    SymbolTable.instance.attempt(body.checkAsBody())
    declaredLocals = SymbolTable.instance.closeScope()
  }

  override def completesNormally: Boolean = condition.exists(c => !c.constantValue.contains(true))

  private def checkInitialization(initialization: Statement): Unit =
    initialization match {
      case s: (LocalDeclaration | AssignmentStatement) => s.check()
      case _ => throw new SemanticException(token, "initialization of for must be an assignment or a local variable declaration")
    }

  private def checkUpdate(update: Expression): Unit =
    update match {
      case u: (Assignment | PostfixExpression) => u.check()
      case _ => throw new SemanticException(token, "update of for must be an assignment or ++/--")
    }

  override def generate(): List[Instruction] = {
    val start = LabelGenerator.newLabel("for")
    val initializationCode = initialization.toList.flatMap(_.generate())
    val updateCode = update.toList.flatMap(u => u.generate() :+ POP)
    val loopCode = condition.filterNot(_.constantValue.contains(true)) match {
      case None => (LABEL(start) :: body.generate()) ++ updateCode :+ JUMP(start)
      case Some(c) =>
        val test = LabelGenerator.newLabel("fortest")
        (JUMP(test) :: LABEL(start) :: body.generate()) ++ updateCode ++ (LABEL(test) :: c.generate()) :+ BT(start)
    }
    (initializationCode ++ loopCode) :+ FMEM(declaredLocals)
  }
}

case class ForEach(token: Token, declaredType: Option[Type], id: Token, iterable: Expression, body: Statement) extends ForStatement {
  private[ast] var declaredLocals: Int = 0
  private[ast] var localVariable: Option[LocalVariableST] = None
  private[ast] var iteratorVariable: Option[LocalVariableST] = None

  override def check(): Unit = {
    val iterableType = iterable.check()
    val elementType = SymbolTable.instance.iteratedType(iterableType).getOrElse(
      throw new SemanticException(token, s"a value of type ${iterableType.displayName} cannot be iterated, it must conform to MiniIterable")
    )
    SymbolTable.instance.openScope()
    declareIterator(iterableType)
    SymbolTable.instance.attempt(declareVariable(elementType))
    SymbolTable.instance.attempt(body.checkAsBody())
    declaredLocals = SymbolTable.instance.closeScope()
  }

  private def declareIterator(iterableType: ExpressionType): Unit = {
    iterableType match {
      case t: Type =>
        val iterator = new LocalVariableST(id.copy(lexeme = s"$$iterator${SymbolTable.instance.localVariablesAlive}"), t)
        SymbolTable.instance.declareLocalVariable(iterator)
        iteratorVariable = Some(iterator)
      case other => throw new IllegalStateException(s"iterable of type ${other.displayName} has no runtime value")
    }
  }

  private def declareVariable(elementType: Type): Unit = {
    val variableType = declaredType match {
      case None => elementType
      case Some(t) =>
        SymbolTable.instance.checkType(t)
        if !elementType.convertsTo(t) then
          throw new SemanticException(id, s"incompatible types in for: element type ${elementType.displayName} does not conform to ${t.displayName}")
        t
    }
    val local = new LocalVariableST(id, variableType)
    SymbolTable.instance.declareLocalVariable(local)
    localVariable = Some(local)
  }

  private def iterableMethod(name: String): MethodST =
    SymbolTable.instance.findType("MiniIterable").flatMap(_.findMethod(name, 0))
      .getOrElse(throw new IllegalStateException(s"method $name of MiniIterable is not declared"))

  private def iterableCall(iterator: LocalVariableST, name: String): List[Instruction] = {
    val m = iterableMethod(name)
    val resultCell = if m.returnsValue then List(RMEM(1)) else List.empty
    resultCell ++ List(LOAD(iterator.offset), DUP, LOADREF(0), LOADREF(m.offset), CALL)
  }

  override def generate(): List[Instruction] = {
    val (iterator, variable) = (iteratorVariable, localVariable) match {
      case (Some(i), Some(v)) => (i, v)
      case _ => throw new IllegalStateException("variables of for were not resolved")
    }
    val start = LabelGenerator.newLabel("foreach")
    val test = LabelGenerator.newLabel("foreachtest")
    (iterable.generate() :+ PUSH(0)) ++ iterableCall(iterator, "start") ++ List(JUMP(test), LABEL(start)) ++ iterableCall(iterator, "next") ++ List(STORE(variable.offset)) ++
      body.generate() ++ (LABEL(test) :: iterableCall(iterator, "hasNext")) ++ List(BT(start), FMEM(declaredLocals))
  }
}
