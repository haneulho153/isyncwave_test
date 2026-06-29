package com.imedisync.isyncwave.signal.read

import com.imedisync.isyncwave.signal.files.ChannelXorEncryptInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelXORDecUnitTest {

    @Test
    fun byteKeyGenerateTest() {
        val expected = (0 until (19 * 20)).map { it ->
            when (it % 8) {
                0 -> arrayOf(0, 1, 20)
                1 -> arrayOf(12, 21, 8)
                2 -> arrayOf(24, 9, 28)
                3 -> arrayOf(4, 29, 16)
                4 -> arrayOf(16, 17, 4)
                5 -> arrayOf(28, 5, 24)
                6 -> arrayOf(8, 25, 12)
                7 -> arrayOf(20, 13, 32)
                else -> arrayOf()
            }
        }
        val key = byteArrayOf(
            1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
            17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32
        )

        val xorInfo = (0 until 19).map {
            ChannelXorEncryptInfo(String(key), 250, it)
        }

        for (sec in 0 until 20) {
            for (c in xorInfo.indices) {
                val info = xorInfo[c]
                val bytes = info.byteKeyWithIndex(sec)
                val exp = expected[(sec * 19) + c]
                assertEquals(500, bytes.size)
                assertEquals(exp[1].toByte(), bytes.first())
                assertEquals(exp[2].toByte(), bytes.last())
            }
        }
    }

}