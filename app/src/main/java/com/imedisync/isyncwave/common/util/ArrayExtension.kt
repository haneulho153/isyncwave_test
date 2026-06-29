package com.imedisync.isyncwave.common.util


fun ByteArray.toShortArray(): ShortArray {
    var bytes = this
    if (bytes.size % 2 == 1) {
        bytes += byteArrayOf(0)
    }
    return bytes.asList()
        .chunked(2)
        .map { (l, h) -> (l.toInt() + h.toInt().shl(8)).toShort() }
        .toShortArray()
}

fun ShortArray.toDoubleArray(): DoubleArray {
    return map { it.toDouble() }.toDoubleArray()
}