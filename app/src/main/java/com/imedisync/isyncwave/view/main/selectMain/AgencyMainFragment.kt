package com.imedisync.isyncwave.view.main.selectMain

import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageInfo
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.fasterxml.jackson.databind.util.ClassUtil.getPackageName
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.iSyncConvert
import com.imedisync.isyncwave.databinding.FragmentAgencyMainBinding
import com.imedisync.isyncwave.signal.device.ScannedWaveDeviceManager
import com.imedisync.isyncwave.view.agencyTablet.infoViewUserAccount.InfoViewUserAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient.SearchTherapyPatientFragment
import com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount.SettingPatientAccountFragment
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment
import com.imedisync.isyncwave.view.settingMenu.SettingMainFragment


class AgencyMainFragment : BaseFragment(), ObserverListener, iSyncConvert.OniSynConvertListener {
    var binding: FragmentAgencyMainBinding? = null
    private var mWaitingDialog: AlertDialog? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_agency_main, container, false)
        binding!!.setActivity(this)
        init()
        return binding!!.getRoot()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    private fun init() {
        Global.currentTab = Global.Tab.MY
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
        binding?.run {

            textViewVersion.text =  "version : "+CommonUtil.versionName+"("+ CommonUtil.versionCode +")"
        }

    }

    fun userChange(view: View?) {
        starMyInfoManageFragment()
    }

    fun moveSelectPatient(view: View?) {

//        val fragmentManager = requireActivity().supportFragmentManager
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        val searchMeasurePatientFragment = SearchMeasurePatientFragment()
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.add(R.id.mainContent_layout, searchMeasurePatientFragment, "searchMeasurePatientFragment")
//        fragmentTransaction.commit()

        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        startActivity(intent)

        val scannedManager = ScannedWaveDeviceManager.sharedScannedDevice
        scannedManager.tryAutoConnectWithLastDevice()
    }

    private fun starMyInfoManageFragment() {
        val mInfoViewUserAccountFragment = InfoViewUserAccountFragment()
        val bundle = Bundle()
        bundle.putString(Constants.USER_EMAIL, SharedPreferencesUtil.adminUUID)
        mInfoViewUserAccountFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.add(R.id.mainContent_layout, mInfoViewUserAccountFragment, null)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()

    }

    fun moveSearchPatientTherapyFragment(view: View?) {
//        val searchPatientAccountFragment = SearchTherapyPatientFragment()
//        val fragmentManager = requireActivity().supportFragmentManager
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.replace(R.id.mainContent_layout, searchPatientAccountFragment)
//        fragmentTransaction.commit()
        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.PBM_MODE)
        intent.putExtra(Constants.EXTRAS_PATIENT_UUID, "0000001")
        startActivity(intent)


    }

    fun movePatientAccountFragment(mView: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingPatientAccountFragment = SettingPatientAccountFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, settingPatientAccountFragment)
        fragmentTransaction.commit()
    }

    fun moveResultListFragment(mView: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mSettingResultListFragment = SettingResultListFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mSettingResultListFragment)
        fragmentTransaction.commit()
    }

    fun moveSettingMain(mView: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mSettingMainFragment = SettingMainFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, mSettingMainFragment)
        fragmentTransaction.commit()
    }

    fun menuDown(view: View?) {
        MainActivity.menuDown(requireContext())
    }


    override fun update(objects: Array<Any>) {
        if (isAdded) {
            var observerPatten = arrayOf(objects)
            var observerUpdate = observerPatten[0][0]

            if (observerUpdate.equals(Constants.LIST_TYPE_THERAPY)) {
                val searchPatientAccountFragment = SearchTherapyPatientFragment()
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                fragmentTransaction.addToBackStack(null)
                fragmentTransaction.replace(R.id.mainContent_layout, searchPatientAccountFragment)
                fragmentTransaction.commit()
            }else {
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                val mSettingResultListFragment = SettingResultListFragment()
                fragmentTransaction.addToBackStack(null)
                fragmentTransaction.add(R.id.mainContent_layout, mSettingResultListFragment)
                fragmentTransaction.commitAllowingStateLoss()
            }
        }
    }



    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        publisher?.delete(this)
    }

    override fun onItemConvertEdfDoneEvent(mode: Int, name: String) {
        TODO("Not yet implemented")
    }

    override fun onItemConvertDoneEvent(mode: Int) {
        TODO("Not yet implemented")
    }

    override fun onItemConvertFail(mode: Int) {
        TODO("Not yet implemented")
    }

    override fun onItemAllDelete() {
        TODO("Not yet implemented")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("AgencyMainFragment", "onDestroy")

    }
}