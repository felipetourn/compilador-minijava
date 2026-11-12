package compiler.generation

import compiler.entity.symbolTable.{ClassST, ReferenceType, Type}
import compiler.generation.Instruction.*
import compiler.generation.LabelGenerator.encodeName
import compiler.semantic.SymbolTable

import scala.collection.mutable

object InstanceOfRoutines:
  private val testedTypes = mutable.LinkedHashSet.empty[String]
  private val lambdas = mutable.ListBuffer.empty[(Type, String)]

  def reset(): Unit = {
    testedTypes.clear()
    lambdas.clear()
  }

  def label(typeName: String): String = {
    testedTypes += typeName
    routineLabel(typeName)
  }

  def addLambda(target: Type, vtLabel: String): Unit = lambdas += (target -> vtLabel)

  def routines: List[List[Instruction]] = testedTypes.toList.map(routine)

  private def routineLabel(typeName: String): String = s"instanceof_${encodeName(typeName)}"

  private def isSubtype(t: Type, typeName: String): Boolean = t match {
    case rt: ReferenceType => SymbolTable.instance.findSupertype(rt, typeName).isDefined
    case _ => false
  }

  private def virtualTables(typeName: String): List[String] = {
    val classes = SymbolTable.instance.allTypes.collect {
      case c: ClassST if c.isValid && isSubtype(ReferenceType(c.token, None), typeName) => c.vtLabel
    }
    classes.toList ++ lambdas.collect { case (target, vt) if isSubtype(target, typeName) => vt }
  }

  private def routine(typeName: String): List[Instruction] = {
    val encoded = encodeName(typeName)
    val found = s"instanceof_found_$encoded"
    val missed = s"instanceof_missed_$encoded"
    val end = s"instanceof_end_$encoded"
    val comparisons = virtualTables(typeName).flatMap(vt => List(DUP, PUSH_LABEL(vt), EQ, BT(found))) // compara la VT del objeto con cada VT de un subtipo
    List(
      LABEL(routineLabel(typeName)), LOADFP, LOADSP, STOREFP, // instanceof_T(o): arma el marco, o en 3, retorno en 4
      PUSH(0), STORE(4), // false por defecto
      LOAD(3), BF(end), // si o es nulo devuelve false
      LOAD(3), LOADREF(0) // apila la VT del objeto
    ) ++ comparisons ++ List(
      JUMP(missed), // ninguna VT coincide: devuelve false
      LABEL(found), PUSH(1), STORE(4), // alguna VT coincide: devuelve true
      LABEL(missed), POP, // descarta la VT del objeto
      LABEL(end), STOREFP, RET(1) // restaura fp y saca el parámetro
    )
  }
