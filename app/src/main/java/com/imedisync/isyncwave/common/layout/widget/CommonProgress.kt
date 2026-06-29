package com.imedisync.isyncwave.common.layout.widget

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.View.OnTouchListener
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.StyleRes
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R

/**
 * Created by Wynah on 2017-03-03.
 */
class CommonProgress private constructor(builder: Builder) {
    enum class ProgressValue {
        View, Fragment, Activity
    }

    enum class ProgressType {
        View, Dialog
    }

    var mRootView: View? = null
    var mShowingDialog: InnerDialog? = null
    var mShowingView: View? = null
    var mShowingDrawable: AnimationDrawable? = null
    var tvText: TextView? = null
    private var mOutsideTouchCancel = false
    private var mCancelable = true
    private val hideTouch = OnTouchListener { v, event ->
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (mOutsideTouchCancel) {
                hide()
                return@OnTouchListener true
            }
        }
        false
    }

    fun show() {
        hide()
        if (mShowingDialog != null) {
            val handler = Handler(Looper.getMainLooper())
            handler.postDelayed({ mShowingDialog!!.show() }, 0)
        } else {
            (mRootView as ViewGroup?)!!.addView(mShowingView)
            mShowingView!!.bringToFront()
            mShowingView!!.setOnTouchListener(hideTouch)
        }
    }

    fun hide() {
        if (mShowingDialog != null) {
            mShowingDialog!!.dismiss()
        } else {
            (mRootView as ViewGroup?)!!.removeView(mShowingView)
        }
    }

    class Builder(context: Context?, type: ProgressType?) {
        var value: ProgressValue? = null
        var progressType: ProgressType? = null
        var fragment: Fragment? = null
        var baseView: View? = null
        var activity: Activity? = null
        var mContext: Context? = null
        fun setFragment(f: Fragment?): Builder {
            fragment = f
            value = ProgressValue.Fragment
            return this
        }

        fun setView(v: View?): Builder {
            baseView = v
            value = ProgressValue.View
            return this
        }

        fun setActivity(activity: Activity?): Builder {
            this.activity = activity
            value = ProgressValue.Activity
            return this
        }

        fun build(): CommonProgress {
            if (progressType == ProgressType.View) {
                if (baseView == null && fragment == null && activity == null) throw NullPointerException("Base view null")
            }
            return CommonProgress(this)
        }

        fun show() {
            val progress = build()
            progress.show()
        }

        init {
            progressType = type
            mContext = context
        }
    }

    inner class InnerDialog : Dialog {
        var progressBar: ProgressBar? = null

        constructor(context: Context) : super(context) {
            init()
        }

        constructor(context: Context, @StyleRes themeResId: Int) : super(context, themeResId) {
            init()
        }

        private fun init() {
            window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            requestWindowFeature(Window.FEATURE_NO_TITLE)
        }

        override fun onCreate(savedInstanceState: Bundle) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.common_progress)
            progressBar = findViewById<View>(R.id.common_progress_imageView) as ProgressBar
        }

        override fun show() {
            super.show()
        }

        override fun dismiss() {
            super.dismiss()
        }

        override fun cancel() {
            super.cancel()
        }
    }

    @SuppressLint("ResourceType")
    private fun getRootView(v: View?): View? {
        return if (v!!.id <= 0 || v.id != android.R.id.content) {
            getRootView(v.parent as View)
        } else {
            v
        }
    }

    fun setOutsideTouchCancel(mOutsideTouchCancel: Boolean) {
        this.mOutsideTouchCancel = mOutsideTouchCancel
    }

    fun setCancelable(cancel: Boolean) {
        mCancelable = cancel
    }

    init {
        when (builder.progressType) {
            ProgressType.Dialog -> mShowingDialog = InnerDialog(builder.mContext!!)
            ProgressType.View -> {
                mShowingView = LayoutInflater.from(builder.mContext).inflate(R.layout.common_progress, null)
                when (builder.value) {
                    ProgressValue.View -> mRootView = getRootView(builder.baseView)
                    ProgressValue.Activity -> mRootView = getRootView(builder.activity!!.findViewById(android.R.id.content))
                    ProgressValue.Fragment -> mRootView = getRootView(builder.fragment!!.view)
                    else -> {}
                }
            }
            else -> {}
        }
    }
}