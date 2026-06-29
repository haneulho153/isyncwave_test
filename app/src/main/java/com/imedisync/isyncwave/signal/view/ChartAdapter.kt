package com.imedisync.isyncwave.signal.view

import android.graphics.RectF

private const val GRAPH_SCALE_FOR_EEG = 100f

abstract class ChartAdapter {
    abstract val count: Int

    abstract fun getItem(index: Int): Any

    abstract fun getY(index: Int): Float

    abstract fun getX(index: Int): Float

    open val dataBounds: RectF
        get() {
            // val count = count
            // val hasBaseLine = hasBaseLine()
            // var minY = Float.MAX_VALUE
            // var maxY = -Float.MAX_VALUE
            // // var minX = Float.MAX_VALUE
            // // var maxX = -Float.MAX_VALUE
            // for (i in 0 until count) {
            //     // val x = getX(i)
            //     // minX = minX.coerceAtMost(x)
            //     // maxX = maxX.coerceAtLeast(x)
            //     val y = getY(i)
            //     minY = minY.coerceAtMost(y)
            //     maxY = maxY.coerceAtLeast(y)
            //     // Log.d("artcow", "x : $x, minmax: $minX, $maxX,\ty : $y, minmax : $minY, $maxY")
            // }
            //
            // return createRectF(0f, minY, maxVisibleValueCount.toFloat(), maxY)
            // return createRectF(0f, -100f, maxVisibleValueCount.toFloat(), 100f)
            return RectF(
                0f,
                -maxHeight,
                maxVisibleValueCount.toFloat(),
                maxHeight
            )
        }

    open fun hasBaseLine(): Boolean =
        true

    var maxVisibleValueCount: Int = 1250
        private set

    fun setMaxVisibleValueCount(c: Int) {
        maxVisibleValueCount = c
    }

    var maxHeight: Float = GRAPH_SCALE_FOR_EEG

}
