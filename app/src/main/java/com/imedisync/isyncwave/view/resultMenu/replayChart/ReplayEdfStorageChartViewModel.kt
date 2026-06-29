package com.imedisync.isyncwave.view.resultMenu.replayChart

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.view.bluetooth.eeg.BleEEGCheckViewModel
import com.imedisync.isyncwave.view.resultMenu.localChartList.LocalChartListViewModel
import java.io.IOException

class ReplayEdfStorageChartViewModel : ViewModel(), DefaultLifecycleObserver {

    private val _uploadResponse by lazy { MutableLiveData<EEGUploadSuccessModel>()}
    val uploadResponse: LiveData<EEGUploadSuccessModel> by this::_uploadResponse

    private val _uploadState by lazy { MutableLiveData<LocalChartListViewModel.UploadState>()}
    val uploadState: LiveData<LocalChartListViewModel.UploadState> by this::_uploadState

    val previewExitModel = MutableLiveData(false)


    fun requestUploadMeasureData(filePPG: String, fileEC: String?, fileEO: String?, doctorId: String, patientId: String, eoTimeStampTime:String, ecTimeStampTime:String, mUploadType: String, notch : String) {
        NetworkServiceHelper.requestEEGUploadDataLocalV1(filePPG, fileEC, fileEO, eoTimeStampTime, ecTimeStampTime, doctorId, patientId, mUploadType, notch, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mResponseModel = mapper.readValue(responseModel!!.resultBody, EEGUploadSuccessModel::class.java)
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
                response.message = GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onServerError(responseModel: ResponseModel?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                if(responseModel != null){
                    response.message = responseModel.resultMessage
                }else{
                    response.message = GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                }
                _uploadResponse.value = response
            }

            override fun onUnAuthorization() {
                requestUploadMeasureDataForAccessToken(filePPG, fileEC, fileEO, eoTimeStampTime, ecTimeStampTime, doctorId, patientId, mUploadType, notch)
            }

            override fun onFailure(e: Exception?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                response.message = GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onUnRefreshToken() {
                _uploadState.postValue(LocalChartListViewModel.UploadState.TOKEN)
            }
        })
    }

    fun requestUploadMeasureDataForAccessToken(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String, notch : String) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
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
                response.message = GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                _uploadResponse.value = response
            }

            override fun onServerError(responseModel: ResponseModel?) {
                val response = EEGUploadSuccessModel()
                response.isSuccess = false
                if(responseModel != null){
                    response.message = responseModel.resultMessage
                }else{
                    response.message = GlobalApplication.globalContext?.getString(R.string.network_not_connect)
                }
                _uploadResponse.value = response
            }

            override fun onUnAuthorization() {
                _uploadState.postValue(LocalChartListViewModel.UploadState.TOKEN)
            }

            override fun onFailure(e: Exception?) {
                _uploadState.postValue(LocalChartListViewModel.UploadState.TOKEN)
            }

            override fun onUnRefreshToken() {
                _uploadState.postValue(LocalChartListViewModel.UploadState.TOKEN)
            }
        })
    }
}