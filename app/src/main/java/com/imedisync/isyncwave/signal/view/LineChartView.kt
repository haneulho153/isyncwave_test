package com.imedisync.isyncwave.signal.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.Geometries.Companion.dpToPx

class LineChartView @JvmOverloads constructor(
    private var adapter: LineChartAdapter,
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val contentRect = RectF()
    private val renderPath = Path()
    private val renderPaint = Paint()
    private var visibleWidth: Int = 0
    private var visibleHeight: Int = 0

    init {
        renderPaint.apply {
            color = context.getColor(R.color.eeg_graph_line_color)
            strokeWidth = dpToPx(context, 2).toFloat()
            isDither = true
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            pathEffect = CornerPathEffect(2f)
            isAntiAlias = true
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldW: Int, oldH: Int) {
        super.onSizeChanged(w, h, oldW, oldH)
        updateContentRect()
        populatePath() /*I will show later*/
    }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        super.setPadding(left, top, right, bottom)
        updateContentRect()
        populatePath() /*I will show later*/
    }

    private fun updateContentRect() {
        val updateWidth = if(visibleWidth == 0) width else visibleWidth
        val updateHeight = if(visibleHeight == 0) height else visibleHeight
        val top = (height - (updateHeight + paddingTop + paddingBottom)) / 2f
        synchronized(this) {
            contentRect.set(
                paddingStart.toFloat(),
                top,
                (updateWidth - paddingEnd).toFloat(),
                updateHeight + top
            )
        }
    }

    fun populatePath() {
        synchronized(this) {
            val isFillInternal = true
            val scaleHelper =
                ScaleHelper(adapter, contentRect, renderPaint.strokeWidth, isFillInternal)
            val path = Path()
            for (i in 0 until adapter.count) {
                val x = scaleHelper.getX(adapter.getX(i))
                val y = scaleHelper.getY(adapter.getY(i))

                if (i == 0)
                    path.moveTo(x, y)
                else
                    path.lineTo(x, y)
            }
            this.renderPath.set(path)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        synchronized(this) {
            canvas.drawPath(renderPath, renderPaint)
        }
    }

    fun setVisibleWidth(w: Int) {
        visibleWidth = w
        updateContentRect()
    }

    fun setVisibleHeight(h: Int) {
        visibleHeight = h
        updateContentRect()
    }
}

