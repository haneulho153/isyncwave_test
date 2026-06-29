package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.result.SendEmailResultModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import com.imedisync.isyncwave.view.bluetooth.eeg.BleEEGCheckViewModel
import java.io.IOException

class ResultAnalysisPageViewModel : ViewModel(),DefaultLifecycleObserver {

    private val _showErrorMessage by lazy { MutableLiveData<String>() }
    val showErrorMessage : LiveData<String> by this::_showErrorMessage

    private val _mResponseModel by lazy { MutableLiveData<SendEmailResultModel>() }
    val mResponseModel : LiveData<SendEmailResultModel> by this::_mResponseModel

    private val _convertMode by lazy { MutableLiveData<BleEEGCheckViewModel.ConvertModes>() }
    val convertMode : LiveData<BleEEGCheckViewModel.ConvertModes> by this::_convertMode

    init {


    }

//    fun responseUploadMeasureData(model : SendEmailResultModel) {
//
//    }

    fun requestEmilShareResult(careList : Array<String>) {
        NetworkServiceHelper.requestEmilShareResult(careList,object : NPResponseHandler() {
            override fun onSuccess(responseModel : ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mResponseModel = mapper.readValue(responseModel!!.resultBody, SendEmailResultModel::class.java)
                    if (mResponseModel != null) {
                        if (mResponseModel.isSuccess) {
                            _mResponseModel.postValue(mResponseModel)
                        } else {
                            _mResponseModel.postValue(mResponseModel)
                            _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.ERROR)
                        }
                    }
                } catch (e : IOException) {
                    e.printStackTrace()
                }
            }

            override fun onNetworkConnectFailed() {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
            }

            override fun onServerError(responseModel : ResponseModel?) {
                if (responseModel != null) {
                    _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.ERROR)
                } else {
                    _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
                }
            }

            override fun onUnAuthorization() {
                requestEmilShareResultForAccessToken(careList)
            }

            override fun onFailure(e : Exception?) {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
            }

            override fun onUnRefreshToken() {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.REFRESH_FAIL)
            }
        })
    }

    fun requestEmilShareResultForAccessToken(careList : Array<String>) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        CommonUtil.setAccessToken(mData)
                        requestEmilShareResult(careList)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }

            override fun onNetworkConnectFailed() {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
            }

            override fun onServerError(responseModel: ResponseModel?) {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.ERROR)
            }

            override fun onUnAuthorization() {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.REFRESH_FAIL)
            }

            override fun onFailure(e: Exception?) {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.REFRESH_FAIL)
            }

            override fun onUnRefreshToken() {
                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.REFRESH_FAIL)
            }
        })
    }


}