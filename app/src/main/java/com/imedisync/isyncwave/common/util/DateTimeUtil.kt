package com.imedisync.isyncwave.common.util

import android.util.Log


fun Long.toTimeString(): String {
    return toInt().toTimeString()
}

fun Int.toTimeString(): String {
    val reference = this
    val hours = (reference / (1000 * 60 *60 )) % 24
    val minutes = (reference / (1000 * 60 )) % 60
    val seconds = ( reference / 1000 ) % 60

    val builder = StringBuilder()
    if (hours != 0) {
        builder.append("%02d:".format(hours))
    }

    builder.append("%02d:%02d".format(minutes, seconds))
    return builder.toString()
}