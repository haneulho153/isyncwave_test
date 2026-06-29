package com.imedisync.isyncwave.signal.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View


class SecondsSplitView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dotPaint = Paint()
    var isPlain = true

    init {
        dotPaint.apply {
            isAntiAlias = true
            color = 0xFF4B6B88.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(10f, 20f), 0f)
        }
    }

    override fun onDraw(canvas: Canvas?) {
        super.onDraw(canvas)
        if (!isPlain) {
            val center = width * .5f
            canvas!!.drawLine(center, 0f, center, height.toFloat(), dotPaint)
            setBackgroundColor(Color.TRANSPARENT)
        } else {
            setBackgroundColor(0xFF4B6B88.toInt())
        }
    }
}


// 연필 을 눌르면 나머지가 나옴


// 자르기른 누르면
// 팝업 노출 yn
// 자르기 1회 이상 시도시 초기화 버튼 나옴
// 저장 버튼 나옴 (남기기 제거)
// 연필은 누를수없음