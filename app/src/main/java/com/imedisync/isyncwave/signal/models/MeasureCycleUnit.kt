package com.imedisync.isyncwave.signal.models

import android.util.Log
import com.imedisync.isyncwave.signal.status.Mode
import java.lang.Long.max

class MeasureCycleUnit(
    val mode: Mode,
    var duration: Long, //120 * 1000L
) {
    init {
        duration *= 1000
    }

    val hasRemain: Boolean
        get() = 0 < duration

    val remainDuration: Long
        get() = max(duration, 0)

    fun timeDiscount(ms: Long) {
        duration -= ms
    }
}