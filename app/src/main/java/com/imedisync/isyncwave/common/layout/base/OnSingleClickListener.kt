package com.imedisync.isyncwave.common.layout.base

import android.os.SystemClock
import android.view.View
import com.imedisync.isyncwave.common.util.CommonUtil

abstract class OnSingleClickListener : View.OnClickListener {
    private var mLastClickTime: Long = 0
    abstract fun onSingleClick(v: View?)
    override fun onClick(v: View) {
        val currentClickTime = SystemClock.uptimeMillis()
        val elapsedTime = currentClickTime - mLastClickTime
        mLastClickTime = currentClickTime
        if (elapsedTime > CommonUtil.MIN_CLICK_INTERVAL) {
            onSingleClick(v)
        }
    }
}