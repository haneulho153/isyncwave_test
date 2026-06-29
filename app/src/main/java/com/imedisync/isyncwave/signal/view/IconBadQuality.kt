package com.imedisync.isyncwave.signal.view

import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.imedisync.isyncwave.R

data class IconBadQualityInfo private constructor(
    @DrawableRes
    val icon: Int,
    @StringRes
    val text: Int,
    @StringRes
    val type: Int
) {
    companion object {
        fun ppgInfo(): IconBadQualityInfo {
            return IconBadQualityInfo(
                R.drawable.ic_bad_quality_ppg,
                R.string.measure_bad_quality_text,
                R.string.measure_bad_quality_ppg,
            )
        }

        fun eegInfo(): IconBadQualityInfo {
            return IconBadQualityInfo(
                R.drawable.ic_bad_quality_eeg,
                R.string.measure_bad_quality_text,
                R.string.measure_bad_quality_eeg,
            )
        }
    }
}

class IconBadQualityShowingManager(
    private val referenceEeg: View,
    private val referencePpg: View,
) {
    private val ppgHandler: Handler = Handler(Looper.getMainLooper())
    private val eegHandler: Handler = Handler(Looper.getMainLooper())

    fun showPpg() {
        referencePpg.visibility = View.VISIBLE
        ppgHandler.removeCallbacksAndMessages(null)
        ppgHandler.postDelayed({
            referencePpg.visibility = View.GONE
        }, 500)
    }

    fun showEeg() {
        referenceEeg.visibility = View.VISIBLE
        eegHandler.removeCallbacksAndMessages(null)
        eegHandler.postDelayed({
            referenceEeg.visibility = View.GONE
        }, 250)
    }
}