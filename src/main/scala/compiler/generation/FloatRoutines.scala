package compiler.generation

import compiler.entity.symbolTable.ClassST
import compiler.generation.Instruction.*

object FloatRoutines:
  val unpackLabel: String = "float_unpack"
  val packLabel: String = "float_pack"
  val toStringLabel: String = "float_to_string"
  val fromIntLabel: String = "int_to_float"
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
  private val toStringScientificDigits: String = "float_to_string_scientific_digits"
  private val toStringPositiveExponent: String = "float_to_string_positive_exponent"
  private val toStringOneDigitExponent: String = "float_to_string_one_digit_exponent"
  private val toStringPlain: String = "float_to_string_plain"
  private val toStringZeros: String = "float_to_string_zeros"
  private val toStringZerosEnd: String = "float_to_string_zeros_end"
  private val toStringSmallDigits: String = "float_to_string_small_digits"
  private val toStringIntegerPart: String = "float_to_string_integer_part"
  private val toStringIntegerDigits: String = "float_to_string_integer_digits"
  private val toStringFractionLimit: String = "float_to_string_fraction_limit"
  private val toStringFractionDigits: String = "float_to_string_fraction_digits"
  private val toStringWritten: String = "float_to_string_written"
  private val toStringCopy: String = "float_to_string_copy"
  private val toStringCopied: String = "float_to_string_copied"
  private val toStringEnd: String = "float_to_string_end"

  private val signBit: Int = Int.MinValue
  private val hiddenBit: Int = 8388608
  private val infinityBits: Int = 2139095040
  private val minimumIntBits: Int = -822083584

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

  private def append(value: List[Instruction]): List[Instruction] = // agrega al texto el caracter que deja value y avanza la posición
    List(LOAD(text), LOAD(position), ADD) ++ value ++ List(STOREREF(0), LOAD(position), PUSH(1), ADD, STORE(position))

  private def character(c: Char): List[Instruction] = append(List(PUSH(c.toInt)))

  private val digitAtIndex: List[Instruction] = List(LOAD(buffer), LOAD(index), ADD, LOADREF(0), PUSH(48), ADD) // caracter del dígito index del buffer

  private def appendDigits(loop: String): List[Instruction] = List( // agrega los dígitos del buffer desde index hasta limit (excluido)
    LABEL(loop), LOAD(index), LOAD(limit), LT, BF(s"${loop}_end")
  ) ++ append(digitAtIndex) ++ List(
    LOAD(index), PUSH(1), ADD, STORE(index), JUMP(loop), LABEL(s"${loop}_end")
  )

  private def limitAtLeast(value: List[Instruction], label: String): List[Instruction] = // limit = max(cantidad de dígitos significativos, value)
    List(LOAD(significantDigits), STORE(limit)) ++ value ++ List(LOAD(limit), GT, BF(label)) ++ value ++ List(STORE(limit), LABEL(label))

  private val special: List[Instruction] = List(
    LOAD(exponent), PUSH(255), EQ, BF(toStringFinite), // exponente 255: NaN o infinito
    LOAD(significand), PUSH(0), NE, BF(toStringInfinite) // con fracción distinta de 0 es NaN
  ) ++ StringRoutines.creation("NaN") ++ List(
    STORE(4), JUMP(toStringEnd), LABEL(toStringInfinite), LOAD(sign), BF(toStringPositiveInfinite)
  ) ++ StringRoutines.creation("-Infinity") ++ List(
    STORE(4), JUMP(toStringEnd), LABEL(toStringPositiveInfinite)
  ) ++ StringRoutines.creation("Infinity") ++ List(
    STORE(4), JUMP(toStringEnd),
    LABEL(toStringFinite), LOAD(exponent), PUSH(0), EQ, LOAD(significand), PUSH(0), EQ, AND, BF(toStringNonZero), LOAD(sign), BF(toStringPositiveZero) // exponente y fracción 0: cero con signo
  ) ++ StringRoutines.creation("-0.0") ++ List(
    STORE(4), JUMP(toStringEnd), LABEL(toStringPositiveZero)
  ) ++ StringRoutines.creation("0.0") ++ List(
    STORE(4), JUMP(toStringEnd)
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
  ) ++ append(digitAtIndex) ++ character('.') ++ List(PUSH(1), STORE(index)) ++ limitAtLeast(List(PUSH(2)), toStringScientificLimit) ++ appendDigits(toStringScientificDigits) ++ character('E') ++ List(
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
  ) ++ appendDigits(toStringSmallDigits) ++ List(
    JUMP(toStringWritten),
    LABEL(toStringIntegerPart), PUSH(0), STORE(index), LOAD(decimalExponent), PUSH(1), ADD, STORE(limit) // parte entera: los primeros exponente + 1 dígitos
  ) ++ appendDigits(toStringIntegerDigits) ++ character('.') ++ limitAtLeast(List(LOAD(decimalExponent), PUSH(2), ADD), toStringFractionLimit) ++ appendDigits(toStringFractionDigits) ++ List( // al menos un decimal
    LABEL(toStringWritten), RMEM(1), LOAD(position), PUSH(3), ADD, PUSH_LABEL(HeapRoutines.mallocLabel), CALL, STORE(string), // String del tamaño justo: VT, longitud, caracteres y terminador
    LOAD(string), PUSH_LABEL(ClassST.vtLabel("String")), STOREREF(0), LOAD(string), LOAD(position), STOREREF(1), // desplazamiento 0: VT de String; desplazamiento 1: longitud
    LOAD(string), LOAD(position), ADD, PUSH(0), STOREREF(2), // terminador 0
    LABEL(toStringCopy), LOAD(position), PUSH(0), GT, BF(toStringCopied), LOAD(position), PUSH(1), SUB, STORE(position), // copia el texto de atrás para adelante
    LOAD(string), LOAD(position), ADD, LOAD(text), LOAD(position), ADD, LOADREF(0), STOREREF(2), JUMP(toStringCopy), // caracter position al desplazamiento position + 2
    LABEL(toStringCopied), LOAD(string), STORE(4) // deja el String en la celda de retorno
  )

  private val floatToString: List[Instruction] = List(
    LABEL(toStringLabel), LOADFP, LOADSP, STOREFP, // float_to_string(x): x en 3, retorno en 4
    LOAD(3), PUSH(0), PUSH(0), PUSH_LABEL(unpackLabel), CALL, // signo, exponente y fracción quedan en las locales 0, -1 y -2
    RMEM(localCells + bufferCells - 3) // el resto de las locales y el buffer
  ) ++ special ++ expansion ++ rounding ++ formatting ++ List(
    LABEL(toStringEnd), FMEM(localCells + bufferCells), STOREFP, RET(1) // libera las locales y el buffer, restaura fp y saca el parámetro
  )

  val negation: List[Instruction] = List(PUSH(signBit), ADD) // menos unario: invierte el bit de signo sumando el mínimo int

  val fromInt: List[Instruction] = List(PUSH_LABEL(fromIntLabel), CALL) // convierte a float el int del tope

  val instructions: List[Instruction] = unpack ++ pack ++ fromIntRoutine ++ floatToString
