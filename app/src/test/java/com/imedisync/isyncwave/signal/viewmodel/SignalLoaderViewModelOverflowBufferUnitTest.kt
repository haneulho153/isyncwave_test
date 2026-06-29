package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import org.junit.Assert.assertArrayEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalLoaderViewModelOverflowBufferUnitTest {
    @get:Rule
    var instantExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()
    private val viewModel = SignalLoaderViewModel()
    private lateinit var rightBuffer: Array<ArrayDeque<Float>>
    private lateinit var leftBuffer: Array<ArrayDeque<Float>>
    private val c = SignalConstant.constant

    @Before
    fun setUp() {
        val leftContainers = Array(19) {
            val signals = ArrayList<Float>(c.MAXIMUM_BUFFER_SIZE)
            for (i in 0 until c.MAXIMUM_BUFFER_SIZE) {
                signals.add(i.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }
        val visibleContainers = Array(19) {
            val signals = ArrayList<Float>(c.VISIBLE_FRAME_SIZE)
            for (i in 0 until c.VISIBLE_FRAME_SIZE) {
                signals.add(i + c.MAXIMUM_BUFFER_SIZE.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }
        val rightContainers = Array(19) {
            val signals = ArrayList<Float>(c.MAXIMUM_BUFFER_SIZE)
            for (i in 0 until c.MAXIMUM_BUFFER_SIZE) {
                signals.add(i.toFloat() + c.MAXIMUM_BUFFER_SIZE + c.VISIBLE_FRAME_SIZE)
            }
            FileSignalLoader.SignalContainer(it, signals)
        }

        viewModel.listen(visibleContainers, FileSignalLoader.BufferDirection.NONE, IntRange(20, 25))
        viewModel.listen(leftContainers, FileSignalLoader.BufferDirection.LEFT, IntRange(0, 20))
        viewModel.listen(rightContainers, FileSignalLoader.BufferDirection.RIGHT, IntRange(25, 45))
        viewModel.setFrameReference(object : FrameReference {
            override fun boundsWidth(): Int {
                return 2205
            }

            override fun numberOfSecondsInFrame(): Int {
                return 0
            }

            override fun samplesInSecond(): Float {
                return 0f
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
    fun overFlowLeftBuffer() {
        // FIXME: 버퍼 사이즈 계산 잘못함
//        val remainBufferSize = c.MAXIMUM_BUFFER_SIZE - c.EXCEEDED_DELETE_SIZE + 1
//        val exactsLeftBuffer =
//            Array(remainBufferSize) { it + 3750f }
//        val exactsRightBuffer =
//            Array(c.MAXIMUM_BUFFER_SIZE - 1) { it + c.VISIBLE_FRAME_SIZE + c.MAXIMUM_BUFFER_SIZE + 1f }
//
//        // 부동 소수점 연산의 오차 때문에 2sample 보다작고, 1.764 보다는 크게 설정
//        viewModel.changeDistance(2.5f)
//        assertArrayEquals(exactsLeftBuffer, leftBuffer[0].toArray())
//        assertArrayEquals(exactsRightBuffer, rightBuffer[0].toArray())
    }

    @Test
    fun overFlowRightBuffer() {
        // FIXME: 버퍼 사이즈 계산 잘못함
//        val exactsLeftBuffer = Array(c.MAXIMUM_BUFFER_SIZE) { it.toFloat() }
//        val exactsRightBuffer =
//            Array(c.VISIBLE_FRAME_SIZE) { it.toFloat() + c.MAXIMUM_BUFFER_SIZE + c.VISIBLE_FRAME_SIZE }
//        val referenceXField = viewModel.javaClass.getDeclaredField("referenceX")
//        referenceXField.isAccessible = true
//        referenceXField.setInt(viewModel, 1)
//        val _xPosField = viewModel.javaClass.getDeclaredField("_xPos")
//        _xPosField.isAccessible = true
//        @Suppress("UNCHECKED_CAST")
//        val _xPos = _xPosField.get(viewModel) as MutableLiveData<Float>
//        _xPos.value = 1.764f
//
//        viewModel.changeDistance(-1.764f)
//
//        assertArrayEquals(exactsLeftBuffer, leftBuffer[0].toArray())
//        assertArrayEquals(exactsRightBuffer, rightBuffer[0].toArray())
    }
}
