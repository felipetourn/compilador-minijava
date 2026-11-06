package compiler.generation

object LambdaRoutines:
  private var accumulated: List[Instruction] = List.empty

  def reset(): Unit = accumulated = List.empty

  def add(code: List[Instruction]): Unit = accumulated = accumulated ++ code

  def instructions: List[Instruction] = accumulated