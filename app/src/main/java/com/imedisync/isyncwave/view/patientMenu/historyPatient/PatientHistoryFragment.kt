package com.imedisync.isyncwave.view.patientMenu.historyPatient

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.ListPopupWindow
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestEncKey
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.EncryptDecryptUtils.Companion.decryptWithAES256
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.edf4j.EDFParser
import com.imedisync.isyncwave.databinding.FragmentPatientHistoryBinding
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.patient.ViewPatientModel
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.view.patientMenu.cardInfoPatientAccount.PatientCardFragment
import com.imedisync.isyncwave.view.patientMenu.historyPatient.adapter.PatientCardEEGHistoryAdapter
import com.imedisync.isyncwave.view.patientMenu.historyPatient.adapter.PatientCardTherapyHistoryAdapter
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfChartFragment
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfStorageChartFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.ResultAnalysisPageFragment
import okhttp3.*
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLEncoder
import java.util.*

class PatientHistoryFragment : BaseFragment(), PatientHistoryContract.View, PatientCardEEGHistoryAdapter.OnListClickListener {
    lateinit var binding: FragmentPatientHistoryBinding
    private lateinit var presenter: PatientHistoryContract.Presenter
    private var eegAdapter: PatientCardEEGHistoryAdapter? = null
    private var therapyHistoryAdapter: PatientCardTherapyHistoryAdapter? = null
    private var mPatientUuid: String? = null
    var viewPatientModel: ViewPatientModel? = null
    private var page = 0
    private var totalCount = 0
    private var editMode = false
    private var doctorListPopupWindow: ListPopupWindow? = null
    private lateinit var doctorList: Array<String>
    private lateinit var countryCode: Array<String>
    private var loadAPI = false
    private var calendar: Calendar? = null
    private lateinit var year: Array<String?>
    private var lastDate = 0
    private lateinit var date: Array<String>
    private var doctorId: Long = 0
    private var mDoctorUuid: String? = null
    private var totalListCount = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_patient_history, container, false)
        binding.setFragment(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        presenter = PatientHistoryPresenter(requireContext(), this)
        mPatientUuid = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)
        mDoctorUuid = arguments?.getString(Constants.EXTRAS_DOCTOR_UID)

        presenter.requestEEGHistory(mPatientUuid, 0)
        presenter.requestTherapyHistory(mPatientUuid, 0)
        binding.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, resources.getString(R.string.patient_card_title), null)
        binding.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        eegAdapter = PatientCardEEGHistoryAdapter(context, this)
        binding.eegRecyclerView.setLayoutManager(LinearLayoutManager(context))
        binding.eegRecyclerView.setAdapter(eegAdapter)
        therapyHistoryAdapter = PatientCardTherapyHistoryAdapter(context)
        binding.therapyRecyclerView.setLayoutManager(LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false))
        binding.therapyRecyclerView.setAdapter(therapyHistoryAdapter)
        val snapHelper = LinearSnapHelper()
        //        snapHelper.
        snapHelper.attachToRecyclerView(binding.therapyRecyclerView)
        binding.eegRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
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
                    presenter.requestEEGHistory(mPatientUuid, page)
                }
            }
        })
        binding.therapyRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= (page + 1) * 10 - 3 && page < totalCount) {
                    page = page + 1
                    presenter.requestTherapyHistory(mPatientUuid, page)
                }
            }
        })
        calendar = Calendar.getInstance()
        setYear()
    }

    private fun setYear() {
        year = arrayOfNulls(calendar!![Calendar.YEAR] - 1920 + 1)
        for (i in calendar!![Calendar.YEAR] downTo 1920) {
            year[Math.abs(i - calendar!![Calendar.YEAR])] = i.toString()
        }
    }

    fun startPbmActivity(view: View?) {
        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.PBM_MODE)
        intent.putExtra(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        startActivity(intent)
    }

    fun startMeasureActivity(view: View?) {
        val intent = Intent(activity, ConnectActivity::class.java)
        intent.putExtra(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        intent.putExtra(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        SharedPreferencesUtil.measurePatientId = mPatientUuid
        SharedPreferencesUtil.measurePatientChartNumber = viewPatientModel!!.data!!.chartNo
        SharedPreferencesUtil.measurePatientName = viewPatientModel!!.data!!.name
        SharedPreferencesUtil.measureDoctorUID = viewPatientModel!!.data!!.uid
        startActivity(intent)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}
    override fun responseEEGHistory(model: SettingResultListModel) {
        if (model.isSuccess) {
            if (model.data!!.content!!.size > 0) {
                binding.emptyView.setVisibility(View.GONE)
            } else {
                binding.emptyView.setVisibility(View.VISIBLE)
            }
            eegAdapter!!.addItem(model.data!!.content!!)
            totalCount = model.data!!.totalPages
            totalListCount = model.data!!.totalElements
        } else {
            CommonUtil.setErrorMessageDialog(this.activity, getString(R.string.patient_card_title), model.message)
        }
    }

    override fun responseTherapyHistory(model: SettingResultListModel) {
        if (model.isSuccess) {
            if (model.data!!.content!!.size > 0) {
                binding.pbmEmptyView.setVisibility(View.GONE)
                binding.therapyRecyclerView.setVisibility(View.VISIBLE)
                therapyHistoryAdapter!!.addItem(model.data!!.content!!)
            }
        } else {
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: PatientHistoryContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    override fun onDetailResultClicked(mPosition: Int) {
        val resultAnalysisPageFragment = ResultAnalysisPageFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_CARE_ID, eegAdapter!!.getItemCareId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_REQUEST_ID, eegAdapter!!.getItemRequestId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_HRV_REQUEST_ID, eegAdapter!!.getItemHrvRequestId(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_CARE_DATE, eegAdapter!!.getItemCareDate(mPosition))
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, eegAdapter!!.getItemUuid(mPosition))

        resultAnalysisPageFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, resultAnalysisPageFragment)
        fragmentTransaction.commit()
    }

    override fun onTherapyClicked(mPosition: Int) {}
    override fun onSimpleResultClicked(cardId: String?, mPosition: Int, requestId : String?) {
        val file = File(requireContext().cacheDir, "v3_cleaned_$requestId.edf")
        if (file.exists()) {
            val inputStream = FileInputStream(file)
            val edf = EDFParser.parseHeader(inputStream)
            val n = edf.header?.subjectID
            val splitKey = n?.replace("X X X", "")?.trim()
            val key = URLEncoder.encode(splitKey, "UTF-8")
            requestEncKey(key!!, object : NPResponseHandler() {
                override fun onSuccess(responseModel: ResponseModel?) {
                    val data = JSONObject(responseModel!!.resultBody!!).getJSONObject("data")
                    val bitKey = data.getString("bitKey")
                    val key = data.getString("key")
                    val iv = Base64.decode(splitKey, 0)
                    val decBitKey = decryptWithAES256(
                        key.toByteArray(), Base64.decode(bitKey, 0), iv.take(16).toByteArray()
                    )

                    SignalConstant.constantOfEEG()
                    val edfChartFragment = ReplayEdfStorageChartFragment()
                    val bundle = Bundle()
                    bundle.putBoolean("EEG_TEXT_MODE", false)
                    bundle.putString(Constants.STORAGE_FILE_PATH, file.absolutePath)
                    bundle.putString("XOR_KEY", decBitKey)
                    bundle.putString(Constants.STORAGE_FILE_MODE, Constants.MODE_EC)
                    bundle.putString(Constants.MEASURE_DATE, "edfItem?.date")
                    bundle.putString(Constants.EXTRAS_DOCTOR_UID, "edfItem?.mDoctorID")
                    bundle.putString(Constants.EXTRAS_PATIENT_UUID, "edfItem?.mPatientID")
                    bundle.putString(Constants.EXTRAS_PATIENT_FIRST_NAME, "edfItem?.mPatientFirstName")
                    bundle.putString(Constants.EXTRAS_PATIENT_LAST_NAME, "edfItem?.mPatientLastName")
                    bundle.putString(Constants.EXTRAS_PATIENT_CHART_NUMBER, "edfItem?.mChartNumber")
                    bundle.putString(Constants.EXTRAS_PATIENT_MEASURE_PAIR, "edfItem?.measurePair")
                    bundle.putInt(Constants.STORAGE_NOISE, 0)

                    bundle.putString(Constants.PATIENT_NAME, "name")
                    edfChartFragment.arguments = bundle
                    val fragmentManager = requireActivity().supportFragmentManager
                    val fragmentTransaction = fragmentManager.beginTransaction()
                    fragmentTransaction.addToBackStack(null)
                    fragmentTransaction.replace(R.id.mainContent_layout, edfChartFragment)
                    fragmentTransaction.commit()
                }

                override fun onUnAuthorization() {}
                override fun onServerError(responseModel: ResponseModel?) {

                }

                override fun onNetworkConnectFailed() {}
                override fun onFailure(e: Exception?) {
                }

                override fun onUnRefreshToken() {}
            })
        } else {
            requestId?.toLongOrNull() ?: return
            NetworkServiceHelper.requestIndividualEEG(
                listOf(requestId.toLong()),
                object : NPResponseHandler() {
                    override fun onSuccess(responseModel: ResponseModel?) {
                        val body = responseModel?.resultBody ?: return
                        val data = JSONObject(body)
                        val success = data.getBoolean("success")
                        if (!success) {
                            // todo 분석 안된 케이스
                            CommonUtil.setErrorMessageDialog(
                                context,
                                getString(R.string.common_0008),
                                getString(R.string.setting_cleaned_eeg)
                            )

                            return
                        }
                        val list = data.getJSONArray("list")
                        val firstObject = list.getJSONObject(0)
                        val resultDetailList = firstObject.getJSONArray("resultDetailList")
                        // 클린데이터 2번인덱스
                        val cleanedIndex = 2
                        val firstResult =
                            resultDetailList.getJSONObject(cleanedIndex) // cleaned data index is 1
                        val path = firstResult.getString("rawDataNamePath")
                        val cleanedPath = firstResult.getString("cleanedDataPath")

                        val client = OkHttpClient()
                        val req = Request.Builder().url(path).build()
                        client.newCall(req).enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                            }

                            override fun onResponse(call: Call, response: Response) {
                                val resBody = response.body
                                val stream = resBody?.byteStream() ?: return
                                val tempFile = File.createTempFile("abc", "test.edf")

                                try  {
                                    val fileOutputStream = FileOutputStream(tempFile)
                                    var read: Int
                                    val bytes = ByteArray(1024)
                                    while ((stream.read(bytes).also { read = it }) != -1) {
                                        fileOutputStream.write(bytes, 0, read)
                                    }
                                    tempFile.renameTo(file)

                                } catch (e: Exception) {

                                }
                            }
                        })
                    }
                    override fun onServerError(responseModel: ResponseModel?) {}
                    override fun onFailure(e: Exception?) {
                    }

                    override fun onUnAuthorization() {}
                    override fun onNetworkConnectFailed() {}
                    override fun onUnRefreshToken() {}
                })
        }
    }

    override fun onErrorMessageView(position: Int) {
        CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), eegAdapter!!.getItemErrorMessage(position))
    }

    var onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { compoundButton, b ->
        if (b) compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0aafb1)) else compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.setting_main_text_color))
        CommonUtil.hideKeyboard(compoundButton)
    }

    fun setDoctorName(view: View?) {
        doctorListPopupWindow?.show()
    }

    fun moveLeft(view: View?) {
        Log.d("moveLeft", binding.therapyRecyclerView.getLayoutManager()?.getPosition(binding.therapyRecyclerView).toString() + " ")
        val position: Int? = binding.therapyRecyclerView.getLayoutManager()?.getPosition(binding.therapyRecyclerView)
        if (position != null) {
            binding.eegRecyclerView.smoothScrollToPosition(position - 1)
        }
    }

    fun moveRight(view: View?) {
        Log.d("moveLeft", binding.therapyRecyclerView.getLayoutManager()?.getPosition(binding.therapyRecyclerView).toString() + " ")
        val position: Int? = binding.therapyRecyclerView.getLayoutManager()?.getPosition(binding.therapyRecyclerView)
        if (position != null) {
            binding.eegRecyclerView.smoothScrollToPosition(position + 1)
        }
    }

    fun movePatientCardFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mPatientCardFragment = PatientCardFragment()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        bundle.putString(Constants.EXTRAS_DOCTOR_UID, mDoctorUuid)
        mPatientCardFragment.arguments = bundle
        fragmentManager.beginTransaction().remove(this@PatientHistoryFragment).commit()
        fragmentTransaction.add(R.id.mainContent_layout, mPatientCardFragment)
        fragmentTransaction.commit()
    }
}