package com.imedisync.isyncwave.common.util

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.cameraPermissionCheckCount
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.externalStoragePermissionCheckCount
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.microPhonePermissionCheckCount
import java.util.*

object PermissionCheckUtil {
    private var mDeniedPermission = ArrayList<String>()
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private val tPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.GET_ACCOUNTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.BLUETOOTH_ADVERTISE,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT
    )

    @RequiresApi(Build.VERSION_CODES.S)
    private val mPermissions = arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
            Manifest.permission.GET_ACCOUNTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.BLUETOOTH_ADVERTISE,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT
    )

    private val sPermissions = arrayOf(
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.GET_ACCOUNTS,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    fun checkGPSPermission(activity: Activity?, requestCode: Int): PermissionCheckStatus {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(activity!!, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                val count = microPhonePermissionCheckCount
                microPhonePermissionCheckCount = count + 1
                return if (count > 0 && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION) && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_FALSE
                } else {
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), requestCode)
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_REQUEST
                }
            }
        }
        return PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE
    }

    fun checkCameraPermission(activity: Activity?, requestCode: Int): PermissionCheckStatus {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(activity!!, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                val count = cameraPermissionCheckCount
                cameraPermissionCheckCount = count + 1
                return if (count > 0 && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)) {
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_FALSE
                } else {
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.CAMERA), requestCode)
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_REQUEST
                }
            }
        }
        return PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE
    }

    fun checkExternalStoragePermission(activity: Activity?, requestCode: Int): PermissionCheckStatus {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ActivityCompat.checkSelfPermission(activity!!, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                val count = externalStoragePermissionCheckCount
                externalStoragePermissionCheckCount = count + 1
                return if (count > 0 && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.READ_EXTERNAL_STORAGE) && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_FALSE
                } else {
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), requestCode)
                    PermissionCheckStatus.PERMISSION_CHECK_STATE_REQUEST
                }
            }
        }
        return PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE
    }

    //선택적 접근권한 체크
    fun checkRequiredPermission(activity: Activity?, requestCode: Int): PermissionCheckStatus {
        var requiredPermission = false
        mDeniedPermission.clear()
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) tPermissions else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) mPermissions else sPermissions
        for (permission in permissions) {
            if (ActivityCompat.checkSelfPermission(activity!!, permission) != PackageManager.PERMISSION_GRANTED) {
                Log.d("checkRequiredPermission", "permission : $permission")
                mDeniedPermission.add(permission)
            }
        }
        if (mDeniedPermission.size > 0) {
            val denies = arrayOfNulls<String>(mDeniedPermission.size)
            mDeniedPermission.toArray(denies)

            for (i in mDeniedPermission.indices) {
                if (Manifest.permission.GET_ACCOUNTS != mDeniedPermission[i] && Manifest.permission.READ_PHONE_STATE != mDeniedPermission[i]
                    && Manifest.permission.WRITE_EXTERNAL_STORAGE != mDeniedPermission[i]) {
                    requiredPermission = true
                }
            }
            return if (requiredPermission) {
                ActivityCompat.requestPermissions(activity!!, denies, requestCode)
                PermissionCheckStatus.PERMISSION_CHECK_STATE_REQUEST
            } else {
                PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE
            }
        }
        return PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE
    }

    fun checkAccountPermission(activity: Activity?): Boolean {
        return ActivityCompat.checkSelfPermission(activity!!, Manifest.permission.GET_ACCOUNTS) == PackageManager.PERMISSION_GRANTED
    }

    fun checkAccountPhoneStatePermission(activity: Activity?): Boolean {
        return (ActivityCompat.checkSelfPermission(activity!!, Manifest.permission.GET_ACCOUNTS) == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(activity, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED)
    }

    enum class PermissionCheckStatus {
        PERMISSION_CHECK_STATE_NONE, PERMISSION_CHECK_STATE_TRUE, PERMISSION_CHECK_STATE_FALSE, PERMISSION_CHECK_STATE_REQUEST
    }
}