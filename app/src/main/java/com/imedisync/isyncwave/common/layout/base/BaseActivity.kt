package com.imedisync.isyncwave.common.layout.base

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import java.util.*

open class BaseActivity : AppCompatActivity(), WaveConnectionStatusListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) { // hasFocus is true
            checkBleStatus()
        }
    }

    override fun onResume() {
        super.onResume()
        GlobalApplication.activityResumed()
        checkBleStatus()
    }

    override fun onPause() {
        super.onPause()
        GlobalApplication.activityPaused()
    }

    override fun onDestroy() {
        super.onDestroy()
        finishAfterTransition()
    }

    companion object {
        var actList = ArrayList<Activity>()
    }

    private fun checkBleStatus() {
        if (BLEAdapter.isEnabledBLE.not()) {
            Toast.makeText(this, R.string.bluetooth_device_not_enabled_toast, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private var isShowing = false
    override fun onClassicRequest() {
        if (isShowing.not()) {
            isShowing = true
            NPMobileAlertDialog.Builder(this, true)
                .setLayoutView(View.inflate(this, R.layout.dialog_alert, null))
                .setTitle(R.string.scan_error_already_connect_bluetooth_classic_title)
                .setMessage(R.string.scan_error_already_connect_bluetooth_classic_description)
                .setNegativeButton(R.string.common_0001, View.OnClickListener {
                    val intent = Intent(Settings.ACTION_SETTINGS)
                    startActivity(intent)
                    finish()
                }).show()
        }
    }
}