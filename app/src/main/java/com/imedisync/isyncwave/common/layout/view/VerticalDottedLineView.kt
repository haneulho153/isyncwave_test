package com.imedisync.isyncwave.common.layout.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class VerticalDottedLineView : View {

    private val paint = Paint()

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    private fun init() {
        paint.color = Color.BLACK
        paint.strokeWidth = 5f
        paint.pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f) // 점선 패턴 (10 픽셀 선, 10 픽셀 공백)
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f

        // 세로 점선 그리기
        val path = android.graphics.Path()
        path.moveTo(centerX, 0f)
        path.lineTo(centerX, height.toFloat())
        canvas?.drawPath(path, paint)
    }
}