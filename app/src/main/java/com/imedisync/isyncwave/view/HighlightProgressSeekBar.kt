package com.imedisync.isyncwave.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatSeekBar
import androidx.core.content.ContextCompat
import com.imedisync.isyncwave.R


class HighlightProgressSeekBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.seekBarStyle
) : AppCompatSeekBar(context, attrs, defStyleAttr) {

    private val highlights = ArrayList<IntRange>()
    private val paint = Paint()
    private val react = Rect(0, 0, 0, 0)
    var visibleSec = 5

    fun addHighlight(h: IntRange) {
        highlights.add(h)
    }

    fun removeHighlight(h: IntRange) {
        highlights.remove(h)
    }

    fun addHighlights(h: List<IntRange>) {
        highlights.addAll(h)
    }

    fun resetHighlights(h: List<IntRange>) {
        clearHighlights()
        highlights.addAll(h)
    }

    fun clearHighlights() {
        highlights.clear()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (max != 0) {
            val w = width - paddingLeft - paddingRight
            val p = w / (max + visibleSec).toFloat()
            val d = resources.getDrawable(R.drawable.select_seekbar_bacground, null)

            for (h in highlights) {
                paint.color = ContextCompat.getColor(context, R.color.white)
                d.setBounds((p * h.first).toInt() + paddingLeft, 0, (p * h.last).toInt() + paddingLeft , height)
                d.draw(canvas)
            }
        }

        drawThumb(canvas)
    }


    private fun drawThumb(canvas: Canvas) {
        if (thumb != null) {
            val saveCount = canvas.save()
            canvas.translate((paddingLeft - thumbOffset).toFloat(), paddingTop.toFloat())
            thumb.draw(canvas)
            canvas.restoreToCount(saveCount)
        }
    }
}