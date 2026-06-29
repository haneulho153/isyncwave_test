package com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.google.zxing.integration.android.IntentIntegrator
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.databinding.FragmentShowIsyncwaveManageBinding
import com.imedisync.isyncwave.view.settingMenu.eegSetting.OptionEEGTimeSettingFragment
import com.imedisync.isyncwave.view.settingMenu.filterSetting.SettingFilterFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment

class ISyncWaveManageFragment : BaseFragment(), ObserverListener {
    private var mBinding: FragmentShowIsyncwaveManageBinding? = null
    private var qrScan: IntentIntegrator? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_show_isyncwave_manage, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
        Log.d(TAG, "onDestroy")
    }

    private fun initView() {
        mBinding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_main_isyncwave), null)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()
        qrScan = IntentIntegrator(activity)
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
    }

    fun startiSyncWaveUpdate(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mISyncWaveUpgradeFragment = ISyncWaveUpgradeFragment()
        fragmentManager.beginTransaction().remove(this@ISyncWaveManageFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveUpgradeFragment)
        fragmentTransaction.commit()
    }

    fun startMeauserEEGTime(view: View?) {
        val mOptionEEGTimeSettingFragment = OptionEEGTimeSettingFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentManager.beginTransaction().remove(this@ISyncWaveManageFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mOptionEEGTimeSettingFragment)
        fragmentTransaction.commit()
    }

    fun startiSyncFilterSetting(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingFilterFragment = SettingFilterFragment()
        fragmentManager.beginTransaction().remove(this@ISyncWaveManageFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, settingFilterFragment)
        fragmentTransaction.commit()
    }

    fun moveQrScan(view: View?) {
        qrScan!!.initiateScan()
    }

    override fun update(objects: Array<Any>) {
        if (!isDetached && isAdded && isVisible) {
            val observerPatten = objects[0] as String
            mBinding!!.isyncwaveDeviceManagerEditText.text = observerPatten
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    companion object {
        private val TAG = ISyncWaveManageFragment::class.java.simpleName
    }
}