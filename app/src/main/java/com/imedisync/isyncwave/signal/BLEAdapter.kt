package com.imedisync.isyncwave.signal

import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.widget.Toast
import com.clj.fastble.BleManager
import com.clj.fastble.callback.*
import com.clj.fastble.data.BleDevice
import com.clj.fastble.exception.BleException
import com.clj.fastble.scan.BleScanRuleConfig
import com.imedisync.isyncwave.common.Constants.N110Device
import com.imedisync.isyncwave.common.util.toHex
import com.imedisync.isyncwave.signal.device.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.math.BigInteger
import java.util.*

interface WaveDeviceProtocol {

    fun addStatusListener(listener: WaveConnectionStatusListener)
    fun removeListener(listener: WaveConnectionStatusListener)

    fun initGatt(address: String, autoReconnect: Int = 5, force: Boolean = false)

    fun firmwareVersion(callback: WaveVersionCallback)
    fun batteryStatus(callback: WaveBatteryCallback)
    fun impedanceSignal(callback: WaveImpedanceCallback)
    fun requestBiologicalSignal()
    fun stopBioSignal()
    fun stopImpedanceSignal()
}

private const val TAG = "BLEAdapter"

abstract class WaveDevice private constructor() {

    abstract val eegChannelIndices: IntArray
    abstract val impedanceChannelIndices: IntArray
    abstract val pbmChannelIndices: List<List<Int>>
    abstract val kinds: String
    open val hasMotor: Boolean = true

    companion object {
        fun deviceFromFirmwareVer(ver: String): WaveDevice {
            if (ver.contains(N110Device)) {
                return N110()
            }
            return N100()
        }
    }

    class N100 internal constructor() : WaveDevice() {
        override val eegChannelIndices: IntArray
            get() = intArrayOf(
                5, 4, 3, 15, 14,
                13, 11, 16, 18, 1,
                6, 10, 9, 8, 17,
                7, 12, 0, 2
            )

        override val impedanceChannelIndices: IntArray
            get() = intArrayOf(
                17, 9, 18, 2, 1,
                0, 10, 15, 13, 12,
                11, 6, 16, 5, 4,
                3, 7, 14, 8
            )

        override val pbmChannelIndices: List<List<Int>>
            get() = listOf(
                listOf(8, 7, 4, 5, 6, 1, 2, 3),
                listOf(16, 15, 14, 13, 12, 11, 10, 9),
                listOf(19, 18, 17)
            )

        override val kinds: String
            get() = "N100"
    }

    class N110 internal constructor() : WaveDevice() {
        override val eegChannelIndices: IntArray
            get() = intArrayOf(
                0, 2, 17, 12, 7,
                6, 1, 5, 11, 10,
                15, 16, 18, 4, 3,
                9, 8, 14, 13,
            )

        override val impedanceChannelIndices: IntArray
            get() = intArrayOf(
                0, 6, 1, 14, 13,
                7, 5, 4, 16, 15,
                9, 8, 3, 18, 17,
                10, 11, 2, 12
            )

        override val pbmChannelIndices: List<List<Int>>
            get() = listOf(
                listOf(3, 10, 11, 16, 17, 15, 19, 18),
                listOf(13, 1, 2, 9, 8, 6, 12, 7),
                listOf(4, 5, 14)
            )

        override val kinds: String
            get() = "N110"

        override val hasMotor = false
    }
}


class BLEAdapter private constructor() : WaveDeviceProtocol, BleGattCallback() {

    interface BioSignalListener {
        fun onBioSignal(data: ByteArray)
    }

    private val serviceHandler = WaveServiceHandler()

