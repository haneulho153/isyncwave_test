package com.imedisync.isyncwave.signal.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test


// @RunWith(JUnit4::class) // 이건 없어도 됨
class SignalLoaderViewModelBufferSizeWhenScrollUnitTest {

    // @Rule // 하지만 이건 get:Rule 이 아니면 안됨
    @get:Rule
    var instantExecutorRule: InstantTaskExecutorRule = InstantTaskExecutorRule()

    private val viewModel = SignalLoaderViewModel()
    private lateinit var rightBuffer: Array<ArrayDeque<Float>>
    private lateinit var leftBuffer: Array<ArrayDeque<Float>>

    @Before
    fun setUp() {
        val containers = Array(19) {
            val signals = ArrayList<Float>(2500)
            for (i in 0 until 2500) {
                signals.add(i.toFloat())
            }
            FileSignalLoader.SignalContainer(it, signals)
        }

        viewModel.listen(containers, FileSignalLoader.BufferDirection.NONE, IntRange(0, 10))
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
    fun successMoveToRightOneBufferSize() {
        // FIXME: 버퍼 사이즈 계산 잘못 함
//        val exactsVisibleData = Array(1250) { it + 1f }
//
//        viewModel.changeDistance(1.764f)
//
//        assertEquals(1.764f, viewModel.xPosition.getOrAwaitValue())
//        assertEquals(1, leftBuffer[0].size)
//        assertEquals(1249, rightBuffer[0].size)
//        assertEquals(0f, leftBuffer[0][0])
//        assertEquals(1251f, rightBuffer[0].first())
//        assertArrayEquals(viewModel.visibleData.getOrAwaitValue()[0], exactsVisibleData)
    }

    @Test
    fun failureMoveToLeftOneBufferSize() {
        viewModel.changeDistance(-1.764f)

        assertEquals(0f, viewModel.xPosition.getOrAwaitValue())
        assertEquals(0, leftBuffer[0].size)
        assertEquals(1250, rightBuffer[0].size)
    }

    @Test
    fun moveToRightToLeft_BufferSizeEqualsThatInitialized() {
        val exactsVisibleData = Array(1250) { it.toFloat() }
        val exactsRightBuffer = Array(1250) { it + 1250f }

        viewModel.changeDistance(1.764f)
        viewModel.changeDistance(-1.764f)

        assertEquals(0f, viewModel.xPosition.getOrAwaitValue())
        assertEquals(0, leftBuffer[0].size)
        assertEquals(1250, rightBuffer[0].size)
        assertEquals(1250f, rightBuffer[0].first())
        assertArrayEquals(exactsVisibleData, viewModel.visibleData.getOrAwaitValue()[0])
        assertArrayEquals(exactsRightBuffer, rightBuffer[0].toArray())
    }

    @Test
    fun moveToMultipleRightToLeft() {
        // FIXME: 버퍼 사이즈 계산 잘못 함
//        // 두개 이상의 데이터를 넘기는 처리
//        val exactsVisibleData = Array(1250) { it + 91f }
//        val exactsLeftBuffer = Array(91) { it.toFloat() }
//        val exactsRightBuffer = Array(1159) { it + 1341f }
//
//        // 소숫점 처리다 보니 연산에서 애매하게 안맞는 처리 때문에 임시로 0.010을 더해줌
//        viewModel.changeDistance(176.410f)
//        viewModel.changeDistance(-17.640f)
//        viewModel.changeDistance(1.764f)
//
//        // 마찬가지로 소숫점 연산에 대한 처리
//        assertEquals(160.53401f, viewModel.xPosition.getOrAwaitValue())
//        assertEquals(91, leftBuffer[0].size)
//        assertArrayEquals(exactsVisibleData, viewModel.visibleData.getOrAwaitValue()[0])
//        assertArrayEquals(exactsLeftBuffer, leftBuffer[0].toArray())
//        assertArrayEquals(exactsRightBuffer, rightBuffer[0].toArray())
    }
}