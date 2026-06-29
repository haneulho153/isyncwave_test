package com.imedisync.isyncwave.view.bluetooth.eeg.complete

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.iSyncConvert
import com.imedisync.isyncwave.common.util.iSyncConvert.OniSynConvertListener
import com.imedisync.isyncwave.common.util.iSyncMeUtil
import com.imedisync.isyncwave.databinding.FragmentEegCompleteBinding
import com.imedisync.isyncwave.view.main.selectMain.AgencyMainFragment
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEegChartFragment
import com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient.SearchMeasurePatientFragment
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.selectPatientType.SelectPatientTypeFragment

class BleCompleteFragment : BaseFragment(), ConnectActivity.onKeyBackPressedListener, OniSynConvertListener {
    private var mBinding: FragmentEegCompleteBinding? = null
    private var mDeviceAddress: String? = null
    private var mWaveID = 0
    private var mConverData: iSyncConvert? = null
    private var mWaitingDialog: AlertDialog? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST BleCompleteFragment onCreateView:")
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_eeg_complete, container, false)
        mBinding!!.setFragment(this)
//        mDeviceAddress = requireArguments().getString(Constants.EXTRAS_DEVICE_ADDRESS)
//        mWaveID = requireArguments().getInt(Constants.EXTRAS_MEASURE_WAVE_ID)
        Global.currentSubTab = Global.SubTab.NONE
        Global.currentTab = Global.Tab.PATIENT
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mConverData = iSyncConvert(requireContext(), this)
        //        mBinding.eegEndInfoTextView.setText(String.format(getResources().getString(R.string.complete_wave_id), mWaveID));
    }

    fun startBleEEGCheckFragment(view: View?) {
        requireActivity().supportFragmentManager.popBackStack()
    }

    fun startMainFragment(view: View?) {
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        this.requireActivity().finish()
        GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(SearchMeasurePatientFragment::class.java, arrayOf())
        GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(AgencyMainFragment::class.java,  arrayOf(Constants.LIST_TYPE_TREATMENT))
        GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(SelectPatientTypeFragment::class.java,  arrayOf())

    }

    fun startEegChartFragment(view: View?) {
        mWaitingDialog = NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_upload_popup, null)).show()
        Handler().postDelayed({ mConverData!!.convertEEGData(requireContext(), iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG, 6) }, 300)
    }

    private fun ClearFragmentBackStack() {
        val fm = requireActivity().supportFragmentManager
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST BleEEGSignalTestFragment onCreateView:")
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    override fun onBackPressed() {
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        (context as ConnectActivity?)!!.finish()

    }

    override fun forcePause() {
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context as ConnectActivity).setOnKeyBackPressedListener(this)
    }

    override fun onItemConvertEdfDoneEvent(mode: Int, name: String) {
        TODO("Not yet implemented")
    }

    override fun onItemConvertDoneEvent(mode: Int) {
        mWaitingDialog!!.dismiss()
        val replayEegChartFragment = ReplayEegChartFragment()
        val bundle = Bundle()
        bundle.putBoolean("EEG_TEXT_MODE", true)
        replayEegChartFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentManager.beginTransaction().remove(this@BleCompleteFragment).commit()
        fragmentTransaction.replace(R.id.ConnectContent_layout, replayEegChartFragment)
        fragmentTransaction.commit()
    }

    override fun onItemConvertFail(mode: Int) {}
    override fun onItemAllDelete() {}
}