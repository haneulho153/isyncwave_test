package com.imedisync.isyncwave.signal

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import com.imedisync.isyncwave.signal.view.LineChartAdapter
import com.imedisync.isyncwave.signal.view.LineChartView


class ChartAdapterView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
    private val adapter: LineChartAdapter = LineChartAdapter(),
    private val lineChartView: LineChartView = LineChartView(adapter, context, attrs),
) : ViewGroup(context, attrs, defStyleAttr) {

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val p = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        lineChartView.layoutParams = p
        addView(lineChartView)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        lineChartView.layout(0, 0, r - l, b - t)
    }

    override fun invalidate() {
        super.invalidate()
        lineChartView.invalidate()
    }

    fun addSignal(signals: Array<Float>) {
        adapter.addData(signals.toFloatArray())
        lineChartView.populatePath()
    }

    fun setSignals(signals: Array<Float>) {
        adapter.setData(signals.toFloatArray())
        lineChartView.populatePath()
    }

    fun setChartHeight(num: Int) {
        adapter.maxHeight = num.toFloat()
        lineChartView.populatePath()
        invalidate()
    }

    fun setChartMaxWidth(w: Int) {
        adapter.setMaxVisibleValueCount(w)
    }

    fun setVisibleWidth(w: Int) {
        lineChartView.setVisibleWidth(w)
    }

    fun setVisibleHeight(h: Int) {
        lineChartView.setVisibleHeight(h)
    }
}