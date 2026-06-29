package com.imedisync.isyncwave.signal.files

import com.imedisync.isyncwave.common.util.edf4j.EDFConstants
import java.nio.ByteBuffer
import java.text.DecimalFormat
import kotlin.math.floor

class WriteHelper {
    companion object {
        fun put(
            bb: ByteBuffer, lengthPerValue: Int, values: Array<Double>, df: DecimalFormat
        ) {
            for (value in values) {
                put(bb, lengthPerValue, value, df)
            }
        }

        fun put(bb: ByteBuffer, length: Int, value: Double, df: DecimalFormat) {
            if (floor(value) == value) {
                put(bb, length, value.toInt())
            } else {
                put(bb, length, df.format(value))
            }
        }

        fun put(bb: ByteBuffer, lengthPerValue: Int, values: Array<Int>) {
            for (value in values) {
                put(bb, lengthPerValue, value)
            }
        }

        fun put(bb: ByteBuffer, length: Int, value: Int) {
            put(bb, length, value.toString())
        }

        fun put(bb: ByteBuffer, lengthPerValue: Int, values: Array<String>) {
            for (value in values) {
                put(bb, lengthPerValue, value)
            }
        }

        fun put(bb: ByteBuffer, length: Int, value: String) {
            val valueBuffer = ByteBuffer.allocate(length)
            valueBuffer.put(value.toByteArray(EDFConstants.CHARSET))

            while (valueBuffer.remaining() > 0) {
                valueBuffer.put(" ".toByteArray())
            }
            valueBuffer.rewind()
            bb.put(valueBuffer)
        }

        fun put(bb: ByteBuffer, values: Array<ByteArray>) {
            for (`val` in values) {
                bb.put(`val`)
            }
        }
    }
}