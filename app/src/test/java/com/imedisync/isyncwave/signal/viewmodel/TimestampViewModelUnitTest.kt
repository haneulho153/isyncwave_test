package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.TimestampedViewModel
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class TimestampViewModelUnitTest : FrameReference {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private var referenceX = 0f

    override fun boundsWidth(): Int {
        return 1250
    }

    override fun numberOfSecondsInFrame(): Int {
        return 250
    }

    override fun samplesInSecond(): Float {
        return 1f
    }

    override fun currentSeconds(): Int {
        return 0
    }

    override fun offsetsX(): Float {
        return referenceX
    }

    private val viewModel = TimestampedViewModel()

    @Before
    fun setUp() {
        viewModel.setFrameReference(this)
    }

    @Test
    fun didNotPass() {
        viewModel.needsLayout()

        val frame = viewModel.secondsSplits.getOrAwaitValue()

        assertEquals(0, frame[0])
        assertEquals(250, frame[1])
        assertEquals(500, frame[2])
        assertEquals(750, frame[3])
        assertEquals(1000, frame[4])
        assertEquals(5, frame.size)
    }

    @Test
    fun passByOneSecond() {
        referenceX = 250f
        viewModel.needsLayout()

        val frame = viewModel.secondsSplits.getOrAwaitValue()

        assertEquals(0, frame[0])
        assertEquals(250, frame[1])
        assertEquals(500, frame[2])
        assertEquals(750, frame[3])
        assertEquals(1000, frame[4])
        assertEquals(5, frame.size)
    }

    @Test
    fun passByHalfSecond() {
        referenceX = 125f
        viewModel.needsLayout()

        val frame = viewModel.secondsSplits.getOrAwaitValue()

        assertEquals(1125, frame[0])
        assertEquals(125, frame[1])
        assertEquals(375, frame[2])
        assertEquals(625, frame[3])
        assertEquals(875, frame[4])
        assertEquals(5, frame.size)
    }

    @Test
    fun passByOneHalfSecond() {
        referenceX = 375f
        viewModel.needsLayout()

        val frame = viewModel.secondsSplits.getOrAwaitValue()

        assertEquals(1125, frame[0])
        assertEquals(125, frame[1])
        assertEquals(375, frame[2])
        assertEquals(625, frame[3])
        assertEquals(875, frame[4])
        assertEquals(5, frame.size)
    }

    @Test
    fun passByOneSample() {
        referenceX = 1f
        viewModel.needsLayout()

        val frame = viewModel.secondsSplits.getOrAwaitValue()

        assertEquals(1249, frame[0])
        assertEquals(249, frame[1])
        assertEquals(499, frame[2])
        assertEquals(749, frame[3])
        assertEquals(999, frame[4])
        assertEquals(5, frame.size)
    }

}