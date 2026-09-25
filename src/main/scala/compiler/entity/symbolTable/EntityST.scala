package compiler.entity.symbolTable

import compiler.entity.Token

trait EntityST {
  def token: Token

  def name: String = token.lexeme
}
