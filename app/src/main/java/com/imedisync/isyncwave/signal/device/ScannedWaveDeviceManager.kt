package com.imedisync.isyncwave.signal.device

import com.imedisync.isyncwave.signal.BLEAdapter

class ScannedWaveDeviceManager : WaveScanCallback {

    companion object {
        private var sharedObject: ScannedWaveDeviceManager? = null
        val sharedScannedDevice: ScannedWaveDeviceManager
            get() = synchronized(this) {
                if (sharedObject == null) {
                    sharedObject = ScannedWaveDeviceManager()
                }
                return@synchronized sharedObject!!
            }
    }

    private var prevAddress: String? = null
    private val deviceList = ArrayList<WaveInformation>()

    override fun onScanning(waveDevice: WaveInformation) {
        synchronized(this) {
            deviceList.add(waveDevice)
        }
        autoConnect()
    }

    override fun onScanFinished(scanResultList: List<WaveInformation>) {
        synchronized(this) {
            deviceList.clear()
            deviceList.addAll(scanResultList)
        }
        autoConnect()
    }

    private fun autoConnect() {
        val prev = prevAddress ?: return
        synchronized(this) {
            for (d in deviceList) {
                if (prev == d.deviceAddress()) {
                    prevAddress = null
                    BLEAdapter.sharedInstance().initGatt(prev)
                }
            }
        }
    }

    fun tryAutoConnectWithLastDevice() {
        deviceList.clear()
        if (!BLEAdapter.sharedInstance().isConnected) {
            prevAddress = BLEAdapter.getLastConnectedDevice()
            if (prevAddress != null) {
                BLEAdapter.scanDevice(this)
            }
        }
    }
}