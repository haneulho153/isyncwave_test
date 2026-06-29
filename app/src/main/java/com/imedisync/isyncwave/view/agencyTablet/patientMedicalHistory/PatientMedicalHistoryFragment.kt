package com.imedisync.isyncwave.view.agencyTablet.patientMedicalHistory

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentPatientMedicalHistoryBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.view.agencyTablet.patientMedicalHistory.adapter.PatientMedicalHistoryAdapter
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfChartFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.ResultAnalysisPageFragment
import com.imedisync.isyncwave.view.therapyMenu.therapyDialog.TherapyViewDialog

class PatientMedicalHistoryFragment : Fragment(), PatientMedicalHistoryContract.View, PatientMedicalHistoryAdapter.OnListClickListener {
    private lateinit var binding: FragmentPatientMedicalHistoryBinding
    private var patientMedicalHistoryAdapter: PatientMedicalHistoryAdapter? = null
    private lateinit var presenter: PatientMedicalHistoryContract.Presenter
    private var therapyViewDialog: TherapyViewDialog? = null
    private var mPatientUuid: String? = null
    private var mPatientName: String? = null
    private var page = 0
    private var totalCount = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_patient_medical_history, container, false)
        binding.setFragment(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        mPatientUuid = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)
        mPatientName = arguments?.getString(Constants.EXTRAS_PATIENT_NAME)
        presenter = PatientMedicalHistoryPresenter(requireContext(), this)
        binding.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, String.format(resources.getString(R.string.patient_medical_history_digital_title), mPatientName), null)
        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_patient_setting_title))
        binding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        binding.titleBarLayout.setTitleBarBackLayoutListener(activity)
        patientMedicalHistoryAdapter = PatientMedicalHistoryAdapter(context, this)
        binding.searchList.layoutManager = LinearLayoutManager(context)
        binding.searchList.adapter = patientMedicalHistoryAdapter
        binding.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= (page + 1) * 10 - 3 && page < totalCount) {
                    page = page + 1
                    presenter.requestPatientMedicalHistoryUserList(page, mPatientUuid)
                }
            }
        })
        presenter.requestPatientMedicalHistoryUserList(0, mPatientUuid)
    }

    fun nextPage(view: View?) {}
    fun setLayoutParams(): LinearLayout.LayoutParams {
        val layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        layoutParams.gravity = Gravity.CENTER
        return layoutParams
    }

    //    public void selectUser(View view) {
    //        ListPopupWindow listPopupWindow = new ListPopupWindow(getContext());
    //        listPopupWindow.setWidth(350);
    //        listPopupWindow.setHeight(450);
    //        listPopupWindow.setAnchorView(binding.spinnerSelectUser);
    //        listPopupWindow.setAdapter(new ArrayAdapter<String>(getContext(), R.layout.spinner_dropdown_text, getResources().getStringArray(R.array.dropdown_setting_user)));//어댑터 연결
    //        listPopupWindow.setModal(true);
    //        listPopupWindow.setOnItemClickListener(new AdapterView.OnItemClickListener() {
    //            @Override
    //            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
    //                binding.spinnerSelectUserText.setText(getResources().getStringArray(R.array.dropdown_setting_user)[i].toString());
    //                listPopupWindow.dismiss();
    //            }
    //        });
    //        listPopupWindow.show();
    //    }
    override fun errorView(resultCode: Int, resultMessage: String?) {}
    override fun responsePatientMedicalHistoryUserList(mResultList: SettingResultListModel?) {
        if (mResultList != null) {
            totalCount = mResultList.data!!.totalElements
            binding.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_count_information), mResultList.data!!.totalElements)
            if (mResultList.data!!.content!!.size > 0) {
                patientMedicalHistoryAdapter!!.addItem(mResultList.data!!.content!!)
                binding.emptyView.visibility = View.GONE
                binding.searchList.visibility = View.VISIBLE
            }
        } else {
            CommonUtil.setErrorMessageDialog(getContext(), getString(R.string.new_patient_account_title), mResultList?.message.toString());
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: PatientMedicalHistoryContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    override fun onTherapyClicked(mPosition: Int) {
        therapyViewDialog = TherapyViewDialog(requireContext())
        therapyViewDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
        therapyViewDialog!!.show()
    }

    override fun onDetailResultClicked(mPosition: Int) {
        val resultAnalysisPageFragment = ResultAnalysisPageFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_CARE_ID, patientMedicalHistoryAdapter!!.getItemCareId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_REQUEST_ID, patientMedicalHistoryAdapter!!.getRequestId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_HRV_REQUEST_ID, patientMedicalHistoryAdapter!!.getItemHrvRequestId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_CARE_DATE, patientMedicalHistoryAdapter!!.getItemCareDate(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, patientMedicalHistoryAdapter!!.getItemUuid(mPosition))

        resultAnalysisPageFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, resultAnalysisPageFragment)
        fragmentTransaction.commit()
    }

    override fun onSimpleResultClicked(careId: String?, mPosition: Int) {
        val edfChartFragment = ReplayEdfChartFragment()
        val bundle = Bundle()
        bundle.putBoolean("EEG_TEXT_MODE", false)
        bundle.putInt(Constants.EXTRAS_PATIENT_CARE_ID, careId!!.toInt())
        bundle.putString(Constants.MEASURE_DATE, patientMedicalHistoryAdapter!!.getMeasureDate(mPosition))
        bundle.putString(Constants.PATIENT_NAME, patientMedicalHistoryAdapter!!.getPatientName(mPosition))
        edfChartFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack("tag")
        fragmentTransaction.add(R.id.mainContent_layout, edfChartFragment)
        fragmentTransaction.commit()
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): PatientMedicalHistoryFragment {
            val fragment = PatientMedicalHistoryFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}