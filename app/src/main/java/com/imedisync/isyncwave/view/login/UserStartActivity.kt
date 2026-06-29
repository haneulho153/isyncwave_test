package com.imedisync.isyncwave.view.login

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseActivity
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.EnumNetwork
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.NetworkUtil
import com.imedisync.isyncwave.common.util.PermissionCheckUtil
import com.imedisync.isyncwave.common.util.PermissionCheckUtil.PermissionCheckStatus
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.ActivityUserStartBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.DeviceVersionModel
import com.imedisync.isyncwave.model.login.LoginResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.notice.NoticeListModel
import com.imedisync.isyncwave.view.bluetooth.eeg.BleEEGCheckV2Fragment
import com.imedisync.isyncwave.view.login.UserStartContract.Presenter
import com.imedisync.isyncwave.view.login.permissionCheck.PermissionCheckFragment
import com.imedisync.isyncwave.view.login.userLogin.LoginFragment
import com.imedisync.isyncwave.view.main.MainActivity
import com.lowagie.text.FontFactory.contains
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class UserStartActivity : BaseActivity(),
    NPMobileAlertDialog.Builder.OnItemClickListener,
    ObserverListener {
    private var mBinding: ActivityUserStartBinding? = null
    private var mPresenter: Presenter? = null
    var waveId: String? = null
    private var networkInit = false
    private var screenAlert: AlertDialog? = null
    private var mOnKeyBackPressedListener: onKeyBackPressedListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


    //remove title bar
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_user_start)
        mBinding!!.setActivity(this)

        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        mBinding?.run{
            when{
                BuildConfig.BUILD_TYPE.contains("debug")  ->{
                    textViewBuildType.text = "디버그"
                }
                else -> {}
            }
        }

        val direct = false
        if (direct) {
            eegFragment()
            Log.e("artcow", "oncreate")
        } else {
            val extras = intent.extras
            if (extras != null) waveId = intent.extras!!.getString("wave_id")
            init()
        }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent != null) {
            waveId = getIntent().extras!!.getString("wave_id")
        }
    }

    private fun init() {
        if (getScreenSize(this)) {
            Handler().postDelayed({ networkCheck() }, DEFAULT_SPLASH_DELAY_TIMEMILLIS)
        } else {
            showScreenRatioAlert()
        }
    }

    private fun showScreenRatioAlert() {
        if (screenAlert == null || !screenAlert!!.isShowing) {
            screenAlert = NPMobileAlertDialog.Builder(this, true)
                .setLayoutView(View.inflate(this, R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.alert_dialog_screen_ratio)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    screenAlert!!.dismiss()
                    Handler().postDelayed({ networkCheck() }, 200)
                }).show()
        }
    }

    private fun networkCheck() {
        if (!isFinishing) {

            updateAppVersion()
        }
    }

    private fun updateAppVersion() {
        // 버전 체크 API 호출
        networkInit = true
        if (!SharedPreferencesUtil.isPermissionCheck) {
            //TODO v2.0 거부 알림을 띄웠을경우 예외 처리 x
//            appAuthorityDialog = AppAuthorityDialog(this, onClickListener)
//            appAuthorityDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
//            appAuthorityDialog!!.show()

            startPermissionCheckFragment()
        } else {
            checkAllPermission()
        }
    }

    private fun startPermissionCheckFragment() {
        val mPermissionCheckFragment = PermissionCheckFragment(onClickListener)
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(mBinding!!.mainLayout.id, mPermissionCheckFragment)
        fragmentTransaction.commit()
    }

    private fun eegFragment() {

        val mChannelList: MutableMap<String, Any> = HashMap()

        mChannelList["f4"] = 0.0
        mChannelList["fz"] = 0.0
        mChannelList["f3"] = 0.0

        mChannelList["p3"] = 0.0
        mChannelList["pz"] = 0.0
        mChannelList["p4"] = 0.0

        mChannelList["t4"] = 0.0
        mChannelList["t6"] = 0.0
        mChannelList["o2"] = 0.0
        mChannelList["fp2"] = 0.0
        mChannelList["f8"] = 0.0
        mChannelList["c4"] = 0.0
        mChannelList["cz"] = 0.0

        mChannelList["t3"] = 0.0
        mChannelList["o1"] = 0.0
        mChannelList["c3"] = 0.0

        mChannelList["t5"] = 0.0
        mChannelList["fp1"] = 0.0
        mChannelList["f7"] = 0.0

        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bleEegCheckV2Fragment = BleEEGCheckV2Fragment()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_DEVICE_NAME, "mDeviceName")
        bundle.putString(Constants.EXTRAS_DEVICE_ADDRESS, "mDeviceAddress")
        //        bundle.putSerializable(Constants.EXTRAS_PATIENT_IMPEDANCE_VALUE, (Serializable) mDiseaseInfo);
        bundle.putSerializable(
            Constants.EXTRAS_PATIENT_IMPEDANCE_VALUE,
            mChannelList as Serializable
        )
        bleEegCheckV2Fragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(mBinding!!.mainLayout.id, bleEegCheckV2Fragment)
        fragmentTransaction.commit()

    }

    private val onClickListener = View.OnClickListener { // 퍼미션 체크
        checkAllPermission()
        //appAuthorityDialog!!.dismiss()
    }

    private fun checkAllPermission() {
        val permissionCheckStatus = PermissionCheckUtil.checkRequiredPermission(this, REQUEST_CODE_PERMISSION_ALL)
//        Log.d(TAG,  "permissionCheckStatus = $permissionCheckStatus")
        if (permissionCheckStatus == PermissionCheckStatus.PERMISSION_CHECK_STATE_TRUE) {
            SharedPreferencesUtil.isPermissionCheck = true
            initView()
        } else if (permissionCheckStatus == PermissionCheckStatus.PERMISSION_CHECK_STATE_FALSE) {
            // 퍼미션 다이얼로그 출력
            showPermissionDialog()
        }

    }

    private fun showPermissionDialog() {
        NPMobileAlertDialog.Builder(this)
            .setLayoutView(LayoutInflater.from(this).inflate(R.layout.dialog_common_popup, null))
            .setTitle(R.string.splash_0004)
            .setMessage(R.string.splash_0005)
            .setPositiveButton(R.string.splash_0006, View.OnClickListener { finishAffinity() })
            .setCancelable(false)
            .show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        var bPermissionDenied = false
        when (requestCode) {
            REQUEST_CODE_PERMISSION_ALL -> {
                var ii = 0
                while (ii < permissions.size) {
                    val grantResult = grantResults[ii]
                    Log.d(TAG, "permissions : ${permissions[ii]} , grantResults : ${grantResults[ii]}")
                    //선택적 접근 권한 체크
                    if (grantResult == PackageManager.PERMISSION_DENIED && permissions[ii] != Manifest.permission.GET_ACCOUNTS
                        && permissions[ii] != Manifest.permission.READ_PHONE_STATE
                    ) {
                        bPermissionDenied = true
                    }
                    ii++
                }
                if (bPermissionDenied) {
                    showPermissionDialog()
                } else {
                    // next process
                    SharedPreferencesUtil.isPermissionCheck = true
                    initView()
                }
            }
        }
    }

    fun initView() {
        loginAfterPage
    }


    val loginAfterPage: Unit
        get() {
            startMainActivity()
        }

    private fun startLoginFragment() {
        val LoginFragment = LoginFragment()
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(mBinding!!.mainLayout.id, LoginFragment)
        fragmentTransaction.commitAllowingStateLoss()
    }

    private fun startMainActivity() {
        val intent: Intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    fun moveLoginActivity(mPassWordData: String?, mEmail: String?) {
        startLoginFragment()
    }

    private fun ClearFragmentBackStack() {
        val fm = supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    public override fun onDestroy() {
        super.onDestroy()
        GlobalApplication.instance!!.mObserverPublisher!!.delete(this)

        Log.d(TAG, "onDestroy")
    }

    fun getScreenSize(activity: Activity): Boolean {
        val outMetrics = DisplayMetrics()
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
            display?.getRealMetrics(outMetrics)

        } else {
            @Suppress("DEPRECATION")
            val display = activity.windowManager.defaultDisplay
            @Suppress("DEPRECATION")
            display.getMetrics(outMetrics)
        }

        val density = resources.displayMetrics.density
        val dpHeight = outMetrics.heightPixels / density
        val dpWidth = outMetrics.widthPixels / density

        //dp별 layout 별도 적용
        Log.d(TAG, "dpHeight : : $dpHeight  dpWidth : $dpWidth  density : $density")

        if (dpHeight > 700) {
            return true
        }

        return false
    }


    fun appLogout() {
        SharedPreferencesUtil.clear()
        finishAffinity()
        val intent = Intent(this, UserStartActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
    }

    interface onKeyBackPressedListener {
        fun onBackPressed()
    }

    fun setOnKeyBackPressedListener(listener: onKeyBackPressedListener?) {
        mOnKeyBackPressedListener = listener
    }

    override fun onBackPressed() {
        if (mOnKeyBackPressedListener != null) {
            mOnKeyBackPressedListener!!.onBackPressed()
        } else {
            val count = supportFragmentManager.backStackEntryCount
            if (count > 1) {   //popup message view back
                supportFragmentManager.popBackStack()
            } else {   //scan screen back
                if (mOnKeyBackPressedListener != null) {
                    setOnKeyBackPressedListener(null)
                }
                finish()
            }
        }
    }

    companion object {
        private val TAG = UserStartActivity::class.java.simpleName
        private const val DEFAULT_SPLASH_DELAY_TIMEMILLIS = 800L
        private const val REQUEST_CODE_PERMISSION_ALL = 0
    }

    override fun onItemClick(position: Int) {
        if (position==0) finish()
    }

    override fun update(objects: Array<Any>) {
        var observerPatten = arrayOf(objects)
        var observerUpdate = observerPatten[0][0]

        if (observerUpdate.equals(Constants.APP_NOTICE)) {
            this.runOnUiThread(Runnable {
                AlertMessageDialog.Builder(this@UserStartActivity)
                    .setLayoutView(LayoutInflater.from(applicationContext).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(getString(R.string.common_0008))
                    .setMessage(R.string.server_error)
                    .setPositiveDismiss(true)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        finish()
                    })
                    .setCancelable(false)
                    .show()
            })
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        GlobalApplication.instance!!.mObserverPublisher!!.add(this)
    }
}