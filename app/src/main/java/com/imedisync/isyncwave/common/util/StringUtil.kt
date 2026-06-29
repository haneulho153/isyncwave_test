package com.imedisync.isyncwave.common.util

import java.io.File
import java.io.FileInputStream
import java.math.BigInteger
import java.security.MessageDigest
import java.text.DecimalFormat
import java.util.*
import kotlin.experimental.or

object StringUtil {

    /**
     * 숫자를  소수 1째자리 표시
     */
    fun convertDecimal_0_0(number : Any): String {
        number?.let {
            val decimalFormat = DecimalFormat("#,##0.0") // 소수점 2자리까지 표시
            return decimalFormat.format(it)
        }
       return "0.0"
    }

    fun digest(file: File, engine: String): String {
        val md = MessageDigest.getInstance(engine)
        FileInputStream(file).use { fi ->
            val bytes = ByteArray(4096)
            while (true) {
                val length = fi.read(bytes)
                if (length <= 0) {
                    break
                }
                md.update(bytes, 0, length)
            }
            val byteData = md.digest()
            return String(byteData)
        }
    }

    /**
     * 스트링이 null 이면 공백을 리턴한다.
     * @param str
     * @return
     */
    fun getNullToSpace(str: Any?): String {
        return str?.toString() ?: ""
    }

    /**
     * 바이너리 스트링을 바이트배열로 변환
     *
     * @param s
     * @return
     */
    fun binaryStringToByteArray(s: String): ByteArray {
        val count = s.length / 8
        val b = ByteArray(count)
        for (i in 1 until count) {
            val t = s.substring((i - 1) * 8, i * 8)
            b[i - 1] = binaryStringToByte(t)
        }
        return b
    }

    /**
     * 바이너리 스트링을 바이트로 변환
     *
     * @param s
     * @return
     */
    fun binaryStringToByte(s: String): Byte {
        var ret: Byte = 0
        var total: Byte = 0
        for (i in 0..7) {
            ret = if (s[7 - i] == '1') (1 shl i).toByte() else 0
            total = (ret or total) as Byte
        }
        return total
    }
}

fun ByteArray.toHex(sp: String = ""): String = joinToString(sp) { eb -> "%02X".format(eb) }
fun String.toDec(): Number {
    val h = this.uppercase(Locale.getDefault())
    val isNegative = h.startsWith("8") || h.startsWith("9") ||
            h.startsWith("A") || h.startsWith("B") ||
            h.startsWith("C") || h.startsWith("D") ||
            h.startsWith("E") || h.startsWith("F")
    // Check if high bit is set.
    return if (isNegative) {
        // Negative number
        val subtrahend = BigInteger.ONE.shiftLeft(h.length * 4)
        // (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
        BigInteger(h, 16).subtract(subtrahend).toLong() * 0.000217213
    } else {
        // Positive number
        // (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
        BigInteger(h, 16).toLong() * 0.000217213
    }
}

val negativeRegex: Regex
    get() {
        return Regex("^[89ABCDEFabcdef]")
    }
