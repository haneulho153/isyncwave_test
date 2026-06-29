package com.imedisync.isyncwave.view.main

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.location.LocationManager
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.google.zxing.integration.android.IntentIntegrator
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseActivity
import com.imedisync.isyncwave.common.layout.widget.CustomBottomPopUp.SelectionChoiceListener
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.FileUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.ActivityMainBinding
import com.imedisync.isyncwave.measure.ActiveMeasure
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.notice.NoticeListModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.model.room.RoomBaseModel
import com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount.SettingPatientAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.SettingUserAccountFragment
import com.imedisync.isyncwave.view.bluetooth.scan.BleDeviceScanFragment
import com.imedisync.isyncwave.view.login.UserStartActivity
import com.imedisync.isyncwave.view.main.selectMain.AgencyMainFragment
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.MyInfoUserSelectFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment
import com.imedisync.isyncwave.view.settingMenu.SettingMainFragment
import com.imedisync.isyncwave.view.settingMenu.filterSetting.SettingFilterFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting.ISyncWaveManageFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : BaseActivity(),  ObserverListener{
    private var mSettingResultListFragment: SettingResultListFragment? = null
    private var settingPatientAccountFragment: SettingPatientAccountFragment? = null
    private var mSettingMainFragment: SettingMainFragment? = null
    private var transaction: FragmentTransaction? = null
    private var settingUserAccountFragment: SettingUserAccountFragment? = null
    private var mAgencyMainFragment: AgencyMainFragment? = null
    private var mOnKeyBackPressedListener: onKeyBackPressedListener? = null
    var token: String? = null
    private var lastTimeBackPressed: Long = 0
    var waveId: String? = null
    var locationManager: LocationManager? = null

    lateinit var roomBaseDBList: List<RoomBaseModel>
    private var mWaitingDialog: AlertDialog? = null
    private lateinit var roomBaseDB: RoomBaseDB

    override fun update(objects: Array<Any>) {
        if (!isFinishing) {
            var observerPatten = arrayOf(objects)
            var observerUpdate = observerPatten[0][0]

            if (observerUpdate.equals(Constants.APP_NOTICE)) {

                this.runOnUiThread(Runnable {
                    AlertMessageDialog.Builder(this@MainActivity)
                        .setLayoutView(LayoutInflater.from(applicationContext).inflate(R.layout.dialog_confirm_alert, null))
                        .setTitle(getString(R.string.common_0008))
                        .setMessage(R.string.server_error)
                        .setPositiveDismiss(true)
                        .setPositiveButton(R.string.common_0001, View.OnClickListener {
                            //startMyInfoUserSelectFragment()
                            finish()
                        })
                        .setCancelable(false)
                        .show()
                })
            } else {
                this.runOnUiThread(Runnable {
                    AlertMessageDialog.Builder(this@MainActivity)
                        .setLayoutView(LayoutInflater.from(applicationContext).inflate(R.layout.dialog_confirm_alert, null))
                        .setTitle(getString(R.string.common_0008))
                        .setMessage(R.string.alert_user_device_connect_error)
                        .setPositiveDismiss(true)
                        .setPositiveButton(R.string.common_0001, View.OnClickListener {
                            //startMyInfoUserSelectFragment()
                            SharedPreferencesUtil.isAutoLogin = false
                            finish()
                        })
                        .setCancelable(false)
                        .show()
                })
            }
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        GlobalApplication.instance!!.mObserverPublisher!!.add(this@MainActivity)
    }

    private fun searchRoomDbList() {
        roomBaseDB = RoomBaseDB.getInstance(this)!!

        //db 초기화, update 를 위한 db 조회
        CoroutineScope(Dispatchers.IO).launch {
            val list = roomBaseDB.edfFileDao().getAll()
        }
    }

    interface onKeyBackPressedListener {
        fun onBackPressed()
    }

    fun setOnKeyBackPressedListener(listener: onKeyBackPressedListener?) {
        mOnKeyBackPressedListener = listener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CommonUtil.transStautsBar(this)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        mBinding!!.setActivity(this)
        Companion.fragmentManager = supportFragmentManager
        searchRoomDbList()
        initView()
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_EDIT_PASSWORD) {
            if (resultCode == Activity.RESULT_OK) {
                appLogout()
            }
        } else if (requestCode == REQUEST_ENABLE_BT) {
            if (resultCode == Activity.RESULT_OK) {
                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(BleDeviceScanFragment::class.java, arrayOf<Any>(Constants.BLE_CONNECT_RESPONSE))
            }
        } else if (requestCode == REQUEST_QR_SCAN) {
            if (resultCode == Activity.RESULT_OK) {
                val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
                Log.d("onActivityResult", result.contents + " ")
                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(ISyncWaveManageFragment::class.java, arrayOf<Any>(result.contents))
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    fun startiSyncFilterSetting() {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingFilterFragment = SettingFilterFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, settingFilterFragment)
        fragmentTransaction.commit()
    }

    public override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    public override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    public override fun onDestroy() {
        super.onDestroy()
        RoomBaseDB.destroyInstance()
        Log.d(TAG, "onDestroy")
    }

    override fun onBackPressed() {
        if (mOnKeyBackPressedListener != null) {
            Log.d("TEST_BACK_KET", "TEST_BACK_KET 01")
            mOnKeyBackPressedListener!!.onBackPressed()
        } else {
            //super.onBackPressed();
            val count = supportFragmentManager.backStackEntryCount
            if (count == 0) {
                if (Global.currentTab != Global.Tab.MY) {
                    ClearFragmentBackStack()
                    Global.currentTab = Global.Tab.MY
                    mAgencyMainFragment = AgencyMainFragment()
                    val fragmentManager = supportFragmentManager
                    val fragmentTransaction = fragmentManager.beginTransaction()
                    fragmentTransaction.addToBackStack(null)
                    fragmentTransaction.replace(R.id.mainContent_layout, mAgencyMainFragment!!)
                    fragmentTransaction.commit()
                    onClickMyLayoutTab()
                } else {
                    //두 번 클릭시 어플 종료
                    if (System.currentTimeMillis() - lastTimeBackPressed < 1500) {
                        finish()
                        return
                    }
                    lastTimeBackPressed = System.currentTimeMillis()
                    CommonUtil.showToastShort(getString(R.string.common_0013))
                }
            } else {
                Log.d("TEST_BACK_KET", "TEST_BACK_KET 02")
                Log.d("TEST", "TEST_TAB:" + Global.currentTab)
                Log.d("TEST", "TEST_SUB_TAB:" + Global.currentSubTab)
                supportFragmentManager.popBackStack()
            }
        }
    }

    private fun ClearFragmentBackStack() {
        val fm = this.supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    private fun clearBackStack() {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
    }

    private fun initView() {
        menuDown(this)
        ActiveMeasure.clear(this)
        val prevMeasure = ActiveMeasure.prevMeasure(this)
        if (prevMeasure != null) {
            // TODO: 이전에 측정한 기록이 있기 때문에 바로 웨이브 연결 시나리오를 따라야 함
            //  to a-young 화면 연결 후 임피던스 측정까지는 하는게 맞을것 같습니다.
        } else {
            mAgencyMainFragment = AgencyMainFragment()
            moveAgencyMainFragment()
            settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
            mBinding!!.myLayout.isSelected = true
            waveId = intent.getStringExtra("wave_id")
            mBinding!!.mainMenuDropdown.setOnClickListener {
                if (mBinding!!.menuLayout.translationX.toDouble() != 0.0) {
                    mBinding!!.arrowImage.background = getDrawable(R.drawable.tab_arrow_open)
                    mBinding!!.menuLayout.animate().translationX(0f)
                } else {
                    mBinding!!.arrowImage.background = getDrawable(R.drawable.tab_arrow_close)
                    mBinding!!.menuLayout.animate().translationX(CommonUtil.convertDpToPx(Constants.MENU_LAYOUT.toFloat(), applicationContext).toFloat())
                }
            }

            Log.d(TAG, CommonUtil.userLocale.language.toString() + " ")

            if(SharedPreferencesUtil.filterValue==0){
                AlertMessageDialog.Builder(this@MainActivity)
                    .setLayoutView(LayoutInflater.from(this@MainActivity).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(getString(R.string.common_0008))
                    .setMessage(getString(R.string.setting_country_dialog_1))
                    .setPositiveDismiss(true)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        startiSyncFilterSetting()
                    })
                    .setCancelable(false)
                    .show()
            }
        }
    }


    private fun moveAgencyMainFragment() {
        val fm = supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
        transaction = Companion.fragmentManager!!.beginTransaction()
        transaction!!.replace(R.id.mainContent_layout, mAgencyMainFragment!!).commitAllowingStateLoss()
    }

    private fun initFragmnet(showFragment: Fragment?) {
        val fm = supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
        transaction = Companion.fragmentManager!!.beginTransaction()
        showFragment!!.activity
        transaction!!.addToBackStack(null)
        transaction!!.replace(R.id.mainContent_layout, showFragment).commitAllowingStateLoss()
    }

    fun onMenuButtonClicked(view: View) {
        try {
            val refreshTab = false
            when (view.id) {
                R.id.my_layout -> if (checkTabPressCurrentFragment(view)) {
                    menuDown(this)
                    startIsyncMeInfo(view)
                }
                R.id.user_setting -> if (checkTabPressCurrentFragment(view)) {
                    starUserSettingFragment(view)
                    //startBleDeviceScan(view);
                }
                R.id.patient_setting -> if (checkTabPressCurrentFragment(view)) {
                    startPatientAccountFragment(view)
                }
                R.id.symptom_layout -> if (checkTabPressCurrentFragment(view)) {
                    startResultListFragment(view)
                }
                R.id.therapy_layout -> if (checkTabPressCurrentFragment(view)) {
                    startSettingMain(view)
                }
            }
        } catch (ignore: Exception) {
            ignore.printStackTrace()
        }
    }

    private fun startIsyncMeInfo(mView: View) {
        Global.currentSubTab = Global.SubTab.NONE
        initFragmnet(mAgencyMainFragment)
        Global.currentTab = Global.Tab.MY
        mBinding!!.myLayout.isSelected = mBinding!!.myLayout.id == mView.id
        menuButtonSelectedControl(mView)
    }

    private fun starUserSettingFragment(mView: View) {
        settingUserAccountFragment = SettingUserAccountFragment()
        initFragmnet(settingUserAccountFragment)
        Global.currentSubTab = Global.SubTab.NONE
        Global.currentTab = Global.Tab.PATIENT
        mBinding!!.userSetting.isSelected = mBinding!!.userSetting.id == mView.id
        menuButtonSelectedControl(mView)
    }

    private fun startPatientAccountFragment(mView: View) {
        settingPatientAccountFragment = SettingPatientAccountFragment()
        initFragmnet(settingPatientAccountFragment)
        Global.currentTab = Global.Tab.PATIENT
        mBinding!!.patientSetting.isSelected = mBinding!!.patientSetting.id == mView.id
        menuButtonSelectedControl(mView)
    }

    private fun startResultListFragment(mView: View) {
        mSettingResultListFragment = SettingResultListFragment()
        initFragmnet(mSettingResultListFragment)
        Global.currentTab = Global.Tab.THERAPY
        mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == mView.id
        menuButtonSelectedControl(mView)
    }

    private fun startSettingMain(mView: View) {
        mSettingMainFragment = SettingMainFragment()
        initFragmnet(mSettingMainFragment)
        Global.currentTab = Global.Tab.SETTING
        mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == mView.id
        menuButtonSelectedControl(mView)
    }

    private fun menuButtonSelectedControl(v: View) {
        try {
            mBinding!!.myLayout.isSelected = mBinding!!.myLayout.id == v.id
            mBinding!!.userSetting.isSelected = mBinding!!.userSetting.id == v.id
            mBinding!!.patientSetting.isSelected = mBinding!!.patientSetting.id == v.id
            mBinding!!.symptomLayout.isSelected = mBinding!!.symptomLayout.id == v.id
            mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == v.id
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkTabPressCurrentFragment(mView: View): Boolean {
        return if (Global.currentTab == Global.Tab.EEG && Global.currentSubTab == Global.SubTab.MEASURE) {
            if (mView.id != R.id.user_setting) {
                mBinding!!.mainCustomBottomPopUp.setSectionChoiceListener(onSelectionClickListener)
                mBinding!!.mainCustomBottomPopUp.setTabName(mView)
                mBinding!!.mainCustomBottomPopUp.setTitle(resources.getString(R.string.common_0008))
                mBinding!!.mainCustomBottomPopUp.setDescriptionTextView(resources.getString(R.string.alert_eeg_end_message))
                mBinding!!.mainCustomBottomPopUp.show()
            }
            false
        } else if (Global.currentTab == Global.Tab.THERAPY && Global.currentSubTab == Global.SubTab.MEASURE) {
            if (mView.id != R.id.therapy_layout) {
                mBinding!!.mainCustomBottomPopUp.setSectionChoiceListener(onSelectionClickListener)
                mBinding!!.mainCustomBottomPopUp.setTabName(mView)
                mBinding!!.mainCustomBottomPopUp.setTitle(resources.getString(R.string.common_0008))
                mBinding!!.mainCustomBottomPopUp.setDescriptionTextView(resources.getString(R.string.alert_pbm_end_message))
                mBinding!!.mainCustomBottomPopUp.show()
            }
            false
        } else {
            true
        }
    }

    private val onSelectionClickListener: SelectionChoiceListener = object : SelectionChoiceListener {
        override fun onChangeTabListener(mView: View?) {
            when (mView!!.id) {
                R.id.my_layout -> startIsyncMeInfo(mView)
                R.id.user_setting -> starUserSettingFragment(mView)
                R.id.patient_setting -> startPatientAccountFragment(mView)
                R.id.symptom_layout -> startResultListFragment(mView)
                R.id.therapy_layout -> startSettingMain(mView)
            }
        }

        override fun onChangeTabKeepListener() {
//            ClearFragmentBackStack();
            Global.currentSubTab = Global.SubTab.NONE
            Global.currentTab = Global.Tab.EEG
            //            //mBleBleDeviceScanFragment = new BleDeviceScanFragment();
//            mAgencyMainFragment = new AgencyMainFragment();
//
//            initFragmnet(mAgencyMainFragment);
            supportFragmentManager.popBackStack()
        }
    }


    private fun dataDelete() {
        FileUtil.deleteUploadFile(this, roomBaseDBList.get(0))
        val removeDB = Runnable {
            roomBaseDB?.roomBaseDBDao()?.deletePosition(roomBaseDBList.get(0).num!!)
        }
        val thread = Thread(removeDB)
        thread.start()
    }

    fun appLogout() {
        SharedPreferencesUtil.clear()
        finishAffinity()
        val intent = Intent(this, UserStartActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }


    companion object {
        private val TAG = MainActivity::class.java.simpleName
        private const val REQUEST_ENABLE_BT = 1
        private const val REQUEST_EDIT_PASSWORD = 2003
        private const val REQUEST_QR_SCAN = 49374
        private var mBinding: ActivityMainBinding? = null
        private var fragmentManager: FragmentManager? = null

        @JvmStatic
        fun menuUp() {
            if (mBinding != null) mBinding!!.menuLayout.visibility = View.VISIBLE
        }

        @JvmStatic
        fun dropdownKeyboardStatus(context: Context, view: View?) {
            try {
                if (mBinding!!.menuLayout != null && mBinding!!.menuLayout.translationX.toDouble() == 0.0) menuDown(context)
            } catch (e: NullPointerException) {
            }
            if (CommonUtil.isKeyboard(view!!)) CommonUtil.hideKeyboard(view!!)
        }

        @JvmStatic
        fun menuDown(context: Context) {
            mBinding!!.arrowImage.background = context.getDrawable(R.drawable.tab_arrow_close)
            mBinding!!.menuLayout.animate().translationX(CommonUtil.convertDpToPx(Constants.MENU_LAYOUT.toFloat(), context).toFloat())
        }

        fun onClickMySettingTab() {
            Global.currentSubTab = Global.SubTab.NONE
            Global.currentTab = Global.Tab.SETTING
            try {
                mBinding!!.myLayout.isSelected = mBinding!!.myLayout.id == R.id.therapy_layout
                mBinding!!.userSetting.isSelected = mBinding!!.userSetting.id == R.id.therapy_layout
                mBinding!!.patientSetting.isSelected = mBinding!!.patientSetting.id == R.id.therapy_layout
                mBinding!!.symptomLayout.isSelected = mBinding!!.symptomLayout.id == R.id.therapy_layout
                mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == R.id.therapy_layout
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        @JvmStatic
        fun onClickMyLayoutTab() {
            Global.currentSubTab = Global.SubTab.NONE
            Global.currentTab = Global.Tab.MY
            try {
                mBinding!!.myLayout.isSelected = mBinding!!.myLayout.id == R.id.my_layout
                mBinding!!.userSetting.isSelected = mBinding!!.userSetting.id == R.id.my_layout
                mBinding!!.patientSetting.isSelected = mBinding!!.patientSetting.id == R.id.my_layout
                mBinding!!.symptomLayout.isSelected = mBinding!!.symptomLayout.id == R.id.my_layout
                mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == R.id.my_layout
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun onClickBleLayoutTab() {
            Global.currentSubTab = Global.SubTab.NONE
            Global.currentTab = Global.Tab.EEG
            try {
                mBinding!!.myLayout.isSelected = mBinding!!.myLayout.id == R.id.my_layout
                mBinding!!.userSetting.isSelected = mBinding!!.userSetting.id == R.id.my_layout
                mBinding!!.patientSetting.isSelected = mBinding!!.patientSetting.id == R.id.my_layout
                mBinding!!.symptomLayout.isSelected = mBinding!!.symptomLayout.id == R.id.my_layout
                mBinding!!.therapyLayout.isSelected = mBinding!!.therapyLayout.id == R.id.my_layout
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun onClickTherapyTab() {
            Global.currentSubTab = Global.SubTab.NONE
            Global.currentTab = Global.Tab.THERAPY
        }

        @JvmStatic
        fun setMenuState(flag: Boolean) {
            if (mBinding!!.menuLayout != null) {
                if (flag) mBinding!!.menuLayout.visibility = View.VISIBLE else mBinding!!.menuLayout.visibility = View.GONE
            }
        }
    }


}