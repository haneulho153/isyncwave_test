package com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting

import android.app.Activity
import android.app.NotificationManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.preference.PreferenceManager
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.service.DfuService
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.ZipDownload
import com.imedisync.isyncwave.common.util.iSyncMeUtil
import com.imedisync.isyncwave.databinding.FragmentIsyncwaveUpgradeBinding
import com.imedisync.isyncwave.model.bluetooth.BluetoothScanResponseModel
import com.imedisync.isyncwave.model.setting.ISyncWaveUpdateModel
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.signal.device.WaveVersionCallback
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.BleDeviceScanDialog
import com.imedisync.isyncwave.view.bluetooth.scan.popupScan.BleDeviceScanDialog.BleDeviceScanDialogListener
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.settingMenu.eegSetting.OptionEEGTimeSettingFragment
import com.imedisync.isyncwave.view.settingMenu.filterSetting.SettingFilterFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting.ISyncWaveManageFragment
import no.nordicsemi.android.dfu.*
import java.io.File

class ISyncWaveUpgradeFragment : BaseFragment(), BleDeviceScanDialogListener, ISyncWaveUpgradeContract.View, ZipDownload.FileDownLoad, MainActivity.onKeyBackPressedListener,
WaveConnectionStatusListener {
    private var mBinding: FragmentIsyncwaveUpgradeBinding? = null
    private var mScanDialog: BleDeviceScanDialog? = null
    private var mSelectedDevice: BluetoothScanResponseModel? = null
    private var mFilePath: String? = null
    private val mBleScanEnterMode = Constants.GUIDE_MODE
    private var mGattCharacteristics = ArrayList<ArrayList<BluetoothGattCharacteristic>>()
    private val LIST_NAME = "NAME"
    private val LIST_UUID = "UUID"
    var presenter: ISyncWaveUpgradePresenter? = null
    var mVersion: String? = null
    var iSyncWaveUpdateModel: ISyncWaveUpdateModel? = null
    private val mDfuProgressListener: DfuProgressListener = object : DfuProgressListenerAdapter() {
        override fun onDeviceConnecting(deviceAddress: String) {
            mBinding!!.progressbarFile.isIndeterminate = true
            mBinding!!.progressStatusText.setText(R.string.wave_update_connecting)
        }

        override fun onDfuProcessStarting(deviceAddress: String) {
            mBinding!!.progressbarFile.isIndeterminate = true
            //            mBinding.progressStatusText.setText(R.string.dfu_status_starting);
        }

        override fun onEnablingDfuMode(deviceAddress: String) {
            mBinding!!.progressbarFile.isIndeterminate = true
            //            mBinding.progressStatusText.setText(R.string.dfu_status_switching_to_dfu);
        }

        override fun onFirmwareValidating(deviceAddress: String) {
            mBinding!!.progressbarFile.isIndeterminate = true
            //            mBinding.progressStatusText.setText(R.string.dfu_status_validating);
        }

        override fun onDeviceDisconnecting(deviceAddress: String) {}
        override fun onDfuCompleted(deviceAddress: String) {
            mBinding!!.progressStatusText.setText(R.string.wave_update_connecting_success)
            mBinding!!.isyncwaveDeviceManagerConfirmCode.visibility = View.GONE
            // let's wait a bit until we cancel the notification. When canceled immediately it will be recreated by service again.
            Handler().postDelayed({ // if this activity is still open and upload process was completed, cancel the notification
                val manager = context!!.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.cancel(200)
            }, 200)
        }

        override fun onDfuAborted(deviceAddress: String) {
            mBinding!!.progressStatusText.setText(R.string.dfu_status_aborted)
            // let's wait a bit until we cancel the notification. When canceled immediately it will be recreated by service again.
            Handler().postDelayed({ // if this activity is still open and upload process was completed, cancel the notification
                val manager = context!!.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.cancel(200)
            }, 200)
        }

        override fun onProgressChanged(deviceAddress: String, percent: Int, speed: Float, avgSpeed: Float, currentPart: Int, partsTotal: Int) {
            mBinding!!.progressbarFile.isIndeterminate = false
            mBinding!!.progressbarFile.progress = percent
            //mBinding.progressStatusText.setText(percent);
//            if (partsTotal > 1)
//                mTextUploading.setText(getString(R.string.dfu_status_uploading_part, currentPart, partsTotal));
//            else
//                mTextUploading.setText(R.string.dfu_status_uploading);
        }

        override fun onError(deviceAddress: String, error: Int, errorType: Int, message: String) {
            // We have to wait a bit before canceling notification. This is called before DfuService creates the last notification.
            Handler().postDelayed({ // if this activity is still open and upload process was completed, cancel the notification
                val manager = context!!.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.cancel(200)

                //mBinding.progressbarFile.setIndeterminate(true);
                mBinding!!.progressbarFile.visibility = View.GONE
                mBinding!!.progressStatusText.setText(R.string.wave_update_connecting_fail)
                mBinding!!.retryButton.visibility = View.VISIBLE
            }, 200)
        }
    }

    private val ble = BLEAdapter.sharedInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_isyncwave_upgrade, container, false)
        mBinding!!.fragment = this
        presenter = ISyncWaveUpgradePresenter(requireContext(), this)
        initView()
        DfuServiceListenerHelper.registerProgressListener(requireContext(), mDfuProgressListener)
        return mBinding!!.root
    }

    override fun onResume() {
        super.onResume()
        val manager = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(DfuBaseService.NOTIFICATION_ID)

        ble.addStatusListener(this)
    }

    override fun onPause() {
        super.onPause()
        ble.removeListener(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroy")
        deleteFile()
        if (ble.isConnected) {
            ble.disconnect()
        }
        DfuServiceListenerHelper.unregisterProgressListener(requireContext(), mDfuProgressListener)
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
    }

    private fun initView() {
        mBinding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_main_isyncwave), null)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()
        (context as MainActivity?)!!.setOnKeyBackPressedListener(this)
        presenter!!.requestVersionUpdate()
    }

    fun onUploadClicked() {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = preferences.edit()
        val writeFile = File(GlobalApplication.instance!!.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).toString() + "/" + "ZIP_FILE.zip")
        val path = writeFile.path
        val file = File(path)
        mFilePath = path
        Log.d("mFilePath", path)
        editor.putString("no.nordicsemi.android.nrftoolbox.dfu.PREFS_DEVICE_NAME", mSelectedDevice!!.getmDeviceName())
        editor.putString("no.nordicsemi.android.nrftoolbox.dfu.PREFS_FILE_NAME", file.name)
        editor.putString("no.nordicsemi.android.nrftoolbox.dfu.PREFS_FILE_TYPE", "ZIP")
        editor.putString("no.nordicsemi.android.nrftoolbox.dfu.PREFS_FILE_SCOPE", "n/a")
        editor.putString("no.nordicsemi.android.nrftoolbox.dfu.PREFS_FILE_SIZE", java.lang.Long.toString(file.length()))
        editor.apply()
        val starter = DfuServiceInitiator(mSelectedDevice!!.getmDeviceAddress()!!)
                .setDeviceName(mSelectedDevice!!.getmDeviceName())
                .setKeepBond(true)
        starter.setZip(mFilePath!!)
        starter.start(requireContext(), DfuService::class.java)
    }

    var activityResultLauncher = registerForActivityResult(
            StartActivityForResult(),
            ActivityResultCallback { result ->
                if (result.resultCode == Activity.RESULT_CANCELED) {
                    return@ActivityResultCallback
                } else if (result.resultCode == Activity.RESULT_OK) {
                    mScanDialog = BleDeviceScanDialog(requireContext(), this@ISyncWaveUpgradeFragment, mBleScanEnterMode, this@ISyncWaveUpgradeFragment)
                    mScanDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                    mScanDialog!!.show()
                }
            })

    fun startBleScanDialog(view: View?) {
        if (BLEAdapter.isEnabledBLE) {
            mScanDialog = BleDeviceScanDialog(context, mBleScanEnterMode, this)
            mScanDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
            mScanDialog!!.show()
        } else {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            activityResultLauncher.launch(intent)
        }
    }

    fun startDFURetryButton(view: View?) {
        mBinding!!.progressStatusText.text = ""
        mBinding!!.layout03.visibility = View.GONE
        mBinding!!.retryButton.visibility = View.GONE
        mBinding!!.upgradeButton.visibility = View.VISIBLE
    }

    override fun OnListConnectStart(mRecommandId: Int, mChannelType: String?, mDetailType: String?, mScanDevice: BluetoothScanResponseModel?) {
        Log.e("artcow", "OnListConnectStart")
        mSelectedDevice = mScanDevice
        mBinding!!.bleConectButton.visibility = View.GONE
    }

    override fun OnExitButton() {}
    fun startiSyncWaveRegist(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mISyncWaveManageFragment = ISyncWaveManageFragment()
        fragmentManager.beginTransaction().remove(this@ISyncWaveUpgradeFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveManageFragment)
        fragmentTransaction.commit()
    }

    fun startMeauserEEGTime(view: View?) {
        val mOptionEEGTimeSettingFragment = OptionEEGTimeSettingFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentManager.beginTransaction().remove(this@ISyncWaveUpgradeFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mOptionEEGTimeSettingFragment)
        fragmentTransaction.commit()
    }

    fun startiSyncFilterSetting(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingFilterFragment = SettingFilterFragment()
        fragmentManager.beginTransaction().remove(this@ISyncWaveUpgradeFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, settingFilterFragment)
        fragmentTransaction.commit()
    }

    fun onVersionData(mData: String?) {
//        Log.d("onVersionData", mData + " " + "version = " + changeHexToString(mData))
        mVersion = mData

        mBinding!!.isyncwaveDeviceInfoTitle.text = this.getString(R.string.setting_app_version) + mVersion
        mBinding!!.isyncwaveDeviceInfoTitle.visibility = View.VISIBLE

        if (iSyncWaveUpdateModel!!.list!!.get(0).downloadUrl != null && !mVersion!!.contains(iSyncWaveUpdateModel!!.list!!.get(0).versionName.toString())) {
            mBinding!!.upgradeButton.visibility = View.VISIBLE
            mBinding!!.upgradeButton.setOnClickListener { //for test local zip
                //server response
                if (iSyncWaveUpdateModel!!.list!!.size > 0) {
                    ZipDownload(this@ISyncWaveUpgradeFragment).execute(iSyncWaveUpdateModel!!.list!![0].downloadUrl, Constants.MODE_ZIP)
                } else {
                    CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_main_isyncwave), getString(R.string.wave_update_cur_message))
                }
            }
        } else {
            mBinding!!.doneButton.setVisibility(View.VISIBLE);
        }
    }

    private fun changeHexToString(data: String?): String {
        var mData = ""
        mData = data!!.replace(" ".toRegex(), "")
        val sb = StringBuilder()
        var i = 0
        while (i < mData.length - 1) {

            //grab the hex in pairs
            val output = mData.substring(i, i + 2)
            //convert hex to decimal
            val decimal = output.toInt(16)
            //convert the decimal to character
            sb.append(decimal.toChar())
            i += 2
        }
        return sb.toString()
    }

    override fun responseVersionUpdate(model: ISyncWaveUpdateModel?) {
        if (model!!.isSuccess) {
            iSyncWaveUpdateModel = model
        } else {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.setting_main_isyncwave), model.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun setmPresenter(mPresenter: ISyncWaveUpgradeContract.Presenter?) {}
    override fun onDownLoadDoneEvent(fileName: File?) {
        mBinding!!.layout03.visibility = View.VISIBLE
        mBinding!!.upgradeButton.visibility = View.GONE
        onUploadClicked()
    }

    override fun onBackPressed() {
        try {
            val fragmentManager = requireActivity().supportFragmentManager
            fragmentManager.beginTransaction().remove(this@ISyncWaveUpgradeFragment).commit()

            (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
            (context as MainActivity?)!!.onBackPressed()
        } catch (e: Exception) {
        }

    }

    fun deleteFile() {
        try {
            val data = File(GlobalApplication.instance!!.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).toString() + "/")
            val files = data.listFiles()
            for (i in files.indices) {
                if (files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DFU_DATA)) {
                    if (files[i].delete()) {
                        println(files[i].name + " 삭제성공" + i + files.size)
                    } else {
                        println(files[i].name + " 삭제실패")
                    }
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    companion object {
        private val TAG = ISyncWaveUpgradeFragment::class.java.simpleName

        fun StartBleServiceDisconnection() {
            BLEAdapter.sharedInstance().disconnect()
        }
    }

    // WaveConnectionStatusListener

    override fun onConnectionCompleted() {
        super.onConnectionCompleted()
        mScanDialog?.dismiss()

        ble.firmwareVersion(object : WaveVersionCallback {
            override fun onVersion(version: String?) {
                onVersionData(version)
            }

        })
    }

    override fun onDisconnected() {
        super.onDisconnected()
        startBleScanDialog(null)
    }

}