package com.imedisync.isyncwave.view.resultMenu.localChartList

import android.app.Application
import android.util.Log
import androidx.lifecycle.*
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.FileUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.StringUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.PacketConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class LocalChartListViewModel(application: Application) : DefaultLifecycleObserver, AndroidViewModel(application) {

    private val _measureChartList by lazy { MutableLiveData<MutableList<EdfFileModel>>() }
    val measureChartList: LiveData<MutableList<EdfFileModel>> by this::_measureChartList

    private val _localChartList by lazy { MutableLiveData<MutableList<EdfFileModel>>() }
    val localChartList: LiveData<MutableList<EdfFileModel>> by this::_localChartList

    private val _uploadResponse by lazy { MutableLiveData<EEGUploadSuccessModel>() }
    val uploadResponse: LiveData<EEGUploadSuccessModel> by this::_uploadResponse

    private val _uploadState by lazy { MutableLiveData<UploadState>() }
    val uploadState: LiveData<UploadState> by this::_uploadState

    enum class UploadState {
        KEY_ERROR, TOKEN
    }

    private val _checkedList = MutableLiveData<ArrayList<Long>>(ArrayList())
    val checkedList: LiveData<ArrayList<Long>> by this::_checkedList

    lateinit var databaseDb: RoomBaseDB

    companion object {
        private val TAG = LocalChartListViewModel::class.java.simpleName
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        databaseDb = GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!
    }

    fun checkClear(){
        _checkedList.value?.clear()
    }
    fun updateCheckedList(num: Long) {
        val prev = _checkedList.value ?: return

        if (prev.contains(num)) {
            prev.remove(num)
        } else {
            prev.add(num)
        }
        _checkedList.value = prev
    }

    fun updateCheckedListAll(bool: Boolean) {
        val prev = _checkedList.value ?: return
        prev.clear()

        if (bool) {
            for (item in _localChartList.value!!) {
                prev.add(item.edfId!!)
            }
        } else {
            prev.clear()
        }
        _checkedList.value = prev
    }

    fun getRoomDBList(searchName: String, searchValue: String) { // 검색 조건 별 목록 조회
        viewModelScope.launch(Dispatchers.IO) {
            when (searchName) {
                Constants.NAME -> {
                    _localChartList.postValue(databaseDb.edfFileDao()
                        .getListLikeSearchName("%$searchValue%") as MutableList<EdfFileModel>)
                }
                Constants.CHART_NO -> {
                    _localChartList.postValue(databaseDb.edfFileDao()
                        .getListLikeSearchChartNumber("%$searchValue%") as MutableList<EdfFileModel>)
                }
                Constants.MEASURE_DATE -> {
                    if (searchValue.equals("")) {
                        _localChartList.postValue(databaseDb.edfFileDao()
                            .getAll() as MutableList<EdfFileModel>)
                    } else {
                        if (searchValue.length == 4) { //년 검색 2022
                            _localChartList.postValue(searchDate("${searchValue}0101000000", "${searchValue}1231235959"))
                        } else if (searchValue.length == 5) { //20221
                            _localChartList.postValue(searchDate(searchValue.substring(0, 3) + String.format("%02d", (searchValue.substring(3, 4)).toInt()) + "01000000", searchValue.substring(0, 4) + String.format("%02d", searchValue.substring(4, 5)
                                .toInt()) + "31235959"))
                        } else if (searchValue.length == 6) { //202201
                            _localChartList.postValue(searchDate("${searchValue}01000000", "${searchValue}31235959"))
                        } else if (searchValue.length == 8) { //20022012509
                            _localChartList.postValue(searchDate("${searchValue}000000", "${searchValue}235959"))
                        }
                    }
                }
                Constants.STORAGE_FILE_NAME -> {
                    _localChartList.postValue(databaseDb.edfFileDao()
                        .getListLikeSearchFileName("%$searchValue%") as MutableList<EdfFileModel>)
                }
            }
        }
    }

    fun searchDate(starDate: String, endDate: String): ArrayList<EdfFileModel> {
        val list = databaseDb.edfFileDao().getAll()
        val sortList = arrayListOf<EdfFileModel>()

        for (item in list) {
            val dateFormat_compare = SimpleDateFormat("yyyyMMddHHmmss")
            val dateFormat_standard = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")

            val date_st: Date = dateFormat_compare.parse(starDate) as Date
            val date_en: Date = dateFormat_compare.parse(endDate) as Date
            val date_now: Date = dateFormat_standard.parse(item.date) as Date
            if (date_st.time < date_now.time && date_now.time < date_en.time) {
                sortList.add(item)
            }
        }
        return sortList
    }

    fun getRoomDBList(measureId: Long) { // 검사 번호 별 목록 조회
        _measureChartList.value =
            databaseDb.edfFileDao().getMeasureList(measureId) as MutableList<EdfFileModel>
    }

    fun getRoomDBList() { // 전체 목록 조회
        viewModelScope.launch(Dispatchers.IO) {
            _localChartList.postValue(databaseDb.edfFileDao().getAll() as MutableList<EdfFileModel>)
        }
    }

    fun roomDBItemDelete() {
        val prev = _checkedList.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            for (num in prev) {
                var fileName = databaseDb.edfFileDao().getFileName(num)
                if (!fileName.isNullOrEmpty()) FileUtil.deleteDownloadedFile(getApplication<Application>().applicationContext, fileName)
                databaseDb.edfFileDao().deletePosition(num)
            }
            prev.clear()
            _localChartList.postValue(databaseDb.edfFileDao().getAll() as MutableList<EdfFileModel>)
            _checkedList.postValue(prev)
        }
    }

    fun chartItemUpload(position : ArrayList<Long>) {
        var fileNamePPG = ""
        var fileNameEC = ""
        var fileNameEO = ""
        lateinit var model : EdfFileModel
        val typeArray = booleanArrayOf(false, false, false)
        for (check in 0 until position.size) {
            for (chart in 0 until _localChartList.value!!.size) {
                var lo = _localChartList.value ?: return
                if (lo[chart].edfId == position[check]){
                    model = lo[chart]
                    when (lo[chart].chartType) {
                        "PPG" -> {
                            fileNamePPG = lo[chart].fileName!!
                            typeArray[2] = true
                        }
                        "EC" -> {
                            fileNameEC = lo[chart].fileName!!
                            typeArray[0] = true
                        }
                        "EO" -> {
                            fileNameEO = lo[chart].fileName!!
                            typeArray[1] = true
                        }
                        "EEG" -> {
                            val file = File(GlobalApplication.instance!!.filesDir.toString() + "/" + lo[chart].fileName!!)
                            val loader = FileSignalLoader.Builder()
                                .reference(file)
                                .converter(PacketConverter.defaultTimeConverter()).build()
                            val markers = loader.markers()
                            if (markers.filter { it.getAnnotations().contains("EC") }.isNotEmpty()) {
                                fileNameEC = lo[chart].fileName!!
                                typeArray[0] = true
                            }
                            if (markers.filter { it.getAnnotations().contains("EO") }.isNotEmpty()) {
                                fileNameEO = lo[chart].fileName!!
                                typeArray[1] = true
                            }

                        }
                    }
                }
            }
        }
        val ref = arrayOf("EC", "EO", "PPG")
        val sb = ArrayList<String>(3)
        for (i in typeArray.indices) {
            if (typeArray[i]) {
                sb.add(ref[i])
            }
        }
        val uploadType = sb.joinToString(",") { it }
        requestUploadMeasureData(fileNamePPG, fileNameEC, fileNameEO,
            model.mDoctorID!!, model.mPatientID!!, model.eoTimeStampTime!!,
            model.ecTimeStampTime!!, uploadType,
            model.noiseFilter)
    }

    fun chartItemUpload(mPosition: Int) {
        val roomModel = _localChartList.value?.get(mPosition)
        if (roomModel != null) {
            val mFile = File(GlobalApplication.instance!!.filesDir, roomModel.fileName!!)
            val keyString = StringUtil.digest(mFile, "SHA-256")

            if (keyString == roomModel.secretKey) {
                var fileNamePPG = ""
                var fileNameEC = ""
                var fileNameEO = ""
                when (roomModel.chartType) {
                    "PPG" -> fileNamePPG = roomModel.fileName!!
                    "EC" -> fileNameEC = roomModel.fileName!!
                    "EO" -> fileNameEO = roomModel.fileName!!
                    "EEG" -> {
                        fileNameEC = roomModel.fileName!!
                        fileNameEO = roomModel.fileName!!
                    }
                }

                requestUploadMeasureData(fileNamePPG, fileNameEC, fileNameEO, roomModel.mDoctorID!!,
                    roomModel.mPatientID!!, roomModel.eoTimeStampTime!!, roomModel.ecTimeStampTime!!,
                    "EC,EO", roomModel.noiseFilter)
            } else {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                response.message =
                    GlobalApplication.globalContext?.getString(R.string.security_error_room_chart_data_message)
                _uploadResponse.value = response
            }
        }
    }

    fun requestUploadMeasureData(filePPG: String, fileEC: String?, fileEO: String?, doctorId: String, patientId: String, eoTimeStampTime: String, ecTimeStampTime: String, mUploadType: String, notch: String) {
        NetworkServiceHelper.requestEEGUploadDataLocalV1(filePPG, fileEC, fileEO, eoTimeStampTime, ecTimeStampTime, doctorId, patientId, mUploadType, notch, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mResponseModel =
                        mapper.readValue(responseModel!!.resultBody, EEGUploadSuccessModel::class.java)
                    if (mResponseModel != null) {
                        _uploadResponse.value = mResponseModel
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }

            override fun onNetworkConnectFailed() {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                response.message =
                    GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onServerError(responseModel: ResponseModel?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                if (responseModel != null) {
                    response.message = responseModel.resultMessage
                } else {
                    response.message =
                        GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                }
                _uploadResponse.value = response
            }

            override fun onUnAuthorization() {
                requestUploadMeasureDataForAccessToken(filePPG, fileEC, fileEO, eoTimeStampTime, ecTimeStampTime, doctorId, patientId, mUploadType, notch)
            }

            override fun onFailure(e: Exception?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                response.message =
                    GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onUnRefreshToken() {
                _uploadState.postValue(UploadState.TOKEN)
            }
        })
    }

    fun requestUploadMeasureDataForAccessToken(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String, notch: String) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData =
                        mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        CommonUtil.setAccessToken(mData)
                        requestUploadMeasureData(filePPG, fileEC, fileEO, doctorId, patientId, eoTime, ecTime, mUploadType, notch)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }

            override fun onNetworkConnectFailed() {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                response.message =
                    GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onServerError(responseModel: ResponseModel?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                if (responseModel != null) {
                    response.message = responseModel.resultMessage
                } else {
                    response.message =
                        GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                }
                _uploadResponse.value = response
            }

            override fun onUnAuthorization() {
                _uploadState.postValue(UploadState.TOKEN)
            }

            override fun onFailure(e: Exception?) {
                _uploadState.postValue(UploadState.TOKEN)
            }

            override fun onUnRefreshToken() {
                _uploadState.postValue(UploadState.TOKEN)
            }
        })
    }
}