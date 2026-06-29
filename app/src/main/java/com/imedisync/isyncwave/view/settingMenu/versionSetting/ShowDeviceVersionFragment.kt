package com.imedisync.isyncwave.view.settingMenu.versionSetting

import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.network.NetworkConstants.ISYNC_API_SERVER_ADDRESS
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.iSyncMeUtil
import com.imedisync.isyncwave.databinding.FragmentShowDeviceVersionBinding
import com.imedisync.isyncwave.model.login.DeviceVersionModel
import com.imedisync.isyncwave.view.login.UserStartActivity

class ShowDeviceVersionFragment : BaseFragment(), ShowDeviceVersionContract.View {
    private var mBinding: FragmentShowDeviceVersionBinding? = null
    private var presenter: ShowDeviceVersionContract.Presenter? = null

    val URL_CLICK_INTERVAL: Long = 1500
    private var mLastClickTime: Long = 0
    private var mLastClickCount: Int = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_show_device_version, container, false)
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
                null, getString(R.string.isync_setting_service_app_version_text), null)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mBinding!!.titleBarLayout.setBackButtonImage()
        presenter = ShowDeviceVersionPresenter(requireContext(), this)
        mBinding!!.appInfoCurrentVersionTextView.text = CommonUtil.versionName
        presenter!!.requestVersionUpdate()


        showServerURLButtonClickTimer()
    }

    private fun showServerURLButtonClickTimer() {

        if(!ISYNC_API_SERVER_ADDRESS.contains("wave")) {
            mBinding!!.serverInfoLayout.visibility = View.VISIBLE

            if(ISYNC_API_SERVER_ADDRESS.contains("temp-api"))
                mBinding!!.currentServerDetailInfo.setText("Develop API Server")
            else
                mBinding!!.currentServerDetailInfo.setText("Stage API Server")
        }
    }

    override fun responseVersionUpdate(deviceVersionModel: DeviceVersionModel?) {
        if (deviceVersionModel!!.isSuccess) {
            val curVersion = deviceVersionModel.data?.curVersion?.toIntOrNull() ?: return
            val appVersion = CommonUtil.versionCode
            mBinding!!.appInfoLatestVersionTextView.text = deviceVersionModel.data.curVersionName

            if (appVersion < curVersion) {
                mBinding!!.appInfoUpdateButtonTextView.setOnClickListener {
                    if (deviceVersionModel.data.curVersion!!.toInt() > CommonUtil.versionCode) {
                        NPMobileAlertDialog.Builder(activity)
                            .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.dialog_alert, null))
                            .setTitle(R.string.setting_version_update_text)
                            .setMessage(R.string.wave_update_message)
                            .setPositiveButton(R.string.common_0001, View.OnClickListener {
                                CommonUtil.goPlayStore(activity, requireActivity().packageName)
                                requireActivity().finishAffinity()
                            })
                            .setNegativeButton(R.string.common_0002, View.OnClickListener { })
                            .setCancelable(false)
                            .show()
                    } else {
                        CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_version_update_text), getString(R.string.wave_update_cur_message))
                    }
                }
            } else {
                mBinding!!.appInfoUpdateButtonTextView.setText(R.string.wave_update_cur_message)
            }
        }
    }

    override fun refreshFail() {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_version_update_text), getString(R.string.server_error))
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_version_update_text), getString(R.string.server_error))
    }

    override fun setmPresenter(mPresenter: ShowDeviceVersionContract.Presenter?) {}

    companion object {
        private val TAG = ShowDeviceVersionFragment::class.java.simpleName
    }
}