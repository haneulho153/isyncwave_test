package com.imedisync.isyncwave.view.settingMenu.filterSetting

import android.app.AlertDialog
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSettingFilterBinding
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.settingMenu.eegSetting.OptionEEGTimeSettingFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting.ISyncWaveManageFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment

class SettingFilterFragment : Fragment(), MainActivity.onKeyBackPressedListener  {
    var binding: FragmentSettingFilterBinding? = null
    var filterCount = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_filter, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        (context as MainActivity?)!!.setOnKeyBackPressedListener(this)

        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_main_isyncwave), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()


        if (SharedPreferencesUtil.filterValue == 50) binding!!.filter50.isChecked = true
        else if (SharedPreferencesUtil.filterValue == 60) binding!!.filter60.isChecked = true

        binding!!.filter50.setOnCheckedChangeListener(onCheckedChangeListener)
        binding!!.filter60.setOnCheckedChangeListener(onCheckedChangeListener)

        binding!!.confirmButton.setOnClickListener {
            if (filterCount != 0) {
                SharedPreferencesUtil.filterValue = filterCount
                Toast.makeText(context,  R.string.setting_filter_save, Toast.LENGTH_LONG).show()
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.setting_filter_error))
            }
        }
    }

    var onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { compoundButton, b -> if (b) filterCount = compoundButton.tag.toString().toInt() }

    fun startiSyncWaveUpdate(view: View?) {
        if (SharedPreferencesUtil.filterValue != 0) {
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            val mISyncWaveUpgradeFragment = ISyncWaveUpgradeFragment()
            fragmentManager.beginTransaction().remove(this@SettingFilterFragment).commit()
            fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveUpgradeFragment)
            fragmentTransaction.commit()
        }else{
           if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000){
               CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
               CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.setting_filter_error))
           }
        }
    }

    fun startiSyncWaveRegist(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mISyncWaveManageFragment = ISyncWaveManageFragment()
        fragmentManager.beginTransaction().remove(this@SettingFilterFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveManageFragment)
        fragmentTransaction.commit()
    }

    fun startMeauserEEGTime(view: View?) {
        if (SharedPreferencesUtil.filterValue != 0) {
            val mOptionEEGTimeSettingFragment = OptionEEGTimeSettingFragment()
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            fragmentManager.beginTransaction().remove(this@SettingFilterFragment).commit()
            fragmentTransaction.replace(R.id.mainContent_layout, mOptionEEGTimeSettingFragment)
            fragmentTransaction.commit()
        }else {
            if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000) {
                CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.setting_filter_error))
            }
        }
    }

    override fun onDestroyView() {
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)

        super.onDestroyView()
        binding = null
    }

    override fun onBackPressed() {
        if (SharedPreferencesUtil.filterValue == 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.setting_filter_error))
        }else{
            (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
            (context as MainActivity?)!!.onBackPressed()
        }
    }
}