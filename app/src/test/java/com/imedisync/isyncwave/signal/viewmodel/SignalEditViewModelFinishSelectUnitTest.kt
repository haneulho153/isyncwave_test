package com.imedisync.isyncwave.signal.viewmodel

import android.util.Log
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.imedisync.isyncwave.common.util.toTimeString
import com.imedisync.isyncwave.getOrAwaitValue
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.viewmodels.SignalEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SignalEditViewModelFinishSelectUnitTest : FrameReference {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    private val viewModel = SignalEditViewModel()
    private var currentSeconds: Int = 0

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
        return 0f
    }

    override fun unFinishedFrameOutBoundsWidth(): Int {
        return 10
    }

    @Before
    fun setUp() {

        viewModel.setFrameReference(this)
        viewModel.toggleEditing()

        val field = viewModel.javaClass.getDeclaredField("_splitRange")
        field.isAccessible = true

        @Suppress("UNCHECKED_CAST")
        val splitRange = field.get(viewModel) as MutableLiveData<IntRange?>
        splitRange.value = IntRange(3, Int.MAX_VALUE)
    }


    @Test
    fun secondTouchesInFirstArea() {
        viewModel.selectPosition(0f)
        val range = viewModel.splitRange.getOrAwaitValue()!!
        assertEquals(0, range.first)
        assertEquals(3, range.last)
    }

    @Test
    fun secondTouchesInSecondArea() {
        viewModel.selectPosition(125.1f)
        val range = viewModel.splitRange.getOrAwaitValue()!!
        assertEquals(1, range.first)
        assertEquals(3, range.last)
    }

    @Test
    fun secondTouchesInThirdArea() {
        viewModel.selectPosition(125.1f + 250f)
        val range = viewModel.splitRange.getOrAwaitValue()!!
        assertEquals(2, range.first)
        assertEquals(3, range.last)
    }

    @Test
    fun secondTouchesInFifthArea() {
        viewModel.selectPosition(125.1f + 750f)
        val range = viewModel.splitRange.getOrAwaitValue()!!
        assertEquals(3, range.first)
        assertEquals(4,  range.last)
    }

    @Test
    fun failureSameRangeAreaSelect() {
        viewModel.selectPosition(124f + 750f)
        val range = viewModel.splitRange.getOrAwaitValue()!!
        assertEquals(3, range.first)
        assertEquals(Int.MAX_VALUE, range.last)
    }

    @Test
    fun testElafie(){
        val reference = (120 * 1000)
        val hours = (reference / (1000 * 60 *60 )) % 24
        val remain = reference - hours * 60 * 60
        val minutes = (reference / (1000 * 60 )) % 60
        val seconds = ( reference / 1000 ) % 60

        val builder = StringBuilder()
        if (hours != 0) {
            builder.append("%02d:".format(hours))
        }

        builder.append("%02d:%02d".format(minutes, seconds))
    }
}