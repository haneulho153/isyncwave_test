package com.imedisync.isyncwave.view.resultMenu.localChartList

import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.ListPopupWindow
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentLocalChartListBinding
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.resultMenu.localChartList.adapter.LocalChartAdapter
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfStorageChartFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class LocalChartListFragment : BaseFragment(), LocalChartAdapter.OnListClickListener {

    private lateinit var mBinding : FragmentLocalChartListBinding
    private lateinit var viewModel: LocalChartListViewModel

    companion object {
        private const val TAG = "LocalChartListFragment"
    }

    private var localChartAdapter: LocalChartAdapter? = null

    private var mWaitingDialog: AlertDialog? = null
    var listPopupWindow: ListPopupWindow? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment

        mBinding = FragmentLocalChartListBinding.inflate(inflater, container, false)
        viewModelStore.clear()
        viewModel = ViewModelProvider(this)[LocalChartListViewModel::class.java]
        lifecycle.addObserver(viewModel)
        mBinding.fragment = this

        initUI()
        initObserver()
        setUploadCheck(false)

        return mBinding.root
    }

    private fun initUI(){

        localChartAdapter = LocalChartAdapter(context, this)
        mBinding.searchList.layoutManager = LinearLayoutManager(context)
        mBinding.searchList.adapter = localChartAdapter

        listPopupWindow = ListPopupWindow(requireContext())
        listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
        listPopupWindow!!.height = 400
        listPopupWindow!!.anchorView = mBinding.spinnerLayout
        listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
        listPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_text, resources.getStringArray(R.array.dropdown_search_low_data)))
        listPopupWindow!!.isModal = true
        listPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        listPopupWindow!!.setOnItemClickListener(AdapterView.OnItemClickListener { adapterView, view, i, l ->
            mBinding.spinnerText.text = resources.getStringArray(R.array.dropdown_search_low_data).get(i).toString()
            listPopupWindow!!.dismiss()
            if ((mBinding.spinnerText.text.toString() == getString(R.string.local_chart_sub_date))) {
                mBinding.searchText.hint = "YYYYMMDD"
            } else {
                mBinding.searchText.hint = ""
            }

            if((mBinding.spinnerText.text.toString() == getString(R.string.isync_userlist_select_all))){
                mBinding.searchText.setText("")
            }
        })

        mBinding.checkboxAll.setOnClickListener { v ->
            val cb = v as? CheckBox ?: return@setOnClickListener
            viewModel.updateCheckedListAll(cb.isChecked)
        }

        // 페이징 처리
        mBinding.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= viewModel.localChartList.value?.size!!-2 ) mBinding.recyclerBottomView.visibility = View.GONE
                else mBinding.recyclerBottomView.visibility = View.VISIBLE

