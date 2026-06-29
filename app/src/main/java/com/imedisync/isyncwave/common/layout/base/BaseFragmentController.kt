package com.imedisync.isyncwave.common.layout.base

import android.content.Context
import android.os.Bundle
import android.os.Parcelable

abstract class BaseFragmentController(protected val context: Context) {
    val bundle: Bundle

    fun putString(key: String?, value: String?) {
        bundle.putString(key, value)
    }

    fun putInt(key: String?, value: Int) {
        bundle.putInt(key, value)
    }

    fun putLong(key: String?, value: Long) {
        bundle.putLong(key, value)
    }

    fun putBoolean(key: String?, value: Boolean) {
        bundle.putBoolean(key, value)
    }

    fun putParcelable(key: String?, value: Parcelable?) {
        bundle.putParcelable(key, value)
    }

    fun getBundleString(key: String?): String {
        return bundle.getString(key, BUNDLE_DEFAULT_VALUE_STRING)
    }

    fun getBundleInt(key: String?): Int {
        return bundle.getInt(key, BUNDLE_DEFAULT_VALUE_INT)
    }

    fun getBundleBoolean(key: String?): Boolean {
        return bundle.getBoolean(key, false)
    }

    fun getBundleParcelable(key: String?): Parcelable? {
        return bundle.getParcelable(key)
    }

    fun getBundleLong(key: String?): Long {
        return bundle.getLong(key)
    }

    abstract val fragment: BaseFragment?

    companion object {
        /** Bundle default values  */
        const val BUNDLE_DEFAULT_VALUE_INT = -1
        const val BUNDLE_DEFAULT_VALUE_STRING = ""
    }

    init {
        bundle = Bundle()
    }
}