package com.imedisync.isyncwave.view.resultMenu.treatmentEEGResultList

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.os.Bundle
import android.util.Base64.decode
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestEncKey
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.EncryptDecryptUtils.Companion.decryptWithAES256
import com.imedisync.isyncwave.common.util.edf4j.EDFParser
import com.imedisync.isyncwave.databinding.FragmentSettingEegResultListBinding
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.ImpedanceResultModel
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfStorageChartFragment
import com.imedisync.isyncwave.view.resultMenu.therapyResultList.SettingTherapyListFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.ResultAnalysisPageFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.adapter.SettingResultListAdapter
import com.imedisync.isyncwave.view.therapyMenu.therapyDialog.TherapyViewDialog
import okhttp3.*
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.URLEncoder
import java.util.*

class SettingResultEEGListFragment : BaseFragment(), SettingResultListAdapter.OnListClickListener,
    SettingResultEEGListContract.View, ObserverListener {
    private var binding: FragmentSettingEegResultListBinding? = null
    private var settingResultListAdapter: SettingResultListAdapter? = null
    private var dialog: DatePickerDialog? = null
    var presenter: SettingResultEEGListContract.Presenter? = null

    private val yearFormat = "yyyy"
    private val monthFormat = "MM"
    private val dayFormat = "dd"

    private val dateFormat = "yyyy-MM-dd HH:mm:ss"
    private val viewTextFormat = "yyyy/MM/dd"
    private var page = 0
    private var totalCount = 0
    private var totalListCount = 0

    private var therapyViewDialog: TherapyViewDialog? = null

    private lateinit var utcStartDate: String
    private lateinit var utcEndDate: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_setting_eeg_result_list,
            container,
            false
        )
        binding!!.setFragment(this)

        init()
        return binding!!.getRoot()
    }

    fun init() {
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        presenter = SettingResultEEGListPresenter(requireContext(), this)

        utcEndDate = CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
        utcStartDate =
            CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "START")

        val binding = binding?: return

        binding!!.spinnerStartDate.text =
            CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
        binding!!.spinnerEndDate.text =
            CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)

        settingResultListAdapter = SettingResultListAdapter(context, this)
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
                if (lastVisible >= totalListCount - 2) binding!!.recyclerBottomView.visibility =
                    View.GONE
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

        var startString = CommonUtil.changeUTCDateText(dateFormat, "yyyyMMdd", utcStartDate)
        var endString = CommonUtil.changeUTCDateText(dateFormat, "yyyyMMdd", utcEndDate)

        if ((Integer.parseInt(startString) + 1) > Integer.parseInt(endString)) {
            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.common_0008),
                getString(R.string.select_date_error)
            )
        } else {
            dropdownKeyboardStatus(requireContext(), view)
            settingResultListAdapter!!.clear()
            presenter!!.requestResultAllUserList(page, utcStartDate, utcEndDate)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
    }

    private val startListener = OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
        val searchCalendar = Calendar.getInstance()
        searchCalendar.set(Calendar.YEAR, year)
        searchCalendar.set(Calendar.MONTH, monthOfYear)
        searchCalendar.set(Calendar.DATE, dayOfMonth)

        utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")
        binding!!.spinnerStartDate.text =
            CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
        utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

    }
    private val endListener = OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
        val searchCalendar = Calendar.getInstance()
        searchCalendar.set(Calendar.YEAR, year)
        searchCalendar.set(Calendar.MONTH, monthOfYear)
        searchCalendar.set(Calendar.DATE, dayOfMonth)

        utcEndDate = CommonUtil.changeSelectUTCDate(dateFormat, searchCalendar.time, "END")
        binding!!.spinnerEndDate.text =
            CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
    }

    override fun onDetailIconClick(mPosition: Int) {
        val resultAnalysisPageFragment = ResultAnalysisPageFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(
            Constants.EXTRAS_PATIENT_CARE_ID,
            settingResultListAdapter!!.getItemCareId(mPosition)
        )
        bundle.putString(
            Constants.EXTRAS_PATIENT_REQUEST_ID,
            settingResultListAdapter!!.getItemRequestId(mPosition)
        )
        bundle.putString(
            Constants.EXTRAS_PATIENT_CARE_DATE,
            settingResultListAdapter!!.getItemCareDate(mPosition)
        )
        bundle.putString(
            Constants.EXTRAS_PATIENT_HRV_REQUEST_ID,
            settingResultListAdapter!!.getItemHrvRequestId(mPosition)
        )
        bundle.putString(
            Constants.EXTRAS_PATIENT_UUID,
            settingResultListAdapter!!.getItemUuid(mPosition)
        )

        resultAnalysisPageFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, resultAnalysisPageFragment)
        fragmentTransaction.commit()
    }

    fun startDateDialog(view: View?) {
        dialog = DatePickerDialog(
            requireActivity(),
            startListener,
            CommonUtil.changeUTCDateText(dateFormat, yearFormat, utcStartDate).toInt(),
            CommonUtil.changeUTCDateText(dateFormat, monthFormat, utcStartDate).toInt() - 1,
            CommonUtil.changeUTCDateText(dateFormat, dayFormat, utcStartDate).toInt() + 1
        )
//        dialog!!.datePicker.maxDate = System.currentTimeMillis()
        dialog!!.show()
    }

    fun endDateDialog(view: View?) {
        dialog = DatePickerDialog(
            requireActivity(),
            endListener,
            CommonUtil.changeUTCDateText(dateFormat, yearFormat, utcEndDate).toInt(),
            CommonUtil.changeUTCDateText(dateFormat, monthFormat, utcEndDate).toInt() - 1,
            CommonUtil.changeUTCDateText(dateFormat, dayFormat, utcEndDate).toInt()
        )
//        dialog!!.datePicker.maxDate = System.currentTimeMillis()
        dialog!!.show()
    }

    fun getAfterWeek(view: View) {
        page = 0
        settingResultListAdapter!!.clear()

        val searchCalendar = Calendar.getInstance()

        if (view.id == R.id.today) {
            utcEndDate =
                CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate =
                CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "START")

            binding!!.spinnerEndDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)

        } else if (view.id == R.id.after_week) {
            searchCalendar.add(Calendar.DATE, -7)

            utcEndDate =
                CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")

            binding!!.spinnerEndDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)

            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        } else if (view.id == R.id.after_month) {
            searchCalendar.add(Calendar.MONTH, -1)
            utcEndDate =
                CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")

            binding!!.spinnerEndDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        } else if (view.id == R.id.after_three_month) {
            searchCalendar.add(Calendar.MONTH, -3)
            utcEndDate =
                CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")
            binding!!.spinnerEndDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
            binding!!.spinnerStartDate.text =
                CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)
            utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

        }
        presenter!!.requestResultAllUserList(0, utcStartDate, utcEndDate)
    }

    override fun onEEGIconClick(cardId: String?, requestId: String?, position: Int) {
        val file = File(requireContext().cacheDir, "v3_cleaned_$requestId.edf")
        if (file.exists()) {
            Log.d("artcow", "load file : ${file.absolutePath}")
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
                    val iv = decode(splitKey, 0)
                    val decBitKey = decryptWithAES256(
                        key.toByteArray(), decode(bitKey, 0), iv.take(16).toByteArray()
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
                    fragmentTransaction.add(R.id.mainContent_layout, edfChartFragment)
                    fragmentTransaction.commit()
                }

                override fun onUnAuthorization() {}
                override fun onServerError(responseModel: ResponseModel?) {
                    Log.e("artcow", "server... error ")

                }

                override fun onNetworkConnectFailed() {}
                override fun onFailure(e: Exception?) {
                    Log.d("artcow", "key fail : $e")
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
                        Log.e("artcow", "cleanedPath : $cleanedPath")


                        val client = OkHttpClient()
                        val req = Request.Builder().url(path).build()
                        client.newCall(req).enqueue(object : Callback {
                            override fun onFailure(call: Call, e: IOException) {
                                Log.e("artcow", "ok http failure")
                            }

                            override fun onResponse(call: Call, response: Response) {
                                Log.e("artcow", "ok http response")
                                val resBody = response.body
                                Log.e("artcow", "여기까지 온냐? : $resBody")
                                val stream = resBody?.byteStream() ?: return
                                val tempFile = File.createTempFile("abc", "test.edf")
                                Log.e("artcow", "tempFile : $tempFile")

                                try  {
                                    val fileOutputStream = FileOutputStream(tempFile)
                                    var read: Int
                                    val bytes = ByteArray(1024)
                                    while ((stream.read(bytes).also { read = it }) != -1) {
//                                        Log.d("artcow", "read : $read")
                                        fileOutputStream.write(bytes, 0, read)
                                    }
                                    Log.e("artcow", "eow : ${tempFile.length()}")

                                    tempFile.renameTo(file)
                                    Log.e("artcow", "끝.!")

                                } catch (e: Exception) {

                                }
                            }
                        })
//                        for (i in 0 until resultDetailList.length()) {
//                            val res = resultDetailList.getJSONObject(i)
//                            val p = res.getString("rawDataNamePath")
//                            val img = res.getString("cleanedDataPath")
//                            Log.e("artcow", "loop : $p, img : $img")
//                        }
                    }
                    override fun onServerError(responseModel: ResponseModel?) {}
                    override fun onFailure(e: Exception?) {
                        Log.e("artcow", "onFailure")
                    }

                    override fun onUnAuthorization() {}
                    override fun onNetworkConnectFailed() {}
                    override fun onUnRefreshToken() {}
                })
        }
