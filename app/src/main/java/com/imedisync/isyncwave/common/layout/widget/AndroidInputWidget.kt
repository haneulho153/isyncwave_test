package com.imedisync.isyncwave.common.layout.widget

import android.R
import android.app.Activity
import android.content.Context
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup.MarginLayoutParams
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.widget.FrameLayout
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown

class AndroidInputWidget private constructor(activity: Activity, view: View, margin: Int) {
    // For more information, see https://code.google.com/p/android/issues/detail?id=5497
    // To use this class, simply invoke assistActivity() on an Activity that already has its content view set.
    private val activity: Activity
    private var usableHeightPrevious = 0
    private val frameLayoutParams: FrameLayout.LayoutParams
    private fun possiblyResizeChildOfContent(context: Context, view: View, margin: Int) {
        val usableHeightNow = computeUsableHeight()
        if (usableHeightNow != usableHeightPrevious) {
            val usableHeightSansKeyboard = mChildOfContent.rootView.height
            val heightDifference = usableHeightSansKeyboard - usableHeightNow
            val params = view.layoutParams as MarginLayoutParams
            if (heightDifference > usableHeightSansKeyboard / 4) {
                view.setPadding(view.paddingLeft, view.paddingTop, view.paddingLeft, 500)
                if (activity.localClassName == "MainActivity") menuDown(context)
            } else {
                view.setPadding(view.paddingLeft, view.paddingTop, view.paddingRight, 0)
            }
            view.requestLayout()
            mChildOfContent.requestLayout()
            usableHeightPrevious = usableHeightNow
        }
    }

    private fun computeUsableHeight(): Int {
        val r = Rect()
        mChildOfContent.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top
    }

    companion object {
        private lateinit var mChildOfContent: View
        private lateinit var layoutListener: OnGlobalLayoutListener
        @JvmStatic
        fun assistActivity(ac: Activity, view: View, margin: Int) {
            AndroidInputWidget(ac, view, margin)
        }

        @JvmStatic
        fun destroyView() {
            mChildOfContent.viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
        }
    }

    init {
        val content = activity.findViewById<View>(R.id.content) as FrameLayout
        this.activity = activity
        mChildOfContent = content.getChildAt(0)
        layoutListener = OnGlobalLayoutListener { possiblyResizeChildOfContent(activity.applicationContext, view, margin) }
        mChildOfContent.viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
        frameLayoutParams = mChildOfContent.layoutParams as FrameLayout.LayoutParams
    }
}