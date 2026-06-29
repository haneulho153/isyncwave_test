package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalLoaderViewModelRestoreBufferUnitTest {
    @get:Rule
    var instantExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()
    private val viewModel = SignalLoaderViewModel()
    private lateinit var rightBuffer: Array<ArrayDeque<Float>>
    private lateinit var leftBuffer: Array<ArrayDeque<Float>>

    @Before
    fun setUp() {
        val leftContainers = Array(19) {
            val signals = ArrayList<Float>(250)
            for (i in 0 until 250) {
                signals.add(i.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }
        val visibleContainers = Array(19) {
            val signals = ArrayList<Float>(250)
            for (i in 0 until 250) {
                signals.add(i + 2500f)
            }
            FileSignalLoader.SignalContainer(it, signals)
        }
        val rightContainers = Array(19) {
            val signals = ArrayList<Float>(250)
            for (i in 0 until 250) {
                signals.add(i + 3750f)
            }
            FileSignalLoader.SignalContainer(it, signals)
        }

        viewModel.listen(visibleContainers, FileSignalLoader.BufferDirection.NONE, IntRange(1, 2))
        viewModel.listen(leftContainers, FileSignalLoader.BufferDirection.LEFT, IntRange(0, 1))
        viewModel.listen(rightContainers, FileSignalLoader.BufferDirection.RIGHT, IntRange(2, 3))
        viewModel.setFrameReference(object : FrameReference {
            override fun boundsWidth(): Int {
                return 2205
            }

            override fun numberOfSecondsInFrame(): Int {
                return 1250 / 5
            }

            override fun samplesInSecond(): Float {
                return 1.764f
            }

            override fun currentSeconds(): Int {
                return 0
            }

            override fun offsetsX(): Float {
                return 0f
            }

        })

        val leftBufferField = viewModel.javaClass.getDeclaredField("leftBuffer")
        leftBufferField.isAccessible = true
        val rightBufferField = viewModel.javaClass.getDeclaredField("rightBuffer")
        rightBufferField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        leftBuffer = leftBufferField.get(viewModel) as Array<ArrayDeque<Float>>
        @Suppress("UNCHECKED_CAST")
        rightBuffer = rightBufferField.get(viewModel) as Array<ArrayDeque<Float>>
    }

    @Test
    fun restoreBuffers() {
        val visibleContainers = Array(19) {
            val signals = ArrayList<Float>(250)
            for (i in 0 until 250) {
                signals.add(i.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }
        val exactsLeftBuffer = Array(0) { it.toFloat() }
        val exactsRightBuffer = Array(0) { it.toFloat() }

        viewModel.listen(visibleContainers, FileSignalLoader.BufferDirection.NONE, IntRange(0, 1))

        Assert.assertArrayEquals(exactsLeftBuffer, leftBuffer[0].toArray())
        Assert.assertArrayEquals(exactsRightBuffer, rightBuffer[0].toArray())
    }
}