package com.imedisync.isyncwave.signal

import com.imedisync.isyncwave.common.util.negativeRegex
import java.math.BigInteger
import java.util.*

abstract class PacketConverter {

    // 리얼타임 필터링 비슷한거 있어야 함
    // edf 와 다르게 min/max 가 없기 때문

    abstract fun samplePerPacket(): UInt

    class DefaultPacketConverter : PacketConverter() {
        override fun samplePerPacket(): UInt {
            // 0.016 * 62.5 = 1초
            // 4 * 62.5
            // 4 samples in 16 ms
            return 4u
        }
    }

    class RealTimePacketConverter internal constructor() : PacketConverter() {

        override fun samplePerPacket(): UInt {
            return 4u
        }

        companion object {

            private fun convertToRealtimeDouble(hex: String): Double {
                val isNegative = hex.contains(negativeRegex)
                val b = BigInteger(hex, 16)
                val res: Long = if (isNegative) {
                    // Negative number
                    b.subtract(BigInteger.ONE.shiftLeft(hex.length * 4)).toLong()
                } else {
                    b.toLong()
                }
                return res * 0.000217213
            }
        }

        fun convertSignal(
            data: ByteArray,
            wave: WaveDevice
        ): Pair<List<ArrayList<Double>>, List<Double>> {
            val arr = LinkedList(data.map { String.format("%02X", it) })
            // 228 / 19 = 12 : (3 * 4)
            val per = samplePerPacket().toInt()
            val sb = StringBuilder()
            val oneTimeEEGPacket = (0..18).map { ArrayList<Double>() }
            val channels = wave.eegChannelIndices
            for (s in 0 until per) {

                for (i in channels.iterator()) {
                    for (b in 0 until 3) {
                        sb.append(arr.removeFirst())
                    }
                    val value = convertToRealtimeDouble(sb.toString())
                    oneTimeEEGPacket[i].add(value)
                    sb.clear()
                }
            }

            val oneTimePPGPacket = DoubleArray(2) {
                convertToRealtimeDouble(
                    (0..2).joinToString("") { arr.removeFirst() }
                )
            }.toList()

            return Pair(oneTimeEEGPacket, oneTimePPGPacket)
        }
    }

    companion object {
        fun defaultTimeConverter(): DefaultPacketConverter {
            return DefaultPacketConverter()
        }

        fun realTimeConverter(): RealTimePacketConverter {
            return RealTimePacketConverter()
        }
    }
}
