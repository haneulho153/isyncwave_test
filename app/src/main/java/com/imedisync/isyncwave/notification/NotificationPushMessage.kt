package com.imedisync.isyncwave.notification

import android.app.Activity
import android.os.Bundle
import com.imedisync.isyncwave.common.util.CommonUtil.isRunningApplication
import java.util.*

class NotificationPushMessage : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val classNameList: MutableList<String?> = ArrayList()
        classNameList.add(javaClass.name)
        classNameList.add(NotificationPushMessage::class.java.name)
        val bRunning = isRunningApplication(this, classNameList)
        //        String notificationData = getIntent().getExtras().getString("wave_id");

//        if (bRunning) { //App running
//            MainActivity.moveEEGResultPage(notificationData);
//        } else {
//            Intent intent = new Intent(this, UserStartActivity.class);
//            intent.putExtra("wave_id", notificationData);
//            startActivity(intent);
//        }
        finish()
    }
}