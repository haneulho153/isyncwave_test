package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalEditViewModelInitialSelectUnitTest : FrameReference {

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

    override fun unFinishedFrameDefaultWidth(): Int {
        return 1
    }

    override fun unFinishedFrameOutBoundsWidth(): Int {
        return 10
    }

    @Before
    fun setUp() {
        viewModel.setFrameReference(this)
        viewModel.toggleEditing()
    }

    @Test
    fun firstTouchInFirstArea1() {
        viewModel.selectPosition(0f) // select 0 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(0, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(0, frame.left)
    }

    @Test
    fun firstTouchInFirstArea2() {
        viewModel.selectPosition(124f) // select 0 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(0, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(0, frame.left)
    }

    @Test
    fun firstTouchInSecondArea1() {
        viewModel.selectPosition(125.1f) // select 1 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(1, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(250, frame.left)
    }

    @Test
    fun firstTouchInSecondArea2() {
        viewModel.selectPosition(124f + 250f) // select 1 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(1, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(250, frame.left)
    }

    @Test
    fun firstTouchInThirdArea1() {
        viewModel.selectPosition(125.1f + 250f) // select 2 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(2, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(500, frame.left)
    }

    @Test
    fun firstTouchInThirdArea2() {
        viewModel.selectPosition(124f + 500f) // select 2 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(2, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(500, frame.left)
    }


    @Test
    fun firstTouchInFourthArea1() {
        viewModel.selectPosition(125.1f + 500f) // select 3 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(3, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(750, frame.left)
    }

    @Test
    fun firstTouchInFourthArea2() {
        viewModel.selectPosition(124f + 750f) // select 3 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(3, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(750, frame.left)
    }

    @Test
    fun firstTouchInFifthArea1() {
        viewModel.selectPosition(125.1f + 750f) // select 4 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(4, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(1000, frame.left)
        // FIXME: 여기는 1000 이 아니라 1000 - width 정도로 보여줘야 함
    }

    @Test
    fun firstTouchInFifthArea2() {
        viewModel.selectPosition(124.9f + 1000f) // select 4 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(4, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(1000, frame.left)
        // FIXME: 여기는 1000 이 아니라 1000 - width 정도로 보여줘야 함
    }

    @Test
    fun offsetsFirstTouchInFirstArea1() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(0f) // select 0 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(5, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(0, frame.left)
    }

    @Test
    fun offsetsFirstTouchInFirstArea2() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(124f) // select 0 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(5, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(0, frame.left)
    }

    @Test
    fun offsetsFirstTouchInSecondArea1() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(125.1f) // select 1 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(6, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(250, frame.left)
    }

    @Test
    fun offsetsFirstTouchInSecondArea2() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(124f + 250f) // select 1 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(6, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(250, frame.left)
    }

    @Test
    fun offsetsFirstTouchInThirdArea1() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(125.1f + 250f) // select 2 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(7, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(500, frame.left)
    }

    @Test
    fun offsetsFirstTouchInThirdArea2() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(124f + 500f) // select 2 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(7, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(500, frame.left)
    }


    @Test
    fun offsetsFirstTouchInFourthArea1() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(125.1f + 500f) // select 3 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(8, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(750, frame.left)
    }

    @Test
    fun offsetsFirstTouchInFourthArea2() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(124f + 750f) // select 3 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(8, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(750, frame.left)
    }

    @Test
    fun offsetsFirstTouchInFifthArea1() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(125.1f + 750f) // select 4 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(9, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(1000, frame.left)
    }

    @Test
    fun offsetsFirstTouchInFifthArea2() {
        currentSeconds = 5
        offsetX = 1250f
        viewModel.selectPosition(124.9f + 1000f) // select 4 second

        val range = viewModel.splitRange.getOrAwaitValue()!!
        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(9, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
        assertEquals(1000, frame.left)
    }
}