    companion object {
        private const val SENSOR_DATA_SERVICE = "53011700-558a-41fa-ba27-84faed3056bb"

        private const val PREF_NAME = "BLEAdapter"
        private const val LAST_DEVICE = "LAST_CONNECTED_DEVICE"

        fun applyLastConnectedDevice(isClear: Boolean = false) {
            val ctx = BleManager.getInstance().context
            val device = if (!isClear) sharedInstance().bleDevice?.mac else null
            val editor = ctx.getSharedPreferences(PREF_NAME, 0).edit()
            editor.putString(LAST_DEVICE, device)
            editor.apply()
        }

        fun getLastConnectedDevice(): String? {
            val ctx = BleManager.getInstance().context
            val pref = ctx.getSharedPreferences(PREF_NAME, 0)
            return pref.getString(LAST_DEVICE, null)
        }

        private var _this: BLEAdapter? = null
        fun sharedInstance(): BLEAdapter {
            synchronized(this) {
                if (_this == null) {
                    _this = BLEAdapter()
                }
                return _this!!
            }
        }

        fun scanDevice(callback: WaveScanCallback) {
            BleManager.getInstance().scan(object : BleScanCallback() {
                override fun onScanStarted(success: Boolean) {
                    Log.e("artcow", "onScanStarted : $success")
                }

                override fun onScanning(bleDevice: BleDevice?) {
                    val ble = bleDevice ?: return
                    val waveInfo = WaveInformationDevice(
                        ble.device,
                        ble.rssi,
                        ble.scanRecord,
                        ble.timestampNanos
                    )
                    callback.onScanning(waveInfo)
                }

                override fun onScanFinished(scanResultList: MutableList<BleDevice>?) {
                    val results = scanResultList ?: return
                    callback.onScanFinished(results.map {
                        WaveInformationDevice(
                            it.device,
                            it.rssi,
                            it.scanRecord,
                            it.timestampNanos
                        )
                    })
                }
            })
        }

        fun cancelScan() {
            BleManager.getInstance().cancelScan()
        }

        fun initialConfig(application: Application) {
            val manager = BleManager.getInstance()
            manager.init(application)
            manager.enableLog(true).setConnectOverTime(20000).operateTimeout = 5000
            // .setReConnectCount(1, 5000)
            val serviceUuids = arrayOf(UUID.fromString(SENSOR_DATA_SERVICE))
            val scanRuleConfig = BleScanRuleConfig.Builder()
                .setAutoConnect(false)
                .setServiceUuids(serviceUuids)
                .build()
            manager.initScanRule(scanRuleConfig)
        }

        val isEnabledBLE: Boolean
            get() = BleManager.getInstance().isBlueEnable

        private fun hexStringToByteArray(s: String): ByteArray {
            val len = s.length
            val data = ByteArray(len / 2)
            var i = 0
            while (i < len) {
                data[i / 2] =
                    ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
                i += 2
            }
            return data
        }
    }

    private val defaultScope: Job
    private val convertChannel: Channel<ByteArray> = Channel(20, BufferOverflow.DROP_OLDEST)

    private var bleDevice: BleDevice?
    private var bioListener: BioSignalListener? = null

    var waveDevice: WaveDevice? = null
        private set
    private val statusListener = ArrayList<WeakReference<WaveConnectionStatusListener>>()

    fun setBioListener(l: BioSignalListener) {
        bioListener = l
    }

    // auto reconnect attributes
    private var autoReconnectCount = 0
    private var remainReconnectCount = 0
    var isConnecting: Boolean = false
        private set

