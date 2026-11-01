package compiler.generation

object LabelGenerator:
  private var count: Int = 0

  def reset(): Unit = count = 0

  def newLabel(prefix: String): String = {
    count += 1
    s"${prefix}_$count"
  }
