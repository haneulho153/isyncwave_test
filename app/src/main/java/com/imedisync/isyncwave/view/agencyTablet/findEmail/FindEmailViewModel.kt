package com.imedisync.isyncwave.view.agencyTablet.findEmail

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.KeyCryptoUtil
import com.imedisync.isyncwave.model.login.FindIdResponseModel
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.result.ErrorBodyModel
import com.imedisync.isyncwave.model.result.ValidationErrorModel
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.SecureRandom

class FindEmailViewModel : ViewModel() , DefaultLifecycleObserver {

    private val _searchedEmail by lazy { MutableLiveData<String>() }
    val searchedEmail: LiveData<String> by this::_searchedEmail

    private var keyPair:KeyPair? = null
    var entryOrgName = null
    var entryFirstName = ""
    var entryLastName = ""
    var entryTel = ""
    var entryEncKey = ""

    enum class FindEmailInputType {
        FIRST_NAME,
        LAST_NAME,
        PHONE_NUMBER
    }

    private val _successResponseModel by lazy { MutableLiveData<FindIdResponseModel>() }
    val successResponseModel: LiveData<FindIdResponseModel> by this::_successResponseModel

    private val _serverErrorModel by lazy { MutableLiveData<ResponseModelV2>() }
    val serverErrorModel: LiveData<ResponseModelV2> by this::_serverErrorModel

    private val _errorResponseModelV2 by lazy { MutableLiveData<ErrorBodyModel>() }
    val errorResponseModelV2: LiveData<ErrorBodyModel> by this::_errorResponseModelV2

    private val _errorValidationResponse by lazy { MutableLiveData<ValidationErrorModel>() }
    val errorValidationResponse: LiveData<ValidationErrorModel> by this::_errorValidationResponse

    private val _rejectedValidationType by lazy { MutableLiveData<FindEmailInputType>() }
    val rejectedValidationType: LiveData<FindEmailInputType> by this::_rejectedValidationType

    fun requestSearchEmail(){
        if(entryFirstName.isEmpty()){
//            rejectedValidation.value = true
            _rejectedValidationType.value = FindEmailInputType.FIRST_NAME
            return
        }

        if(entryLastName.isEmpty()){
//            rejectedValidation.value = true
            _rejectedValidationType.value = FindEmailInputType.LAST_NAME
            return
        }

        if(entryTel.isEmpty()){
//            rejectedValidation.value = true
            _rejectedValidationType.value = FindEmailInputType.PHONE_NUMBER
            return
        }

        val keygen = KeyPairGenerator.getInstance("RSA")
        keygen.initialize(2048, SecureRandom())
        keyPair = keygen.genKeyPair()
        var rsaFirstName = KeyCryptoUtil.getRSAEncryptString(entryFirstName )
        var rsaLastName = KeyCryptoUtil.getRSAEncryptString(entryLastName)
        var rsaTel = KeyCryptoUtil.getRSAEncryptString(entryTel)
        var encKey = KeyCryptoUtil.KeytoPEM(keyPair!!.public)

        rsaFirstName = KeyCryptoUtil.sliceLineBreak(rsaFirstName)
        rsaLastName = KeyCryptoUtil.sliceLineBreak(rsaLastName)
        rsaTel = KeyCryptoUtil.sliceLineBreak(rsaTel)
//        encKey = KeyCryptoUtil.sliceLineBreak(encKey)

        NetworkServiceHelper.requestFindId(entryOrgName, rsaFirstName, rsaLastName, rsaTel, encKey , object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                if (responseModel?.resultCode == 201) {
                    val responseEmail = mapper.readValue(responseModel.resultBody, FindIdResponseModel::class.java)
                    _searchedEmail.value = KeyCryptoUtil.getRSADecryptStringOwnKey(responseEmail.email!!, keyPair!!.private)
                }else if(responseModel?.resultCode == 422){
                    _errorValidationResponse.value = mapper.readValue(responseModel.resultBody, ValidationErrorModel::class.java)
                }else{
//                    _errorResponseModelV2.value = mapper.readValue(responseModel?.resultBody, ErrorBodyModel::class.java)
                    val verificationModel = mapper.readValue(responseModel?.resultBody, ErrorBodyModel::class.java)
                    _errorResponseModelV2.postValue(verificationModel)
                }
            }

            override fun onNetworkConnectFailed() {}

            override fun onUnAuthorization() {}

            override fun onServerError(responseModel: ResponseModelV2?) {
                _serverErrorModel.postValue(responseModel)
            }

            override fun onFailure(e: Exception?) {}

            override fun onUnRefreshToken() {}
        })
    }
}