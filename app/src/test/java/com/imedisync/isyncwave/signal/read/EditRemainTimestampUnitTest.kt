package com.imedisync.isyncwave.signal.read

import com.imedisync.isyncwave.LocalFileHelper
import com.imedisync.isyncwave.common.util.toRange
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.PacketConverter
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import com.imedisync.isyncwave.signal.status.EditMode
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Test

class EditRemainTimestampUnitTest {
    /**
        // 테스트 케이스
        // 온전하게 다 남기는거 0
        // 다 잘라 내는거 - 정상적인 시나리오에서는 없음 0
        // 시간 줄이는거 (앞) 0
        // 시간 줄이는거 (뒤)
        // 시간있는 스탬프 없애는거 0
        // 시간 없는 스탬프 없애는거 0
     */
    private val file = LocalFileHelper.fileFromPath(this, "C-10-63521297_20221019_103328_EC.edf")
    private val fileLoader = FileSignalLoader.Builder()
        .reference(file).frequency(NoiseFrequency.FREQUENCY_60)
        .converter(PacketConverter.defaultTimeConverter())
        .build()

    @Before
    fun setUp() {
        val field = fileLoader.javaClass.getDeclaredField("annotations")
        field.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val annotations = field.get(fileLoader) as ArrayList<StreamMarker>
        annotations.add(StreamMarker("0.0", "61.0", arrayOf("EC")))
        annotations.add(StreamMarker("40.0", "0.0", arrayOf("T")))
        annotations.add(StreamMarker("50.0", "0.0", arrayOf("A")))
        annotations.add(StreamMarker("61.0", "15.0", arrayOf("EO")))
        annotations.add(StreamMarker("62.0", "3.2", arrayOf("Z")))
        annotations.add(StreamMarker("63.6", "0.0", arrayOf("X")))
        annotations.add(StreamMarker("81.2", "0.0", arrayOf("Q")))
    }

    @Test
    fun remainAllStampsWithMultiRanges() {
        val editingRanges = (0 until fileLoader.numberOfSeconds).map { it.toRange() }
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()
        assertEquals(7, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(61.0, annotations[0].duration)
        assertEquals(40.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(50.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(61.0, annotations[3].onSet)
        assertEquals(15.0, annotations[3].duration)
        assertEquals(62.0, annotations[4].onSet)
        assertEquals(3.2, annotations[4].duration)
        assertEquals(63.6, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
        assertEquals(81.2, annotations[6].onSet)
        assertEquals(0.0, annotations[6].duration)
    }

    @Test
    fun remainAllStampsWithSingleRanges() {
        val editingRanges = listOf(IntRange(0, fileLoader.numberOfSeconds))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()
        assertEquals(7, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(61.0, annotations[0].duration)
        assertEquals(40.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(50.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(61.0, annotations[3].onSet)
        assertEquals(15.0, annotations[3].duration)
        assertEquals(62.0, annotations[4].onSet)
        assertEquals(3.2, annotations[4].duration)
        assertEquals(63.6, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
        assertEquals(81.2, annotations[6].onSet)
        assertEquals(0.0, annotations[6].duration)
    }

    @Test
    fun removeAllStampsWithMultiRanges() {
        val editingRanges = (85 until fileLoader.numberOfSeconds).map { it.toRange() }
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()
        assertEquals(0, annotations.size)
    }

    @Test
    fun removeAllStampsWithSingleRanges() {
        val editingRanges = listOf(IntRange(85, fileLoader.numberOfSeconds))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()
        assertEquals(0, annotations.size)
    }

    @Test
    fun decreaseOnSetAllStamps() {
        // 앞 시간 줄이는거
        val editingRanges = listOf(IntRange(30, fileLoader.numberOfSeconds))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()

        assertEquals(7, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(31.0, annotations[0].duration)
        assertEquals(10.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(20.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(31.0, annotations[3].onSet)
        assertEquals(15.0, annotations[3].duration)
        assertEquals(32.0, annotations[4].onSet)
        assertEquals(3.2, annotations[4].duration)
        assertEquals(33.6, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
        assertEquals(51.2, annotations[6].onSet)
        assertEquals(0.0, annotations[6].duration)
    }

    @Test
    fun decreaseDuration() {
        val editingRanges = listOf(IntRange(0, 19), IntRange(20, 100))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()
        assertEquals(7, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(60.0, annotations[0].duration)
        assertEquals(39.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(49.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(60.0, annotations[3].onSet)
        assertEquals(15.0, annotations[3].duration)
        assertEquals(61.0, annotations[4].onSet)
        assertEquals(3.2, annotations[4].duration)
        assertEquals(62.6, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
        assertEquals(80.2, annotations[6].onSet)
        assertEquals(0.0, annotations[6].duration)
    }

    @Test
    fun deleteStampWithNoDuration() {
        val editingRanges = listOf(IntRange(0, 40), IntRange(41, 100))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()

        assertEquals(6, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(60.0, annotations[0].duration)
        assertEquals(49.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(60.0, annotations[2].onSet)
        assertEquals(15.0, annotations[2].duration)
        assertEquals(61.0, annotations[3].onSet)
        assertEquals(3.2, annotations[3].duration)
        assertEquals(62.6, annotations[4].onSet)
        assertEquals(0.0, annotations[4].duration)
        assertEquals(80.2, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
    }

    @Test
    fun deleteStampWithHasDuration() {
        val editingRanges = listOf(IntRange(0, 62), IntRange(66, 100))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()

        assertEquals(5, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(61.0, annotations[0].duration)
        assertEquals(40.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(50.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(61.0, annotations[3].onSet)
        assertEquals(11.0, annotations[3].duration)
        assertEquals(77.2, annotations[4].onSet)
        assertEquals(0.0, annotations[4].duration)
    }

    @Test
    fun deleteStampWithOverOnSet() {
        val editingRanges = listOf(IntRange(0, 80))
        fileLoader.setEditingRanges(editingRanges)
        fileLoader.previewEdited(EditMode.REMAIN)

        val annotations = fileLoader.annotationEdited()

        assertEquals(6, annotations.size)
        assertEquals(0.0, annotations[0].onSet)
        assertEquals(61.0, annotations[0].duration)
        assertEquals(40.0, annotations[1].onSet)
        assertEquals(0.0, annotations[1].duration)
        assertEquals(50.0, annotations[2].onSet)
        assertEquals(0.0, annotations[2].duration)
        assertEquals(61.0, annotations[3].onSet)
        assertEquals(15.0, annotations[3].duration)
        assertEquals(62.0, annotations[4].onSet)
        assertEquals(3.2, annotations[4].duration)
        assertEquals(63.6, annotations[5].onSet)
        assertEquals(0.0, annotations[5].duration)
    }


}