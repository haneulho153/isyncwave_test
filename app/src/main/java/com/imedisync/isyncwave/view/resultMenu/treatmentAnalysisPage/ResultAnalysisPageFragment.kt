package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage

import android.content.Context
import android.os.*
import android.print.*
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.network.NetworkConstants
import com.imedisync.isyncwave.common.util.*
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.patientMenu.editPatientAccount.EditPatientAccountFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter.ResultAnalysisEEG_addChildPageAdapter
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter.ResultAnalysisMCIPageAdapter
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter.ResultAnalysisPPGPageAdapter
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.*
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci.ResultMCIAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci.ResultMCIAnalysisPageSecond
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppg.*
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageSecond
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageThird
import com.lowagie.text.Document
import com.lowagie.text.DocumentException
import com.lowagie.text.PageSize
import com.lowagie.text.pdf.BaseFont
import com.lowagie.text.pdf.PdfImportedPage
import com.lowagie.text.pdf.PdfReader
import com.lowagie.text.pdf.PdfWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.*
import java.util.*

/**
 * 요약지 페이지
 */
class ResultAnalysisPageFragment : BaseFragment(), ResultAnalysisPageContract.View, PDFDownload.FileDownLoad {
    private lateinit var mBinding: FragmentResultAnalysisPageBinding
    private var presenter: ResultAnalysisPageContract.Presenter? = null
    private var eegAddChildAdapter: ResultAnalysisEEG_addChildPageAdapter? = null
    private var ppgAdapter: ResultAnalysisPPGPageAdapter? = null
    private var mciAdapter: ResultAnalysisMCIPageAdapter? = null
    private var pagePosition = 1
    private var mPatientCareID: String? = null
    private var mPatientRequestId: String? = null
    private var mPatientHrvRequestId: String? = null


    private var mPatientCareDate: String? = null
    private var fileMode: String? = null
    var summaryResultModel: SummaryResultModel? = null
    private var mDownloadEC = false
    private var mDownloadEO = false
    private var mDownloadPPG = false
    private var mDownloadMCI = false
    private var mFileDownloadCount = 0
    private var mPatientUuid: String? = null
    private var mEmail : String? = null
    private var clientName = ""


    /**
     * 요약지 타입
     */
    sealed class ResultViewType{
        object EEG : ResultViewType()
        object HRV : ResultViewType()
        object MCI : ResultViewType()
    }
    private var selectedResultViewType : ResultViewType= ResultViewType.EEG //처음 선택 요약지 타입.

    private lateinit var viewModel: ResultAnalysisPageViewModel

    private enum class ReportStatus {
        UNKNOWN,            // 상태를 알 수 없는 경우.
        NOT_FOUND,          // 상품에 포함되어 있지만 존재하지 않는 경우.
        NOT_SUPPORTED,      // 상품에 포함되어 있지않아 존재하지 않는 경우.
        FAILED,             // 상품에 포함되어 있지만 분석에 실패하여 존재하지 않는 경우.
        SUCCESS;            // 존재하는 경우.
    }

    fun newInstance(): ResultAnalysisPageFragment {
        return ResultAnalysisPageFragment()
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page, container, false)
        mBinding!!.setFragment(this)
        viewModel = ViewModelProvider(this)[ResultAnalysisPageViewModel::class.java]

