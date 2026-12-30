package li.songe.json5

/**
 * A parsed JSON5 number in normalized form. Use [Json5Document.text] with the
 * containing [Json5NumberLiteral] when the original source spelling is needed.
 */
public class Json5Number internal constructor(
    public val value: String,
) : Number() {
    override fun toString(): String {
        return value
    }

    override fun toByte(): Byte {
        return toInt().toByte()
    }

    override fun toDouble(): Double {
        return value.toDouble()
    }

    override fun toFloat(): Float {
        return toDouble().toFloat()
    }

    override fun toInt(): Int {
        val first = value[0]
        val negative = first == '-'
        var result = if (negative) 0 else first - '0'
        if (result !in 0..9) return toDouble().toInt()

        for (i in 1 until value.length) {
            val digit = value[i] - '0'
            if (digit !in 0..9) return toDouble().toInt()
            if (result >= Int.MAX_VALUE / 10 && result > (Int.MAX_VALUE - digit) / 10) {
                // A negative exponent can bring the value back into range.
                for (j in i + 1 until value.length) {
                    if (value[j] !in '0'..'9') return toDouble().toInt()
                }
                return if (negative) Int.MIN_VALUE else Int.MAX_VALUE
            }
            result = result * 10 + digit
        }
        return if (negative) -result else result
    }

    override fun toLong(): Long {
        val first = value[0]
        val negative = first == '-'
        val initial = if (negative) 0 else first - '0'
        val length = if (negative) value.lastIndex else value.length
        if (initial !in 0..9 || length > 19) return toDouble().toLong()

        // The first 18 decimal digits always fit in a Long.
        val end = if (length == 19) value.lastIndex else value.length
        var result = initial.toLong()
        for (i in 1 until end) {
            val digit = value[i] - '0'
            if (digit !in 0..9) return toDouble().toLong()
            result = result * 10 + digit
        }

        if (length == 19) {
            val digit = value.last() - '0'
            if (digit !in 0..9) return toDouble().toLong()
            if (result > (Long.MAX_VALUE - digit) / 10) {
                return if (negative) Long.MIN_VALUE else Long.MAX_VALUE
            }
            result = result * 10 + digit
        }
        return if (negative) -result else result
    }

    override fun toShort(): Short {
        return toInt().toShort()
    }
}
