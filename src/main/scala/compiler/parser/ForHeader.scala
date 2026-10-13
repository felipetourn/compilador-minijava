package compiler.parser

import compiler.entity.Token
import compiler.entity.ast.{Expression, Statement}
import compiler.entity.symbolTable.Type

sealed trait ForHeader

case class ClassicHeader(initialization: Option[Statement], condition: Option[Expression], update: Option[Expression]) extends ForHeader

case class EachHeader(declaredType: Option[Type], id: Token, iterable: Expression) extends ForHeader