    private val bluetoothAdapter: BluetoothAdapter by lazy {
        val m =
            BleManager.getInstance().context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        m.adapter
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            context ?: return
            if (action == BluetoothAdapter.ACTION_STATE_CHANGED) {

                when (bluetoothAdapter.state) {
                    BluetoothAdapter.STATE_TURNING_OFF -> {
                        applyLastConnectedDevice()
                        disconnect()
                    }
                    BluetoothAdapter.STATE_ON -> {
                        val d = getLastConnectedDevice() ?: return
                        initGatt(d)
                    }
                    BluetoothAdapter.STATE_OFF -> {}
                    BluetoothAdapter.STATE_TURNING_ON -> {}
                }
            }
        }
    }

    private fun restoreReconnectInfo() {
        autoReconnectCount = 0
        remainReconnectCount = 0
        isConnecting = false
    }

    init {
        // TODO: initialize ble
        bleDevice = null
        defaultScope = CoroutineScope(Dispatchers.Default).launch {
            notifyChartData()
        }
        val ctx = BleManager.getInstance().context
        val intentFilter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        ctx.registerReceiver(receiver, intentFilter)

        ctx.registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                statusListener.forEach { it.get()?.onClassicRequest() }
            }
        }, IntentFilter(BluetoothDevice.ACTION_PAIRING_REQUEST))
    }

    override fun requestBiologicalSignal() {
        val c = serviceHandler.eegAttr
        val device = bleDevice ?: return
        BleManager.getInstance().notify(
            device, c.service.uuid.toString(), c.uuid.toString(),
            object : BleNotifyCallback() {
                override fun onNotifySuccess() {}
                override fun onNotifyFailure(exception: BleException?) {}
                override fun onCharacteristicChanged(data: ByteArray?) {
                    data ?: return
                    convertChannel.trySend(data)
                }
            }
        )
    }

    override fun stopBioSignal() {
        val device = bleDevice ?: return
        val c = serviceHandler.eegAttr
        BleManager.getInstance().stopNotify(
            device, c.service.uuid.toString(), c.uuid.toString()
        )
    }

    override fun stopImpedanceSignal() {
        val device = bleDevice ?: return
        val c = serviceHandler.impedanceAttr
        BleManager.getInstance().stopNotify(
            device, c.service.uuid.toString(), c.uuid.toString()
        )
    }

    override fun batteryStatus(callback: WaveBatteryCallback) {
        if (waveDevice?.kinds == "N100") {
            val c = serviceHandler.batteryAttr
            val device = bleDevice ?: return
            val manager = BleManager.getInstance()
            manager.notify(
                device,
                c.service.uuid.toString(),
                c.uuid.toString(),
                object : BleNotifyCallback() {
                    override fun onNotifySuccess() {}

                    override fun onNotifyFailure(exception: BleException?) {
                        checkContinuous(null)
                    }

                    override fun onCharacteristicChanged(data: ByteArray?) {
                        checkContinuous(data)
                    }

                    private fun checkContinuous(data: ByteArray?) {
                        val level = data?.toHex()?.toInt(16)
                        if (!callback.onBatteryLevel(level)) {
                            manager.stopNotify(device, c.service.uuid.toString(), c.uuid.toString())
                        }
                    }
                })
        } else {
            // NOTE: N110의 배터리 Interface 구현시 까지 임시 처리
            callback.onBatteryLevel(null)
        }
    }

    override fun impedanceSignal(callback: WaveImpedanceCallback) {
        val device = bleDevice ?: return
        val c = serviceHandler.impedanceAttr
        val manager = BleManager.getInstance()
        manager.notify(
            device, c.service.uuid.toString(), c.uuid.toString(),
            object : BleNotifyCallback() {
                override fun onNotifySuccess() {}
                override fun onNotifyFailure(exception: BleException?) {
                    callback.onImpedanceFailure()
                }

                override fun onCharacteristicChanged(data: ByteArray?) {
                    checkContinuous(data)
                }

                private fun checkContinuous(data: ByteArray?) {
                    val impedance = data?.toHex(" ")
                    if (!callback.onImpedanceSignal(impedance)) {
                        manager.stopNotify(device, c.service.uuid.toString(), c.uuid.toString())
                    }
                }
            }
        )
    }

    fun nirLEDCare(pbmData: String) {
        val device = bleDevice ?: return
        val c = serviceHandler.pbmAttr
        BleManager.getInstance().write(
            device, c.service.uuid.toString(), c.uuid.toString(),
            hexStringToByteArray(pbmData),
            object : BleWriteCallback() {
                override fun onWriteSuccess(current: Int, total: Int, justWrite: ByteArray?) {}
                override fun onWriteFailure(exception: BleException?) {}
            }
        )
    }

    fun vibrator(data: String): Boolean {
        val c = serviceHandler.motorAttr ?: return false
        val device = bleDevice ?: return false

        val two = data.toInt(2)
        val six = Integer.toHexString(two)
        val bytes = BigInteger(six, 16).toByteArray()

        BleManager.getInstance().write(
            device, c.service.uuid.toString(), c.uuid.toString(), bytes,
            object : BleWriteCallback() {
                override fun onWriteSuccess(current: Int, total: Int, justWrite: ByteArray?) {}
                override fun onWriteFailure(exception: BleException?) {}
            }
        )
        return true
    }

    private suspend fun notifyChartData() {
        defaultScope ?: return
        while (defaultScope.isActive) {
            val v = convertChannel.receiveCatching().getOrNull()
            val l = bioListener
            if (v != null && l != null) {
                l.onBioSignal(v)
            }
        }
    }

    override fun addStatusListener(listener: WaveConnectionStatusListener) {
        removeListener(listener)
        statusListener.add(WeakReference(listener))
    }

    override fun removeListener(listener: WaveConnectionStatusListener) {
        statusListener.removeAll(
            statusListener.filter { it.get() == listener || it.get() == null }.toSet()
        )
    }

    override fun initGatt(address: String, autoReconnect: Int, force: Boolean) {
        if (bluetoothAdapter.state == BluetoothAdapter.STATE_OFF) {
            val ctx = BleManager.getInstance().context
            Toast.makeText(ctx, "Bluetooth not enable!", Toast.LENGTH_LONG).show()
        } else {
            if (!isConnecting || force) {
                if (!force) {
                    isConnecting = true
                    autoReconnectCount = autoReconnect
                    remainReconnectCount = autoReconnect
                }
                BleManager.getInstance().connect(address, this)
            } else {
                Log.e(TAG, "init gatt duplicate call")
            }
        }
    }

    override fun firmwareVersion(callback: WaveVersionCallback) {
        val device = this.bleDevice ?: return
        val attr = this.serviceHandler.versionAttr
        BleManager.getInstance().read(
            device, attr.service.uuid.toString(), attr.uuid.toString(),
            object : BleReadCallback() {
                override fun onReadSuccess(data: ByteArray?) {
                    val d = data ?: return callback.onVersion(null)
                    val version = String(d)
                    Log.e("artcow", "version : ${version}")
                    callback.onVersion(version)
                }

                override fun onReadFailure(exception: BleException?) {
                    Log.d("artcow", "exception : $exception")
                    callback.onVersion(null)
                }

            })
    }

    override fun onStartConnect() {
        val isReConnect = remainReconnectCount != autoReconnectCount
        statusListener.forEach { it.get()?.onConnectionStart(isReConnect) }
    }

    override fun onConnectFail(bleDevice: BleDevice?, exception: BleException?) {
        val hasNext = bleDevice != null && 0 < remainReconnectCount--
        statusListener.forEach {
            it.get()?.onConnectFail(hasNext, exception?.description ?: "Unknown")
        }
        if (hasNext) {
            if (bleDevice != null) {
                initGatt(bleDevice.mac, force = true)
            }
        } else {
            restoreReconnectInfo()
            val ctx = BleManager.getInstance().context
            Toast.makeText(ctx, exception?.description ?: "Unknown", Toast.LENGTH_LONG).show()
        }
    }

    override fun onConnectSuccess(bleDevice: BleDevice?, gatt: BluetoothGatt?, status: Int) {
        if (gatt == null || bleDevice == null) {
            statusListener.forEach { it.get()?.onDisconnected() }
        } else {
            this.bleDevice = bleDevice
            for (gattService in gatt.services) {
                for (characteristic in gattService.characteristics) {
                    serviceHandler.updateAttr(characteristic)
                }
            }
            firmwareVersion(object : WaveVersionCallback {
                override fun onVersion(version: String?) {
                    version ?: return disconnect()
                    waveDevice = WaveDevice.deviceFromFirmwareVer(version)
                    statusListener.forEach { it.get()?.onConnectionCompleted() }
                }
            })
        }
        restoreReconnectInfo()
    }

    override fun onDisConnected(
        isActiveDisConnected: Boolean,
        device: BleDevice?,
        gatt: BluetoothGatt?,
        status: Int
    ) {
        statusListener.forEach { it.get()?.onDisconnected() }
        restoreReconnectInfo()
    }

    fun disconnect() {
        BleManager.getInstance().disconnect(bleDevice)
        restoreReconnectInfo()
    }

    val isConnected: Boolean
        get() = BleManager.getInstance().isConnected(bleDevice)

    val deviceLikes: String?
        get() = waveDevice?.kinds


    fun getDeviceInfo(): WaveInformation? {
        val ble = bleDevice ?: return null
        return WaveInformationDevice(ble.device, ble.rssi, ble.scanRecord, ble.timestampNanos)
    }
}


