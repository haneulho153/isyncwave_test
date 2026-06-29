package com.imedisync.isyncwave.signal.view

import android.content.Context
import android.graphics.Color
import android.graphics.Color.*
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.Size
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.graphics.alpha
import androidx.core.view.children
import com.imedisync.isyncwave.common.util.Geometries.Companion.dpToPx
import com.imedisync.isyncwave.signal.files.StreamMarker
import java.util.*

class TimestampAppearanceView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    companion object {
        const val DEFAULT_WIDTH = 35
        const val STAMP_DEFAULT_COLOR = 0x826BDAD5.toInt()
        const val STAMP_HIGHLIGHT_COLOR = 0x82FFC5C5.toInt()
        const val TEXT_DEFAULT_COLOR = 0xFF127C79.toInt()
        const val TEXT_HIGHLIGHT_COLOR = 0xFFFF6A6A.toInt()
    }

    private val markerSplits = LinkedList<View>()
    private val durationBlockView = View(context)
    private val defaultWidth: Int
    init {
        defaultWidth = dpToPx(context, DEFAULT_WIDTH)
        durationBlockView.layoutParams = LayoutParams(0, 0)
        durationBlockView.setBackgroundColor(STAMP_HIGHLIGHT_COLOR)
        addView(durationBlockView)
    }

    private val markers = mutableListOf<StreamMarker>()


    fun setTimeStamps(markers: List<Pair<Size, StreamMarker>>) {
        durationBlockView.visibility = View.GONE
        if (markers.isEmpty()) {
            for (v in markerSplits.iterator()) {
                v.visibility = View.GONE
            }
        } else {
            val cnt = Integer.max(markers.size, markerSplits.size)
            for (i in 0 until cnt) {
                if (markerSplits.size <= i) {
                    val view = viewForMarkerSplit()
                    addView(view)
                    markerSplits.add(view)
                }
                val v = markerSplits[i] as LinearLayout
                if (i < markers.size) {
                    v.visibility = View.VISIBLE
                    val it = markers[i]
                    val size = it.first
                    val marker = it.second
                    val layoutParams = v.layoutParams as LayoutParams
                    layoutParams.height = height
                    layoutParams.leftMargin = size.width
//                    layoutParams.width = Integer.max(minWidth, markers[i].first.height)
                    layoutParams.width = defaultWidth
                    v.layoutParams = layoutParams
                    val textView = v.children.filter { c ->  c is TextView }.first() as TextView
                    textView.text = marker.getAnnotations().first()!!
                        .toCharArray().joinToString("\n")
                    if (marker.isHighlight) {
                        // fixme: 임시 주석
//                        durationBlockView.visibility = View.VISIBLE
//                        val p = durationBlockView.layoutParams
//                        p.width = size.height
//                        p.height = height
//                        durationBlockView.layoutParams = p

                        v.setBackgroundColor(STAMP_HIGHLIGHT_COLOR)
                        textView.setTextColor(TEXT_HIGHLIGHT_COLOR)
                    } else {
                        v.setBackgroundColor(STAMP_DEFAULT_COLOR)
                        textView.setTextColor(TEXT_DEFAULT_COLOR)
                    }
                } else {
                    v.visibility = View.GONE
                }
            }
        }

    }

    private fun populateMarker() {

    }


    private fun viewForMarkerSplit() : View {
        // NOTE: 측정에서 사용된 타임스템프 셋과, 실제로 저장된 마커의 싱크 여부 문제로
        // 다시보기에서는 이미지 사용을 하지 않는게 좋을것 같습니다.
        // 예) 타임스탬프 셋의 편집 등
        val view = LinearLayout(context)
        view.gravity = Gravity.CENTER
        view.orientation = LinearLayout.VERTICAL

        val layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT)
        val textview = TextView(context)
        // todo: 해상도에 따라 텍스트가 뭉개지는 현상이 있었기 때문에 일단은 17로 조정,
        //  추후 TimestampLineView 같은 실시간 차트, 다시보기 차트에서 공통적으로 사용 할 수 있는 전용 객체를 만들어야 함
        textview.textSize = dpToPx(context, 17).toFloat()
        textview.typeface = Typeface.DEFAULT_BOLD

        layoutParams.gravity = Gravity.CENTER
        textview.gravity = Gravity.CENTER
        textview.layoutParams = layoutParams

        view.addView(textview)
        view.layoutParams = LayoutParams(0, height)
        return view
    }

}