package com.imedisync.isyncwave.view.resultMenu.therapyResultList

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSettingTherapyResultListBinding
import com.imedisync.isyncwave.model.pbm.TherapyDataModel
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfChartFragment
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.resultMenu.therapyResultList.adapter.SettingTherapyListAdapter
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment
import com.imedisync.isyncwave.view.therapyMenu.therapyDialog.TherapyViewDialog
import java.text.SimpleDateFormat
import java.util.*

/**
 * 결과관리 >> 광신경치료(PBM)
 */
class SettingTherapyListFragment : BaseFragment(), SettingTherapyListAdapter.OnListClickListener, SettingTherapyListContract.View {
    private var binding: FragmentSettingTherapyResultListBinding? = null
    private var settingResultListAdapter: SettingTherapyListAdapter? = null
    private var dialog: DatePickerDialog? = null
    var presenter: SettingTherapyListContract.Presenter? = null

    private val yearFormat = "yyyy"
    private val monthFormat = "MM"
    private val dayFormat = "dd"

    private val dateFormat = "yyyy-MM-dd HH:mm:ss"
    private val viewTextFormat = "yyyy/MM/dd"

    private var page = 0
    private var totalCount = 0
    private var totalListCount = 0
    private var therapyViewDialog: TherapyViewDialog? = null

    private lateinit var utcStartDate : String
    private lateinit var utcEndDate : String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_therapy_result_list, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        presenter = SettingTherapyListPresenter(requireContext(), this)

        utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
        utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "START")

        binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
        binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)

        settingResultListAdapter = SettingTherapyListAdapter(context, this)
        binding!!.searchList.layoutManager = LinearLayoutManager(context)
        binding!!.searchList.adapter = settingResultListAdapter
        binding!!.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= totalListCount-2 ) binding!!.recyclerBottomView.visibility = View.GONE
                else binding!!.recyclerBottomView.visibility = View.VISIBLE

                if (lastVisible >= (page + 1) * 10 - 3 && page < totalCount) {
                    page = page + 1
                    presenter!!.requestResultAllUserList(page, utcStartDate, utcEndDate)
                }
            }
        })
        presenter!!.requestResultAllUserList(0, utcStartDate, utcEndDate)
    }

    fun search(view: View?) {
        page = 0

        var startString= CommonUtil.changeUTCDateText(dateFormat, "yyyyMMdd", utcStartDate)
        var endString= CommonUtil.changeUTCDateText(dateFormat, "yyyyMMdd", utcEndDate)

        if((Integer.parseInt(startString)+1) > Integer.parseInt(endString)){

            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_date_error))
        }else{
            dropdownKeyboardStatus(requireContext(), view)
            settingResultListAdapter!!.clear()

            presenter!!.requestResultAllUserList(page,utcStartDate,utcEndDate)
        }
    }

    private fun getTodayDate(format: String, date: Date): Int {
        return SimpleDateFormat(format).format(date).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private val startListener = OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
        val searchCalendar = Calendar.getInstance()
        searchCalendar.set(Calendar.YEAR, year)
        searchCalendar.set(Calendar.MONTH, monthOfYear)
        searchCalendar.set(Calendar.DATE, dayOfMonth)

        utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")
        binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
        utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

    }
    private val endListener = OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
        val searchCalendar = Calendar.getInstance()
        searchCalendar.set(Calendar.YEAR, year)
        searchCalendar.set(Calendar.MONTH, monthOfYear)
        searchCalendar.set(Calendar.DATE, dayOfMonth)

        utcEndDate = CommonUtil.changeSelectUTCDate(dateFormat, searchCalendar.time, "END")
        binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
    }

    override fun onDetailIconClick(mPosition: Int) {
        presenter!!.requestResultTherapyList(SharedPreferencesUtil.subDoctorUID, Integer.parseInt(settingResultListAdapter!!.getItemCareId(mPosition)))
        //        ResultAnalysisPageFragment resultAnalysisPageFragment = new ResultAnalysisPageFragment();
//
//        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//
//        Bundle bundle = new Bundle();
//        bundle.putString(Constants.EXTRAS_PATIENT_CARE_ID, settingResultListAdapter.getItemCareId(mPosition));
//        resultAnalysisPageFragment.setArguments(bundle);
//
//        fragmentTransaction.addToBackStack(null);
//        fragmentTransaction.add(R.id.mainContent_layout, resultAnalysisPageFragment);
//        fragmentTransaction.commit();
    }

    fun startDateDialog(view: View?) {
        dialog = DatePickerDialog(requireActivity(), startListener, CommonUtil.changeUTCDateText(dateFormat, yearFormat, utcStartDate).toInt(),
                CommonUtil.changeUTCDateText(dateFormat, monthFormat, utcStartDate).toInt()-1, CommonUtil.changeUTCDateText(dateFormat, dayFormat, utcStartDate).toInt()+1)
        dialog!!.show()
    }

    fun endDateDialog(view: View?) {
        dialog = DatePickerDialog(requireActivity(), endListener, CommonUtil.changeUTCDateText(dateFormat, yearFormat, utcEndDate).toInt(),
                CommonUtil.changeUTCDateText(dateFormat, monthFormat, utcEndDate).toInt()-1, CommonUtil.changeUTCDateText(dateFormat, dayFormat, utcEndDate).toInt())
        dialog!!.show()
    }

    fun getAfterWeek(view: View) {

        page = 0
        settingResultListAdapter!!.clear()

        val searchCalendar = Calendar.getInstance()

        if(view.id == R.id.today){
            utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "START")

            binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)

        }else if (view.id == R.id.after_week) {
            searchCalendar.add(Calendar.DATE, -7)

            utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")

            binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)

            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        }else if (view.id == R.id.after_month) {
            searchCalendar.add(Calendar.MONTH, -1)
            utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")

            binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        }else if (view.id == R.id.after_three_month) {
            searchCalendar.add(Calendar.MONTH, -3)
            utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")
            binding!!.spinnerEndDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text = CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        }
        presenter!!.requestResultAllUserList(0, utcStartDate, utcEndDate)
    }

    override fun onEEGIconClick(cardId: String?, position: Int) {
        val edfChartFragment = ReplayEdfChartFragment()
        val bundle = Bundle()
        bundle.putBoolean("EEG_TEXT_MODE", false)
        bundle.putInt(Constants.EXTRAS_PATIENT_CARE_ID, Integer.parseInt(cardId))
        bundle.putString(Constants.MEASURE_DATE, settingResultListAdapter!!.getMeasureDate(position))
        bundle.putString(Constants.PATIENT_NAME, settingResultListAdapter!!.getPatientName(position))
        edfChartFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack("tag")
        fragmentTransaction.add(R.id.mainContent_layout, edfChartFragment)
        fragmentTransaction.commit()
    }

    override fun onErrorMessageView(position: Int) {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), settingResultListAdapter!!.getItemErrorMessage(position))
    }

    override fun onClickImpedanceView(mCareId: String?) {}
    override fun onResume() {
        super.onResume()
    }

    override fun errorView(resultCode: Int, resultMessage: String?) {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_result_list_title), resultMessage)
    }

    override fun responseResultAllUserList(mResultList: SettingResultListModel?) {
        if (mResultList!!.isSuccess) {
            if (isAdded && isVisible) {
                totalCount = mResultList.data!!.totalPages
                totalListCount = mResultList.data!!.totalElements
                if (mResultList.data!!.content!!.size == 0 && mResultList.data!!.totalElements == 0) {
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_count_information), mResultList.data!!.totalElements)
                    binding!!.searchList.visibility = View.GONE
                    binding!!.emptyView.visibility = View.VISIBLE
                } else {
                    if (page==0) settingResultListAdapter!!.clear()
                    mResultList.data!!.content?.let { settingResultListAdapter!!.addItem(it) }
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_count_information), settingResultListAdapter!!.itemCount)
                    binding!!.emptyView.visibility = View.GONE
                    binding!!.searchList.visibility = View.VISIBLE
                }
            }
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), mResultList.message)
        }
    }

    override fun responseResultTherapyList(therapyDataModel: TherapyDataModel?) {
        if (therapyDataModel!!.isSuccess) {
            if (therapyViewDialog == null || therapyViewDialog?.isShowing == false){
                therapyViewDialog = TherapyViewDialog(requireContext(), therapyDataModel)
                therapyViewDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
                therapyViewDialog!!.show()
            }
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), therapyDataModel.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    fun moveSettingResultListFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingFilterFragment = SettingResultListFragment()
        fragmentManager.beginTransaction().remove(this@SettingTherapyListFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, settingFilterFragment)
        fragmentTransaction.commit()
    }

    override fun setmPresenter(mPresenter: SettingTherapyListContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    companion object {
        fun newInstance(): SettingTherapyListFragment {
            val fragment = SettingTherapyListFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}