// 배터리 상태
// eeg 측정
// 임피던스
// pbm
// 진동
// 펌웨어 업데이트
// 버전정보


// 커넥트 액티비티 BleDeviceScanFragment -> 조회 -> 서비스 실행 -> 다음화면

// TODO: 삭제 해야함


// ********* Attributes Backup *********
//val GENERIC_ACCESS_SERVICE = "00001800-0000-1000-8000-00805f9b34fb"
//val GENERIC_ACCESS_DEVICE_NAME_CHAR_SERVICE = "00002a00-0000-1000-8000-00805f9b34fb"
//val GENERIC_ACCESS_DEVICE_APPEARANCE_CHAR_SERVICE = "00002a01-0000-1000-8000-00805f9b34fb"
//val GENERIC_ACCESS_DEVICE_PERIPHERAL_CONNECTION_PARAMETERS_CHAR_SERVICE = "00002a04-0000-1000-8000-00805f9b34fb"
//val GENERIC_ACCESS_DEVICE_CENTRAL_ADDRESS_RESOLUTION_CHAR_SERVICE = "00002aa6-0000-1000-8000-00805f9b34fb"
//val GENERIC_ATTRIBUTE_SERVICE = "00001801-0000-1000-8000-00805f9b34fb"
//val IMEDISYN_BATTERY_SERVICE = "0000180F-0000-1000-8000-00805f9b34fb"
//@JvmField
//val IMEDISYN_BATTERY_CHAR_LEVEL_SERVICE = "00002a19-0000-1000-8000-00805f9b34fb"
//val IMEDISYN_SENSOR_DATA_SERVICE = "53011700-558a-41fa-ba27-84faed3056bb"
//@JvmField
//val IMEDISYN_SENSOR_DATA_CHAR_SERVICE = "53011701-558a-41fa-ba27-84faed3056bb"
//val IMEDISYN_CONTROL_SERVICE = "53022700-558a-41fa-ba27-84faed3056bb"
//@JvmField
//val IMEDISYN_CONTROL_NIR_CHAR_SERVICE = "53022701-558a-41fa-ba27-84faed3056bb"
//val IMEDISYN_CONTROL_IMPEDENCE_CHECK_CHAR_SERVICE = "53022702-558a-41fa-ba27-84faed3056bb"
//@JvmField
//val IMEDISYN_CONTROL_IMPEDENCE_VALUE_CHAR_SERVICE = "53022703-558a-41fa-ba27-84faed3056bb"
//@JvmField
//val IMEDISYN_CONTROL_VIBRATOR_CHAR_SERVICE = "53022704-558a-41fa-ba27-84faed3056bb"
//val IMEDISYN_CONTROL_DEVIATION_DETECT_CHAR_SERVICE = "53022705-558a-41fa-ba27-84faed3056bb"
//val IMEDISYN_DEVICE_ONOFF_SERVICE = "0000fe59-0000-1000-8000-00805f9b34fb"
//val IMEDISYN_DEVICE_ONOFF_CHAR_SERVICE = "0000fe59-0000-1000-8000-00805f9b34fb"
//val IMEDISYN_BLE_VERSION_SERVICE = "0000180a-0000-1000-8000-00805f9b34fb"
//@JvmField
//val IMEDISYN_BLE_VERSION_CHAR_SERVICE = "00002a28-0000-1000-8000-00805f9b34fb"
//
//
////N110
//val IMEDISYN_CONTROL_IMPEDENCE_VALUE_CHAR_SERVICE_N110 = "53011703-558a-41fa-ba27-84faed3056bb"
// ********* Attributes Backup *********
