package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalEditViewModelInitialLayoutChangeUnitTest : FrameReference {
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

    @Before
    fun setUp() {
        viewModel.setFrameReference(this)
        viewModel.toggleEditing()

        val field = viewModel.javaClass.getDeclaredField("_splitRange")
        field.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val splitRange = field.get(viewModel) as MutableLiveData<IntRange?>
        splitRange.value = IntRange(6, Int.MAX_VALUE)
    }

    @Test
    fun didNotPass() {
        viewModel.needsLayout()

        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(1240, frame.left)
        assertEquals(10, frame.width)
    }

    @Test
    fun threeDotFiveSecondsHavePassed() {
        // 3.5 초 흘러감
        offsetX = 875f
        viewModel.needsLayout()

        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(625, frame.left)
        assertEquals(1, frame.width)
    }

    @Test
    fun eightSecondsHavePassed() {
        // 8초 흘러감
        offsetX = 2000f
        viewModel.needsLayout()

        val frame = viewModel.unfinishedFrame.getOrAwaitValue()!!

        assertEquals(0, frame.left)
        assertEquals(10, frame.width)
    }


}