package com.imedisync.isyncwave.common.application

import androidx.multidex.MultiDexApplication

open class CrashLoggerApplication : MultiDexApplication() {
    override fun onCreate() {
        super.onCreate()
//        Thread.setDefaultUncaughtExceptionHandler(CrashLoggerExceptionHandler(this))
    }
}