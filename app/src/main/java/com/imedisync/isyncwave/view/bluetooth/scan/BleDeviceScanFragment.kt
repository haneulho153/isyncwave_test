package com.imedisync.isyncwave.view.bluetooth.scan

//import com.imedisync.isyncwave.view.bluetooth.ConnectActivity.onDisconnectListener
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.text.SpannableString
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.databinding.FragmentDeviceScanBinding
import com.imedisync.isyncwave.model.bluetooth.BluetoothScanResponseModel
import com.imedisync.isyncwave.model.myInfo.UserDiseaseInfo
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveBatteryCallback
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.ConnectViewModel
import com.imedisync.isyncwave.view.bluetooth.impedance.BleImpedanceCheckFragment
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.BleDeviceScanDialog
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.BleDeviceScanDialog.BleDeviceScanDialogListener
import com.imedisync.isyncwave.view.therapyMenu.detail.TherapyDetailFragment
import java.io.Serializable

/**
 * Activity for scanning and displaying available Bluetooth LE devices.
 */
class BleDeviceScanFragment : BaseFragment(), BleDeviceScanDialogListener, ObserverListener, WaveConnectionStatusListener {
    private var mBinding: FragmentDeviceScanBinding? = null
    private var mDiseaseInfo: ArrayList<UserDiseaseInfo>? = ArrayList()
    private var mBleScanEnterMode: String? = Constants.EEG_MODE
    private var mScanDialog: BleDeviceScanDialog? = null
    private var locationManager : LocationManager? = null
    private val sharedViewModel: ConnectViewModel by activityViewModels()

