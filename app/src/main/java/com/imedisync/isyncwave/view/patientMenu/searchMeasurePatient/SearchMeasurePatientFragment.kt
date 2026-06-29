package com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSearchMeasurePatientAccountBinding
import com.imedisync.isyncwave.model.patient.PatientListModel
import com.imedisync.isyncwave.model.patient.PointRemainModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.product.SelectProductFragment
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount.PersonalAgreementFragment
import com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient.adapter.SearchMeasurePatientAdapter
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.SettingResultListFragment
import com.imedisync.isyncwave.view.settingMenu.guideVideo.MeasureGuideFragment
import java.net.URLEncoder
import java.util.regex.Pattern

class SearchMeasurePatientFragment() : BaseFragment(), SearchMeasurePatientContract.View, SearchMeasurePatientAdapter.OnListClickListener, ObserverListener {
    lateinit var binding: FragmentSearchMeasurePatientAccountBinding
    var searchPatientAdapter: SearchMeasurePatientAdapter? = null
    lateinit var presenter: SearchMeasurePatientContract.Presenter
    var listPopupWindow: ListPopupWindow? = null
    var loadActivity: String? = null
    private var totalCount = 0
    private var totalListCount = 0
    private var page = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_search_measure_patient_account, container, false)
        binding.setFragment(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        val context = context ?: return
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)
        binding.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.patient_search_title), null)
        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(context, R.drawable.tablet_create_user_title_icon))
        binding.titleBarLayout.setBackGround(ContextCompat.getColor(context, R.color.title_bar_background))
        binding.titleBarLayout.setTitleBarBackLayoutListener(activity)
        presenter = SearchMeasurePatientPresenter(requireContext(), this)
        listPopupWindow = ListPopupWindow(context)
        listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
        listPopupWindow!!.height = 400
        listPopupWindow!!.anchorView = binding.spinnerLayout
        listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(context, R.drawable.selector_list_bottom_grey_bg))
        listPopupWindow!!.setAdapter(ArrayAdapter(context, R.layout.spinner_dropdown_text, resources.getStringArray(R.array.dropdown_search_search)))
        listPopupWindow!!.isModal = true
        listPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        listPopupWindow!!.setOnItemClickListener { adapterView,view,i,l ->
            binding.spinnerText.text = resources.getStringArray(R.array.dropdown_search_search).get(i).toString()

            listPopupWindow!!.dismiss()

            if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) {
                binding.searchText.hint = "YYYYMMDD"
            } else {
                binding.searchText.hint = getString(R.string.input_name_hint)
            }
        }
        searchPatientAdapter = SearchMeasurePatientAdapter(context, this@SearchMeasurePatientFragment)
        binding.searchList.layoutManager = LinearLayoutManager(context)
        binding.searchList.adapter = searchPatientAdapter
        binding.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                    var searchText = binding.searchText.text.toString()
                    if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding.searchText.text.toString().trim { it <= ' ' }.length == 8) {
                        val year = searchText.substring(0, 4)
                        val month = searchText.substring(4, 6)
                        val date = searchText.substring(6, 8)
                        searchText = "$year-$month-$date"
                    }
                    presenter.requestSearchMeasurePatientAccount(page, if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO
                    else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME else if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH
                    else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE
                    else Constants.CHART_NO, searchText)
                }
            }
        })
        presenter.requestSearchMeasurePatientAccount(0, if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO
        else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME
        else if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH
        else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE
        else Constants.CHART_NO, binding.searchText.text.toString())
    }

    fun startGuideVideo() {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mMeasureGuideFragment = MeasureGuideFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        mMeasureGuideFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, mMeasureGuideFragment)
        fragmentTransaction.commit()
    }

    fun startSelectPaymentProductFragment() {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val selectProductFragment = SelectProductFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        selectProductFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, selectProductFragment)
        fragmentTransaction.commit()
    }

    private fun checkRemainPoint() {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.row_point_message)
                .setPositiveButton(R.string.common_0007, object : View.OnClickListener {
                    override fun onClick(v: View) {}
                }).show()
    }

    fun startMeasure() {
//        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//
//        BleDeviceScanFragment bleDeviceScanFragment = new BleDeviceScanFragment();
//
//        Bundle bundle = new Bundle();
//        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE);
//        bleDeviceScanFragment.setArguments(bundle);
//
//        fragmentTransaction.addToBackStack(null);
//        fragmentTransaction.add(R.id.mainContent_layout, bleDeviceScanFragment);
//        fragmentTransaction.commit();
        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        startActivity(intent)
    }

    private fun startPersonalAgreemnetFragment(mPatientUuid: String?, mPatientName: String?) {
        val mPersonalAgreementFragment = PersonalAgreementFragment()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_NAME, mPatientName)
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        bundle.putString(Constants.LOAD_FRAGMENT, this.javaClass.simpleName)
        mPersonalAgreementFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mPersonalAgreementFragment)
        fragmentTransaction.commit()
    }

    fun confirm(view: View?) {
       val context = context ?: return
        if (binding!!.spinnerText.text.toString() == getString(R.string.isync_userlist_select_all) && binding!!.searchText.text.toString().length != 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_search_message))
        } else {
            page = 0
            dropdownKeyboardStatus(context, view)
            searchPatientAdapter!!.clear()
            var searchText = binding.searchText.text.toString()
            if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding.searchText.text.toString().trim { it <= ' ' }.length == 8) {
                val year = searchText.substring(0, 4)
                val month = searchText.substring(4, 6)
                val date = searchText.substring(6, 8)
                searchText = "$year-$month-$date"
            }else if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding.searchText.text.toString().trim { it <= ' ' }.length == 6) {
                val year = searchText.substring(0, 4)
                val month = searchText.substring(4, 6)
                searchText = "$year-$month"
            }else if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday)) && binding.searchText.text.toString().trim { it <= ' ' }.length == 5) {
                val year = searchText.substring(0, 4)
                val month = String.format("%02d", searchText.substring(4, 5).toInt())
                searchText = "$year-$month"
            }

            presenter!!.requestSearchMeasurePatientAccount(0, if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO
            else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_name))) Constants.NAME
            else if ((binding.spinnerText.text.toString() == getString(R.string.isync_profile_birthday))) Constants.BIRTH
            else if ((binding.spinnerText.text.toString() == getString(R.string.create_patient_account_phone_num))) Constants.PHONE
            else Constants.CHART_NO, URLEncoder.encode(searchText, "UTF-8"))
        }

    }

    fun testButton(view: View?) {
        startMeasure()
    }

    fun showSpinner(view: View?) {
        val context = context ?: return

        dropdownKeyboardStatus(context, view)
        Handler().postDelayed({
            listPopupWindow!!.show()
        }, 300)

    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.new_patient_account_title), getString(R.string.server_error))
    }

    override fun responseSearchMeasurePatientAccount(patientListModel: PatientListModel) {
        if (isAdded) {
            if (patientListModel.isSuccess) {
                if (patientListModel.data!!.content!!.size == 0 && patientListModel.data!!.totalElements == 0) {
                    binding.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), patientListModel.data!!.totalElements)
                    binding.searchList.visibility = View.GONE
                    binding.emptyView.visibility = View.VISIBLE
                } else {
                    if(page==0) searchPatientAdapter!!.clear()
                    totalCount = patientListModel.data!!.totalPages
                    totalListCount = patientListModel.data!!.totalElements
                    binding.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), patientListModel.data!!.totalElements)
                    searchPatientAdapter!!.addItem(patientListModel.data!!.content!!)
                    binding.searchList.visibility = View.VISIBLE
                    binding.emptyView.visibility = View.GONE
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.new_patient_account_title), patientListModel.message)
            }
        }
    }

    override fun responseSearchRemainPointPatient(pointRemainModel: PointRemainModel) {
        if (pointRemainModel.isSuccess) {
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), pointRemainModel.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SearchMeasurePatientContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    fun keyboardHide(view: View?) {
        val context = context ?: return
        dropdownKeyboardStatus(context, view)
    }

    override fun onListClicked(mPosition: PatientListModel.Content?) {
        if (mPosition!!.terms != null) {
            SharedPreferencesUtil.measurePatientId = mPosition.uuid
            SharedPreferencesUtil.measurePatientChartNumber = mPosition.chartNo

            SharedPreferencesUtil.measurePatientName = mPosition.name
            SharedPreferencesUtil.measurePatientFirstName = mPosition.firstName
            SharedPreferencesUtil.measurePatientLastName = mPosition.lastName
            SharedPreferencesUtil.measureDoctorUID = mPosition.uid
//            startSelectPaymentProductFragment()
            startGuideVideo()
        } else {
            //start terms
            SharedPreferencesUtil.measurePatientId = mPosition.uuid
            SharedPreferencesUtil.measurePatientChartNumber = mPosition.chartNo
            SharedPreferencesUtil.measurePatientName = mPosition.name
            SharedPreferencesUtil.measurePatientFirstName = mPosition.firstName
            SharedPreferencesUtil.measurePatientLastName = mPosition.lastName
            SharedPreferencesUtil.measureDoctorUID = mPosition.uid
            startPersonalAgreemnetFragment(mPosition.uuid, mPosition.name)
        }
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

    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): SearchMeasurePatientFragment {
            val fragment = SearchMeasurePatientFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}