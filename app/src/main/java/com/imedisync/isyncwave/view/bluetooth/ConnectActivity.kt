package com.imedisync.isyncwave.view.bluetooth

import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothGattCharacteristic
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModelProvider
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PBM_MODE
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseActivity
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ActivityConnectBinding
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.view.bluetooth.impedance.BleImpedanceCheckFragment
import com.imedisync.isyncwave.view.bluetooth.scan.BleDeviceScanFragment
import com.imedisync.isyncwave.view.therapyMenu.detail.TherapyDetailFragment

class ConnectActivity : BaseActivity(), FragmentManager.OnBackStackChangedListener, ObserverListener, WaveConnectionStatusListener {
    private var transaction: FragmentTransaction? = null
    private var mBleScanFragment: Fragment? = null
    private var mOnKeyBackPressedListener: onKeyBackPressedListener? = null
    var mToken: String? = null
    private var mBleScanEnterMode: String? = null
    private var bleDialog: NPMobileAlertDialog.Builder? = null
    private var bluetoothClassicDialog: AlertDialog? = null
    private var isClassicBT = false
    private lateinit var sharedViewModel: ConnectViewModel

    private val ble = BLEAdapter.sharedInstance()


    override fun update(objects: Array<Any>) {
        var observerPatten = arrayOf(objects)
        val updateObserverPatten = objects[0]
        var observerUpdate = observerPatten[0][0]

        if (updateObserverPatten.equals(Constants.PUSH_LOGIN) && CommonUtil.getTopActivity(this@ConnectActivity)
                .contains("ConnectActivity")
        ) {
            finish()
        } else if (observerUpdate.equals(Constants.APP_NOTICE)) {
            finish()
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        GlobalApplication.instance!!.mObserverPublisher!!.add(this)
    }

    interface onKeyBackPressedListener {
        fun onBackPressed()
        fun forcePause()
    }

    fun setOnKeyBackPressedListener(listener: onKeyBackPressedListener?) {
        mOnKeyBackPressedListener = listener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_connect)
        mBinding!!.activity = this
        sharedViewModel = ViewModelProvider(this)[ConnectViewModel::class.java]

        Companion.fragmentManager = supportFragmentManager
        mBleScanEnterMode = intent.getStringExtra(Constants.BLE_SCAN_ENTER_MODE)
        initView()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
        val fm = supportFragmentManager
        fm.addOnBackStackChangedListener(this)

        bleDialog = NPMobileAlertDialog.Builder(this, true)
            .setLayoutView(View.inflate(this, R.layout.dialog_alert, null))
            .setTitle(R.string.scan_disconnected).setMessage(R.string.reconnect_message)
            .setPositiveButton(R.string.common_0011, View.OnClickListener {
                StartBleServiceConnection(BLEAdapter.getLastConnectedDevice())
            }).setPositiveDismiss(false)
            .setNegativeButton(R.string.common_0012, View.OnClickListener { //getSupportFragmentManager().popBackStack();
                finish()
            })

        ble.addStatusListener(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_EDIT_PASSWORD) {
            if (resultCode == Activity.RESULT_OK) {
            }
        } else if (requestCode == REQUEST_ENABLE_BT) {
            if (resultCode == Activity.RESULT_OK) {

                //                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(BleDeviceScanFragment::class.java, arrayOf<Any>(Constants.BLE_CONNECT_RESPONSE))
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    public override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
        try {
            if (visibleFragment is onKeyBackPressedListener) {
                mOnKeyBackPressedListener!!.forcePause()
            }
        } catch (e: NullPointerException) {
            Log.d(TAG, "mOnKeyBackPressedListener is null : ${e.message}")
        }
    }

    public override fun onDestroy() {
        super.onDestroy()
        bleDialog = null
        ble.removeListener(this)
        Global.currentSubTab = Global.SubTab.NONE
        Global.currentTab = Global.Tab.PATIENT
        GlobalApplication.instance!!.mObserverPublisher!!.delete(this)
        Log.d(TAG, "onDestroy")
    }

    override fun onBackStackChanged() { //onKeyBackPressedListener 관리. addToBackStack 이후 activity 의 onBackPressed  시 onKeyBackPressedListener를 다시 set 해주기 위함.
        if (visibleFragment is onKeyBackPressedListener) {
            setOnKeyBackPressedListener(visibleFragment as onKeyBackPressedListener?)
        }
    }


    override fun onUserLeaveHint() {
        if (visibleFragment is onKeyBackPressedListener) {
            mOnKeyBackPressedListener!!.forcePause()
        }
    }

    override fun onBackPressed() {
        if (mOnKeyBackPressedListener != null) {
            Log.d("TEST_BACK_KET", "TEST_BACK_KET CONNECT 01")
            mOnKeyBackPressedListener!!.onBackPressed()
        } else { //finish app todo hana
            val count = supportFragmentManager.backStackEntryCount
            Log.d("TEST_BACK_KET", "TEST_BACK_KET CONNECT 02 count:$count")
            if (count > 1) {   //popup message view back
                supportFragmentManager.popBackStack()
            } else {   //scan screen back
                if (mOnKeyBackPressedListener != null) {
                    setOnKeyBackPressedListener(null)
                }
                finish() //getSupportFragmentManager().popBackStack();
            }
        }
    }

    val visibleFragment: Fragment?
        get() = supportFragmentManager.findFragmentById(R.id.ConnectContent_layout)

    private fun ClearFragmentBackStack() {
        val fm = this.supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    private fun initView() {
        mBleScanFragment = if (ble.isConnected) {
            if (mBleScanEnterMode == PBM_MODE ) {
                TherapyDetailFragment()
            } else {
                BleImpedanceCheckFragment()
            }
        } else {
            BleDeviceScanFragment()
        }
        transaction = Companion.fragmentManager!!.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, mBleScanEnterMode)
        mBleScanFragment!!.arguments = bundle
        transaction!!.addToBackStack(null)
        transaction!!.replace(R.id.ConnectContent_layout, mBleScanFragment!!)
            .commitAllowingStateLoss()
    }

    fun StartBleServiceConnection(mAddress: String?) {
        if (mAddress != null) {
            ble.initGatt(mAddress)
        }
    }

    fun StartBleServiceDisconnection() {
        ble.disconnect()
    }

    fun measureEndBleServiceDisconnection() {
        ble.disconnect()
    }

    private fun showDeviceDisconnectMessage() {
        if (bleDialog != null) {
            if (!bleDialog!!.isShowing) bleDialog!!.show()
        }
    }

    fun dismissDeviceDisconnectMessage() {
        if (bleDialog != null) {
            if (bleDialog!!.isShowing) bleDialog!!.dismiss()
        }
    }

    // todo : BluetoothDevice.ACTION_PAIRING_REQUEST 일때 이거 처리
    private fun showBluetoothClassicErrorMessage() {
        if (bluetoothClassicDialog == null || !bluetoothClassicDialog!!.isShowing) {
            if (!(this as Activity).isFinishing) {
                bluetoothClassicDialog = NPMobileAlertDialog.Builder(this, true)
                    .setLayoutView(View.inflate(this, R.layout.dialog_alert, null))
                    .setTitle(R.string.scan_error_already_connect_bluetooth_classic_title)
                    .setMessage(R.string.scan_error_already_connect_bluetooth_classic_description)
                    .setNegativeButton(R.string.common_0001, View.OnClickListener {
                        val intent = Intent(Settings.ACTION_SETTINGS)
                        startActivity(intent)
                        isClassicBT = false
                        finish()
                    }).show()
            }
        }
    }

    fun checkWifiConnect(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return cm.activeNetworkInfo != null && cm.activeNetworkInfo!!.isConnected
    }

    companion object {
        private val TAG = ConnectActivity::class.java.simpleName
        private const val REQUEST_ENABLE_BT = 1
        private const val REQUEST_EDIT_PASSWORD = 2003
        private var mBinding: ActivityConnectBinding? = null
        private var fragmentManager: FragmentManager? = null
    }

    // WaveConnectionStatusListener

    override fun onConnectionStart(isReconnect: Boolean) { //        bleDialog!!.show()
    }

    override fun onConnectionCompleted() {
        if (bleDialog != null && bleDialog!!.isShowing) {
            bleDialog!!.dialog!!.dismiss()
        }
    }

    override fun onConnectFail(hasRemainReconnect: Boolean, reason: String) {
        if (!hasRemainReconnect) {
            if (bleDialog != null && bleDialog!!.isShowing) {
                bleDialog!!.changePositiveBtn(getString(R.string.common_0011))
            }
        }
    }

    override fun onDisconnected() {
        showDeviceDisconnectMessage()
    }
}