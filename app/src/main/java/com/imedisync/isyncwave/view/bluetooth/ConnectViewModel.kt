package com.imedisync.isyncwave.view.bluetooth

import android.bluetooth.BluetoothGattCharacteristic
import android.util.Log
import androidx.lifecycle.*
import com.clj.fastble.BleManager
import com.clj.fastble.callback.BleReadCallback
import com.clj.fastble.data.BleDevice
import com.clj.fastble.exception.BleException
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment

class ConnectViewModel :ViewModel(), DefaultLifecycleObserver {
    private val _deviceVersion by lazy { MutableLiveData<String>() }
    val deviceVersion: LiveData<String> by this::_deviceVersion

    fun readSWVersion(bleDevice: BleDevice?, characteristic : BluetoothGattCharacteristic?){
        bleDevice ?: return
        characteristic ?: return

        BleManager.getInstance().read(
                bleDevice,
                characteristic.service.uuid.toString(),
                characteristic.uuid.toString(), object : BleReadCallback(){
            override fun onReadSuccess(data: ByteArray?) {
                Log.d("readSWVersion onReadSuccess", String(data!!, Charsets.UTF_8))
                _deviceVersion.postValue(String(data!!, Charsets.UTF_8))
            }

            override fun onReadFailure(exception: BleException?) {
                Log.d("readSWVersion onReadFailure", exception.toString())

            }
        })
    }
}