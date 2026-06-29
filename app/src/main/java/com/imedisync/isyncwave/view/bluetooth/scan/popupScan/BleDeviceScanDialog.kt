package com.imedisync.isyncwave.view.bluetooth.scan.popupScan

import android.app.Dialog
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.DialogDeviceScanBinding
import com.imedisync.isyncwave.model.bluetooth.BluetoothScanResponseModel
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.signal.device.WaveInformation
import com.imedisync.isyncwave.signal.device.WaveScanCallback
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.adapter.DeviceScanDialogAdapter
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment

/**
 * Activity for scanning and displaying available Bluetooth LE devices.
 */
class BleDeviceScanDialog : Dialog, DeviceScanDialogAdapter.OnBLEItemClickListener, WaveScanCallback, WaveConnectionStatusListener {
    private var mBinding: DialogDeviceScanBinding? = null
    private var mLeDeviceListAdapter: DeviceScanDialogAdapter? = null
    private var mScanning = false
    private var mConnected = true
    private var mPosition = 0
    private var mScanDevice: BluetoothScanResponseModel? = null
    private var mRecommandId = 0
    private var mChannelType: String? = null
    private var mDetailType: String? = null
    private var mEnterMode: String? = null
    private var mContext: Context? = null
    private var mOnItemClickListener: BleDeviceScanDialogListener? = null
    private var fragment: BaseFragment? = null

    private val ble = BLEAdapter.sharedInstance()

    interface BleDeviceScanDialogListener {
        fun OnListConnectStart(mRecommandId: Int, mChannelType: String?, mDetailType: String?, mScanDevice: BluetoothScanResponseModel?)
        fun OnExitButton()
    }

    constructor(context: Context?, enterMode: String?, OnItemClickListener: BleDeviceScanDialogListener?) : super(context!!) {
        mContext = context
        mEnterMode = enterMode
        mOnItemClickListener = OnItemClickListener
    }

    constructor(context: Context, fragment: BaseFragment?, enterMode: String?, OnItemClickListener: BleDeviceScanDialogListener?) : super(context) {
        mContext = context
        mEnterMode = enterMode
        mOnItemClickListener = OnItemClickListener
        this.fragment = fragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_device_scan, null, false)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        mBinding!!.setDialog(this)
        setContentView(mBinding!!.getRoot())
        setCanceledOnTouchOutside(false)
        init()
    }

    override fun dismiss() {
        super.dismiss()
        BLEAdapter.cancelScan()
    }

    fun init() {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            Toast.makeText(context, R.string.ble_not_supported, Toast.LENGTH_SHORT).show()
        }

        if (mEnterMode == Constants.PBM_MODE) {
            mBinding!!.listDescriptionView.text = context.getString(R.string.bluetooth_device_connect_for_pbm)
        } else {
            mBinding!!.listDescriptionView.text = context.getString(R.string.bluetooth_device_connect_for_eeg)
        }

        mBinding!!.dialogPositiveButton.setOnClickListener {
            if (mEnterMode == Constants.GUIDE_MODE) {
                ISyncWaveUpgradeFragment.StartBleServiceDisconnection()
            } else {
                (mContext as ConnectActivity).StartBleServiceDisconnection()
            }
            BLEAdapter.cancelScan()
            dismiss()
            mOnItemClickListener!!.OnExitButton()
        }
        mBinding!!.listRefreshButton.setOnClickListener {
            BLEAdapter.cancelScan()
            mLeDeviceListAdapter!!.setDeviceClear()
            BLEAdapter.scanDevice(this)
        }
        initAdapter()
        BLEAdapter.scanDevice(this)
    }

    override fun onBleItemClick(position: Int) {
        Log.e(TAG, "onBleItemClick : $position")
//        BLEAdapter.cancelScan()

        mPosition = position
        ble.initGatt(mLeDeviceListAdapter!!.getDevice(position).getmDeviceAddress()!!)
    }

    private fun StartTherapyDetailFragment() {
        //save ble address
        //send wave battery level
        mOnItemClickListener!!.OnListConnectStart(mRecommandId, mChannelType, mDetailType, mScanDevice)
        dismiss()
    }

    private fun initAdapter() {
        mBinding!!.scanitemRecyclerView.layoutManager = LinearLayoutManager(context)
        mLeDeviceListAdapter = DeviceScanDialogAdapter(context, this)
        mBinding!!.scanitemRecyclerView.adapter = mLeDeviceListAdapter
    }

    companion object {
        private val TAG = BleDeviceScanDialog::class.java.simpleName
        private const val REQUEST_ENABLE_BT = 0
        private const val SCAN_PERIOD: Long = 10000 // Stops scanning after 10 seconds.
    }

    override fun onScanning(waveDevice: WaveInformation) {
        mBinding!!.deviceScanListLayout.visibility = View.VISIBLE
        val mDevice = BluetoothScanResponseModel()
        mDevice.setmDeviceAddress(waveDevice.deviceAddress())
        mDevice.setmDeviceName(waveDevice.name())
        mDevice.setmDeviceStatus(BluetoothScanResponseModel.DeviceStatusMode.DEVICE_NONE_MODE)
        mLeDeviceListAdapter!!.addDeviceList(mDevice)

    }

    override fun onScanFinished(scanResultList: List<WaveInformation>) {
        mLeDeviceListAdapter!!.setDeviceList(scanResultList.map {
            BluetoothScanResponseModel().apply {
                setmDeviceAddress(it.deviceAddress())
                setmDeviceName(it.name())
                setmDeviceStatus(BluetoothScanResponseModel.DeviceStatusMode.DEVICE_NONE_MODE)
            }
        })
    }

    override fun onConnectionStart(isReconnect: Boolean) {
        mLeDeviceListAdapter!!.updateDeviceStatus(mPosition, BluetoothScanResponseModel.DeviceStatusMode.DEVICE_CONNECTING_MODE)
    }

    override fun onConnectFail(hasRemainReconnect: Boolean, resson: String) {
        mLeDeviceListAdapter!!.updateDeviceStatus(mPosition, BluetoothScanResponseModel.DeviceStatusMode.DEVICE_DISCONNECTED_MODE)
    }
}