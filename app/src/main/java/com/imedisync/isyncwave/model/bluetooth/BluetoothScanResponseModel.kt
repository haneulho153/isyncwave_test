package com.imedisync.isyncwave.model.bluetooth

import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class BluetoothScanResponseModel {
    private var mDeviceName: String? = null
    private var mDeviceAddress: String? = null
    private var mDeviceStatus: DeviceStatusMode? = null

    enum class DeviceStatusMode {
        DEVICE_NONE_MODE, DEVICE_CONNECTING_MODE, DEVICE_SEARCHING_SERVICE_MODE, DEVICE_CONNECTED_MODE, DEVICE_DISCONNECTED_MODE
    }

    fun getmDeviceAddress(): String? {
        return mDeviceAddress
    }

    fun getmDeviceName(): String? {
        return mDeviceName
    }

    fun getmDeviceStatus(): DeviceStatusMode? {
        return mDeviceStatus
    }

    fun setmDeviceAddress(mDeviceAddress: String?) {
        this.mDeviceAddress = mDeviceAddress
    }

    fun setmDeviceName(mDeviceName: String?) {
        this.mDeviceName = mDeviceName
    }

    fun setmDeviceStatus(mDeviceStatus: DeviceStatusMode?) {
        this.mDeviceStatus = mDeviceStatus
    }
}