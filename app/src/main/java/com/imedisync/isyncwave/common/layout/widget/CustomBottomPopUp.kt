package com.imedisync.isyncwave.common.layout.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.View.OnTouchListener
import android.view.animation.DecelerateInterpolator
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.CommonUtil

class CustomBottomPopUp : LinearLayout {
    private var backgroundView: View? = null
    private var mainFrameView: View? = null
    private var titleTextView: TextView? = null
    private var descriptionTextView: TextView? = null
    private var positiveTextView: TextView? = null
    private var negativeTextView: TextView? = null
    private var isSetTitle = false
    private var mNextTabView: View? = null
    private var onItemClickListener: OnItemClickListener? = null
    private var selectionChoiceListener: SelectionChoiceListener? = null
    private val backTouch = OnTouchListener { v, event ->
        hide()
        true
    }

    interface OnItemClickListener {
        fun onItemClick(idx: Int)
    }

    interface SelectionChoiceListener {
        fun onChangeTabListener(mView: View?)
        fun onChangeTabKeepListener()
    }

    constructor(context: Context?) : super(context) {
        init()
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    private fun init() {
        View.inflate(context, R.layout.layout_common_board_popup, this)
        backgroundView = findViewById(R.id.background_view)
        mainFrameView = findViewById(R.id.main_frame_layout)
        titleTextView = findViewById<View>(R.id.dialogTitle_textView) as TextView
        descriptionTextView = findViewById<View>(R.id.dialogMessage_textView) as TextView
        positiveTextView = findViewById<View>(R.id.dialogNegative_button) as TextView
        negativeTextView = findViewById<View>(R.id.dialogPositive_button) as TextView
        positiveTextView!!.setOnClickListener {
            if (mNextTabView != null) {
                selectionChoiceListener!!.onChangeTabListener(mNextTabView)
            } else {
                selectionChoiceListener!!.onChangeTabKeepListener()
            }
            hide()
        }
        negativeTextView!!.setOnClickListener { hide() }
        backgroundView!!.setOnTouchListener(backTouch)
    }

    fun setSectionChoiceListener(selectionChoiceListener: SelectionChoiceListener?) {
        this.selectionChoiceListener = selectionChoiceListener
    }

    fun set() {
        backgroundView!!.alpha = 0f
        backgroundView!!.visibility = View.GONE
        mainFrameView!!.y = CommonUtil.displaySize.y.toFloat()
        titleTextView!!.visibility = if (isSetTitle) View.VISIBLE else View.GONE
        visibility = View.GONE
    }

    private val DURATION = 300L
    private val dec: Interpolator = DecelerateInterpolator()
    private val lin: Interpolator = LinearInterpolator()
    fun show() {
        visibility = View.VISIBLE
        backgroundView!!.visibility = View.VISIBLE
    }

    @JvmOverloads
    fun hide(idx: Int = -1) {
        backgroundView!!.visibility = View.GONE
        visibility = View.GONE
    }

    fun setTabName(mView: View?) {
        mNextTabView = mView
    }

    fun setTitle(resStr: Int) {
        setTitle(resources.getString(resStr))
    }

    fun setTitle(title: String?) {
        isSetTitle = if (title != null && title.length != 0) true else false
        titleTextView!!.text = title
    }

    fun setDescriptionTextView(description: String?) {
        isSetTitle = if (description != null && description.length != 0) true else false
        descriptionTextView!!.text = description
    }

    fun setOnItemClickListener(onItemClickListener: OnItemClickListener?) {
        this.onItemClickListener = onItemClickListener
    }
}