package compiler.entity

enum ContextualKeyword(val lexeme: String):
  case Sealed extends ContextualKeyword("sealed")
  case Non extends ContextualKeyword("non")
  case Permits extends ContextualKeyword("permits")

  def description: String = s"\"$lexeme\""

object ContextualKeyword:

  val NonSealedDescription: String = "\"non-sealed\""