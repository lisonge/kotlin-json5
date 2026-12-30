package li.songe.json5

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class Json5NumberTest {
    private fun parse(source: String): Json5Number {
        return assertIs<Json5NumberLiteral>(Json5.parseToDocument(source).root).value
    }

    @Test
    fun convertsSingleDigitsWithAndWithoutASign() {
        for (digit in 0..9) {
            for (source in listOf("$digit", "+$digit", "-$digit")) {
                val number = parse(source)
                val expected = if (source.startsWith('-')) -digit else digit
                assertEquals(expected, number.toInt(), source)
                assertEquals(expected.toLong(), number.toLong(), source)
            }
        }
    }

    @Test
    fun convertsIntegersAcrossTheLongRange() {
        assertEquals(0L, parse("-0").toLong())
        assertEquals(999_999_999_999_999_999L, parse("+999999999999999999").toLong())
        assertEquals(-1_000_000_000_000_000_001L, parse("-1000000000000000001").toLong())
        assertEquals(Long.MAX_VALUE, parse("9223372036854775807").toLong())
        assertEquals(Long.MIN_VALUE + 1, parse("-9223372036854775807").toLong())
        assertEquals(Long.MIN_VALUE, parse("-0x8000000000000000").toLong())
    }

    @Test
    fun convertsNineAndTenDigitIntegers() {
        assertEquals(999_999_999, parse("+999999999").toInt())
        assertEquals(-1_000_000_000, parse("-1000000000").toInt())
        assertEquals(Int.MAX_VALUE - 1, parse("2147483646").toInt())
        assertEquals(Int.MIN_VALUE + 1, parse("-2147483647").toInt())
        assertEquals(Int.MIN_VALUE, parse("-0x80000000").toInt())
    }

    @Test
    fun clampsOutOfRangeIntegers() {
        assertEquals(Long.MAX_VALUE, parse("9223372036854775808").toLong())
        assertEquals(Long.MIN_VALUE, parse("-9223372036854775809").toLong())
        assertEquals(Long.MAX_VALUE, parse("9999999999999999999").toLong())
        assertEquals(Long.MIN_VALUE, parse("-123456789012345678901234567890").toLong())
        assertEquals(Int.MAX_VALUE, parse("2147483647").toInt())
        assertEquals(Int.MIN_VALUE, parse("-2147483648").toInt())
        assertEquals(Int.MAX_VALUE, parse("2147483648").toInt())
        assertEquals(Int.MIN_VALUE, parse("-2147483649").toInt())
        assertEquals(Int.MAX_VALUE, parse("9999999999").toInt())
        assertEquals(Int.MAX_VALUE, parse("10000000000").toInt())
        assertEquals(Int.MIN_VALUE, parse("-10000000000").toInt())
    }

    @Test
    fun narrowsBytesAndShortsAfterConvertingToInt() {
        assertEquals((-1).toByte(), parse("0xff").toByte())
        assertEquals(Byte.MAX_VALUE, parse("-129").toByte())
        assertEquals(Short.MIN_VALUE, parse("32768").toShort())
        assertEquals(Short.MAX_VALUE, parse("-32769").toShort())
        assertEquals((-1).toByte(), parse("2147483648").toByte())
        assertEquals(0.toShort(), parse("-2147483649").toShort())
    }

    @Test
    fun preservesFloatingPointConversions() {
        val sources = listOf(
            "-3.5", "1e3", "1.25e-2", "12345678.9", "-10000000000e-9",
            "9007199254740993.0", "9007199254740993e-1",
            "12345678901234567890e-19", "NaN", "Infinity", "-Infinity",
        )
        for (source in sources) {
            val number = parse(source)
            val expected = source.toDouble()
            assertEquals(expected.toInt(), number.toInt(), source)
            assertEquals(expected.toLong(), number.toLong(), source)
            assertEquals(expected.toFloat(), number.toFloat(), source)
        }
        assertEquals((-0.0f).toBits(), parse("-0").toFloat().toBits())
    }

    @Test
    fun roundTripsRandomIntegers() {
        val random = Random(5)
        repeat(1_000) {
            val int = random.nextInt()
            val long = random.nextLong()
            val number = Json5Number(int.toString())
            assertEquals(int, number.toInt())
            assertEquals(int.toByte(), number.toByte())
            assertEquals(int.toShort(), number.toShort())
            assertEquals(long, Json5Number(long.toString()).toLong())
        }
    }
}
