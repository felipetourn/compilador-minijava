package compiler.generation

object LabelGenerator:
  private var count: Int = 0

  def reset(): Unit = count = 0

  def newLabel(prefix: String): String = {
    count += 1
    s"${prefix}_$count"
  }

  def encodeName(name: String): String =
    name.flatMap(c => if c.isUpper then "$" + c.toLower else c.toString)