//                if (lastVisible >= (page + 1) * 10 - 3 && page < totalCount) {
//                    page = page + 1
//                    presenter!!.requestResultAllUserList(page, utcStartDate, utcEndDate)
//                }
            }
        })

        mBinding.buttonUpload.setOnClickListener{
            val checkedList = viewModel.checkedList.value ?: return@setOnClickListener
            onUploadIconClick(checkedList)
        }

        viewModel.getRoomDBList()
    }

    private fun initObserver(){

        viewModel.localChartList.observe(viewLifecycleOwner){
            mBinding.searchResultText.text = getString(R.string.setting_result_list_count_information, it.size)
            mBinding.checkboxAll.isChecked = false
            if (it.size != 0) {
                localChartAdapter!!.addItem(it)
                mBinding.emptyView.visibility = View.GONE
                mBinding.searchList.visibility = View.VISIBLE
                mBinding.recyclerBottomView.visibility = View.VISIBLE
            } else {
                localChartAdapter!!.clear()
                mBinding.emptyView.visibility = View.VISIBLE
                mBinding.searchList.visibility = View.GONE
                mBinding.recyclerBottomView.visibility = View.GONE
            }
        }

        viewModel.uploadResponse.observe(viewLifecycleOwner){
            if (mWaitingDialog!!.isShowing) mWaitingDialog!!.dismiss()
            if (it.isSuccess) {
                val databaseDb =
                    GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!

                runBlocking {
                    val checkedList = viewModel.checkedList.value ?: return@runBlocking
                    for (i in 0 until checkedList.size) {
                        val checkNum = checkedList[i].toInt()

                        CoroutineScope(Dispatchers.IO).launch {
                            databaseDb.edfFileDao().upDateUploadResponse(1, checkNum)
                        }
                    }
                }

                confirm(view)
                setUploadCheck(false)
                viewModel.checkClear()
                localChartAdapter!!.checkClear()


                NPMobileAlertDialog.Builder(requireContext())
                    .setLayoutView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(R.string.main_upload_message_success)
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                    .setCancelable(false)
                    .show()
            } else {
                NPMobileAlertDialog.Builder(requireContext())
                    .setLayoutView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(it.message.toString())
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                    .setCancelable(false)
                    .show()
            }

        }

        viewModel.uploadState.observe(viewLifecycleOwner){
            when(it){
                LocalChartListViewModel.UploadState.TOKEN ->{ refreshFail() }
                else ->{}
            }
        }

        viewModel.checkedList.observe(viewLifecycleOwner) {
            val list = viewModel.localChartList.value ?: return@observe
            val checkedList = it

            localChartAdapter?.setSelectedItems(it)
            localChartAdapter?.let { a ->
                mBinding.checkboxAll.isChecked = a.itemCount == it.size
            }

            val models = ArrayList<EdfFileModel>(3)
            var measurePair: String? = null
            var chartType: String? = null
            var mPatientID: String? = null
            for (i in 0 until list.size) {
                val model = list[i]

                if (checkedList.contains(model.edfId)) {
                    if (models.isEmpty()) {
                        models.add(model)
                        measurePair = model.measurePair
                        chartType = model.chartType
                        mPatientID = model.mPatientID
                    } else {
                        if (measurePair != model.measurePair) {
                            setUploadCheck(false)
                            return@observe
                        } else if (models.map { m -> m.chartType }.contains(model.chartType)) {
                            setUploadCheck(false)
                            return@observe
                        } else if (mPatientID != model.mPatientID) {
                            setUploadCheck(false)
                            return@observe
                        } else {
                            models.add(model)
                        }
                    }
                }
            }
            setUploadCheck(checkedList.isNotEmpty())
        }
    }

    fun showSpinner(view: View?) {
        context ?: return
        Log.d(TAG, "showSpinner")
        MainActivity.dropdownKeyboardStatus(requireContext(), view)
        Handler().postDelayed({
            listPopupWindow!!.show()
        }, 300)
    }

    fun confirm(view: View?) {
        context ?: return
        MainActivity.dropdownKeyboardStatus(requireContext(), view)
        localChartAdapter!!.clear()
        var searchText = mBinding.searchText.text?.trim { it <= ' ' }.toString()

        viewModel.getRoomDBList(
            if ((mBinding.spinnerText.text.toString() == getString(R.string.create_patient_account_chart_num))) Constants.CHART_NO
            else if ((mBinding.spinnerText.text.toString() == getString(R.string.low_data_user_name))) Constants.NAME
            else if ((mBinding.spinnerText.text.toString() == getString(R.string.local_chart_sub_date))) Constants.MEASURE_DATE
            else if(mBinding.spinnerText.text.toString() == getString(R.string.low_data_list_file_name)) Constants.STORAGE_FILE_NAME
            else Constants.CHART_NO, searchText)

    }

    fun deleteEdf(view:View?){
        Log.d(TAG, "deleteEdf")
        val checkedList = viewModel.checkedList.value ?: return
        if(checkedList.size != 0){
            NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                .setTitle(R.string.common_0008)
                .setMessage(R.string.pop_up_message_chart_data_delete)
                .setPositiveButton(R.string.common_0012, View.OnClickListener {})
                .setNegativeButton(R.string.common_0011, View.OnClickListener {
                    viewModel.roomDBItemDelete()
                }).show()
        }else{
            CommonUtil.showToastShort(getString(R.string.upload_select_hint))
        }
    }

    fun onUploadIconClick(mPosition: ArrayList<Long>) {
        NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
            .setTitle(R.string.common_0008)
            .setMessage(R.string.pop_up_message_chart_data_upload)
            .setPositiveButton(R.string.common_0012, View.OnClickListener {})
            .setNegativeButton(R.string.common_0011, View.OnClickListener {
                mWaitingDialog = NPMobileAlertDialog.Builder(requireContext())
                    .setLayoutView(View.inflate(requireContext(), R.layout.dialog_data_upload_popup, null))
                    .setCancelable(false).show()
                viewModel.chartItemUpload(mPosition)
            }).show()
    }

    override fun onReplayIconClick(mPosition: Int) {
        val edfItem = viewModel.localChartList.value?.get(mPosition)
        if (edfItem?.chartType == Constants.MODE_PPG) {
            SignalConstant.constantOfPPG()
        } else {
            SignalConstant.constantOfEEG()
        }
        val edfChartFragment = ReplayEdfStorageChartFragment()
        val bundle = Bundle()
        bundle.putBoolean("EEG_TEXT_MODE", false)
        bundle.putString(Constants.STORAGE_FILE_PATH, edfItem?.fileName)
        bundle.putString(Constants.STORAGE_FILE_MODE, edfItem?.chartType)
        bundle.putString(Constants.MEASURE_DATE, edfItem?.date)
        bundle.putString(Constants.EXTRAS_DOCTOR_UID, edfItem?.mDoctorID)
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, edfItem?.mPatientID)
        bundle.putString(Constants.EXTRAS_PATIENT_FIRST_NAME, edfItem?.mPatientFirstName)
        bundle.putString(Constants.EXTRAS_PATIENT_LAST_NAME, edfItem?.mPatientLastName)
        bundle.putString(Constants.EXTRAS_PATIENT_CHART_NUMBER, edfItem?.mChartNumber)

        Log.d("post EXTRAS_PATIENT_MEASURE_PAIR", edfItem?.measurePair.toString())

        bundle.putString(Constants.EXTRAS_PATIENT_MEASURE_PAIR, edfItem?.measurePair)
        bundle.putInt(Constants.STORAGE_NOISE, if (edfItem?.noiseFilter.equals("")) 0 else edfItem?.noiseFilter!!.toInt())

        val lang = CommonUtil.userLocale.language
        var name = if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            edfItem?.mPatientLastName + " "+ edfItem?.mPatientFirstName
        } else {
            edfItem?.mPatientFirstName + " "+ edfItem?.mPatientLastName
        }
        bundle.putString(Constants.PATIENT_NAME, name)
        edfChartFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, edfChartFragment)
        fragmentTransaction.commit()
    }

    private fun setUploadCheck(boolean: Boolean){
        mBinding.buttonUpload.isEnabled = boolean
        mBinding.icUpload.isEnabled = boolean
        mBinding.textUpload.isEnabled = boolean
    }

    override fun onCheckedIconClick(mPosition: Long) {
        viewModel.updateCheckedList(mPosition)
    }

    fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }
}