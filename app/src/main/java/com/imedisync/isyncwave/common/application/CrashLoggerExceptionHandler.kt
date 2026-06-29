package com.imedisync.isyncwave.common.application

import android.content.Context
import com.imedisync.isyncwave.BuildConfig

class CrashLoggerExceptionHandler(context: Context?) : Thread.UncaughtExceptionHandler {
    private var defaultUEH: Thread.UncaughtExceptionHandler? = null
    private var mContext: Context? = null
    override fun uncaughtException(thread: Thread, ex: Throwable) {
        defaultUEH!!.uncaughtException(thread, ex)
    }

    companion object {
        private const val CRASH_LOGGER_SERVER_SEND_URL = ""
    }

    init {
        defaultUEH = Thread.getDefaultUncaughtExceptionHandler()
        mContext = context
    }
}