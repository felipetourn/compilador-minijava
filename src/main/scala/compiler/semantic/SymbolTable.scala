package compiler.semantic

import compiler.entity.Token
import compiler.entity.TokenType.CLASS_IDENTIFIER
import compiler.entity.symbolTable.Inheritance.*
import compiler.entity.symbolTable.{ClassST, DefinedTypeST, Inheritance, ReferenceType}

import scala.collection.mutable
import scala.compiletime.uninitialized

class SymbolTable {
  private val types = mutable.LinkedHashMap.empty[String, DefinedTypeST]
  var currentType: DefinedTypeST = uninitialized

  private def predefinedClass(name: String, inheritance: Inheritance): Unit = {
    val classST = new ClassST(Token(CLASS_IDENTIFIER, name, 0))
    classST.inheritance = inheritance
    types(name) = classST
  }

  predefinedClass("Object", Root)
  predefinedClass("String", Extends(ReferenceType.objectType))
  predefinedClass("System", Extends(ReferenceType.objectType))

  def findType(name: String): Option[DefinedTypeST] = types.get(name)

  def insertType(defined: DefinedTypeST): Unit =
    if types.contains(defined.name) then
      throw new SemanticException(defined.token, s"type ${defined.name} is already declared")
    else
      types(defined.name) = defined

  def checkDeclarations(): Unit =
    types.values.foreach(_.checkDeclaration(this))
}
