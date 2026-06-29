package com.imedisync.isyncwave.signal.device

interface WaveScanCallback {
    fun onScanning(waveDevice: WaveInformation)
    fun onScanFinished(scanResultList: List<WaveInformation>)
}

interface WaveVersionCallback {
    fun onVersion(version: String?)
}

interface WaveBatteryCallback {
    fun onBatteryLevel(level: Int?): Boolean
}

interface WaveImpedanceCallback {
    fun onImpedanceFailure()
    fun onImpedanceSignal(data: String?): Boolean
}