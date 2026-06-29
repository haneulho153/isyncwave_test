package com.imedisync.isyncwave.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment

class FcmListenerService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)


        //todo hana token send to app server
        Log.d(TAG, "FirebaseInstanceIDService : $token")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d("onMessageReceived", remoteMessage.toString() + " getData: " + remoteMessage.data + " getFrom: " + remoteMessage.from + " getMessageId: " + remoteMessage.messageId + " getTo: " + remoteMessage.to)
        sendNotification(remoteMessage)

        //기관정보 API - Point 상품명
    }

    private fun sendNotification(remoteMessage: RemoteMessage) {
        Log.d("sendNotification", remoteMessage.toString() + " : Message : " + remoteMessage.data)
        val intent = Intent(this, NotificationPushMessage::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

//        String type = remoteMessage.getNotification().getBody();
        if (remoteMessage.data["type"] == Constants.PUSH_TYPE_LOGIN) {
            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(MainActivity::class.java, arrayOf<Any>(Constants.PUSH_LOGIN))
            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(ConnectActivity::class.java, arrayOf<Any>(Constants.PUSH_LOGIN))
        } else if (remoteMessage.data["type"] == Constants.PUSH_TYPE_ANALYSIS) {
            val message = remoteMessage.notification!!.body
            val pendingIntent = PendingIntent.getActivity(this, 99999, intent, PendingIntent.FLAG_IMMUTABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = "iSyncWave"
                val channel_nm = "iSyncWave"
                val pushChannel = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channelMessage = NotificationChannel(channel, channel_nm,
                        NotificationManager.IMPORTANCE_DEFAULT)
                channelMessage.description = "iSyncWave Analysis Complete Alarm"
                channelMessage.enableLights(true)
                channelMessage.enableVibration(true)
                channelMessage.setShowBadge(false)
                channelMessage.vibrationPattern = longArrayOf(100, 200, 100, 200)
                pushChannel.createNotificationChannel(channelMessage)
                val notificationBuilder = NotificationCompat.Builder(this, channel)
                        .setSmallIcon(R.drawable.imedisync_ic_logo)
                        .setContentTitle(remoteMessage.notification!!.title)
                        .setContentText(message)
                        .setChannelId(channel)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)
                        .setDefaults(Notification.DEFAULT_SOUND or Notification.DEFAULT_VIBRATE)
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(9999, notificationBuilder.build())
            } else {
                val notificationBuilder = NotificationCompat.Builder(this, "")
                        .setSmallIcon(R.drawable.imedisync_ic_logo)
                        .setContentTitle(remoteMessage.notification!!.title)
                        .setContentText(message)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)
                        .setDefaults(Notification.DEFAULT_SOUND or Notification.DEFAULT_VIBRATE)
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(9999, notificationBuilder.build())
            }
            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(SettingResultListFragment::class.java, arrayOf())
        }
        //        Log.d(TAG, "message: " + message);
    }

    companion object {
        private val TAG = FcmListenerService::class.java.simpleName
        private val sToast: Toast? = null
    }
}