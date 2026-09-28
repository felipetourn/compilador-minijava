package compiler.entity.symbolTable

import compiler.entity.symbolTable.Visibility.Public

trait MemberST extends EntityST {
  def visibility: Visibility

  def isInheritable: Boolean = visibility == Public
}