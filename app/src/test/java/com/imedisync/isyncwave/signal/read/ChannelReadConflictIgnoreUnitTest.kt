package com.imedisync.isyncwave.signal.read

import com.imedisync.isyncwave.LocalFileHelper
import com.imedisync.isyncwave.signal.ChannelReader
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test

class ChannelReadConflictIgnoreUnitTest {

    private val channelReader = ChannelReader(
        LocalFileHelper.fileFromPath(this, "C-10-63521297_20221019_103328_EC.edf"),
        padding = 250u,
        samplesPerRecord = 19u,
        sample = 250u,
        records = 120u,
        headerSize = 5120u,
        unitsInDigit = 0.012012129396505682,
        noiseFilter = NoiseFrequency.FREQUENCY_60.filter()
    )

    private val appliedIgnoreRange =
        channelReader.javaClass.getDeclaredMethod("appliedIgnoreRange", IntRange::class.java)

    private val ignoresField = channelReader.javaClass.getDeclaredField("ignores")
    private lateinit var ignores: ArrayList<IntRange>
    @Before
    fun setUp() {
        appliedIgnoreRange.isAccessible = true
        ignoresField.isAccessible = true
        ignores = ignoresField.get(channelReader) as ArrayList<IntRange>
    }


    @Test
    fun appendLeftIgnore() {
        // 앞을 추가
        channelReader.addIgnore(IntRange(2, 3))
        channelReader.addIgnore(IntRange(1, 2))
        // 2-3 : 1-2 => 1..3

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 3), ignores[0])
        assertEquals(118u, channelReader.getTotalSeconds())
    }

    @Test
    fun appendRightIgnoreWithPadding() {
        // 뒤에 추가 중간에 padding 있음
        channelReader.addIgnore(IntRange(1, 2))
        channelReader.addIgnore(IntRange(2, 3))
        // 1-2, 2-3 => 1-2, 3-4

        assertEquals(2, ignores.size)
        assertEquals(IntRange(1, 2), ignores[0])
        assertEquals(IntRange(3, 4), ignores[1])
        assertEquals(118u, channelReader.getTotalSeconds())
    }

    @Test
    fun appendRightIgnore() {
        // 뒤에 추가 ignore no padding
        // 1, 2 : 1, 2 => 1, 2 : 2, 3 => 1..3
        channelReader.addIgnore(IntRange(1, 2))
        channelReader.addIgnore(IntRange(1, 2))

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 3), ignores[0])
        assertEquals(118u, channelReader.getTotalSeconds())
    }

    @Test
    fun wrappingIgnore() {
        // 감싸는 형태

        channelReader.addIgnore(IntRange(2, 3))
        channelReader.addIgnore(IntRange(1, 3))

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 4), ignores[0])
        assertEquals(117u, channelReader.getTotalSeconds())

        ignores.clear()
        channelReader.addIgnore(IntRange(2, 3))
        channelReader.addIgnore(IntRange(1, 4))
        // 2-3, 1-4 -> 2-3, 1-5 -> 1-5

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 5), ignores[0])
        assertEquals(116u, channelReader.getTotalSeconds())

        ignores.clear()
        channelReader.addIgnore(IntRange(1, 2))
        channelReader.addIgnore(IntRange(1, 3))
        // 1, 2 : 1, 3 => 1, 2 : 2, 4 => 1..4

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 4), ignores[0])
        assertEquals(117u, channelReader.getTotalSeconds())
    }

    @Test
    fun wrappingMultipleIgnores() {
        // 여러개의 ignore 중복 처리
        channelReader.addIgnore(IntRange(2, 3))
        println(ignores)
        channelReader.addIgnore(IntRange(4, 5))
        println(ignores)
        channelReader.addIgnore(IntRange(2, 5))
        // 2-3, 4-5, 2-5 -> 2-3, 5-6, 2-6 -> 2-7

        assertEquals(1, ignores.size)
        assertEquals(IntRange(2, 7), ignores[0])
        assertEquals(115u, channelReader.getTotalSeconds())

        ignores.clear()
        channelReader.addIgnore(IntRange(2, 3))
        println(ignores)
        channelReader.addIgnore(IntRange(4, 5))
        println(ignores)
        channelReader.addIgnore(IntRange(1, 6))
        // 2-3, 4-5, 1-6 -> 2-3, 5-6, 1-8 -> 1-8

        assertEquals(1, ignores.size)
        assertEquals(IntRange(1, 8), ignores[0])
        assertEquals(113u, channelReader.getTotalSeconds())

    }
}
