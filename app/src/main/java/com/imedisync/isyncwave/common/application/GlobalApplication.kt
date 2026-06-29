package com.imedisync.isyncwave.common.application

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Handler
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.common.event.observer.ObserverPublisher
import com.imedisync.isyncwave.signal.BLEAdapter
import com.orhanobut.logger.AndroidLogAdapter
import com.orhanobut.logger.Logger
import no.nordicsemi.android.dfu.DfuBaseService

class GlobalApplication : CrashLoggerApplication() {
    var mObserverPublisher: ObserverPublisher? = null
    var LoopBarMiddleNumber = 0

    enum class ServerType {
        SERVER_TYPE_DEV, SERVER_TYPE_REAL
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        applicationHandler = Handler(this.mainLooper)
        mObserverPublisher = ObserverPublisher()
        Logger.addLogAdapter(AndroidLogAdapter())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notificationChannel = NotificationChannel(DfuBaseService.NOTIFICATION_CHANNEL_DFU, DfuBaseService.NOTIFICATION_CHANNEL_DFU, NotificationManager.IMPORTANCE_DEFAULT)
            notificationChannel.description = "channel description"
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.GREEN
            notificationChannel.enableVibration(true)
            notificationChannel.vibrationPattern = longArrayOf(100, 200, 100, 200)
            notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            notificationManager.createNotificationChannel(notificationChannel)
        }
//        System.loadLibrary("native-lib");
        globalContext = applicationContext

        BLEAdapter.initialConfig(this)
    }

    override fun onTerminate() {
        super.onTerminate()
    }

    fun getObserverPublisher(): ObserverPublisher {
        if (mObserverPublisher == null) mObserverPublisher = ObserverPublisher()
        return mObserverPublisher!!
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Glide.get(this).clearMemory()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        Glide.get(this).trimMemory(level)
    }

    companion object {
        @JvmStatic
        var instance: GlobalApplication? = null
        @JvmField
        var applicationHandler: Handler? = null

        var mSNS_HIDE = false
        var globalContext: Context? = null
        private var serverType = ServerType.SERVER_TYPE_REAL

        val appName: String
            get() {
                var appName: String?
                appName = "MYDOCTOR"
                return appName
            }

        fun activityResumed() {
            isActivityVisible = true
        }

        fun activityPaused() {
            isActivityVisible = false
        }

        var isActivityVisible = false
            private set

        fun setServerType(type: Boolean) {
            serverType = if (type) ServerType.SERVER_TYPE_REAL else ServerType.SERVER_TYPE_DEV

            //todo hana network connect
//        NetworkConstants.setApiServerAddress();
//        NetworkConstants.setPortalServerAddress();
        }
    }
}