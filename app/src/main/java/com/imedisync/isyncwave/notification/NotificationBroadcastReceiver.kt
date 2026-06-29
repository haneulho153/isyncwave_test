package com.imedisync.isyncwave.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.notification.model.NotificationData
import java.util.*

class NotificationBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Constants.ACTION_GET_NOTIFICATION) {
            val notificationData = intent.getSerializableExtra(Constants.NOTIFICATION_DATA_EXTRA_KEY) as NotificationData?
            getNotificationData(context, notificationData)
        }
    }

    fun getNotificationData(context: Context?, notificationData: NotificationData?) {
        Log.d("TAG", "getNotificationData " + Date(System.currentTimeMillis()))

        //TODO: 새로운 Notification 을 가져왔을 경우에만 완료 Broadcast Send
        showNotification(context, notificationData)
    }

    fun showNotification(context: Context?, notificationData: NotificationData?) {}
}