        mPatientCareID = requireArguments().getString(Constants.EXTRAS_PATIENT_CARE_ID)
        mPatientRequestId = requireArguments().getString(Constants.EXTRAS_PATIENT_REQUEST_ID)
        mPatientHrvRequestId = requireArguments().getString(Constants.EXTRAS_PATIENT_HRV_REQUEST_ID)
        mPatientUuid = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)


        mPatientCareDate = requireArguments().getString(Constants.EXTRAS_PATIENT_CARE_DATE) ?: "2023-02-20T01:52:31.483"

        initView()
        initObserver()

        return mBinding!!.getRoot()
    }

    override fun onDestroy() {
        super.onDestroy()
        val deleteFile = Runnable {
            FileUtil.deleteDownloadedFile(GlobalApplication.globalContext!!, iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG_PDF)
            FileUtil.deleteDownloadedFile(GlobalApplication.globalContext!!, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_PDF)
            FileUtil.deleteDownloadedFile(GlobalApplication.globalContext!!, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_MCI_PDF)
//            FileUtil.deleteDownloadedFile(GlobalApplication.globalContext!!, iSyncMeUtil.LOCATE_SAVE_DATA_PDF_ZIP)
            val pdfFileName = "$clientName-$mPatientCareDate.pdf"
            FileUtil.deleteDownloadedFile(GlobalApplication.globalContext!!, pdfFileName)
        }
        val thread = Thread(deleteFile)
        thread.start()

    }

    private fun initObserver(){
        viewModel.mResponseModel.observe(viewLifecycleOwner) {
            if (viewModel.mResponseModel.value?.isSuccess == true) {
                Toast.makeText(requireContext(), R.string.send_email_info_toast, Toast.LENGTH_SHORT).show()
            } else if (viewModel.mResponseModel.value?.isSuccess != true) {
                CommonUtil.setErrorMessageDialog(requireContext(), getString(R.string.common_0008), viewModel.mResponseModel.value?.msg)
            }
        }
    }

    private fun initView(){
        presenter = ResultAnalysisPagePresenter(requireContext(), this)

        ///api/analysis/v2/wave/summary-report 분석 데이터 요청v2
        (presenter as ResultAnalysisPagePresenter).requestEEGResult(mPatientCareID, mPatientRequestId, mPatientHrvRequestId)

        mBinding!!.pagerLeft.setOnClickListener {
            context ?: return@setOnClickListener

            //
            var viewPage : ViewPager2 = when(selectedResultViewType){
                ResultViewType.EEG ->{
                    mBinding!!.viewpagerEEG
                }

                ResultViewType.HRV ->{
                    mBinding!!.viewpagerHRV
                }

                ResultViewType.MCI ->{
                    mBinding!!.viewpagerMCI
                }
            }

            pagePosition = viewPage.currentItem

            if (viewPage.adapter!!.itemCount > pagePosition && pagePosition != 0) {
                viewPage.setCurrentItem(pagePosition - 1, true)
            }


        }
        mBinding!!.pagerRight.setOnClickListener {
            context ?: return@setOnClickListener

            var viewPage : ViewPager2 = when(selectedResultViewType){
                ResultViewType.EEG ->{
                    mBinding!!.viewpagerEEG
                }

                ResultViewType.HRV ->{
                    mBinding!!.viewpagerHRV
                }

                ResultViewType.MCI ->{
                    mBinding!!.viewpagerMCI
                }
            }

            pagePosition = viewPage.currentItem

            if (viewPage.adapter!!.itemCount - 1 > pagePosition) {
                viewPage.setCurrentItem(pagePosition + 1, true)
            }
        }
        mBinding!!.backButton.setOnClickListener { requireActivity().onBackPressed() }


        mBinding!!.titleEeg.setOnClickListener {
            context ?: return@setOnClickListener

            selectedResultViewType = ResultViewType.EEG

            mBinding?.run {
                setLeftRightButton(viewpagerEEG)
            }

            if (summaryResultModel!!.data!!.ec != null
                || summaryResultModel!!.data!!.eo != null) {
                mBinding!!.titleEeg.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
                mBinding!!.titlePpg.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)
                mBinding!!.titleMci.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)

                mBinding?.run {
                    viewpagerEEG.visibility = View.VISIBLE
                    viewpagerHRV.visibility = View.GONE
                    viewpagerMCI.visibility = View.GONE
                }
                mBinding!!.testEegInfo.visibility = View.VISIBLE
                mBinding!!.testPpgInfo.visibility = View.GONE
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.eeg_result_eeg_error_message_alert))
            }
        }
        mBinding!!.titlePpg.setOnClickListener {
            context ?: return@setOnClickListener

            selectedTabHRV()
        }
        mBinding!!.titleMci.setOnClickListener {
            context ?: return@setOnClickListener

            selectedResultViewType = ResultViewType.MCI

            mBinding?.run {
                setLeftRightButton(viewpagerMCI)
            }

            if (summaryResultModel!!.data!!.mci != null) {
                mBinding!!.titleEeg.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)
                mBinding!!.titlePpg.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)
                mBinding!!.titleMci.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)

                mBinding?.run {
                    viewpagerEEG.visibility = View.GONE
                    viewpagerHRV.visibility = View.GONE
                    viewpagerMCI.visibility = View.VISIBLE
                }

                mBinding!!.testEegInfo.visibility = View.GONE
                mBinding!!.testPpgInfo.visibility = View.GONE
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.eeg_result_mci_error_message_alert))
            }
        }

    }

    fun selectedTabHRV(){
        selectedResultViewType = ResultViewType.HRV

        mBinding?.run {
            setLeftRightButton(viewpagerHRV)
        }

        if (summaryResultModel!!.data!!.hrv != null) {
            mBinding!!.titleEeg.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)
            mBinding!!.titlePpg.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
            mBinding!!.titleMci.setBackgroundResource(R.drawable.selector_gray_bg_enable_main)

            mBinding?.run {
                viewpagerEEG.visibility = View.GONE
                viewpagerHRV.visibility = View.VISIBLE
                viewpagerMCI.visibility = View.GONE
            }

            mBinding!!.testEegInfo.visibility = View.GONE
            mBinding!!.testPpgInfo.visibility = View.VISIBLE
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.eeg_result_hrv_error_message_alert))
        }
    }

    /**
     * EEG 요약지 정보 입력.
     */
    override fun responseEEGResult(mResultListModel: SummaryResultModel?) {
        if (isAdded) {
            if (mResultListModel!!.isSuccess) {
                SharedPreferencesUtil.reportType = null
                SharedPreferencesUtil.hrvReportType = null
                SharedPreferencesUtil.mciReportType = null


                if (mResultListModel.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString())
                    || mResultListModel.data!!.ecStatus!!.equals(ReportStatus.FAILED.toString())
                    || mResultListModel.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString())
                    || mResultListModel.data!!.eoStatus!!.equals(ReportStatus.FAILED.toString())) {
                    mBinding.titleEeg.visibility = View.VISIBLE
                } else {
                    mBinding.titleEeg.visibility = View.GONE
                }


                if (mResultListModel.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString())
                    || mResultListModel.data!!.hrvStatus!!.equals(ReportStatus.FAILED.toString())) {
                    mBinding.titlePpg.visibility = View.VISIBLE
                } else {
                    mBinding.titlePpg.visibility = View.GONE
                }

                if (mResultListModel.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString())
                    || mResultListModel.data!!.mciStatus!!.equals(ReportStatus.FAILED.toString())) {
                    mBinding.titleMci.visibility = View.VISIBLE
                } else {
                    mBinding.titleMci.visibility = View.GONE
                }


                if (mResultListModel.data!!.ec != null
                    || mResultListModel.data!!.eo != null) {

                    val ec_eo_ECModel = NetworkUtil.selectedECModel(mResultListModel)

                    SharedPreferencesUtil.reportType = ec_eo_ECModel!!.reportType

                    var itemList = ArrayList<Fragment>()
                    //소아청소년
                    if(ec_eo_ECModel?.frontalLobeDevelopmentGraph_image != null
                        && NetworkConstants.getDisplayLanguage() == Constants.KoLang//todo: 한국 버전만 나오게 함. 글로벌 버전 시작하면 지웁시다.
                        ){
                        itemList.add(ResultEEGAnalysisPage_SensorTBR_00())
                        itemList.add(ResultEEGAnalysisPage_SensorTBR_01())
                        itemList.add(ResultEEGAnalysisPage_alphaWaveDevelopmentIndicator_00())
                        itemList.add(ResultEEGAnalysisPage_brainBalance())
                        itemList.add(ResultEEGAnalysisPage_AgeOfBrainDevelopment())
                    }
                    if(ec_eo_ECModel.lobe != null){//소아청소년은 eo 데이타만 넘어올때 있는데 이때 뒤 화면은 삭제 합니다.
                        when(SharedPreferencesUtil.reportType){
                            Constants.REPORT_TYPE_N1 ->{
                                itemList.add(ResultEEGAnalysisPageFirst())
                                itemList.add(ResultEEGAnalysisPageSecond())
                            }
                            Constants.REPORT_TYPE_P1->{
                                itemList.add(ResultEEGAnalysisPageFirst())
                                itemList.add(ResultEEGAnalysisPageSecond())
                                itemList.add(ResultEEGAnalysisPageThird())
                            }
                            Constants.REPORT_TYPE_P2->{
                                itemList.add(ResultEEGAnalysisPageFirst())
                                itemList.add(ResultEEGAnalysisPageSecond())
                                itemList.add(ResultEEGAnalysisPageThird())
                                itemList.add(ResultEEGAnalysisPageFourth())
                                itemList.add(ResultEEGAnalysisPageFifth())
                                itemList.add(ResultEEGAnalysisPageSixth())
                                itemList.add(ResultEEGAnalysisPageSeventh())
                            }
                        }

                    }

                    eegAddChildAdapter = ResultAnalysisEEG_addChildPageAdapter(
                        this,itemList,mResultListModel
                    )
                }

                if (mResultListModel.data!!.hrv != null) {
                    SharedPreferencesUtil.hrvReportType = mResultListModel.data!!.hrv!!.reportType

                    if (mResultListModel?.data!!.hrv?.reportType!!.toString().contains(Constants.HRV_REPORT_TYPE_N1.toString())) { //서초 치매
                        ppgAdapter = ResultAnalysisPPGPageAdapter(this, ResultAgencyPPGAnalysisPageFirst(), ResultAgencyPPGAnalysisPageSecond(), ResultAgencyPPGAnalysisPageThird())
                    } else if (mResultListModel?.data!!.hrv?.reportType!!.toString().contains(Constants.HRV_REPORT_TYPE_P1.toString())) { //HRV 통합
                        ppgAdapter = ResultAnalysisPPGPageAdapter(
                            this,
                            ResultPPGAnalysisPageFirst(),
                            ResultPPGAnalysisPageSecond(),
                            ResultPPGAnalysisPageThird(),
                            ResultPPGAnalysisPageFourth(),
                            ResultPPGAnalysisPageFifth()
                        )
                    } else {
                        ppgAdapter = ResultAnalysisPPGPageAdapter(
                            this,
                            ResultPPGAnalysisPageFirst(),
                            ResultPPGAnalysisPageSecond(),
                            ResultPPGAnalysisPageThird(),
                            ResultPPGAnalysisPageFourth(),
                            ResultPPGAnalysisPageFifth()
                        )
                    }
                }
                if (mResultListModel.data!!.mci != null && mResultListModel.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString())) {
                    SharedPreferencesUtil.mciReportType = mResultListModel.data!!.mci!!.reportType
                    if (SharedPreferencesUtil.mciReportType!!.contains(Constants.MCI_REPORT_TYPE_C1)) {
                        mciAdapter = ResultAnalysisMCIPageAdapter(this, ResultMCIAnalysisPageFirst(), ResultMCIAnalysisPageSecond())
                    }
                }
                if (isAdded) {
                    fileMode = Constants.MODE_EC
                    summaryResultModel = mResultListModel

                    if (mResultListModel.data!!.mci != null) {
                        mciAdapter!!.setResultModel(mResultListModel)
                        fileMode = Constants.MODE_MCI
                    }

                    if (mResultListModel.data!!.hrv != null) {
                        ppgAdapter!!.setResultModel(mResultListModel)
                    }

                    //viewPage 세팅.
                    if (mResultListModel.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString())) {
                        mBinding!!.titleEeg.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
                        mBinding!!.viewpagerEEG.adapter = eegAddChildAdapter
                    }

                    if (mResultListModel.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString())) {
                        mBinding!!.titleEeg.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
                        mBinding!!.viewpagerEEG.adapter = eegAddChildAdapter
                    }

                    if (mResultListModel.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString())) {
//                        mBinding!!.titlePpg.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
                        mBinding!!.viewpagerHRV.adapter = ppgAdapter
                    }
                    if (mResultListModel.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString())) {
//                        mBinding!!.titleMci.setBackgroundResource(R.drawable.selector_gray_bg_disable_main)
                        mBinding!!.viewpagerMCI.adapter = mciAdapter
                    }

                    clientName = if(mResultListModel!!.data!!.customer?.clientLastName.isNullOrEmpty() || mResultListModel!!.data!!.customer?.clientLastName.isNullOrEmpty()|| mResultListModel!!.data!!.customer?.clientFirstName.isNullOrEmpty()) {
                        mResultListModel.data!!.customer!!.clientName.toString()
                    } else {
                        val lang = CommonUtil.userLocale.language
                        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                            mResultListModel.data!!.customer!!.clientLastName + " " + mResultListModel.data!!.customer!!.clientFirstName
                        } else {
                            mResultListModel.data!!.customer!!.clientFirstName + " " + mResultListModel.data!!.customer!!.clientLastName
                        }
                    }

                    mBinding!!.patientName.text = clientName
                    mEmail = mResultListModel.data!!.customer!!.clientEmail

                    mBinding!!.gender.text =
                        if (mResultListModel.data!!.customer!!.clientGender == Constants.MAN) getString(R.string.isync_user_add_male) else getString(R.string.isync_user_add_female)
                    mBinding!!.testDataText.text = CommonUtil.changeLocalDate(mPatientCareDate, "yyyy-MM-dd")