//        val edfChartFragment = ReplayEdfChartFragment()
//        val bundle = Bundle()
//        bundle.putBoolean("EEG_TEXT_MODE", false)
//        bundle.putInt(Constants.EXTRAS_PATIENT_CARE_ID, Integer.parseInt(cardId))
//        bundle.putString(Constants.MEASURE_DATE, settingResultListAdapter!!.getMeasureDate(position))
//        bundle.putString(Constants.PATIENT_NAME, settingResultListAdapter!!.getPatientName(position))
//        edfChartFragment.arguments = bundle
//        val fragmentManager = requireActivity().supportFragmentManager
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        fragmentTransaction.addToBackStack("tag")
//        fragmentTransaction.add(R.id.mainContent_layout, edfChartFragment)
//        fragmentTransaction.commit()
    }

    override fun onErrorMessageView(position: Int) {
        if (settingResultListAdapter!!.getItemErrorMessage(position) != null) {

            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.common_0008),
                settingResultListAdapter!!.getItemErrorMessage(position)
            )

        }

    }

    override fun onClickImpedanceView(mCareId: String?) {
        if (BuildConfig.DEBUG) {
            presenter!!.requestResultImpedanceValue(mCareId)
        }
    }

    override fun onResume() {
        super.onResume()
        val binding = binding ?: return

        binding.today.isChecked = false
        binding.afterWeek.isChecked = false
        binding.afterMonth.isChecked = false
        binding.afterThreeMonth.isChecked = false

        getAfterWeek(binding.today)

        if (BuildConfig.DEBUG_MODE) {
            binding?.run {
                afterWeek.isChecked = true

                val searchCalendar = Calendar.getInstance()
                searchCalendar.add(Calendar.DATE, -7)

                utcEndDate =
                    CommonUtil.changeTodayUTCDate(dateFormat, Calendar.getInstance().time, "END")
                utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "END")

                binding!!.spinnerEndDate.text =
                    CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcEndDate)
                binding!!.spinnerStartDate.text =
                    CommonUtil.changeUTCDateText(dateFormat, viewTextFormat, utcStartDate)

                utcStartDate = CommonUtil.changeTodayUTCDate(dateFormat, searchCalendar.time, "START")

                presenter!!.requestResultAllUserList(0, utcStartDate, utcEndDate)
            }
        }
    }

    override fun errorView(resultCode: Int, resultMessage: String?) {
        CommonUtil.setErrorMessageDialog(
            context,
            getString(R.string.setting_result_list_title),
            resultMessage
        )
    }

    override fun responseResultAllUserList(mResultList: SettingResultListModel?) {
        if (mResultList!!.isSuccess) {
            if (isAdded && isVisible) {
                totalCount = mResultList.data!!.totalPages
                totalListCount = mResultList.data!!.totalElements
                if (mResultList.data!!.content!!.size == 0 && mResultList.data!!.totalElements == 0) {
                    binding!!.searchResultText.text = String.format(
                        resources.getString(R.string.setting_result_list_count_information),
                        mResultList.data!!.totalElements
                    )
                    binding!!.searchList.visibility = View.GONE
                    binding!!.emptyView.visibility = View.VISIBLE
                    binding!!.recyclerBottomView.visibility = View.GONE
                } else {
                    if (page == 0) settingResultListAdapter!!.clear()
                    binding!!.searchResultText.text = String.format(
                        resources.getString(R.string.setting_result_list_count_information),
                        mResultList.data!!.totalElements
                    )
                    mResultList.data!!.content?.let { settingResultListAdapter!!.addItem(it) }
                    binding!!.emptyView.visibility = View.GONE
                    binding!!.searchList.visibility = View.VISIBLE
                    binding!!.recyclerBottomView.visibility = View.VISIBLE
                }
            }
        } else {
            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.common_0008),
                mResultList.message
            )
        }
    }

    override fun responseResultImpedanceValue(mImpedanceResultModel: ImpedanceResultModel?) {
        if (mImpedanceResultModel!!.isSuccess) {
            therapyViewDialog = TherapyViewDialog(requireContext(), mImpedanceResultModel)
            therapyViewDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
            therapyViewDialog!!.show()
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SettingResultEEGListContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    override fun update(objects: Array<Any>) {
        if (!isDetached && isAdded && isVisible) {
            page = 0
            requireActivity().runOnUiThread(Runnable {
                settingResultListAdapter!!.clear()
            })
            presenter!!.requestResultAllUserList(0, utcStartDate, utcEndDate)
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    fun moveSettingTherapyListFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val settingTherapyListFragment = SettingTherapyListFragment()
        fragmentManager.beginTransaction().remove(this@SettingResultEEGListFragment).commit()
        fragmentTransaction.replace(R.id.mainContent_layout, settingTherapyListFragment)
        fragmentTransaction.commit()
    }

    companion object {
        fun newInstance(): SettingResultEEGListFragment {
            val fragment = SettingResultEEGListFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}