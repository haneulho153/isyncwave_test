package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.geometry.ViewFrame
import com.imedisync.isyncwave.signal.viewmodels.SignalEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalEditViewModelLayoutChangeUnitTest : FrameReference {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    private val viewModel = SignalEditViewModel()
    private var currentSeconds: Int = 0
    private var offsetX: Float = 0f

    override fun boundsWidth(): Int {
        return 1250
    }

    override fun numberOfSecondsInFrame(): Int {
        return 1250 / 5
    }

    override fun samplesInSecond(): Float {
        return numberOfSecondsInFrame() / 250f
    }

    override fun currentSeconds(): Int {
        return currentSeconds
    }

    override fun offsetsX(): Float {
        return offsetX
    }

    override fun unFinishedFrameOutBoundsWidth(): Int {
        return 10
    }

    @Before
    fun setUp() {
        viewModel.setFrameReference(this)

        val field = viewModel.javaClass.getDeclaredField("_selectedRanges")
        field.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val selectedRanges =
            field.get(viewModel) as MutableLiveData<HashMap<IntRange, ViewFrame>>
        val map = HashMap<IntRange, ViewFrame>()
        map[IntRange(0, 4)] = ViewFrame(0, 0)
        map[IntRange(6, 7)] = ViewFrame(0, 0)
        map[IntRange(13, 25)] = ViewFrame(0, 0)
        selectedRanges.value = map
    }

    @Test
    fun didNotPass() {
        viewModel.needsLayout()

        val ranges = viewModel.selectedRanges.getOrAwaitValue()
        val f1 = ranges[IntRange(0, 4)]!!
        val f2 = ranges[IntRange(6, 7)]!!
        val f3 = ranges[IntRange(13, 25)]!!

        // 해당 시간에 표시되는 모든 영역 표시
        assertEquals(0, f1.left)
        assertEquals(1000, f1.width)
        // 아직 시간이 다가오지 않은 영역은 표시 하지 않음
        assertEquals(1250, f2.left)
        assertEquals(0, f2.width)
        assertEquals(1250, f3.left)
        assertEquals(0, f3.width)
    }

    @Test
    fun threeDotFiveSecondsHavePassed() {
        // 3.5 초 흘러감
        offsetX = 875f
        viewModel.needsLayout()

        val ranges = viewModel.selectedRanges.getOrAwaitValue()
        val f1 = ranges[IntRange(0, 4)]!!
        val f2 = ranges[IntRange(6, 7)]!!
        val f3 = ranges[IntRange(13, 25)]!!

        // 시간이 일부 흘러간 영역의 잔여 구간 표시
        assertEquals(0, f1.left)
        assertEquals(125, f1.width)
        // 일부 다가온 영영의 잔여구간 표시
        assertEquals(625, f2.left)
        assertEquals(250, f2.width)
        // 시간이 다가오지 않은 영역 표시 하지 않음
        assertEquals(1250, f3.left)
        assertEquals(0, f3.width)
    }

    @Test
    fun eightSecondsHavePassed() {
        // 8초 흘러감
        offsetX = 2000f
        viewModel.needsLayout()

        val ranges = viewModel.selectedRanges.getOrAwaitValue()
        val f1 = ranges[IntRange(0, 4)]!!
        val f2 = ranges[IntRange(6, 7)]!!
        val f3 = ranges[IntRange(13, 25)]!!

        // 시간이 모두 지나간 영역 표시 하지 않음
        assertEquals(0, f1.left)
        assertEquals(0, f1.width)
        assertEquals(0, f2.left)
        assertEquals(0, f2.width)
        // 시간이 다가오지 않은 영역 표시 하지 않음
        assertEquals(1250, f3.left)
        assertEquals(0, f3.width)
    }

    @Test
    fun nineSecondsHavePassed() {
        // 9초 흘러감
        offsetX = 2250f
        viewModel.needsLayout()

        val ranges = viewModel.selectedRanges.getOrAwaitValue()
        val f1 = ranges[IntRange(0, 4)]!!
        val f2 = ranges[IntRange(6, 7)]!!
        val f3 = ranges[IntRange(13, 25)]!!

        // 시간이 모두 지나간 영역 표시 하지 않음
        assertEquals(0, f1.left)
        assertEquals(0, f1.width)
        assertEquals(0, f2.left)
        assertEquals(0, f2.width)
        // 일부 다가온 영영의 잔여구간 표시
        assertEquals(1000, f3.left)
        assertEquals(250, f3.width)
    }

    @Test
    fun fourteenSecondsHavePassed() {
        // 14초 흘러감
        offsetX = 3500f
        viewModel.needsLayout()

        val ranges = viewModel.selectedRanges.getOrAwaitValue()
        val f1 = ranges[IntRange(0, 4)]!!
        val f2 = ranges[IntRange(6, 7)]!!
        val f3 = ranges[IntRange(13, 25)]!!

        // 시간이 모두 지나간 영역 표시 하지 않음
        assertEquals(0, f1.left)
        assertEquals(0, f1.width)
        assertEquals(0, f2.left)
        assertEquals(0, f2.width)
        // 보이는 영역보다 더 큰 범위의 시간은 모두 표시
        assertEquals(0, f3.left)
        assertEquals(1250, f3.width)
    }

}