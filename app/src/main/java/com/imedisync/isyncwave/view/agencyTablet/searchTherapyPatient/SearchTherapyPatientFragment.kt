package com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSearchPatientAccountBinding
import com.imedisync.isyncwave.model.patient.PatientListModel
import com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient.adpater.SearchTherapyPatientAdapter
import com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient.adpater.SearchTherapyPatientAdapter.OnListClickListener
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.settingMenu.guideVideo.MeasureGuideFragment
import java.net.URLEncoder

class SearchTherapyPatientFragment() : Fragment(), SearchTherapyPatientContract.View, OnListClickListener {
    //therapy, measuer
    var binding: FragmentSearchPatientAccountBinding? = null
    var searchPatientAdapter: SearchTherapyPatientAdapter? = null
    var presenter: SearchTherapyPatientContract.Presenter? = null
    var listPopupWindow: ListPopupWindow? = null
    var loadActivity: String? = null
    private var totalCount = 0
    private var page = 0
    private var totalListCount = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_search_patient_account, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        val context = context ?: return

        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.patient_search_title), null)
        binding!!.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(context, R.drawable.tablet_create_user_title_icon))
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(context, R.color.title_bar_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        presenter = SearchTherapyPatientPresenter(context, this)
        listPopupWindow = listPopupView()

        binding!!.titleLastCheck.text = getString(R.string.item_list_patient_search_last_check_therapy_title)
        binding!!.titleButtonCheck.text = getString(R.string.threapy_title)
        searchPatientAdapter = SearchTherapyPatientAdapter(context, this)
        binding!!.searchList.layoutManager = LinearLayoutManager(context)
        binding!!.searchList.adapter = searchPatientAdapter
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

                if (lastVisible >= ((page + 1) * 10) - 3 && page < totalCount) {
                    var searchText = binding!!.searchText.text.toString()
                    if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding!!.searchText.text.toString().trim { it <= ' ' }.length == 8) {
                        val year = searchText.substring(0, 4)
                        val month = searchText.substring(4, 6)
                        val date = searchText.substring(6, 8)
                        searchText = "$year-$month-$date"
                    }
                    page = page + 1
                    presenter!!.requestSearchTherapyPatientAccount(page, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.CHART_NO, searchText)
                }
            }
        })
        presenter!!.requestSearchTherapyPatientAccount(0, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.CHART_NO, binding!!.searchText.text.toString())
    }

    private fun listPopupView() : ListPopupWindow {
        var list = ListPopupWindow(requireContext())
        list!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
        list!!.height = 400
        list!!.anchorView = binding!!.spinnerLayout
        list!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
        list!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_text, resources.getStringArray(R.array.dropdown_search_user)))
        list!!.isModal = true
        list!!.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        list!!.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, i, l ->
            binding!!.spinnerText.text = resources.getStringArray(R.array.dropdown_search_user).get(i).toString()
            list!!.dismiss()
            if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) {
                binding!!.searchText.hint = "YYYYMMDD"
            } else {
                binding!!.searchText.hint = ""
            }
        })

        return list
    }

    fun startTherapy(uuid: String?) {
        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.PBM_MODE)
        intent.putExtra(Constants.EXTRAS_PATIENT_UUID, uuid)
        startActivity(intent)
    }

    fun confirm(view: View?) {
        val context = context ?: return
        if (binding!!.spinnerText.text.toString() == getString(R.string.isync_userlist_select_all) && binding!!.searchText.text.toString().length != 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_search_message))
            return
        }
        page = 0
        dropdownKeyboardStatus(context, view)
        searchPatientAdapter!!.clear()
        var searchText = binding!!.searchText.text.toString()
        if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding!!.searchText.text.toString().trim { it <= ' ' }.length == 8) {
            val year = searchText.substring(0, 4)
            val month = searchText.substring(4, 6)
            val date = searchText.substring(6, 8)
            searchText = "$year-$month-$date"
        }else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding!!.searchText.text.toString().trim { it <= ' ' }.length == 6) {
            val year = searchText.substring(0, 4)
            val month = searchText.substring(4, 6)
            searchText = "$year-$month"
        }else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding!!.searchText.text.toString().trim { it <= ' ' }.length == 5) {
            val year = searchText.substring(0, 4)
            val month = String.format("%02d", searchText.substring(4, 5).toInt())
            searchText = "$year-$month"
        }
        presenter!!.requestSearchTherapyPatientAccount(0, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.CHART_NO,
            URLEncoder.encode(searchText, "UTF-8"))
    }

    fun startGuideVideo() {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mMeasureGuideFragment = MeasureGuideFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.PBM_MODE)
        mMeasureGuideFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, mMeasureGuideFragment)
        fragmentTransaction.commit()
    }

    fun showSpinner(view: View?) {
        val context = context ?: return

        dropdownKeyboardStatus(context, view)

        Handler().postDelayed({
            if (listPopupWindow != null) {
                listPopupWindow!!.show()
            }
        },300)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseSearchMeasurePatientAccount(patientListModel: PatientListModel?) {
        if(isAdded){
            if (patientListModel!!.isSuccess) {
                binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), patientListModel.data!!.totalElements)
                if(patientListModel.data!!.totalElements == 0) {
                    binding!!.emptyView.visibility = View.VISIBLE
                }else {
                    if(page==0) searchPatientAdapter!!.clear()
                    binding!!.emptyView.visibility = View.GONE
                    totalCount = patientListModel.data!!.totalPages
                    totalListCount = patientListModel.data!!.totalElements
                    searchPatientAdapter!!.addItem(patientListModel.data!!.content!!)
                    binding!!.searchList.visibility = View.VISIBLE
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), patientListModel.message)
            }
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SearchTherapyPatientContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun keyboardHide(view: View?) {
        val context = context ?: return

        dropdownKeyboardStatus(context, view)
    }

    override fun onListClicked(mPosition: PatientListModel.Content?) {
        startTherapy(mPosition?.uuid!!)
        //        startGuideVideo();
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): SearchTherapyPatientFragment {
            val fragment = SearchTherapyPatientFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}