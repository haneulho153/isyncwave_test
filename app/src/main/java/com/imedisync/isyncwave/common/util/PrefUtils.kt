package com.imedisync.isyncwave.common.util

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import com.imedisync.isyncwave.common.Constants

class PrefUtils {
    fun saveSecretKey(value: String?) {
        val editor = myPrefs!!.edit()
        editor.putString(Constants.SECRET_KEY, value)
        editor.apply()
    }

    val secretKey: String?
        get() = myPrefs!!.getString(Constants.SECRET_KEY, null)

    companion object {
        val prefUtils = PrefUtils()
        var myPrefs: SharedPreferences? = null
        @JvmStatic
        fun getInstance(context: Context?): PrefUtils {
            if (null == myPrefs) myPrefs = PreferenceManager.getDefaultSharedPreferences(context)
            return prefUtils
        }
    }
}