//                    mBinding!!.textDiseaseCode.text = mResultListModel.data!!.customer!!.diseaseCode
                    mBinding!!.ageText.text = String.format(
                        resources.getString(R.string.result_patient_birthday_age),
                        mResultListModel.data!!.customer!!.clientBirth, mResultListModel.data!!.customer!!.clientAge.toString()
                    )

                    //눈 감음,눈 뜸
                    mBinding?.run {

                        var StringEOEC: String? = null

                        if(mResultListModel?.data?.requestId != null && mResultListModel?.data?.eoRequestId != null){
                            StringEOEC = "${getString(R.string.ec)}/${getString(R.string.eo)}" //눈 감음,눈 뜸
                        }else if(mResultListModel?.data?.requestId != null){
                            StringEOEC = getString(R.string.ec) //눈 감음
                        }else if(mResultListModel?.data?.eoRequestId != null){
                            StringEOEC =getString(R.string.eo) //눈 뜸
                        }else{
                        }

                        if(StringEOEC == null){
                            layoputEysCloseOpen.visibility = View.GONE
                        }else{
                            textViewEysCloseOpen.text = StringEOEC
                        }
                    }

                    mBinding?.run {
                        setViewPager(viewpagerEEG)
                        setViewPager(viewpagerHRV)
                        setViewPager(viewpagerMCI)

                        //main thread idle 상태체크.
                        CoroutineScope(Dispatchers.Default).launch {
                            while(true){
                                var looper = Looper.getMainLooper();
                                var queue = looper.queue
                                if(queue.isIdle){
                                    Thread.sleep(100)
                                    withContext(Dispatchers.Main){
                                        //eeg 데이타가 없으면
                                        if(viewpagerEEG.adapter == null){
                                            selectedTabHRV()
                                        }

                                        layoutProgressbar.visibility = View.GONE
                                    }
                                    break
                                }
                                Thread.sleep(500)
                            }
                        }
                    }
                }
            } else {//통신 실패 시 얼럿
                NPMobileAlertDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.replay_eeg_signal_sub_title)
                    .setMessage(mResultListModel.message.toString())
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        requireActivity().onBackPressed()
                    })
                    .setCancelable(false)
                    .show()
            }
        }
    }

    fun setViewPager(viewPager : ViewPager2){
        mBinding?.run {
            viewPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL

            viewPager.registerOnPageChangeCallback(object :OnPageChangeCallback(){
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    pagePosition = position

                    setLeftRightButton(viewPager)

                }
            }
            )
            viewPager.adapter?.let {
                try {
                    viewPager.offscreenPageLimit = it.itemCount
                }catch (e : Exception){
                    requireActivity().onBackPressed()
                }

            }

        }
    }

    /**
     * viewpager 좌우이동 버튼
     */
    fun setLeftRightButton(viewPager : ViewPager2){
        mBinding?.run {
            //좌우 화살표 표시 기능.
            when (viewPager.currentItem) {
                0 -> {
                    pagerRight.visibility = View.VISIBLE
                    pagerLeft.visibility = View.GONE
                }
                viewPager.adapter!!.itemCount-1 -> {
                    pagerLeft.visibility = View.VISIBLE
                    pagerRight.visibility = View.GONE
                }
                else -> {
                    pagerLeft.visibility = View.VISIBLE
                    pagerRight.visibility = View.VISIBLE
                }
            }
        }
    }


    private fun setEditMode() {
        val editPatientAccountFragment = EditPatientAccountFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        bundle.putString(Constants.EXTRAS_DOCTOR_UID, SharedPreferencesUtil.subDoctorUID)
        editPatientAccountFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, editPatientAccountFragment)
        fragmentTransaction.commit()
    }

    fun shareEmailResult(view: View?) {
        if (mEmail.isNullOrBlank()) {
            NPMobileAlertDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                    .setTitle(R.string.common_0008)
                    .setMessage(String.format(getString(R.string.send_email_info_error), clientName))
                    .setPositiveButton(R.string.common_0011, View.OnClickListener {
                        setEditMode()
                    })
                    .setNegativeButton(R.string.common_0012, View.OnClickListener { })
                    .setCancelable(false)
                    .show()

        } else {
            CommonUtil.positiveAlertDialog(requireContext(), R.layout.dialog_alert, R.string.common_0008, String.format(getString(R.string.send_email_info), clientName),
                    R.string.common_0011, R.string.common_0012, ::sendEmail)
        }
    }

    private fun sendEmail() = viewModel.requestEmilShareResult(arrayOf(mPatientCareID!!))

    var pda: PrintDocumentAdapter = object : PrintDocumentAdapter() {
        @RequiresApi(api = Build.VERSION_CODES.KITKAT)
        override fun onWrite(pages: Array<PageRange>, destination: ParcelFileDescriptor, cancellationSignal: CancellationSignal, callback: WriteResultCallback) {
            var input: InputStream? = null
            var output: OutputStream? = null
//            val ppgFile = File(context!!.getFileStreamPath(iSyncMeUtil.LOCATE_SAVE_DATA_PDF).toString() + ".pdf")
            val pdfFileName = "$clientName-$mPatientCareDate"
            val ppgFile = File(context!!.getFileStreamPath(pdfFileName).toString() + ".pdf")
            Log.d(FileUtil.TAG, "file show PATH:" + ppgFile.path)
            try {
                input = FileInputStream(File(ppgFile.path))
                output = FileOutputStream(destination.fileDescriptor)
                val buf = ByteArray(1024)
                var bytesRead: Int
                while (input.read(buf).also { bytesRead = it } > 0) {
                    output.write(buf, 0, bytesRead)
                }
            } catch (e: Exception) {
            } finally {
                try {
                    input!!.close()
                    output!!.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                } catch (em: NullPointerException) {
                }
            }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        }

        @RequiresApi(api = Build.VERSION_CODES.KITKAT)
        override fun onLayout(oldAttributes: PrintAttributes, newAttributes: PrintAttributes, cancellationSignal: CancellationSignal, callback: LayoutResultCallback, extras: Bundle) {
            if (cancellationSignal.isCanceled) {
                callback.onLayoutCancelled()
                return
            }
            val pdfFileName = "$clientName-$mPatientCareDate"
//            val pdi = PrintDocumentInfo.Builder(iSyncMeUtil.LOCATE_SAVE_DATA_PDF)
            val pdi = PrintDocumentInfo.Builder(pdfFileName)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(totalPage)
                .build()
            callback.onLayoutFinished(pdi, true)
        }
    }

    /**
     * 다운로드 버튼 클릭
     */
    fun downloadPDF(view: View?) {
        if (summaryResultModel!!.data!!.hrv != null) {
            if (summaryResultModel!!.data!!.hrv!!.finalReportPath != null) {
                PDFDownload(this).execute(summaryResultModel!!.data!!.hrv!!.finalReportPath, Constants.MODE_PPG, iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG_PDF)
            }
        }

        if (summaryResultModel!!.data!!.ec != null) {
            if (summaryResultModel!!.data!!.ec!!.finalReportPath != null) {
                PDFDownload(this).execute(summaryResultModel!!.data!!.ec!!.finalReportPath, Constants.MODE_EC, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_PDF)
            }
        }

        if (summaryResultModel!!.data!!.eo != null) {
            if (summaryResultModel!!.data!!.eo!!.finalReportPath != null) {
                PDFDownload(this).execute(summaryResultModel!!.data!!.eo!!.finalReportPath, Constants.MODE_EO, iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG_PDF)
            }
        }

        if (summaryResultModel!!.data!!.mci != null) {
            if (summaryResultModel!!.data!!.mci!!.finalReportPath != null) {
                PDFDownload(this).execute(summaryResultModel!!.data!!.mci!!.finalReportPath, Constants.MODE_MCI, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_MCI_PDF)
            }
        }
    }

    private fun print() {
        val fileArrayList = ArrayList<File>()
       if(summaryResultModel!!.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString()))
           fileArrayList.add(File(GlobalApplication.instance!!.filesDir, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_PDF))
       if(summaryResultModel!!.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString()))
           fileArrayList.add(File(GlobalApplication.instance!!.filesDir, iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG_PDF))
        if(summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString()))
            fileArrayList.add(File(GlobalApplication.instance!!.filesDir, iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG_PDF))
        if(summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString()))
            fileArrayList.add(File(GlobalApplication.instance!!.filesDir, iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_MCI_PDF))

        if (mDownloadPPG || mDownloadEC || mDownloadEC || mDownloadMCI) {
//            getMergePDF(fileArrayList, iSyncMeUtil.LOCATE_SAVE_DATA_PDF)
            val pdfFileName = "$clientName-$mPatientCareDate"
            getMergePDF(fileArrayList, pdfFileName)
            val printManager = requireContext().getSystemService(Context.PRINT_SERVICE) as PrintManager
            val jobName = GlobalApplication.instance!!.resources.getString(R.string.app_name) + " Document"
            printManager.print(jobName, pda, null)
            mFileDownloadCount = 0
            mDownloadPPG = false
            mDownloadEC = false
            mDownloadEC = false
            mDownloadMCI = false
        } else {
            CommonUtil.setErrorMessageDialog(activity, getString(R.string.result_page_eeg_brain_check_title), getString(R.string.eeg_result_file_error))
            mFileDownloadCount = 0
            mDownloadPPG = false
            mDownloadEC = false
            mDownloadEC = false
            mDownloadMCI = false
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun onDetach() {
        super.onDetach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun setmPresenter(mPresenter: ResultAnalysisPageContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    override fun onDownLoadDoneEvent(fileName: File?, mode: String?, mPreDownloadSuccess: Boolean?) {
        mFileDownloadCount++
        if (mode == Constants.MODE_PPG) {
            if (mPreDownloadSuccess!!) {
                mDownloadPPG = true
            }
        } else if (mode == Constants.MODE_EC) {
            if (mPreDownloadSuccess!!) {
                mDownloadEC = true
            }
        }else if (mode == Constants.MODE_EO) {
            if (mPreDownloadSuccess!!) {
                mDownloadEO = true
            }
        }else if (mode == Constants.MODE_MCI) {
            if (mPreDownloadSuccess!!) {
                mDownloadMCI = true
            }
        } else {
            CommonUtil.setErrorMessageDialog(activity, getString(R.string.result_page_eeg_brain_check_title), getString(R.string.eeg_result_file_error))
            return
        }


        if (summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString())
            && summaryResultModel!!.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString())
            && summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString())) {
            if (mFileDownloadCount == 3) {
                if (mDownloadPPG && mDownloadEC && mDownloadMCI) {
                    print()
                } else {
                    CommonUtil.setErrorMessageDialog(activity, getString(R.string.result_page_eeg_brain_check_title), getString(R.string.eeg_result_file_error))
                }
            }

        } else if (
            summaryResultModel!!.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString()) && summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
            summaryResultModel!!.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString()) && summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
            summaryResultModel!!.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString()) && summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
            summaryResultModel!!.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString()) && summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
            summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString()) && summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString())) {
            if (mFileDownloadCount == 2) {
                if (mDownloadEC && mDownloadPPG
                    ||mDownloadEO && mDownloadPPG
                    || mDownloadEC && mDownloadMCI
                    || mDownloadEO && mDownloadMCI
                    || mDownloadPPG && mDownloadMCI) {
                    print()
                } else {
                    CommonUtil.setErrorMessageDialog(activity, getString(R.string.result_page_eeg_brain_check_title), getString(R.string.eeg_result_file_error))
                }
            }
        } else {
            (summaryResultModel!!.data!!.ecStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
                    summaryResultModel!!.data!!.eoStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
                    summaryResultModel!!.data!!.hrvStatus!!.equals(ReportStatus.SUCCESS.toString()) ||
                    summaryResultModel!!.data!!.mciStatus!!.equals(ReportStatus.SUCCESS.toString()))
            if (mFileDownloadCount == 1) {
                print()
            }
        }
    }

    companion object {
        var totalPage = 0

        fun getMergePDF(fileList: ArrayList<File>, wantFileName: String): File {
            val outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + wantFileName + ".pdf")
            try {
                val pdfs: MutableList<InputStream> = ArrayList()
                for (i in fileList.indices) {
                    pdfs.add(FileInputStream(fileList[i]))
                    Log.d(FileUtil.TAG, "파일 리스트 : " + fileList[i].absolutePath)
                }
                val output: OutputStream = FileOutputStream(outputFile, false)
                //concatPDFs
                val document = Document(PageSize.A4)
                try {
                    val readers: MutableList<PdfReader> = ArrayList()
                    totalPage = 0
                    //create Reader for PDF Files
                    for (input in pdfs) {
                        if(input != null){
                            val newReader = PdfReader(input)
                            readers.add(newReader)
                            totalPage += newReader.numberOfPages
                        }
                    }
                    //create writer for Output
                    val writer = PdfWriter.getInstance(document, output)
                    document.open()
                    val bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED)
                    val cb = writer.directContent // Holds the PDF

                    //data
                    var page: PdfImportedPage?
                    var currentPage = 0
                    var pageOfCurrentReaderPDF = 0

                    //add pages
                    for (index in readers.indices) {
                        val reader = readers[index]
                        while (pageOfCurrentReaderPDF < reader.numberOfPages) {
                            document.newPage()
                            pageOfCurrentReaderPDF += 1
                            currentPage += 1
                            page = writer.getImportedPage(reader, pageOfCurrentReaderPDF)
                            cb.addTemplate(page, 0f, 0f)
                        }
                        val file = fileList[index]
                        pageOfCurrentReaderPDF = 0
                        if (file.exists()) {
                        } else {
                        }
                    }
                    output.flush()
                    document.close()
                    output.close()
                } catch (ioe: IOException) {
                    ioe.printStackTrace()
                    Log.d(FileUtil.TAG, "예외처리")
                } catch (e: DocumentException) {
                    e.printStackTrace()
                    Log.d(FileUtil.TAG, "예외처리2")
                } finally {
                    if (document.isOpen) {
                        document.close()
                    }
                    try {
                        output?.close()
                    } catch (ioe: IOException) {
                        ioe.printStackTrace()
                        Log.d(FileUtil.TAG, "예외처리3")
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                Log.d(FileUtil.TAG, "예외처리4")
            }
            //        Log.d(TAG, "outputFile2 > " + outputFile.getAbsolutePath() + " / " + outputFile.length());
            return outputFile
        }
    }
}