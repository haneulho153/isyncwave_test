package com.imedisync.isyncwave.view.settingMenu.guideVideo

import android.content.Context
import android.content.Intent
import android.os.Bundle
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
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Mp4Download
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.iSyncMeUtil
import com.imedisync.isyncwave.databinding.FragmentGuideVideoBinding
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.SettingUserAccountFragment
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient.SearchMeasurePatientFragment
import java.io.File
import java.util.*

class MeasureGuideFragment : BaseFragment(), MeasureGuideContract.View,
    MainActivity.onKeyBackPressedListener, Mp4Download.FileDownLoad {
    var presenter: MeasureGuideContract.Presenter? = null
    private var mBinding: FragmentGuideVideoBinding? = null
    private var mBleScanEnterMode: String? = Constants.EEG_MODE
    private var guideFilePath: String? = null
    lateinit var dialog: NPMobileAlertDialog.Builder
    private val ble = BLEAdapter.sharedInstance()
    private var mWaitingDialog: NPMobileAlertDialog.Builder? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_guide_video, container, false)
        mBinding!!.setFragment(this)
        (context as MainActivity?)!!.setOnKeyBackPressedListener(this)
        presenter = MeasureGuidePresenter(requireContext(), this)
        presenter!!.requestUserGuideLink()
        mBinding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE, null, resources.getString(R.string.measure_guide_fragment), null)
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        mBinding!!.titleBarLayout.setTitleBarBackLayoutListener(getActivity());
        mBinding!!.titleBarLayout.setBackButtonImage()
        try {
            val bundle = this.arguments
            mBleScanEnterMode = bundle!!.getString(Constants.BLE_SCAN_ENTER_MODE)
        } catch (e: NullPointerException) {
        }


        if (mBleScanEnterMode.equals(Constants.GUIDE_MODE)) {
            mBinding!!.createNewPatientNextButton.visibility = View.GONE
        }

        displayAlert()

        mBinding!!.createNewPatientNextButton.text = when (mBleScanEnterMode) {
            Constants.EEG_MODE -> getString(R.string.measure_title)
            Constants.PBM_MODE -> getString(R.string.start_therapy_text)
            else -> getString(R.string.common_0001)
        }

        mBinding!!.createNewPatientNextButton.setOnClickListener { if (!dialog.isShowing) dialog.show() }

        mWaitingDialog = NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_edf_upload_popup, null))

        return mBinding!!.getRoot()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVideoView()
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
        stopVideoView()
    }

    override fun onBackPressed() {
        stopVideoView()
        requireActivity().supportFragmentManager.beginTransaction()
            .remove(this@MeasureGuideFragment).commit()
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
        (context as MainActivity?)!!.onBackPressed()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    protected fun prepareVideoViewVideo() {
        mBinding!!.screenVideoView.setVideoPath(guideFilePath)

        // Set the listener
        mBinding!!.screenVideoView.setOnPreparedListener { playVideoView() }
        if (mBleScanEnterMode != Constants.GUIDE_MODE) {
            mBinding!!.screenVideoView.setOnCompletionListener {
               if(!dialog.isShowing) dialog.show()
            }
        }
    }

    fun getRawResIdByName(resName: String?): Int {
        val pkgName = requireContext().packageName
        // Return 0 if not found.
        return resources.getIdentifier(resName, "raw", pkgName)
    }

    fun displayAlert() {
        var name =
            if (!Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") &&
                !Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) {
                SharedPreferencesUtil.measurePatientFirstName + " " + SharedPreferencesUtil.measurePatientLastName
            } else {
                SharedPreferencesUtil.measurePatientLastName + " " + SharedPreferencesUtil.measurePatientFirstName
            }

        dialog = NPMobileAlertDialog.Builder(context, false)
            .setLayoutView(View.inflate(context, R.layout.dialog_alert, null))
            .setTitle(R.string.common_0008)
            .setMessage(String.format(getString(R.string.dialog_confirm_guide_text), name))
            .setPositiveButton(R.string.common_0011, View.OnClickListener {
                startBleDeviceScanFragment(mBinding!!.screenVideoView)
            })
            .setNegativeButton(R.string.common_0012, View.OnClickListener {
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                val fragment1: SearchMeasurePatientFragment? =
                    fragmentManager.findFragmentByTag("searchMeasurePatientFragment") as SearchMeasurePatientFragment?
                if (fragment1 != null) {
                    onBackPressed()
                } else {
                    val searchMeasurePatientFragment = SearchMeasurePatientFragment()
                    fragmentManager.beginTransaction().remove(this@MeasureGuideFragment)
                        .commit()
                    fragmentTransaction.replace(
                        R.id.mainContent_layout,
                        searchMeasurePatientFragment
                    )
                    fragmentTransaction.commitAllowingStateLoss()

                    (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
                }
            })
    }

    private fun startBleDeviceScanFragment(view: View?) {
        moveConnectActivity()
    }

    private fun moveConnectActivity(){
        context ?: return
        val dialog = mWaitingDialog ?: return
        if (dialog.isShowing) dialog.dismiss()

        val intent = Intent(activity, ConnectActivity::class.java)

        if (mBleScanEnterMode == Constants.EEG_MODE) {
            intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        } else {
            intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.PBM_MODE)
        }
        startActivity(intent)
        requireActivity().onBackPressed()
    }

    protected fun playVideoView() {
        mBinding!!.screenVideoView.start()
    }

    protected fun stopVideoView() {
        mBinding!!.screenVideoView.stopPlayback()
        mBinding!!.screenVideoView.resume()
        mBinding!!.screenVideoView.setOnPreparedListener(null)
    }

    fun startManagementUser(view: View?) {
        stopVideoView()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mSettingUserAccountFragment = SettingUserAccountFragment()
        fragmentManager.beginTransaction().remove(this@MeasureGuideFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, mSettingUserAccountFragment)
        fragmentTransaction.commit()
    }

    override fun errorView(resultCode: Int, resultMessage: String?) {}
    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun responseUserGuideLink(mSettingUserGuideModel: SettingUserGuideModel?) {
        if (isAdded) {
            if (mSettingUserGuideModel!!.isSuccess) {
                //check version  // downloaded
                if (mSettingUserGuideModel.data!!.latestVersion > SharedPreferencesUtil.sharedmemoryUserGuideVersion) {
                    SharedPreferencesUtil.sharedmemoryUserGuideVersion =
                        mSettingUserGuideModel.data!!.latestVersion
                    Mp4Download(this).execute(mSettingUserGuideModel.data!!.link)
                } else if (iSyncMeUtil.checkGuideFileExisted(requireContext()) == null) {
                    Mp4Download(this).execute(mSettingUserGuideModel.data!!.link)
                } else {
                    guideFilePath = iSyncMeUtil.checkGuideFileExisted(requireContext())
                    prepareVideoViewVideo()
                }
            } else {
                CommonUtil.setErrorMessageDialog(
                    context,
                    getString(R.string.home_tab_user_management_text),
                    mSettingUserGuideModel.message
                )
            }
        }
    }

    override fun setmPresenter(mPresenter: MeasureGuideContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    override fun onDownLoadDoneEvent(fileName: File?, mPreDownloadSuccess: Boolean?) {
        Log.d("onDownLoadDoneEvent : ", "$mPreDownloadSuccess File : $fileName")
        if (mPreDownloadSuccess!!) {
            guideFilePath = fileName.toString()
        }
        prepareVideoViewVideo()
    }
}