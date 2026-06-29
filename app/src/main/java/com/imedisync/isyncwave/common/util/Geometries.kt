package com.imedisync.isyncwave.common.util

import android.content.Context
import kotlin.math.round

class Geometries {

    companion object {
        fun dpToPx(context: Context, dp: Int): Int {
            val density = context.resources.displayMetrics.density
            return round(dp * density).toInt()
        }

        fun dpToPx(dp: Int, context: Context): Int {
            val density = context.resources.displayMetrics.density
            return round(dp * density).toInt()
        }
    }

}