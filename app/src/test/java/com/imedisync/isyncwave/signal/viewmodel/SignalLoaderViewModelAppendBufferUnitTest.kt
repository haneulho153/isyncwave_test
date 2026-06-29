package com.imedisync.isyncwave.signal.viewmodel


import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class SignalLoaderViewModelAppendBufferUnitTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    private val viewModel = SignalLoaderViewModel()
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
            val signals = ArrayList<Float>(c.MAXIMUM_BUFFER_SIZE + c.VISIBLE_FRAME_SIZE)
            for (i in 0 until c.MAXIMUM_BUFFER_SIZE + c.VISIBLE_FRAME_SIZE) {
                signals.add(i.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }

        viewModel.listen(visibleContainers, FileSignalLoader.BufferDirection.NONE, IntRange(20, 45))
        viewModel.listen(leftContainers, FileSignalLoader.BufferDirection.LEFT, IntRange(0, 20))
        viewModel.setFrameReference(object : FrameReference {
            override fun boundsWidth(): Int {
                return c.VISIBLE_FRAME_SIZE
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
    }

    @Test
    fun requestRightBuffer() {
        // FIXME: 버퍼 사이즈 계산 잘못 함
//        // 3751 + 1249 = 5000
//        viewModel.changeDistance(c.VISIBLE_FRAME_SIZE.toFloat())
//        viewModel.changeDistance(c.VISIBLE_FRAME_SIZE.toFloat())
//        viewModel.changeDistance(c.VISIBLE_FRAME_SIZE.toFloat())
//
//        // 15 secs moved
//        assertEquals(-1, viewModel.needsRightIndex.getOrAwaitValue())
//
//        viewModel.changeDistance(1f)
//
////        viewModel.changeDistance(-1f)
//
//        // 최초 5초 + 15초 흐름 + 아직 5초 남음 = 필요 요청 시간 25초
//        assertEquals(25, viewModel.needsRightIndex.getOrAwaitValue())
    }

    @Test
    fun requestLeftBuffer() {
        // FIXME: 버퍼 사이즈 계산 잘못 함
//        // 20 초에서 시작 - 15초 왼쪽으로 이동 - 아직 5초 남음 = 필요 요청 시간
//        val _xPosField = viewModel.javaClass.getDeclaredField("_xPos")
//        _xPosField.isAccessible = true
//        @Suppress("UNCHECKED_CAST")
//        val _xPos = _xPosField.get(viewModel) as MutableLiveData<Float>
//        _xPos.value = c.MAXIMUM_BUFFER_SIZE.toFloat()
//
//        val _referenceXField = viewModel.javaClass.getDeclaredField("referenceX")
//        _referenceXField.isAccessible = true
//        _referenceXField.setInt(viewModel, c.MAXIMUM_BUFFER_SIZE)
//
//        viewModel.changeDistance(-c.VISIBLE_FRAME_SIZE.toFloat())
//        viewModel.changeDistance(-c.VISIBLE_FRAME_SIZE.toFloat())
//        viewModel.changeDistance(-c.VISIBLE_FRAME_SIZE.toFloat())
//        // 15 secs moved
//        assertEquals(-1, viewModel.needsLeftIndex.getOrAwaitValue())
//
//        viewModel.changeDistance(-1f)
//
//        assertEquals(5, viewModel.needsLeftIndex.getOrAwaitValue())
    }

}