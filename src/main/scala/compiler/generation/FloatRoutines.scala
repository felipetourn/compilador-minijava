package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object FloatRoutines:
  val unpackLabel: String = "float_unpack"
  val packLabel: String = "float_pack"
  val toStringLabel: String = "float_to_string"
  val fromIntLabel: String = "int_to_float"
  val compareLabel: String = "float_compare"
  val addLabel: String = "float_add"
  val multiplyLabel: String = "float_mul"
  val divideLabel: String = "float_div"
  val remainderLabel: String = "float_rem"
  private val unpackPositive: String = "float_unpack_positive"
  private val packFinite: String = "float_pack_finite"
  private val packShift: String = "float_pack_shift"
  private val packShifted: String = "float_pack_shifted"
  private val packNormal: String = "float_pack_normal"
  private val packRounded: String = "float_pack_rounded"
  private val packSigned: String = "float_pack_signed"
  private val packEnd: String = "float_pack_end"
  private val fromIntNotMinimum: String = "int_to_float_not_minimum"
  private val fromIntPositive: String = "int_to_float_positive"
  private val fromIntEnd: String = "int_to_float_end"
  private val compareOrdered: String = "float_compare_ordered"
  private val compareLeftKey: String = "float_compare_left_key"
  private val compareRightKey: String = "float_compare_right_key"
  private val compareNotLess: String = "float_compare_not_less"
  private val compareEnd: String = "float_compare_end"
  private val addNotNaN: String = "float_add_not_nan"
  private val addLeftFinite: String = "float_add_left_finite"
  private val addRight: String = "float_add_right"
  private val addLeftNonZero: String = "float_add_left_non_zero"
  private val addOrdered: String = "float_add_ordered"
  private val addShift: String = "float_add_shift"
  private val addAligned: String = "float_add_aligned"
  private val addSticky: String = "float_add_sticky"
  private val addDifferentSigns: String = "float_add_different_signs"
  private val addNotCancelled: String = "float_add_not_cancelled"
  private val addRightBigger: String = "float_add_right_bigger"
  private val addNormalize: String = "float_add_normalize"
  private val addPack: String = "float_add_pack"
  private val addEnd: String = "float_add_end"
  private val multiplyNaN: String = "float_mul_nan"
  private val multiplyNotNaN: String = "float_mul_not_nan"
  private val multiplyLeftFinite: String = "float_mul_left_finite"
  private val multiplyRightFinite: String = "float_mul_right_finite"
  private val multiplyNonZero: String = "float_mul_non_zero"
  private val multiplyNormalized: String = "float_mul_normalized"
  private val multiplyPack: String = "float_mul_pack"
  private val multiplyEnd: String = "float_mul_end"
  private val divideNaN: String = "float_div_nan"
  private val divideNotNaN: String = "float_div_not_nan"
  private val divideLeftFinite: String = "float_div_left_finite"
  private val divideRightNonZero: String = "float_div_right_non_zero"
  private val divideZero: String = "float_div_zero"
  private val divideNonZero: String = "float_div_non_zero"
  private val divideLoop: String = "float_div_loop"
  private val divideNoSubtraction: String = "float_div_no_subtraction"
  private val dividePack: String = "float_div_pack"
  private val divideEnd: String = "float_div_end"
  private val remainderFinite: String = "float_rem_finite"
  private val remainderLoop: String = "float_rem_loop"
  private val remainderReduced: String = "float_rem_reduced"
  private val remainderNonZero: String = "float_rem_non_zero"
  private val remainderNormalize: String = "float_rem_normalize"
  private val remainderPack: String = "float_rem_pack"
  private val remainderEnd: String = "float_rem_end"
  private val toStringInfinite: String = "float_to_string_infinite"
  private val toStringPositiveInfinite: String = "float_to_string_positive_infinite"
  private val toStringFinite: String = "float_to_string_finite"
  private val toStringPositiveZero: String = "float_to_string_positive_zero"
  private val toStringNonZero: String = "float_to_string_non_zero"
  private val toStringNormal: String = "float_to_string_normal"
  private val toStringInteger: String = "float_to_string_integer"
  private val toStringPowerOfTwo: String = "float_to_string_power_of_two"
  private val toStringScale: String = "float_to_string_scale"
  private val toStringScaleLoop: String = "float_to_string_scale_loop"
  private val toStringSingleStep: String = "float_to_string_single_step"
  private val toStringStepReady: String = "float_to_string_step_ready"
  private val toStringMultiply: String = "float_to_string_multiply"
  private val toStringMultiplyLoop: String = "float_to_string_multiply_loop"
  private val toStringFlush: String = "float_to_string_flush"
  private val toStringScaled: String = "float_to_string_scaled"
  private val toStringLeading: String = "float_to_string_leading"
  private val toStringSticky: String = "float_to_string_sticky"
  private val toStringRounding: String = "float_to_string_rounding"
  private val toStringRounded: String = "float_to_string_rounded"
  private val toStringSplit: String = "float_to_string_split"
  private val toStringTrim: String = "float_to_string_trim"
  private val toStringTrimmed: String = "float_to_string_trimmed"
  private val toStringUnsigned: String = "float_to_string_unsigned"
  private val toStringScientificLimit: String = "float_to_string_scientific_limit"
  private val toStringPositiveExponent: String = "float_to_string_positive_exponent"
  private val toStringOneDigitExponent: String = "float_to_string_one_digit_exponent"
  private val toStringPlain: String = "float_to_string_plain"
  private val toStringZeros: String = "float_to_string_zeros"
  private val toStringZerosEnd: String = "float_to_string_zeros_end"
  private val toStringIntegerPart: String = "float_to_string_integer_part"
  private val toStringFractionLimit: String = "float_to_string_fraction_limit"
  private val toStringWritten: String = "float_to_string_written"
  private val toStringCopy: String = "float_to_string_copy"
  private val toStringCopied: String = "float_to_string_copied"
  private val toStringEnd: String = "float_to_string_end"
  private val toStringSpecial: String = "float_to_string_special"
  private val toStringAppend: String = "float_to_string_append"
  private val toStringDigits: String = "float_to_string_digits"
  private val toStringDigitsEnd: String = "float_to_string_digits_end"
  private val nanText: String = "float_to_string_nan_text"
  private val infinityText: String = "float_to_string_infinity_text"
  private val negativeInfinityText: String = "float_to_string_negative_infinity_text"
  private val zeroText: String = "float_to_string_zero_text"
  private val negativeZeroText: String = "float_to_string_negative_zero_text"

  private val signBit: Int = Int.MinValue
  private val hiddenBit: Int = 8388608
  private val infinityBits: Int = 2139095040
  private val minimumIntBits: Int = -822083584
  private val nanBits: Int = 2143289344
  private val normalBound: Int = 1 << 30

  private val sign: Int = 0
  private val exponent: Int = -1
  private val significand: Int = -2
  private val buffer: Int = -3
  private val length: Int = -4
  private val carry: Int = -5
  private val factor: Int = -6
  private val steps: Int = -7
  private val index: Int = -8
  private val bigFactor: Int = -9
  private val smallFactor: Int = -10
  private val product: Int = -11
  private val fractionDigits: Int = -12
  private val decimalExponent: Int = -13
  private val digits: Int = -14
  private val roundDigit: Int = -15
  private val sticky: Int = -16
  private val significantDigits: Int = -17
  private val string: Int = -18
  private val position: Int = -19
  private val limit: Int = -20
  private val text: Int = -21
  private val localCells: Int = 22
  private val bufferCells: Int = 120
  private val textStart: Int = 20

  private val leftSign: Int = 0
  private val leftExponent: Int = -1
  private val leftSignificand: Int = -2
  private val rightSign: Int = -3
  private val rightExponent: Int = -4
  private val rightSignificand: Int = -5

  private val unpack: List[Instruction] = List(
    LABEL(unpackLabel), LOADFP, LOADSP, STOREFP, // float_unpack(x, _, _): x en 5; deja el signo en 5, el exponente en 4 y la fracción en 3
    LOAD(5), PUSH(0), LT, STORE(4), // el signo es 1 si el entero es negativo (bit 31 prendido)
    LOAD(4), BF(unpackPositive), LOAD(5), PUSH(signBit), ADD, STORE(5), // si es negativo apaga el bit de signo sumando el mínimo int
    LABEL(unpackPositive), LOAD(5), PUSH(hiddenBit), MOD, STORE(3), // fracción: los 23 bits bajos
    LOAD(4), LOAD(5), PUSH(hiddenBit), DIV, STORE(4), // apila el signo y deja el exponente (8 bits) en 4
    STORE(5), // el signo pasa a 5
    STOREFP, RET(0) // restaura fp; los tres resultados quedan en la pila
  )

  private val pack: List[Instruction] = List(
    LABEL(packLabel), LOADFP, LOADSP, STOREFP, // float_pack(signo, e, m): signo en 5, e en 4, m en 3 con 2^30 <= m < 2^31; vale m * 2^(e - 156); resultado en 5
    LOAD(4), PUSH(254), GE, BF(packFinite), PUSH(infinityBits), STORE(3), JUMP(packSigned), // exponente demasiado grande: infinito
    LABEL(packFinite), LOAD(4), PUSH(0), LT, BF(packNormal), // si e < 0 el resultado es subnormal
    PUSH(0), // sticky en la local 0: si se perdió algún bit al correr m
    LABEL(packShift), LOAD(3), PUSH(2), MOD, LOAD(0), OR, STORE(0), LOAD(3), PUSH(2), DIV, STORE(3), // corre m un bit a la derecha acumulando el bit perdido
    LOAD(4), PUSH(1), ADD, STORE(4), LOAD(4), PUSH(0), LT, BT(packShift), // e++ hasta llegar a 0
    LOAD(0), LOAD(3), PUSH(2), MOD, NOT, AND, BF(packShifted), LOAD(3), PUSH(1), ADD, STORE(3), // si se perdieron bits y m es par prende el bit 0, para que el redondeo los vea
    LABEL(packShifted), POP, // descarta el sticky
    LABEL(packNormal), LOAD(3), PUSH(128), MOD, // r = m % 128 en la local 0: los 7 bits que se redondean
    LOAD(3), PUSH(128), DIV, STORE(3), // q = m / 128 en 3: la mantisa con el bit implícito
    LOAD(0), PUSH(64), GT, LOAD(0), PUSH(64), EQ, LOAD(3), PUSH(2), MOD, AND, OR, BF(packRounded), LOAD(3), PUSH(1), ADD, STORE(3), // redondeo al par: si r > 64, o r = 64 y q es impar, q++
    LABEL(packRounded), POP, LOAD(4), PUSH(hiddenBit), MUL, LOAD(3), ADD, STORE(3), // e * 2^23 + q: el bit implícito suma 1 al exponente y un acarreo del redondeo sube solo
    LABEL(packSigned), LOAD(5), BF(packEnd), LOAD(3), PUSH(signBit), ADD, STORE(3), // si es negativo prende el bit de signo
    LABEL(packEnd), LOAD(3), STORE(5), // deja el resultado en 5
    STOREFP, RET(2) // restaura fp y saca e y m
  )

  private val fromIntRoutine: List[Instruction] = List(
    LABEL(fromIntLabel), LOADFP, LOADSP, STOREFP, // int_to_float(n): n en 3, resultado en 3
    LOAD(3), PUSH(0), EQ, BT(fromIntEnd), // 0 tiene los mismos bits como float
    LOAD(3), PUSH(signBit), EQ, BF(fromIntNotMinimum), PUSH(minimumIntBits), STORE(3), JUMP(fromIntEnd), // el mínimo int no tiene opuesto: -2^31 directo
    LABEL(fromIntNotMinimum), LOAD(3), LOAD(3), PUSH(0), LT, BF(fromIntPositive), LOAD(0), NEG, STORE(0), // m = |n| en la local 0
    LABEL(fromIntPositive), PUSH(156) // e en la local -1: m * 2^(e - 156) = |n|
  ) ++ List(16, 8, 4, 2, 1).flatMap { k => // normaliza m a [2^30, 2^31) corriendo de a 16, 8, 4, 2 y 1 bits
    val shifted = s"int_to_float_shifted_$k"
    List(LOAD(0), PUSH(1 << (31 - k)), LT, BF(shifted), LOAD(0), PUSH(1 << k), MUL, STORE(0), LOAD(-1), PUSH(k), SUB, STORE(-1), LABEL(shifted))
  } ++ List(
    LOAD(3), PUSH(0), LT, LOAD(-1), LOAD(0), PUSH_LABEL(packLabel), CALL, STORE(3), // float_pack(signo, e, m) redondea si |n| > 2^24
    FMEM(2), // libera m y e
    LABEL(fromIntEnd), STOREFP, RET(0) // restaura fp; el resultado queda en la celda de n
  )

  private val unpackOperands: List[Instruction] = List( // deja signo, exponente y fracción de a (en 4) en las locales 0, -1 y -2, y los de b (en 3) en -3, -4 y -5
    LOAD(4), PUSH(0), PUSH(0), PUSH_LABEL(unpackLabel), CALL, LOAD(3), PUSH(0), PUSH(0), PUSH_LABEL(unpackLabel), CALL
  )

  private def isNaN(e: Int, f: Int): List[Instruction] = List(LOAD(e), PUSH(255), EQ, LOAD(f), PUSH(0), NE, AND) // exponente 255 con fracción

  private def isInfinite(e: Int, f: Int): List[Instruction] = List(LOAD(e), PUSH(255), EQ, LOAD(f), PUSH(0), EQ, AND) // exponente 255 sin fracción

  private def isZero(e: Int, f: Int): List[Instruction] = List(LOAD(e), PUSH(0), EQ, LOAD(f), PUSH(0), EQ, AND) // exponente y fracción en 0

  private def result(value: List[Instruction], end: String): List[Instruction] = value ++ List(STORE(4), JUMP(end)) // deja value en la celda de a y termina

  private def signed(bits: Int): List[Instruction] = List(PUSH(bits), LOAD(leftSign), PUSH(signBit), MUL, ADD) // bits con el signo de la local 0 (0 o 1 por el mínimo int)

  private def normalize(e: Int, f: Int, prefix: String): List[Instruction] = List( // mantisa con el bit implícito en [2^23, 2^24): vale m * 2^(e - 150)
    LOAD(e), PUSH(0), EQ, BF(s"${prefix}_normal"), PUSH(1), STORE(e), // subnormal: exponente 1 sin bit implícito
    LABEL(s"${prefix}_shift"), LOAD(f), PUSH(hiddenBit), LT, BF(s"${prefix}_ready"), LOAD(f), PUSH(2), MUL, STORE(f), LOAD(e), PUSH(1), SUB, STORE(e), JUMP(s"${prefix}_shift"), // corre a la izquierda hasta llegar al bit 23
    LABEL(s"${prefix}_normal"), LOAD(f), PUSH(hiddenBit), ADD, STORE(f), // normal: agrega el bit implícito
    LABEL(s"${prefix}_ready")
  )

  private def magnitude(offset: Int, label: String): List[Instruction] = // deja en el tope los bits sin el de signo
    List(LOAD(offset), DUP, PUSH(0), LT, BF(label), PUSH(signBit), ADD, LABEL(label))

  private val compareRoutine: List[Instruction] = List(
    LABEL(compareLabel), LOADFP, LOADSP, STOREFP // float_compare(a, b): a en 4, b en 3; deja en 4 -1, 0 o 1, o 2 si alguno es NaN
  ) ++ magnitude(4, "float_compare_left_magnitude") ++ magnitude(3, "float_compare_right_magnitude") ++ List( // magnitudes en las locales 0 y -1
    LOAD(0), PUSH(infinityBits), GT, LOAD(-1), PUSH(infinityBits), GT, OR, BF(compareOrdered), PUSH(2), STORE(4), JUMP(compareEnd), // magnitud mayor que infinito: NaN
    LABEL(compareOrdered), LOAD(4), PUSH(0), LT, BF(compareLeftKey), LOAD(0), NEG, STORE(0), // clave de a: la magnitud, negada si es negativo (+0 y -0 dan 0)
    LABEL(compareLeftKey), LOAD(3), PUSH(0), LT, BF(compareRightKey), LOAD(-1), NEG, STORE(-1), // clave de b
    LABEL(compareRightKey), LOAD(0), LOAD(-1), LT, BF(compareNotLess), PUSH(-1), STORE(4), JUMP(compareEnd), // -1 si a < b
    LABEL(compareNotLess), LOAD(0), LOAD(-1), GT, STORE(4), // 1 si a > b, 0 si son iguales
    LABEL(compareEnd), FMEM(2), STOREFP, RET(1) // libera las magnitudes, restaura fp y saca b
  )

  private def scaledSignificand(e: Int, f: Int, prefix: String): List[Instruction] = List( // m * 64 (6 bits de guarda) con el bit implícito: vale m * 2^(e - 156)
    LOAD(e), PUSH(0), EQ, BF(s"${prefix}_normal"), PUSH(1), STORE(e), JUMP(s"${prefix}_ready"), // subnormal: exponente 1 sin bit implícito
    LABEL(s"${prefix}_normal"), LOAD(f), PUSH(hiddenBit), ADD, STORE(f),
    LABEL(s"${prefix}_ready"), LOAD(f), PUSH(64), MUL, STORE(f)
  )

  private val addRoutine: List[Instruction] = List(
    LABEL(addLabel), LOADFP, LOADSP, STOREFP // float_add(a, b): a en 4, b en 3, resultado en 4
  ) ++ unpackOperands ++ List(
    RMEM(2) // sticky en -6 y diferencia de exponentes en -7
  ) ++ isNaN(leftExponent, leftSignificand) ++ isNaN(rightExponent, rightSignificand) ++ List(OR, BF(addNotNaN)) ++ result(List(PUSH(nanBits)), addEnd) ++ List( // NaN si alguno lo es
    LABEL(addNotNaN)
  ) ++ isInfinite(leftExponent, leftSignificand) ++ List(BF(addLeftFinite)) ++ isInfinite(rightExponent, rightSignificand) ++ List(
    LOAD(leftSign), LOAD(rightSign), NE, AND, BF(addEnd) // a infinito: el resultado es a, salvo infinitos de distinto signo
  ) ++ result(List(PUSH(nanBits)), addEnd) ++ List(
    LABEL(addLeftFinite)
  ) ++ isInfinite(rightExponent, rightSignificand) ++ List(BT(addRight)) ++ isZero(leftExponent, leftSignificand) ++ List(BF(addLeftNonZero)) ++ isZero(rightExponent, rightSignificand) ++ List(
    BF(addRight) // a es cero: el resultado es b, salvo que los dos sean cero
  ) ++ result(List(LOAD(leftSign), LOAD(rightSign), AND, PUSH(signBit), MUL), addEnd) ++ List( // dos ceros: -0 solo si los dos son -0
    LABEL(addRight)
  ) ++ result(List(LOAD(3)), addEnd) ++ List(
    LABEL(addLeftNonZero)
  ) ++ isZero(rightExponent, rightSignificand) ++ List(BT(addEnd)) ++ // b es cero: el resultado es a
    scaledSignificand(leftExponent, leftSignificand, "float_add_left") ++ scaledSignificand(rightExponent, rightSignificand, "float_add_right") ++ List(
    LOAD(rightExponent), LOAD(leftExponent), GT, BF(addOrdered), // deja en a el de exponente mayor
    LOAD(leftSign), LOAD(rightSign), STORE(leftSign), STORE(rightSign), LOAD(leftExponent), LOAD(rightExponent), STORE(leftExponent), STORE(rightExponent),
    LOAD(leftSignificand), LOAD(rightSignificand), STORE(leftSignificand), STORE(rightSignificand),
    LABEL(addOrdered), LOAD(leftExponent), LOAD(rightExponent), SUB, STORE(-7), PUSH(0), STORE(-6), // diferencia de exponentes y sticky en 0
    LOAD(-7), PUSH(31), GT, BF(addShift), PUSH(0), STORE(rightSignificand), PUSH(1), STORE(-6), JUMP(addAligned), // más de 31 bits: de b solo queda el sticky
    LABEL(addShift), LOAD(-7), PUSH(0), GT, BF(addAligned), // corre b a la derecha hasta alinear los exponentes
    LOAD(rightSignificand), PUSH(2), MOD, LOAD(-6), OR, STORE(-6), LOAD(rightSignificand), PUSH(2), DIV, STORE(rightSignificand), LOAD(-7), PUSH(1), SUB, STORE(-7), JUMP(addShift), // acumula el bit perdido en el sticky
    LABEL(addAligned), LOAD(-6), LOAD(rightSignificand), PUSH(2), MOD, NOT, AND, BF(addSticky), LOAD(rightSignificand), PUSH(1), ADD, STORE(rightSignificand), // si se perdieron bits, prende el bit 0 de b
    LABEL(addSticky), LOAD(leftSign), LOAD(rightSign), EQ, BF(addDifferentSigns), LOAD(leftSignificand), LOAD(rightSignificand), ADD, STORE(leftSignificand), JUMP(addNormalize), // mismo signo: suma las mantisas
    LABEL(addDifferentSigns), LOAD(leftSignificand), LOAD(rightSignificand), EQ, BF(addNotCancelled) // distinto signo: resta la menor de la mayor
  ) ++ result(List(PUSH(0)), addEnd) ++ List( // se cancelan: +0, como en Java
    LABEL(addNotCancelled), LOAD(leftSignificand), LOAD(rightSignificand), GT, BF(addRightBigger), LOAD(leftSignificand), LOAD(rightSignificand), SUB, STORE(leftSignificand), JUMP(addNormalize),
    LABEL(addRightBigger), LOAD(rightSignificand), LOAD(leftSignificand), SUB, STORE(leftSignificand), LOAD(rightSign), STORE(leftSign), // b es mayor: el signo es el de b
    LABEL(addNormalize), LOAD(leftSignificand), PUSH(normalBound), LT, BF(addPack), // normaliza a [2^30, 2^31)
    LOAD(leftSignificand), PUSH(2), MUL, STORE(leftSignificand), LOAD(leftExponent), PUSH(1), SUB, STORE(leftExponent), JUMP(addNormalize),
    LABEL(addPack), LOAD(leftSign), LOAD(leftExponent), LOAD(leftSignificand), PUSH_LABEL(packLabel), CALL, STORE(4), // redondea y arma el float
    LABEL(addEnd), FMEM(8), STOREFP, RET(1) // libera las locales, restaura fp y saca b
  )

  private val multiplyRoutine: List[Instruction] = List(
    LABEL(multiplyLabel), LOADFP, LOADSP, STOREFP // float_mul(a, b): a en 4, b en 3, resultado en 4
  ) ++ unpackOperands ++ List(
    RMEM(7), // mitades de 12 bits de las mantisas en -6..-9, parte media en -10, sticky en -11 y producto en -12
    LOAD(leftSign), LOAD(rightSign), NE, STORE(leftSign) // signo del resultado
  ) ++ isNaN(leftExponent, leftSignificand) ++ isNaN(rightExponent, rightSignificand) ++ List(OR, BF(multiplyNotNaN), LABEL(multiplyNaN)) ++ result(List(PUSH(nanBits)), multiplyEnd) ++ List(
    LABEL(multiplyNotNaN)
  ) ++ isInfinite(leftExponent, leftSignificand) ++ List(BF(multiplyLeftFinite)) ++ isZero(rightExponent, rightSignificand) ++ List(BT(multiplyNaN)) ++ result(signed(infinityBits), multiplyEnd) ++ List( // infinito por cero es NaN
    LABEL(multiplyLeftFinite)
  ) ++ isInfinite(rightExponent, rightSignificand) ++ List(BF(multiplyRightFinite)) ++ isZero(leftExponent, leftSignificand) ++ List(BT(multiplyNaN)) ++ result(signed(infinityBits), multiplyEnd) ++ List(
    LABEL(multiplyRightFinite)
  ) ++ isZero(leftExponent, leftSignificand) ++ isZero(rightExponent, rightSignificand) ++ List(OR, BF(multiplyNonZero)) ++ result(signed(0), multiplyEnd) ++ List( // un cero da cero con signo
    LABEL(multiplyNonZero)
  ) ++ normalize(leftExponent, leftSignificand, "float_mul_left") ++ normalize(rightExponent, rightSignificand, "float_mul_right") ++ List(
    LOAD(leftSignificand), PUSH(4096), DIV, STORE(-6), LOAD(leftSignificand), PUSH(4096), MOD, STORE(-7), // a = alto * 2^12 + bajo
    LOAD(rightSignificand), PUSH(4096), DIV, STORE(-8), LOAD(rightSignificand), PUSH(4096), MOD, STORE(-9), // b = alto * 2^12 + bajo
    LOAD(-6), LOAD(-9), MUL, LOAD(-7), LOAD(-8), MUL, ADD, LOAD(-7), LOAD(-9), MUL, PUSH(4096), DIV, ADD, STORE(-10), // t = productos cruzados + bajo * bajo / 2^12
    LOAD(-7), LOAD(-9), MUL, PUSH(4096), MOD, PUSH(0), NE, STORE(-11), // sticky con los 12 bits perdidos de bajo * bajo
    LOAD(-6), LOAD(-8), MUL, PUSH(128), MUL, LOAD(-10), PUSH(32), DIV, ADD, STORE(-12), // u = alto * alto * 2^7 + t / 2^5: los bits altos del producto de 48 bits, en [2^29, 2^31)
    LOAD(-10), PUSH(32), MOD, PUSH(0), NE, LOAD(-11), OR, STORE(-11), // sticky con los 5 bits perdidos de t
    LOAD(leftExponent), LOAD(rightExponent), ADD, PUSH(127), SUB, STORE(leftExponent), // u * 2^(ea + eb - 127 - 156) es el producto
    LOAD(-12), PUSH(normalBound), LT, BF(multiplyNormalized), LOAD(-12), PUSH(2), MUL, STORE(-12), LOAD(leftExponent), PUSH(1), SUB, STORE(leftExponent), // normaliza a [2^30, 2^31)
    LABEL(multiplyNormalized), LOAD(-11), LOAD(-12), PUSH(2), MOD, NOT, AND, BF(multiplyPack), LOAD(-12), PUSH(1), ADD, STORE(-12), // si se perdieron bits, prende el bit 0
    LABEL(multiplyPack), LOAD(leftSign), LOAD(leftExponent), LOAD(-12), PUSH_LABEL(packLabel), CALL, STORE(4), // redondea y arma el float
    LABEL(multiplyEnd), FMEM(13), STOREFP, RET(1) // libera las locales, restaura fp y saca b
  )

  private val divideRoutine: List[Instruction] = List(
    LABEL(divideLabel), LOADFP, LOADSP, STOREFP // float_div(a, b): a en 4, b en 3, resultado en 4
  ) ++ unpackOperands ++ List(
    RMEM(1), // cociente en -6
    LOAD(leftSign), LOAD(rightSign), NE, STORE(leftSign) // signo del resultado
  ) ++ isNaN(leftExponent, leftSignificand) ++ isNaN(rightExponent, rightSignificand) ++ List(OR, BF(divideNotNaN), LABEL(divideNaN)) ++ result(List(PUSH(nanBits)), divideEnd) ++ List(
    LABEL(divideNotNaN)
  ) ++ isInfinite(leftExponent, leftSignificand) ++ List(BF(divideLeftFinite)) ++ isInfinite(rightExponent, rightSignificand) ++ List(BT(divideNaN)) ++ result(signed(infinityBits), divideEnd) ++ List( // infinito sobre infinito es NaN
    LABEL(divideLeftFinite)
  ) ++ isInfinite(rightExponent, rightSignificand) ++ List(BT(divideZero)) ++ isZero(rightExponent, rightSignificand) ++ List(BF(divideRightNonZero)) ++ isZero(leftExponent, leftSignificand) ++ List( // sobre infinito da cero
    BT(divideNaN) // cero sobre cero es NaN
  ) ++ result(signed(infinityBits), divideEnd) ++ List( // sobre cero da infinito
    LABEL(divideRightNonZero)
  ) ++ isZero(leftExponent, leftSignificand) ++ List(BF(divideNonZero), LABEL(divideZero)) ++ result(signed(0), divideEnd) ++ List(
    LABEL(divideNonZero)
  ) ++ normalize(leftExponent, leftSignificand, "float_div_left") ++ normalize(rightExponent, rightSignificand, "float_div_right") ++ List(
    LOAD(leftExponent), LOAD(rightExponent), SUB, PUSH(157), ADD, STORE(leftExponent), PUSH(0), STORE(-6), // después de n pasos el cociente q vale q * 2^(ea - eb + 157 - n - 156)
    LABEL(divideLoop), LOAD(-6), PUSH(2), MUL, STORE(-6), LOAD(leftSignificand), LOAD(rightSignificand), GE, BF(divideNoSubtraction), // división larga: q = 2q
    LOAD(leftSignificand), LOAD(rightSignificand), SUB, STORE(leftSignificand), LOAD(-6), PUSH(1), ADD, STORE(-6), // si el resto alcanza, resta el divisor y q++
    LABEL(divideNoSubtraction), LOAD(leftSignificand), PUSH(2), MUL, STORE(leftSignificand), LOAD(leftExponent), PUSH(1), SUB, STORE(leftExponent), // resto = 2 * resto
    LOAD(-6), PUSH(normalBound), LT, BT(divideLoop), // hasta que q llegue a [2^30, 2^31)
    LOAD(leftSignificand), PUSH(0), NE, LOAD(-6), PUSH(2), MOD, NOT, AND, BF(dividePack), LOAD(-6), PUSH(1), ADD, STORE(-6), // si queda resto, prende el bit 0
    LABEL(dividePack), LOAD(leftSign), LOAD(leftExponent), LOAD(-6), PUSH_LABEL(packLabel), CALL, STORE(4), // redondea y arma el float
    LABEL(divideEnd), FMEM(7), STOREFP, RET(1) // libera las locales, restaura fp y saca b
  )

  private val remainderRoutine: List[Instruction] = List(
    LABEL(remainderLabel), LOADFP, LOADSP, STOREFP // float_rem(a, b): a en 4, b en 3, resultado en 4 con el signo de a (el resultado es exacto)
  ) ++ unpackOperands ++ List(
    RMEM(1) // pasos que faltan en -6
  ) ++ isNaN(leftExponent, leftSignificand) ++ isNaN(rightExponent, rightSignificand) ++ List(OR) ++ isInfinite(leftExponent, leftSignificand) ++ List(OR) ++ isZero(rightExponent, rightSignificand) ++ List(
    OR, BF(remainderFinite) // NaN si alguno es NaN, a es infinito o b es cero
  ) ++ result(List(PUSH(nanBits)), remainderEnd) ++ List(
    LABEL(remainderFinite)
  ) ++ isInfinite(rightExponent, rightSignificand) ++ isZero(leftExponent, leftSignificand) ++ List(OR, BT(remainderEnd)) ++ // b infinito o a cero: el resultado es a
    normalize(leftExponent, leftSignificand, "float_rem_left") ++ normalize(rightExponent, rightSignificand, "float_rem_right") ++ List(
    LOAD(leftExponent), LOAD(rightExponent), LT, BT(remainderEnd), // |a| < |b|: el resultado es a
    LOAD(leftSignificand), LOAD(rightSignificand), MOD, STORE(leftSignificand), LOAD(leftExponent), LOAD(rightExponent), SUB, STORE(-6), // r = ma % mb, en la escala de b
    LABEL(remainderLoop), LOAD(-6), PUSH(0), GT, BF(remainderReduced), // por cada bit que a tiene de más: r = 2r % mb
    LOAD(leftSignificand), PUSH(2), MUL, LOAD(rightSignificand), MOD, STORE(leftSignificand), LOAD(-6), PUSH(1), SUB, STORE(-6), JUMP(remainderLoop),
    LABEL(remainderReduced), LOAD(leftSignificand), PUSH(0), EQ, BF(remainderNonZero)
  ) ++ result(signed(0), remainderEnd) ++ List( // resto 0: cero con el signo de a
    LABEL(remainderNonZero), LOAD(rightExponent), PUSH(6), ADD, STORE(leftExponent), // r * 2^(eb - 150) = r * 2^(eb + 6 - 156)
    LABEL(remainderNormalize), LOAD(leftSignificand), PUSH(normalBound), LT, BF(remainderPack), // normaliza a [2^30, 2^31)
    LOAD(leftSignificand), PUSH(2), MUL, STORE(leftSignificand), LOAD(leftExponent), PUSH(1), SUB, STORE(leftExponent), JUMP(remainderNormalize),
    LABEL(remainderPack), LOAD(leftSign), LOAD(leftExponent), LOAD(leftSignificand), PUSH_LABEL(packLabel), CALL, STORE(4), // arma el float (no redondea: el resto es exacto)
    LABEL(remainderEnd), FMEM(7), STOREFP, RET(1) // libera las locales, restaura fp y saca b
  )

  private def append(value: List[Instruction]): List[Instruction] = value ++ List(PUSH_LABEL(toStringAppend), CALL) // agrega al texto el caracter que deja value

  private def character(c: Char): List[Instruction] = append(List(PUSH(c.toInt)))

  private val digitAtIndex: List[Instruction] = List(LOAD(buffer), LOAD(index), ADD, LOADREF(0), PUSH(48), ADD) // caracter del dígito index del buffer

  private val appendDigits: List[Instruction] = List(PUSH_LABEL(toStringDigits), CALL) // agrega los dígitos del buffer desde index hasta limit (excluido)

  private val texts: List[Instruction] = List( // textos fijos con su longitud, como los nombres de clase, para copiarlos con string_from_name
    nanText -> "NaN", infinityText -> "Infinity", negativeInfinityText -> "-Infinity", zeroText -> "0.0", negativeZeroText -> "-0.0"
  ).map((label, value) => DW(label, List(value.length.toString, s"\"$value\"")))

  private val subroutines: List[Instruction] = List( // subrutinas sin marco propio: usan las locales de float_to_string porque no cambian fp
    LABEL(toStringAppend), SWAP, LOAD(text), LOAD(position), ADD, SWAP, STOREREF(0), // append: el caracter queda debajo de la dirección de retorno; lo guarda en texto + position
    LOAD(position), PUSH(1), ADD, STORE(position), RET(0), // position++ y vuelve
    LABEL(toStringDigits), LOAD(index), LOAD(limit), LT, BF(toStringDigitsEnd) // digits: mientras index < limit
  ) ++ append(digitAtIndex) ++ List(
    LOAD(index), PUSH(1), ADD, STORE(index), JUMP(toStringDigits), // agrega el dígito index e index++
    LABEL(toStringDigitsEnd), RET(0)
  )

  private def limitAtLeast(value: List[Instruction], label: String): List[Instruction] = // limit = max(cantidad de dígitos significativos, value)
    List(LOAD(significantDigits), STORE(limit)) ++ value ++ List(LOAD(limit), GT, BF(label)) ++ value ++ List(STORE(limit), LABEL(label))

  private val special: List[Instruction] = List(
    LOAD(exponent), PUSH(255), EQ, BF(toStringFinite), // exponente 255: NaN o infinito
    LOAD(significand), PUSH(0), NE, BF(toStringInfinite), PUSH_LABEL(nanText), JUMP(toStringSpecial), // con fracción distinta de 0 es NaN
    LABEL(toStringInfinite), LOAD(sign), BF(toStringPositiveInfinite), PUSH_LABEL(negativeInfinityText), JUMP(toStringSpecial),
    LABEL(toStringPositiveInfinite), PUSH_LABEL(infinityText), JUMP(toStringSpecial),
    LABEL(toStringFinite), LOAD(exponent), PUSH(0), EQ, LOAD(significand), PUSH(0), EQ, AND, BF(toStringNonZero), LOAD(sign), BF(toStringPositiveZero), // exponente y fracción 0: cero con signo
    PUSH_LABEL(negativeZeroText), JUMP(toStringSpecial),
    LABEL(toStringPositiveZero), PUSH_LABEL(zeroText),
    LABEL(toStringSpecial), RMEM(1), SWAP, PUSH_LABEL(StringRoutines.fromNameLabel), CALL, STORE(4), JUMP(toStringEnd) // copia el texto fijo al heap y lo devuelve
  )

  private val expansion: List[Instruction] = List(
    LABEL(toStringNonZero), LOAD(exponent), PUSH(0), EQ, BF(toStringNormal), PUSH(-149), STORE(exponent), JUMP(toStringInteger), // subnormal: vale fracción * 2^-149
    LABEL(toStringNormal), LOAD(significand), PUSH(hiddenBit), ADD, STORE(significand), LOAD(exponent), PUSH(150), SUB, STORE(exponent), // normal: (fracción + 2^23) * 2^(exponente - 150)
    LABEL(toStringInteger), LOADFP, PUSH(-(localCells + bufferCells - 1)), ADD, STORE(buffer), // buffer de dígitos decimales en la pila, debajo de las locales, el menos significativo primero (m * 5^149 tiene a lo sumo 113)
    LOAD(exponent), PUSH(0), LT, BF(toStringPowerOfTwo), // m * 2^e con e < 0 es m * 5^-e / 10^-e: se multiplica por 5 y los últimos -e dígitos son decimales
    PUSH(48828125), STORE(bigFactor), PUSH(5), STORE(smallFactor), LOAD(exponent), NEG, STORE(steps), LOAD(exponent), NEG, STORE(fractionDigits), JUMP(toStringScale), // de a 5^11 mientras se pueda
    LABEL(toStringPowerOfTwo), PUSH(2048), STORE(bigFactor), PUSH(2), STORE(smallFactor), LOAD(exponent), STORE(steps), PUSH(0), STORE(fractionDigits), // con e >= 0 se multiplica por 2, de a 2^11
    LABEL(toStringScale), PUSH(0), STORE(length), LOAD(significand), STORE(carry), JUMP(toStringMultiply), // el buffer arranca vacío y el acarreo inicial m carga sus dígitos
    LABEL(toStringScaleLoop), LOAD(steps), PUSH(0), GT, BF(toStringScaled), // mientras queden multiplicaciones
    LOAD(steps), PUSH(11), GE, BF(toStringSingleStep), LOAD(bigFactor), STORE(factor), LOAD(steps), PUSH(11), SUB, STORE(steps), JUMP(toStringStepReady), // once de una vez
    LABEL(toStringSingleStep), LOAD(smallFactor), STORE(factor), LOAD(steps), PUSH(1), SUB, STORE(steps), // o una sola
    LABEL(toStringStepReady), PUSH(0), STORE(carry),
    LABEL(toStringMultiply), PUSH(0), STORE(index), // multiplica el buffer por factor
    LABEL(toStringMultiplyLoop), LOAD(index), LOAD(length), LT, BF(toStringFlush), // para cada dígito
    LOAD(buffer), LOAD(index), ADD, LOADREF(0), LOAD(factor), MUL, LOAD(carry), ADD, STORE(product), // producto = dígito * factor + acarreo
    LOAD(buffer), LOAD(index), ADD, LOAD(product), PUSH(10), MOD, STOREREF(0), LOAD(product), PUSH(10), DIV, STORE(carry), // el dígito es producto % 10 y el acarreo producto / 10
    LOAD(index), PUSH(1), ADD, STORE(index), JUMP(toStringMultiplyLoop), // index++
    LABEL(toStringFlush), LOAD(carry), PUSH(0), NE, BF(toStringScaleLoop), // mientras quede acarreo, agrega dígitos al final
    LOAD(buffer), LOAD(length), ADD, LOAD(carry), PUSH(10), MOD, STOREREF(0), LOAD(carry), PUSH(10), DIV, STORE(carry),
    LOAD(length), PUSH(1), ADD, STORE(length), JUMP(toStringFlush), // length++
    LABEL(toStringScaled)
  )

  private val rounding: List[Instruction] = List(
    LOAD(length), PUSH(1), SUB, LOAD(fractionDigits), SUB, STORE(decimalExponent), // exponente decimal del primer dígito
    PUSH(0), STORE(digits), LOAD(length), STORE(index), // toma los 7 dígitos más significativos (siempre hay al menos 7)
    LABEL(toStringLeading), LOAD(digits), PUSH(10), MUL, LOAD(buffer), LOAD(index), ADD, LOADREF(-1), ADD, STORE(digits), // digits = digits * 10 + dígito index - 1
    LOAD(index), PUSH(1), SUB, STORE(index), LOAD(length), LOAD(index), SUB, PUSH(7), LT, BT(toStringLeading), // index--; quedan index dígitos debajo
    PUSH(0), STORE(roundDigit), PUSH(0), STORE(sticky),
    LOAD(index), PUSH(0), GT, BF(toStringRounding), LOAD(buffer), LOAD(index), ADD, LOADREF(-1), STORE(roundDigit), LOAD(index), PUSH(1), SUB, STORE(index), // el octavo dígito decide el redondeo
    LABEL(toStringSticky), LOAD(index), PUSH(0), GT, BF(toStringRounding), // sticky si alguno de los de abajo no es 0
    LOAD(buffer), LOAD(index), ADD, LOADREF(-1), PUSH(0), NE, LOAD(sticky), OR, STORE(sticky), LOAD(index), PUSH(1), SUB, STORE(index), JUMP(toStringSticky),
    LABEL(toStringRounding), LOAD(roundDigit), PUSH(5), GT, LOAD(roundDigit), PUSH(5), EQ, LOAD(sticky), LOAD(digits), PUSH(2), MOD, OR, AND, OR, BF(toStringRounded), // redondeo al par
    LOAD(digits), PUSH(1), ADD, STORE(digits), LOAD(digits), PUSH(10000000), EQ, BF(toStringRounded), PUSH(1000000), STORE(digits), LOAD(decimalExponent), PUSH(1), ADD, STORE(decimalExponent), // 9999999 + 1 pasa a 1000000 con un exponente más
    LABEL(toStringRounded), LOAD(buffer), PUSH(0), STOREREF(7), PUSH(7), STORE(index), // reusa el buffer: los 7 dígitos, el más significativo primero, y un 0 después
    LABEL(toStringSplit), LOAD(buffer), LOAD(index), ADD, LOAD(digits), PUSH(10), MOD, STOREREF(-1), LOAD(digits), PUSH(10), DIV, STORE(digits), // dígito index - 1 = digits % 10
    LOAD(index), PUSH(1), SUB, STORE(index), LOAD(index), PUSH(0), GT, BT(toStringSplit),
    PUSH(7), STORE(significantDigits), // descarta los ceros del final, dejando al menos un dígito
    LABEL(toStringTrim), LOAD(significantDigits), PUSH(1), GT, LOAD(buffer), LOAD(significantDigits), ADD, LOADREF(-1), PUSH(0), EQ, AND, BF(toStringTrimmed),
    LOAD(significantDigits), PUSH(1), SUB, STORE(significantDigits), JUMP(toStringTrim),
    LABEL(toStringTrimmed)
  )

  private val formatting: List[Instruction] = List(
    LOAD(buffer), PUSH(textStart), ADD, STORE(text), PUSH(0), STORE(position), // el texto se arma en el buffer, después de los dígitos, y se copia al heap al final
    LOAD(sign), BF(toStringUnsigned)
  ) ++ character('-') ++ List(
    LABEL(toStringUnsigned), LOAD(decimalExponent), PUSH(-3), LT, LOAD(decimalExponent), PUSH(7), GE, OR, BF(toStringPlain), // notación científica si el exponente decimal está fuera de [-3, 7)
    PUSH(0), STORE(index)
  ) ++ append(digitAtIndex) ++ character('.') ++ List(PUSH(1), STORE(index)) ++ limitAtLeast(List(PUSH(2)), toStringScientificLimit) ++ appendDigits ++ character('E') ++ List(
    LOAD(decimalExponent), PUSH(0), LT, BF(toStringPositiveExponent), LOAD(decimalExponent), NEG, STORE(decimalExponent)
  ) ++ character('-') ++ List(
    LABEL(toStringPositiveExponent), LOAD(decimalExponent), PUSH(10), GE, BF(toStringOneDigitExponent) // el exponente tiene a lo sumo 2 dígitos
  ) ++ append(List(LOAD(decimalExponent), PUSH(10), DIV, PUSH(48), ADD)) ++ List(
    LABEL(toStringOneDigitExponent)
  ) ++ append(List(LOAD(decimalExponent), PUSH(10), MOD, PUSH(48), ADD)) ++ List(
    JUMP(toStringWritten),
    LABEL(toStringPlain), LOAD(decimalExponent), PUSH(0), LT, BF(toStringIntegerPart) // menor que 1: 0. y -exponente - 1 ceros antes de los dígitos
  ) ++ character('0') ++ character('.') ++ List(
    LOAD(decimalExponent), PUSH(1), ADD, STORE(index),
    LABEL(toStringZeros), LOAD(index), PUSH(0), LT, BF(toStringZerosEnd)
  ) ++ character('0') ++ List(
    LOAD(index), PUSH(1), ADD, STORE(index), JUMP(toStringZeros),
    LABEL(toStringZerosEnd), LOAD(significantDigits), STORE(limit)
  ) ++ appendDigits ++ List(
    JUMP(toStringWritten),
    LABEL(toStringIntegerPart), PUSH(0), STORE(index), LOAD(decimalExponent), PUSH(1), ADD, STORE(limit) // parte entera: los primeros exponente + 1 dígitos
  ) ++ appendDigits ++ character('.') ++ limitAtLeast(List(LOAD(decimalExponent), PUSH(2), ADD), toStringFractionLimit) ++ appendDigits ++ List( // al menos un decimal
    LABEL(toStringWritten), RMEM(1), LOAD(position), PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, STORE(string), // String del tamaño justo: VT, longitud, caracteres y terminador
    LOAD(string), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), LOAD(string), LOAD(position), STOREREF(1), // desplazamiento 0: VT de String; desplazamiento 1: longitud
    LOAD(string), LOAD(position), ADD, PUSH(0), STOREREF(2), // terminador 0
    LABEL(toStringCopy), LOAD(position), PUSH(0), GT, BF(toStringCopied), LOAD(position), PUSH(1), SUB, STORE(position), // copia el texto de atrás para adelante
    LOAD(string), LOAD(position), ADD, LOAD(text), LOAD(position), ADD, LOADREF(0), STOREREF(2), JUMP(toStringCopy), // caracter position al desplazamiento position + 2
    LABEL(toStringCopied), LOAD(string), STORE(4) // deja el String en la celda de retorno
  )

  private val floatToString: List[Instruction] = (DATA :: texts) ++ List(
    CODE, LABEL(toStringLabel), LOADFP, LOADSP, STOREFP, // float_to_string(x): x en 3, retorno en 4
    LOAD(3), PUSH(0), PUSH(0), PUSH_LABEL(unpackLabel), CALL, // signo, exponente y fracción quedan en las locales 0, -1 y -2
    RMEM(localCells + bufferCells - 3) // el resto de las locales y el buffer
  ) ++ special ++ expansion ++ rounding ++ formatting ++ List(
    LABEL(toStringEnd), FMEM(localCells + bufferCells), STOREFP, RET(1) // libera las locales y el buffer, restaura fp y saca el parámetro
  ) ++ subroutines

  val negation: List[Instruction] = List(PUSH(signBit), ADD) // menos unario: invierte el bit de signo sumando el mínimo int

  val fromInt: List[Instruction] = List(PUSH_LABEL(fromIntLabel), CALL) // convierte a float el int del tope

  val comparison: List[Instruction] = List(PUSH_LABEL(compareLabel), CALL) // compara los dos floats del tope: -1, 0, 1 o 2 si alguno es NaN

  val addition: List[Instruction] = List(PUSH_LABEL(addLabel), CALL) // suma los dos floats del tope

  val multiplication: List[Instruction] = List(PUSH_LABEL(multiplyLabel), CALL) // multiplica los dos floats del tope

  val division: List[Instruction] = List(PUSH_LABEL(divideLabel), CALL) // divide los dos floats del tope

  val remainder: List[Instruction] = List(PUSH_LABEL(remainderLabel), CALL) // resto de los dos floats del tope, como el % de Java

  val routines: List[List[Instruction]] = List(unpack, pack, fromIntRoutine, compareRoutine, addRoutine, multiplyRoutine, divideRoutine, remainderRoutine, floatToString)
