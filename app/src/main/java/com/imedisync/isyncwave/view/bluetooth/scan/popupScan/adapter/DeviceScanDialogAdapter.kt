package com.imedisync.isyncwave.view.bluetooth.scan.popupScan.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ListitemDevicePopupScanBinding
import com.imedisync.isyncwave.model.bluetooth.BluetoothScanResponseModel
import com.imedisync.isyncwave.model.bluetooth.BluetoothScanResponseModel.DeviceStatusMode
import com.imedisync.isyncwave.view.bluetooth.scan.BleDeviceScanFragment
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.adapter.DeviceScanDialogAdapter.DevicePopupScanHolder
import java.util.*

class DeviceScanDialogAdapter(private val mContext: Context, private val mOnListItemClickListenr: OnBLEItemClickListener) : RecyclerView.Adapter<DevicePopupScanHolder>() {
    private val mLeDevices: MutableList<BluetoothScanResponseModel> = ArrayList()

    interface OnBLEItemClickListener {
        fun onBleItemClick(position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DevicePopupScanHolder {
        val mBinding = ListitemDevicePopupScanBinding.inflate(LayoutInflater.from(mContext), parent, false)
        mBinding.deviceScanItem = this
        return DevicePopupScanHolder(mBinding)
    }

    override fun onBindViewHolder(holder: DevicePopupScanHolder, position: Int) {
        holder.mBinding.deviceStatus.text = ""
        holder.mBinding.deviceAddress.text = ""
        holder.mBinding.deviceName.text = ""
        var device = mLeDevices[position]
        var deviceName = device.getmDeviceName()
        if (deviceName != null && deviceName.length > 0) holder.mBinding.deviceName.text = deviceName else holder.mBinding.deviceName.setText(R.string.unknown_device)
        holder.mBinding.deviceAddress.text = device.getmDeviceAddress()
        val deviceStatus = device.getmDeviceStatus()
        when (deviceStatus) {
            DeviceStatusMode.DEVICE_NONE_MODE -> holder.mBinding.deviceStatus.text = ""
            DeviceStatusMode.DEVICE_CONNECTING_MODE -> holder.mBinding.deviceStatus.setText(R.string.scan_connecting)
            DeviceStatusMode.DEVICE_SEARCHING_SERVICE_MODE -> holder.mBinding.deviceStatus.setText(R.string.scan_searching_service)
            DeviceStatusMode.DEVICE_CONNECTED_MODE -> holder.mBinding.deviceStatus.setText(R.string.scan_connected)
            DeviceStatusMode.DEVICE_DISCONNECTED_MODE -> holder.mBinding.deviceStatus.setText(R.string.scan_disconnected)
            else -> {}
        }
        holder.mBinding.deviceLayoutH.setOnClickListener { mOnListItemClickListenr.onBleItemClick(position) }
    }

    override fun getItemCount(): Int {
        return mLeDevices.size
    }

    fun getDevice(position: Int): BluetoothScanResponseModel {
        return mLeDevices[position]
    }

    fun getDeviceAddress(position: Int): String? {
        return mLeDevices[position].getmDeviceAddress()
    }

    fun addDeviceList(item: BluetoothScanResponseModel) {
        var mAddData = true
        for (mData in mLeDevices) {
            if (mData.getmDeviceAddress() == item.getmDeviceAddress()) {
                mAddData = false
            }
        }
        if (mAddData) {
            mLeDevices.add(item)
            notifyDataSetChanged()
        }
    }

    fun setDeviceList(items: List<BluetoothScanResponseModel>) {
        mLeDevices.clear()
        mLeDevices.addAll(items)
        notifyDataSetChanged()
    }

    fun setDeviceClear() {
        mLeDevices.clear()
        notifyDataSetChanged()
    }

    fun updateDeviceStatus(position: Int, deviceMode: DeviceStatusMode?) {
        Log.d(TAG, "select device 02 position:$position")
        if (mLeDevices.size > 0){
            mLeDevices[position].setmDeviceStatus(deviceMode)
            notifyItemChanged(position)
        }
    }

    inner class DevicePopupScanHolder(var mBinding: ListitemDevicePopupScanBinding) : RecyclerView.ViewHolder(mBinding.root)

    companion object {
        private val TAG = BleDeviceScanFragment::class.java.simpleName
    }

}