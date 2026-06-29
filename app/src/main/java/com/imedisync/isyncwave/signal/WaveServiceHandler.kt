package com.imedisync.isyncwave.signal

import android.bluetooth.BluetoothGattCharacteristic

internal class WaveServiceHandler {
    lateinit var eegAttr: BluetoothGattCharacteristic
    lateinit var impedanceAttr: BluetoothGattCharacteristic
    lateinit var pbmAttr: BluetoothGattCharacteristic
    lateinit var batteryAttr: BluetoothGattCharacteristic
    lateinit var versionAttr: BluetoothGattCharacteristic
    var motorAttr: BluetoothGattCharacteristic? = null

    companion object {
        private const val SENSOR_CHAR_SERVICE_N100 = "53011701-558a-41fa-ba27-84faed3056bb"
        private const val IMPEDANCE_SERVICE_N100 = "53022703-558a-41fa-ba27-84faed3056bb"
        private const val IMPEDANCE_SERVICE_N110 = "53011703-558a-41fa-ba27-84faed3056bb"
        private const val PBM_SERVICE = "53022701-558a-41fa-ba27-84faed3056bb"
        private const val BATTERY_SERVICE = "00002a19-0000-1000-8000-00805f9b34fb"
        private const val MOTOR_SERVICE = "53022704-558a-41fa-ba27-84faed3056bb"
        private const val VERSION_SERVICE = "00002a28-0000-1000-8000-00805f9b34fb"
    }

    fun updateAttr(attr: BluetoothGattCharacteristic) {
        when (attr.uuid.toString()) {
            SENSOR_CHAR_SERVICE_N100-> {
                eegAttr = attr
            }
            IMPEDANCE_SERVICE_N100, IMPEDANCE_SERVICE_N110 -> {
                impedanceAttr = attr
            }
            PBM_SERVICE -> {
                pbmAttr = attr
            }
            BATTERY_SERVICE -> {
                batteryAttr = attr
            }
            MOTOR_SERVICE -> {
                motorAttr = attr
            }
            VERSION_SERVICE -> {
                versionAttr = attr
            }
        }
    }
}