package com.imedisync.isyncwave.signal.files

import com.imedisync.isyncwave.common.util.Mathematics

class ChannelXorEncryptInfo(
    key: String,
    sampleSize: Int,
    channelIdx: Int
) {

    private val byteKey: ByteArray = key.toByteArray()
    private val keySize: Int = byteKey.size
    private val step: Int
    private val range: IntRange// = (0 until (2))
    private val padding: Int

    init {
        // key ex : 14bb5db041c425b06df97a24ee6d5940
        padding = Mathematics.remainAtMultiple(keySize, sampleSize * 2 * channelIdx)
        val m = Mathematics.leastCommonMultiple(keySize, padding)
        val div = m / padding // 8
        step = keySize / div * Short.SIZE_BYTES // 2

        val ss = sampleSize * 2
        val t = ss / keySize
        range = (0 until if (t * keySize < ss) t + 1 else t)
    }

    fun byteKeyWithIndex(idx: Int): ByteArray {
        val pd = (padding + (step * idx)) % keySize
        val begin = byteKey.takeLast(pd).toByteArray()
        val keys = begin + range.map { byteKey }.reduce { acc, bytes -> acc + bytes }
        return keys.take(500).toByteArray()
    }

}