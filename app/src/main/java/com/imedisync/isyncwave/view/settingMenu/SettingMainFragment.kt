package com.imedisync.isyncwave.view.settingMenu

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout.TitleBarLayoutListener
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSettingMainBinding
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.SettingUserAccountFragment
import com.imedisync.isyncwave.view.settingMenu.eegSetting.OptionEEGTimeSettingFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting.ISyncWaveManageFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment
import com.imedisync.isyncwave.view.settingMenu.openLicenseSetting.ShowOpenLicenseFragment
import com.imedisync.isyncwave.view.settingMenu.privacyPolicySetting.ShowPrivacyPolicyFragment
import com.imedisync.isyncwave.view.settingMenu.serviceOfTerms.ServiceOfTermsFragment
import com.imedisync.isyncwave.view.settingMenu.serviceQnA.list.ServiceQnAListFragment
import com.imedisync.isyncwave.view.settingMenu.settingPointList.SettingPointListFragment
import com.imedisync.isyncwave.view.settingMenu.versionSetting.ShowDeviceVersionFragment


class SettingMainFragment : BaseFragment() {
    private var mBinding: FragmentSettingMainBinding? = null
    private val mEmailData: String? = null
    private val mConfirmCodeData: String? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_main, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private fun initView() {
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.eeg_background_color))
        mBinding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_LANGUAGE_ICON,
                null, getString(R.string.isync_setting_title_text), null)
        mBinding!!.titleBarLayout.setTitleBarLayoutListener(mTitleBarLayoutListener)
        mBinding!!.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_setting_main))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_748a9d))
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_setting_background))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()
    }

    fun startMeasureTime(View: View?) {
        val mOptionEEGFragment = OptionEEGTimeSettingFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mOptionEEGFragment)
        fragmentTransaction.commit()
    }

    fun startManagementUser(view: View?) {
        val mSettingUserAccountFragment = SettingUserAccountFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mSettingUserAccountFragment)
        fragmentTransaction.commit()
    }

    fun startShowOpenLicenseFragment(view: View?) {
        val mShowOpenLicenseFragment = ShowOpenLicenseFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mShowOpenLicenseFragment)
        fragmentTransaction.commit()
    }

    fun startShowDeviceVersionFragment(view: View?) {
        val mShowDeviceVersionFragment = ShowDeviceVersionFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mShowDeviceVersionFragment)
        fragmentTransaction.commit()
    }

    fun startShowPrivacyPolicyFragment(view: View?) {
        val mShowPrivacyPolicyFragment = ShowPrivacyPolicyFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mShowPrivacyPolicyFragment)
        fragmentTransaction.commit()
    }

    fun startServiceOfTermsFragment(view: View?) {
        val serviceOfTermsFragment = ServiceOfTermsFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, serviceOfTermsFragment)
        fragmentTransaction.commit()
    }

    fun startServiceQuestionsListFragment(view: View?) {
        val serviceQuestionsListFragment = ServiceQnAListFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, serviceQuestionsListFragment)
        fragmentTransaction.commit()
    }

    fun startSyncWaveView(view: View?) {
        val mISyncWaveManageFragment = ISyncWaveManageFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.GUIDE_MODE)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveManageFragment)
        fragmentTransaction.commit()
    }

    fun testDFUUpdate(view: View?) {
        val mISyncWaveUpgradeFragment = ISyncWaveUpgradeFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveUpgradeFragment)
        fragmentTransaction.commit()
    }

    private fun startServiceRequestIntent() {
        val email = Intent(Intent.ACTION_SEND)
        email.type = "message/rfc822"
        email.putExtra(Intent.EXTRA_EMAIL, arrayOf("imedisync@imedisync.com"))
        email.putExtra(Intent.EXTRA_SUBJECT, "<" + getString(R.string.app_name) + " " + "서비스 문의" + ">")
        email.putExtra(Intent.EXTRA_TEXT, """앱 버전 (AppVersion):${CommonUtil.versionName}기기명 (Device):${Build.MODEL}안드로이드 OS (Android OS):${Build.VERSION.SDK_INT}내용 (Content):""".trimIndent())
        startActivity(email)
    }

    fun startPointListFragment(View: View?) {
        val mPointHistoryFragment = SettingPointListFragment();

        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()

        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.replace(R.id.mainContent_layout, mPointHistoryFragment);
        fragmentTransaction.commit();
    }

    fun changeLanguage() {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0010)
                .setMessage(R.string.setting_change_lanuage_title)
                .setNegativeButton(R.string.common_0011, View.OnClickListener { //goto setting for language
                    val intent = Intent(Settings.ACTION_LOCALE_SETTINGS)
                    startActivity(intent)
                })
                .setPositiveButton(R.string.common_0012, View.OnClickListener { }).show()
    }

    var mTitleBarLayoutListener: TitleBarLayoutListener = object : TitleBarLayoutListener {
        override fun onLanguageClicked() {
            changeLanguage()
        }

        override fun onPlayPauseClicked() {}
        override fun onGraphModeChangeClicked() {}
    }

    companion object {
        private val TAG = SettingMainFragment::class.java.simpleName
    }
}