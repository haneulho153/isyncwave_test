package com.imedisync.isyncwave.common.util

import android.util.Log
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication

object Logger {
    private val TAG = GlobalApplication.instance!!.resources.getString(R.string.app_name)
    var isDebug = BuildConfig.DEBUG
    fun e(tag: String?, msg: String?) {
        var msg = msg
        msg = msg ?: "null"
        Log.e(tag, msg)
    }

    fun w(tag: String?, msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.v(tag, msg)
        }
    }

    fun i(tag: String?, msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.v(tag, msg)
        }
    }

    fun d(tag: String?, msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.d(tag, msg)
        }
    }

    fun v(tag: String?, msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.v(tag, msg)
        }
    }

    fun v(msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.v(TAG, msg)
        }
    }

    fun v(msg: String?, throwable: Throwable?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.v(TAG, msg, throwable)
        }
    }

    fun d(msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.d(TAG, msg)
        }
    }

    fun d(msg: String?, throwable: Throwable?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.d(TAG, msg, throwable)
        }
    }

    fun i(msg: String?) {
        var msg = msg
        msg = msg ?: "null"
        Log.i(TAG, msg)
    }

    fun w(msg: String?, throwable: Throwable?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.w(TAG, msg, throwable)
        }
    }

    fun w(msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.w(TAG, msg)
        }
    }

    fun i(msg: String?, throwable: Throwable?) {
        var msg = msg
        msg = msg ?: "null"
        Log.i(TAG, msg, throwable)
    }

    fun e(msg: String?) {
        var msg = msg
        msg = msg ?: "null"
        Log.e(TAG, msg)
    }

    @JvmStatic
    fun e(msg: String?, throwable: Throwable?) {
        var msg = msg
        msg = msg ?: "null"
        Log.e(TAG, msg, throwable)
    }

    fun debugE(tag: String?, msg: String?) {
        var msg = msg
        if (isDebug) {
            msg = msg ?: "null"
            Log.e(tag, msg)
        }
    }

    fun debugE(tag: String?, msg: String?, throwable: Throwable?) {
        var msg = msg
        msg = msg ?: "null"
        Log.e(tag, msg, throwable)
    }
}