package com.imedisync.isyncwave.signal.view


open class LineChartAdapter(private var yData: FloatArray = floatArrayOf()) : ChartAdapter() {

    override val count: Int
        get() = yData.size

    open fun setData(yData: FloatArray) {
        this.yData = yData.takeLast(maxVisibleValueCount).toFloatArray()
    }

    fun addData(yData: FloatArray) {
        val list = (this.yData + yData).takeLast(maxVisibleValueCount).toFloatArray()
        this.yData = list
    }

    override fun hasBaseLine(): Boolean =
        containsNegativeValue()

    private fun containsNegativeValue(): Boolean {
        for (value in yData) {
            if (value < 0)
                return true
        }
        return false
    }

    override fun getItem(index: Int): Any =
        yData[index]

    override fun getY(index: Int): Float =
        yData[index]

    override fun getX(index: Int): Float {
        return index.toFloat()
    }

    fun clearData() {
        setData(floatArrayOf())
    }
}