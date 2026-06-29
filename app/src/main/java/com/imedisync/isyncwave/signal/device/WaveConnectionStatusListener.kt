package com.imedisync.isyncwave.signal.device

interface WaveConnectionStatusListener {
    fun onConnectionStart(isReconnect: Boolean) {}
    fun onConnectionCompleted() {}
    fun onDisconnected() {}
    fun onConnectFail(hasRemainReconnect: Boolean, reason: String) {}
    fun onClassicRequest() {}
}