    private val ble = BLEAdapter.sharedInstance()
    private val isLocationEnabled: Boolean
        get() = locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER) &&
                locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_device_scan, container, false)
        mBinding!!.fragment = this
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
        init()
        return mBinding!!.root
    }

    fun init() {
        try {
            val bundle = this.arguments
            mBleScanEnterMode = bundle!!.getString(Constants.BLE_SCAN_ENTER_MODE)
            if (bundle.getSerializable("USER_SYMPTOM_SELECT_LIST") != null) {
                mDiseaseInfo = bundle.getSerializable("USER_SYMPTOM_SELECT_LIST") as ArrayList<UserDiseaseInfo>?
            }
        } catch (e: NullPointerException) {
        }
        if (!requireContext().packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            Toast.makeText(context, R.string.ble_not_supported, Toast.LENGTH_SHORT).show()
        }

        locationManager = requireActivity().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        val spanString = SpannableString(mBinding!!.bleScanInitText.text.toString())
        spanString.setSpan(UnderlineSpan(), 0, spanString.length, 0)
        spanString.setSpan(StyleSpan(Typeface.ITALIC), 0, spanString.length, 0)
        mBinding!!.bleScanInitText.text = spanString
        mBinding!!.bleConnectButton.setOnClickListener {
            deviceCheck()
        }
        mBinding!!.backButton.setOnClickListener { requireActivity().finish() }

        mScanDialog = BleDeviceScanDialog(context, mBleScanEnterMode, this)
        mScanDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
        deviceCheck()
    }

    var activityResultLocationLauncher = registerForActivityResult( //위치정보
            ActivityResultContracts.StartActivityForResult(),
            ActivityResultCallback { result ->
                Log.d("activityResultLocationLauncher", result.resultCode.toString()+"      " + result.data)
                if (locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER) && locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationEnable()
                }else{
                    return@ActivityResultCallback
                }
            })

    var activityResultBluetoothLauncher = registerForActivityResult( //블루투스
            ActivityResultContracts.StartActivityForResult(),
            ActivityResultCallback { result ->
                if (result.resultCode == Activity.RESULT_CANCELED) {
                    return@ActivityResultCallback
                } else if (result.resultCode == Activity.RESULT_OK) {
                    locationEnable()
                }
            })

    private fun deviceCheck(){
        if (mBinding!!.bleScanAnimationText.text.equals(getString(R.string.common_0018)) ||
                    mBinding!!.bleScanAnimationText.text.equals(getString(R.string.scan_disconnected))){
            if (BLEAdapter.isEnabledBLE) {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                activityResultBluetoothLauncher.launch(intent)
            } else if (!isLocationEnabled) {
                locationEnable()
            } else {
                startBleScanDialog()
            }
        }
    }

    private fun locationEnable() {
        if (!isLocationEnabled) {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(getString(R.string.common_0008))
                    .setMessage(getString(R.string.setting_service_location_ble))
                    .setPositiveDismiss(true)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        if (!locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER) && !locationManager!!.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                            activityResultLocationLauncher.launch(intent)
                        }else {
                            startBleScanDialog()
                        }
                    })
                    .setCancelable(false)
                    .show()
        }else{
            startBleScanDialog()
        }
    }

    override fun update(objects: Array<Any>) {
        startBleScanDialog()
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    override fun onResume() {
        super.onResume()
        ble.addStatusListener(this)
    }

    override fun onPause() {
        super.onPause()
        ble.removeListener(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_ENABLE_BT && resultCode == Activity.RESULT_CANCELED) {
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
    }

    private fun startBleImpedanceCheckFragment(mAddress: String?, mName: String?) {
        //todo hana for test
        if(isAdded) {
            val mBleImpedanceCheckFragment = BleImpedanceCheckFragment()
            if (mAddress != null) BLEAdapter.applyLastConnectedDevice()
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            val bundle = Bundle()
            bundle.putString(Constants.EXTRAS_DEVICE_NAME, mName)
            bundle.putString(Constants.EXTRAS_DEVICE_ADDRESS, mAddress)
            bundle.putSerializable("USER_SYMPTOM_SELECT_LIST", mDiseaseInfo as Serializable?)
            mBleImpedanceCheckFragment.arguments = bundle
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.replace(R.id.ConnectContent_layout, mBleImpedanceCheckFragment)
            fragmentTransaction.commit()
        }
    }

    private fun StartTherapyDetailFragment(mAddress: String?) {
        val mTherapyDetailFragment = TherapyDetailFragment()
        if (mAddress != null) BLEAdapter.applyLastConnectedDevice()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.ConnectContent_layout, mTherapyDetailFragment)
        fragmentTransaction.commit()
    }

    override fun OnListConnectStart(mRecosmmandId: Int, mChannelType: String?, mDetailType: String?, mReturnDevice: BluetoothScanResponseModel?) {
        // connect success
        Log.e("artcow", "연결 시도냐 뭐냐?")
//        mScanDevice = mReturnDevice
        mBinding!!.bleScanAnimationText.text = requireContext().getString(R.string.scan_connected)
    }

    override fun OnExitButton() {}
    private fun startBleScanDialog() {
        if (ble.isConnecting) {
            return
        }
        //get device address
        val beforeConnected = BLEAdapter.getLastConnectedDevice()
        Log.d("startBleScanDialog", "startBleScanDialog")
        if (beforeConnected != null) {
            Log.d("startBleScanDialog", "initGatt")

            mBinding!!.bleScanAnimationText.setText(R.string.scan_connecting)
            ble.initGatt(beforeConnected)
        } else {
            Log.d("startBleScanDialog", "initGatt elselse ")
            mScanDialog!!.show()
        }
    }

    override fun onDisconnected() {
        mBinding!!.bleScanAnimationText.setText(R.string.scan_disconnected)
    }

    fun initBleConnect(view: View?) {
        deviceCheck()
    }

    companion object {
        private val TAG = BleDeviceScanFragment::class.java.simpleName
        private const val REQUEST_ENABLE_BT = 1
    }

    // WaveConnectionStatusListener

    override fun onConnectFail(hasRemainReconnect: Boolean, reason: String) {
        if (!hasRemainReconnect) {
            mBinding!!.bleScanAnimationText.setText(R.string.scan_disconnected)
            if (mScanDialog!!.isShowing) {
                mScanDialog!!.onConnectFail(hasRemainReconnect, reason)
            } else {

                BLEAdapter.applyLastConnectedDevice(true)
                deviceCheck()
            }
        } else {
            Toast.makeText(requireContext(), R.string.connection_delay_toast_msg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onConnectionStart(isReconnect: Boolean) {
        if (mScanDialog!!.isShowing) {
            mScanDialog!!.onConnectionStart(isReconnect)
        }
    }

    override fun onConnectionCompleted() {
        BLEAdapter.applyLastConnectedDevice()
        if (mScanDialog!!.isShowing) {
            mScanDialog?.dismiss()
        }

        mBinding!!.bleScanAnimationText.setText(R.string.scan_searching_service)
        ble.batteryStatus(object : WaveBatteryCallback {
            override fun onBatteryLevel(level: Int?): Boolean {
                val device = ble.getDeviceInfo() ?: return true
                if (mBleScanEnterMode == Constants.EEG_MODE) {
                        startBleImpedanceCheckFragment(device.deviceAddress(), device.name())
                } else if (mBleScanEnterMode == Constants.PBM_MODE) {
//                        StartTherapyDetailFragment(mScanDevice!!.getmDeviceAddress())
                        StartTherapyDetailFragment(device.deviceAddress())
                }
                return false
            }
        })
    }
}