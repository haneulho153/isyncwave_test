package com.imedisync.isyncwave.view.main.selectPatientType

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.databinding.FragmentSelectPatientTypeBinding
import com.imedisync.isyncwave.view.patientMenu.createPatientAccount.CreatePatientAccountFragment
import com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient.SearchMeasurePatientFragment
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.resultMenu.localChartList.LocalChartListFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment

class SelectPatientTypeFragment : BaseFragment(), ObserverListener {
    var binding: FragmentSelectPatientTypeBinding? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_select_patient_type, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    private fun init() {
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        Global.currentTab = Global.Tab.MY
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, resources.getString(R.string.main_info_eeg_text), null)
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_setting_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
    }

    fun startNewPatientFragment(view: View?) {
        val createPatientAccount = CreatePatientAccountFragment()
        val bundle = Bundle()
        bundle.putString(Constants.LOAD_FRAGMENT, this.javaClass.simpleName)
        createPatientAccount.arguments = bundle
        val fragmentManager = requireActivity()!!.supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, createPatientAccount)
        fragmentTransaction.commit()
    }

    fun startSearchPatientFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val searchMeasurePatientFragment = SearchMeasurePatientFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, searchMeasurePatientFragment, "searchMeasurePatientFragment")
        fragmentTransaction.commit()
    }

    fun startLowDataFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val localChartListFragment = LocalChartListFragment()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, localChartListFragment)
        fragmentTransaction.commit()
    }

    fun menuDown(view: View?) {
        MainActivity.menuDown(requireContext())
    }

    override fun update(objects: Array<Any>) {
        if (isAdded) {
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            val mSettingResultListFragment = SettingResultListFragment()
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.add(R.id.mainContent_layout, mSettingResultListFragment)
            fragmentTransaction.commitAllowingStateLoss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        publisher?.delete(this)
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }
}