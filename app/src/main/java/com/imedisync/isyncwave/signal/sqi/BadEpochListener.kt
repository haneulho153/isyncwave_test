package com.imedisync.isyncwave.signal.sqi

interface BadEpochListener {
    fun onPpgBadEpoch(res: BooleanArray)
}