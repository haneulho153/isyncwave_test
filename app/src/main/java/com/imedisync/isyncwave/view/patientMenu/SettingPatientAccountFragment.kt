package com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import android.widget.TextView.OnEditorActionListener
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSettingPatientAccountBinding
import com.imedisync.isyncwave.model.patient.PatientListModel
import com.imedisync.isyncwave.view.patientMenu.createPatientAccount.CreatePatientAccountFragment
import com.imedisync.isyncwave.view.patientMenu.cardInfoPatientAccount.PatientCardFragment
import com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount.adpater.SettingPatientAccountAdapter
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import java.net.URLEncoder

class SettingPatientAccountFragment() : BaseFragment(), SettingPatientAccountAdapter.OnListClickListener, SettingPatientAccountContract.View, ObserverListener {
    private var binding: FragmentSettingPatientAccountBinding? = null
    private var settingUserAccountAdapter: SettingPatientAccountAdapter? = null
    var listPopupWindow: ListPopupWindow? = null
    private var presenter: SettingPatientAccountContract.Presenter? = null
    private var totalCount = 0
    private var totalListCount = 0

    private var page = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_patient_account, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        AndroidInputWidget.assistActivity(requireActivity(), binding!!.constraintLayout, 100)
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
        binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), 0)
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.home_tab_patient_managemnet_text), null)
        binding!!.titleBarLayout.setTitleIcon(ContextCompat.getDrawable((context)!!, R.drawable.ic_patient_setting_title))
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor((context)!!, R.color.title_bar_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        presenter = SettingPatientAccountPresenter((context)!!, this)
        listPopupWindow = ListPopupWindow((context)!!)
        listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
        listPopupWindow!!.height = 400
        listPopupWindow!!.anchorView = binding!!.spinnerLayout
        listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable((context)!!, R.drawable.selector_list_bottom_grey_bg))
        listPopupWindow!!.setAdapter(ArrayAdapter((context)!!, R.layout.spinner_dropdown_text, resources.getStringArray(R.array.dropdown_search_user)))
        listPopupWindow!!.isModal = true
        listPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        listPopupWindow!!.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, i, l ->
            binding!!.spinnerText.text = resources.getStringArray(R.array.dropdown_search_user).get(i).toString()
            listPopupWindow!!.dismiss()
            if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) {
                binding!!.searchText.hint = "YYYYMMDD"
            } else {
                binding!!.searchText.hint = ""
            }
        })
        binding!!.searchText.onFocusChangeListener = object : OnFocusChangeListener {
            override fun onFocusChange(view: View, b: Boolean) {
                if (b) binding!!.searchTextBackground.setBackgroundResource(R.drawable.selector_focus_edittext) else binding!!.searchTextBackground.setBackgroundResource(R.drawable.selector_center_grey_10_button)
            }
        }
        settingUserAccountAdapter = SettingPatientAccountAdapter(context, this)
        binding!!.searchList.layoutManager = LinearLayoutManager(context)
        binding!!.searchList.adapter = settingUserAccountAdapter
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
                    page = page + 1
                    var searchText = binding!!.searchText.text.toString()
                    if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding!!.searchText.text.toString().trim { it <= ' ' }.length == 8) {
                        val year = searchText.substring(0, 4)
                        val month = searchText.substring(4, 6)
                        val date = searchText.substring(6, 8)
                        searchText = "$year-$month-$date"
                    }
                    presenter!!.requestSettingPatientAccount(page, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.NAME, searchText)
                }
            }
        })
        binding!!.searchText.setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                confirm(view)
                return@OnEditorActionListener true
            }
            false
        })
        presenter!!.requestSettingPatientAccount(0, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.NAME
                , binding!!.searchText.text.toString())
    }

    fun confirm(view: View?) {
        if (isVisible) {
            if(binding!!.spinnerText.text.toString() == getString(R.string.isync_userlist_select_all) && binding!!.searchText.text.toString().length != 0){
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_search_message))
            }else{
                page = 0
                dropdownKeyboardStatus((context)!!, view)
                settingUserAccountAdapter!!.clear()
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

                presenter!!.requestSettingPatientAccount(0, if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding!!.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH else if ((binding!!.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE else Constants.NAME
                        , URLEncoder.encode(searchText, "UTF-8"))
            }
        }
    }

    fun addPatient(view: View?) {
        val createPatientAccountFragment = CreatePatientAccountFragment()
        val bundle = Bundle()
        bundle.putString(Constants.LOAD_FRAGMENT, Constants.SETTING_PATIENT)
        createPatientAccountFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, createPatientAccountFragment)
        fragmentTransaction.commit()
    }

    fun keyboardHide(view: View?) {
        dropdownKeyboardStatus((context)!!, view)
    }

    fun showSpinner(view: View?) {
        dropdownKeyboardStatus((context)!!, view)

        Handler().postDelayed({
            listPopupWindow!!.show()
        }, 300)
    }

    override fun onEditPatientClicked(content: PatientListModel.Content?) {
        if (CommonUtil.getClick(view)) {
            val patientCardFragment = PatientCardFragment()
            val bundle = Bundle()
            bundle.putString(Constants.EXTRAS_PATIENT_UUID, content!!.uuid)
            bundle.putString(Constants.EXTRAS_DOCTOR_UID, content!!.uid)
            patientCardFragment.arguments = bundle
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.replace(R.id.mainContent_layout, patientCardFragment)
            fragmentTransaction.commit()
        }
    }

    override fun onResume() {
        super.onResume()
        page = 0
        binding!!.searchText.setText("")
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseSettingPatientAccount(patientListModel: PatientListModel?) {
        if (isVisible) {
            if (patientListModel!!.isSuccess) {
                if (patientListModel.data!!.content!!.size == 0 && patientListModel.data!!.totalElements == 0) {
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), patientListModel.data!!.totalElements)
                    binding!!.searchList.visibility = View.GONE
                    binding!!.emptyView.visibility = View.VISIBLE
                } else {
                    if (page == 0) settingUserAccountAdapter!!.clear()
                    totalCount = patientListModel.data!!.totalPages
                    totalListCount = patientListModel.data!!.totalElements
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), patientListModel.data!!.totalElements)
                    patientListModel.data!!.content?.let { settingUserAccountAdapter!!.addItem(it) }
                    binding!!.searchList.visibility = View.VISIBLE
                    binding!!.emptyView.visibility = View.GONE
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.new_patient_account_title), patientListModel.message)
            }
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SettingPatientAccountContract.Presenter?) {}
    override fun update(objects: Array<Any>) {
        confirm(view)
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    companion object {
        fun newInstance(): SettingPatientAccountFragment {
            val fragment = SettingPatientAccountFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}