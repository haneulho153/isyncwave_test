package com.imedisync.isyncwave.signal.device

import android.bluetooth.BluetoothDevice
import com.clj.fastble.data.BleDevice

interface WaveInformation {
    fun name(): String
    fun deviceAddress(): String
}

class WaveInformationDevice(
    device: BluetoothDevice?,
    rssi: Int,
    scanRecord: ByteArray?,
    timestampNanos: Long
) : BleDevice(device, rssi, scanRecord, timestampNanos), WaveInformation {

    override fun name(): String {
        return this.name ?: "Unknown Device"
    }

    override fun deviceAddress(): String {
        return device.address ?: "00:00:00:00:00:00"
    }
}