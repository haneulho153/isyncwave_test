package com.imedisync.isyncwave.signal

interface SignalHeaderReference {
    // minInUnits, maxInUnits
    fun headerMinMax(): Pair<Array<Double>, Array<Double>>
    fun numberOfChannels(): Int
    fun headerDate(): String? = ""
}