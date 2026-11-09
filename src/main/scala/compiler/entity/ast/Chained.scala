package compiler.entity.ast

import compiler.entity.Token
import compiler.entity.symbolTable.*
import compiler.entity.symbolTable.PrimitiveType.intType
import compiler.generation.Instruction.{CALL, LOADREF, POP, PUSH_LABEL, RMEM, STOREREF, SWAP}
import compiler.generation.{ArrayRoutines, Instruction}
import compiler.semantic.{SemanticException, SymbolTable}

sealed abstract class Chained extends ASTNode, Chainable {
  final def check(receiverType: ExpressionType): ExpressionType = {
    continueChain(checkLink(receiverType))
  }

  final def isAssignable: Boolean = decidedByChain(isLinkAssignable, _.isAssignable)

  protected def checkLink(receiverType: ExpressionType): ExpressionType

  protected def isLinkAssignable: Boolean

  protected def isLinkCall: Boolean

  final def isCall: Boolean = decidedByChain(isLinkCall, _.isCall)

  final def usesTargetAfter(receiverType: ExpressionType): Boolean = {
    chain match {
      case None => linkUsesTarget(receiverType)
      case Some(c) => c.usesTargetAfter(checkLink(receiverType))
    }
  }

  protected def linkUsesTarget(receiverType: ExpressionType): Boolean = false

  final def generate(): List[Instruction] =
    generateLink() ++ chain.toList.flatMap(_.generate())

  protected def generateLink(): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")

  final def generateStore(): List[Instruction] = {
    chain match {
      case None => generateLinkStore()
      case Some(c) => generateLink() ++ c.generateStore()
    }
  }

  protected def generateLinkStore(): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")

  final def generateIncrement(operation: Instruction): List[Instruction] = {
    chain match {
      case None => generateLinkIncrement(operation)
      case Some(c) => generateLink() ++ c.generateIncrement(operation)
    }
  }

  protected def generateLinkIncrement(operation: Instruction): List[Instruction] =
    throw new IllegalStateException(s"generation of ${getClass.getSimpleName} is not implemented")
}

case class ChainedVar(token: Token) extends Chained {

  private var attribute: Option[AttributeST] = None

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = {
    receiverType match {
      case r: ReferenceType => SymbolTable.instance.findType(r.name) match {
        case Some(c: ClassST) => c.findAttribute(token.lexeme) match {
          case None => c.findPrivateAttribute(token.lexeme) match {
            case Some(a) => throw new SemanticException(token, s"attribute ${token.lexeme} has private access in ${a.declaredIn.name}")
            case None => throw new SemanticException(token, s"attribute ${token.lexeme} is not declared in ${c.name}")
          }
          case Some(a) if !SymbolTable.instance.isAccessible(a.declaredIn, a.visibility) =>
            throw new SemanticException(token, s"attribute ${token.lexeme} has private access in ${a.declaredIn.name}")
          case Some(a) =>
            attribute = Some(a)
            a.instantiateAttribute(c.substitutionFor(c, r)).attributeType
        }
        case Some(_: InterfaceST) => throw new SemanticException(token, s"attribute ${token.lexeme} cannot be accessed on interface ${r.name}")
        case _ => throw new IllegalStateException(s"unexpected receiver type ${r.name}")
      }
      case array: ArrayType =>
        if token.lexeme == "length" then intType
        else throw new SemanticException(token, s"attribute ${token.lexeme} is not declared in ${array.displayName}")
      case _ => throw new SemanticException(token, s"attribute ${token.lexeme} cannot be accessed on a value of type ${receiverType.displayName}")
    }
  }

  override protected def isLinkAssignable: Boolean = attribute.isDefined

  override protected def isLinkCall: Boolean = false

  override protected def generateLink(): List[Instruction] = {
    attribute match {
      case Some(a) => List(LOADREF(a.offset))
      case None => List(LOADREF(1))
    }
  }

  override protected def generateLinkStore(): List[Instruction] = {
    attribute match {
      case Some(a) => List(SWAP, STOREREF(a.offset))
      case None => throw new IllegalStateException(s"attribute ${token.lexeme} was not resolved")
    }
  }

  override protected def generateLinkIncrement(operation: Instruction): List[Instruction] = {
    attribute match {
      case Some(a) => PostfixIncrement.onReference(a.offset, operation)
      case None => throw new IllegalStateException(s"attribute ${token.lexeme} was not resolved")
    }
  }
}

