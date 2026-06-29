package com.imedisync.isyncwave.view.settingMenu.eegSetting

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSettingOptionEegBinding
import com.imedisync.isyncwave.view.settingMenu.guideVideo.MeasureGuideFragment
import com.imedisync.isyncwave.view.settingMenu.filterSetting.SettingFilterFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveManageSetting.ISyncWaveManageFragment
import com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting.ISyncWaveUpgradeFragment

class OptionEEGTimeSettingFragment : BaseFragment() {
    private var mBinding: FragmentSettingOptionEegBinding? = null
    private var mEEGOpenTime = 0
    private var mEEGCloseTime = 0
    private var mEEGRepeat = 0
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_option_eeg, container, false)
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
        Log.d(TAG, "onDestroy")
    }

    private fun initView() {
        mBinding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_main_isyncwave), null)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()
        mEEGCloseTime = (SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue- 60 )/ 30 + 1
        mEEGOpenTime = (SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue- 60 )/ 30 + 1
        mEEGRepeat = SharedPreferencesUtil.eEGMeasueSetValue
        mBinding!!.optionEegOpenDescriptionText.text = changeProgressToMinString(mEEGOpenTime)
        mBinding!!.optionEegCloseDescriptionText.text = changeProgressToMinString(mEEGCloseTime)
        val mData = mEEGRepeat.toString() + "Set"
        mBinding!!.optionEegSetDescriptionText.text = mData
        mBinding!!.seekBarClose.progress = mEEGCloseTime
        mBinding!!.seekBarOpen.progress = mEEGOpenTime
        mBinding!!.seekBarSet.progress = mEEGRepeat
        mBinding!!.seekBarClose.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                Log.d(TAG, "seekBarClose progress:$progress")
                mBinding!!.optionEegCloseDescriptionText.text = changeProgressToMinString(progress)
//                if (progress == 1) {
//                    AlertMessageDialog.Builder(context)
//                            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
//                            .setTitle(getString(R.string.common_0008))
//                            .setMessage(getString(R.string.isync_option_eeg_error_text))
//                            .setPositiveDismiss(true)
//                            .setPositiveButton(R.string.common_0001, View.OnClickListener { mBinding!!.seekBarClose.progress = mEEGCloseTime })
//                            .setCancelable(false)
//                            .show()
//                } else {
                    mEEGCloseTime = progress
//                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
        mBinding!!.seekBarOpen.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                Log.d(TAG, "seekBarOpen progress:$progress")
                mBinding!!.optionEegOpenDescriptionText.text = changeProgressToMinString(progress)
//                if (mEEGCloseTime == 1 && progress == 1) {
//                    CommonUtil.showToastLong(context!!.applicationContext.resources.getString(R.string.isync_option_eeg_error_text))
//                    mBinding!!.seekBarOpen.progress = mEEGOpenTime
//                } else {
                    mEEGOpenTime = progress
//                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
        mBinding!!.seekBarSet.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                Log.d(TAG, "seekBarSet progress:$progress")
                val mData = progress.toString() + "Set"
                mBinding!!.optionEegSetDescriptionText.text = mData
                mEEGRepeat = progress
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
        mBinding!!.ConfirmButton.setOnClickListener {
//            if (mEEGOpenTime < 60 || mEEGCloseTime < 60) {
//                showAlertMessage()
//            } else {
                saveMeasureEEGTimeValue()
//            }
        }

//        mBinding.seekBarClose.setOnTouchListener(new View.OnTouchListener() {
    }

    private fun changeProgressToMinString(mProgressValue: Int): String? {
        var mData: String? = null
        when (mProgressValue) {
            1 -> mData = "1minute"
            2 -> mData = "1.5minute"
            3 -> mData = "2minute"
            4 -> mData = "2.5minute"
            5 -> mData = "3minute"
            6 -> mData = "3.5minute"
        }
        return mData
    }

    private fun saveMeasureEEGTimeValue() {
        SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue = (mEEGOpenTime - 1) * 30 + 60
        SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue = (mEEGCloseTime - 1) * 30 + 60
        SharedPreferencesUtil.eEGMeasueSetValue = mEEGRepeat
        SharedPreferencesUtil.eEGMeasureTimeSetValue = mBinding!!.checkTimeSeekBar.isChecked
        CommonUtil.showToast(R.string.isync_option_eeg_save_text)
        Log.d("saveMeasureEEGTimeValue", "eyeClose : " + SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue + "eyeopen : " + SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue)
    }

    private fun showAlertMessage() {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0010)
                .setMessage(R.string.isync_option_eeg_save_alert_message_text)
                .setNegativeButton(R.string.common_0011, View.OnClickListener { saveMeasureEEGTimeValue() })
                .setPositiveButton(R.string.common_0012, View.OnClickListener { }).show()
    }

    fun startiSyncWaveRegist(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mISyncWaveManageFragment = ISyncWaveManageFragment()
        fragmentManager.beginTransaction().remove(this@OptionEEGTimeSettingFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveManageFragment)
        fragmentTransaction.commit()
    }

    fun startiSyncWaveUpdate(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mISyncWaveUpgradeFragment = ISyncWaveUpgradeFragment()
        fragmentManager.beginTransaction().remove(this@OptionEEGTimeSettingFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mISyncWaveUpgradeFragment)
        fragmentTransaction.commit()
    }

    fun startiSyncFilterSetting(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingFilterFragment = SettingFilterFragment()
        fragmentManager.beginTransaction().remove(this@OptionEEGTimeSettingFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, settingFilterFragment)
        fragmentTransaction.commit()
    }

    companion object {
        private val TAG = OptionEEGTimeSettingFragment::class.java.simpleName
    }
}