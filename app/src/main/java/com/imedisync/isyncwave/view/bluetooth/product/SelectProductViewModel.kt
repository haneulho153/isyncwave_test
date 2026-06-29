package com.imedisync.isyncwave.view.bluetooth.product

import android.R.array
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.product.PaymentProductCheckModel
import com.imedisync.isyncwave.model.product.PaymentsOrgPackagesModel
import java.util.*
import java.util.stream.Collectors.toList
import kotlin.collections.ArrayList


class SelectProductViewModel : ViewModel(), DefaultLifecycleObserver {
    private val _check by lazy { MutableLiveData<PaymentProductCheckModel>() }
    val checkLiveData : LiveData<PaymentProductCheckModel> by this::_check

    private val _data by lazy { MutableLiveData<MutableList<PaymentsOrgPackagesModel>>() }
    val liveData : LiveData<MutableList<PaymentsOrgPackagesModel>> by this::_data

    fun dataChecked(position : Int, check : Boolean){
        _data.value?.get(position)?.checked = check
        _check.postValue(PaymentProductCheckModel(position, check))
    }

    fun responsePaymentsOrgPackages(model: PaymentsOrgPackagesModel){

    }

    fun requestPaymentsOrgPackages() {
        NetworkServiceHelper.requestPaymentsOrgPackages(object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                if (responseModel?.resultCode == 200) {
                    val mResponseModel: Array<PaymentsOrgPackagesModel> = mapper.readValue(responseModel!!.resultBody, Array<PaymentsOrgPackagesModel>::class.java)
                    val list : MutableList<PaymentsOrgPackagesModel> = mResponseModel.toMutableList()
                    if (mResponseModel != null) {
                        _data.postValue(list)
                    }
                }
            }

            override fun onNetworkConnectFailed() {
//                if (mIsAlive) {
//                    _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
//                }
            }

            override fun onServerError(responseModel: ResponseModelV2?) {
//                if (mIsAlive) {
//                    if (responseModel != null) {
//                        _mResponseModel.postValue(responseModel)
//                        _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.ERROR)
//                    } else {
//                        _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
//                    }
//                }
            }

            override fun onUnAuthorization() {
//                requestUploadMeasureDataForAccessToken(filePPG, fileEC, fileEO, eoTimeStampTime, ecTimeStampTime, doctorId, patientId, mUploadType)
            }

            override fun onFailure(e: Exception?) {
//                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.FAIL)
            }

            override fun onUnRefreshToken() {
//                _convertMode.postValue(BleEEGCheckViewModel.ConvertModes.REFRESH_FAIL)
            }
        })
    }
}