case class ChainedMethod(token: Token, override val typeArguments: List[Type], args: List[Expression]) extends Chained with Call {

  override protected def linkUsesTarget(receiverType: ExpressionType): Boolean = {
    receiverType match {
      case r: ReferenceType => callsGenericMethod(SymbolTable.instance.findType(r.name).flatMap(_.findMethod(token.lexeme, args.length)))
      case _ => false
    }
  }

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = {
    receiverType match {
      case r: ReferenceType => SymbolTable.instance.findType(r.name) match {
        case Some(definedType) => definedType.findMethod(token.lexeme, args.length) match {
          case None => definedType.findPrivateMethod(token.lexeme, args.length) match {
            case Some(m) => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${m.declaredIn.name}")
            case None => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters is not declared in ${definedType.name}")
          }
          case Some(m) if !SymbolTable.instance.isAccessible(m.declaredIn, m.visibility) =>
            throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters has private access in ${m.declaredIn.name}")
          case Some(m) =>
            checkMethodCall(m.instantiateMethod(definedType.substitutionFor(definedType, r)))
        }
        case _ => throw new IllegalStateException(s"unexpected receiver type ${r.name}")
      }
      case array: ArrayType =>
        SymbolTable.instance.findType("Object").flatMap(_.findMethod(token.lexeme, args.length)).filterNot(_.isStatic) match {
          case Some(m) => checkMethodCall(m)
          case None => throw new SemanticException(token, s"method ${token.lexeme} with ${args.length} parameters is not declared in ${array.displayName}")
        }
      case _ => throw new SemanticException(token, s"method ${token.lexeme} cannot be called on a value of type ${receiverType.displayName}")
    }
  }

  override protected def isLinkAssignable: Boolean = false

  override protected def isLinkCall: Boolean = true

  override protected def generateLink(): List[Instruction] = {
    calledUnit match {
      case Some(m: MethodST) =>
        if m.isStatic then POP :: generateStaticCall(m)
        else generateInstanceCall(m, m.isInheritable)
      case _ => throw new IllegalStateException(s"call to ${token.lexeme} was not resolved")
    }
  }
}

case class ArrayAccess(token: Token, index: Expression) extends Chained {

  override protected def checkLink(receiverType: ExpressionType): ExpressionType = {
    val indexType = index.check()
    if !indexType.convertsTo(intType) then
      throw new SemanticException(token, s"array index must be int, but found ${indexType.displayName}")
    receiverType match {
      case at: ArrayType =>
        ArrayType.withDims(at.base, at.dims - 1)
      case _ => throw new SemanticException(token, s"a value of type ${receiverType.displayName} cannot be indexed")
    }
  }

  override protected def isLinkAssignable: Boolean = true

  override protected def isLinkCall: Boolean = false

  override protected def generateLink(): List[Instruction] = componentAddress :+ LOADREF(0)

  override protected def generateLinkStore(): List[Instruction] = componentAddress ++ List(SWAP, STOREREF(0))

  override protected def generateLinkIncrement(operation: Instruction): List[Instruction] =
    componentAddress ++ PostfixIncrement.onReference(0, operation)

  private def componentAddress: List[Instruction] =
    List(RMEM(1), SWAP) ++ index.generate() ++ List(PUSH_LABEL(ArrayRoutines.componentLabel), CALL)
}
