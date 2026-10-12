package compiler.entity.ast

import compiler.entity.Token

trait ASTNode {
  def token: Token
}
