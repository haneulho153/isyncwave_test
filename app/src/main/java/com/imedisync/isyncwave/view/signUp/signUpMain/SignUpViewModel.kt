package com.imedisync.isyncwave.view.signUp.signUpMain

import androidx.core.util.PatternsCompat
import androidx.lifecycle.*
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.KeyCryptoUtil
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.IndustryListModel
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.model.login.EmailAuthCodeMode
import com.imedisync.isyncwave.model.login.IndustryRequestModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.result.ErrorBodyModel
import com.imedisync.isyncwave.model.result.ValidationErrorModel
import java.io.IOException
import java.util.regex.Pattern

class SignUpViewModel : ViewModel(), DefaultLifecycleObserver {

    val industryDepth = MutableLiveData<Int>()

    val emailUUID = MutableLiveData<String>()

    val responseVerification = MutableLiveData<VerificationCode>()
    enum class VerificationCode{
        SUCCESS,
        FAIL,
        EXPIRED
    }

    val emailValidationFail = MutableLiveData<Boolean>(false)
    val signUpComplete = MutableLiveData<Boolean>(false)

    private val _signUpFailResponseModel by lazy { MutableLiveData<ErrorBodyModel>() }
    val signUpFailResponseModel:LiveData<ErrorBodyModel> by this::_signUpFailResponseModel

    private val _emailAuthResponseModel by lazy { MutableLiveData<EmailAuthCodeMode>() }
    val emailAuthResponseModel: LiveData<EmailAuthCodeMode> by this::_emailAuthResponseModel

    private val _countryCodeListResponseModel by lazy { MutableLiveData<CountryCodeListResponseModel>() }
    val countryCodeListResponseModel: LiveData<CountryCodeListResponseModel> by this::_countryCodeListResponseModel

    private val _industryListModel by lazy { MutableLiveData<IndustryListModel>() }
    val industryListModel: LiveData<IndustryListModel> by this::_industryListModel

    private val _industryDetailModel by lazy { MutableLiveData<IndustryListModel>() }
    val industryDetailModel: LiveData<IndustryListModel> by this::_industryDetailModel

    private val _errorResponseModel by lazy { MutableLiveData<ResponseModel>() }
    val errorResponseModel: LiveData<ResponseModel> by this::_errorResponseModel

    private val _errorResponseModelV2 by lazy { MutableLiveData<ResponseModelV2>() }
    val errorResponseModelV2: LiveData<ResponseModelV2> by this::_errorResponseModelV2

    private val _errorValidationResponse by lazy { MutableLiveData<ValidationErrorModel>() }
    val errorValidationResponse: LiveData<ValidationErrorModel> by this::_errorValidationResponse

    //v1 baseModel
    private val _errorBaseModelV1 by lazy { MutableLiveData<BaseModel>() }
    val errorBaseModelV1 :LiveData<BaseModel> by this::_errorBaseModelV1

    val buttonEnabled = MutableLiveData<Boolean>(false)

    var entryInstituteName = ""
    var entryIndividualBool = false
    var entryInstituteBool = false

    var entryFirstname = ""
     var entryLastName = ""
     var entryEmail = ""
     var entryVerificationCode = ""
     var entryVerificationBool = false
     var entryPassword = ""
     var entryPasswordConfirmation = ""
     var entryCountry = ""
    var entryCountryId = 0
     var entryPhoneNumber = ""
     var entryAddress = ""
     var entryIndustryCategory = ""
    var entryIndustryCategoryId = 0
     var entryIndustryDetail = ""
    var entryIndustryDetailId = 0
     var entryBusinessLicenseNumber = ""
     var entryNursingInstitutionNumber = ""

    val rejectedInstituteName = MutableLiveData<Boolean>(false)
    val rejectedFirstname = MutableLiveData<Boolean>(false)
    val rejectedLastName = MutableLiveData<Boolean>(false)
    val rejectedEmail = MutableLiveData<Boolean>(false)
    val rejectedVerification = MutableLiveData<Boolean>(false)
    val rejectedPassword = MutableLiveData<Boolean>(false)
    val rejectedPasswordConfirmation = MutableLiveData<Boolean>(false)
    val rejectedCountry = MutableLiveData<Boolean>(false)
    val rejectedPhoneNumber = MutableLiveData<Boolean>(false)
    val rejectedAddress = MutableLiveData<Boolean>(false)
    val rejectedIndustryCategory = MutableLiveData<Boolean>(false)
    val rejectedIndustryDetail = MutableLiveData<Boolean>(false)

    val rejectedVerificationApi = MutableLiveData<Boolean>(false)

    val rejectedValidation = MutableLiveData<Boolean>(false)
    val passedExamination = MutableLiveData<Boolean>(false)

    val VALID_EMAIL_ADDRESS_REGEX = PatternsCompat.EMAIL_ADDRESS
    val VALID_PASSWORD_REGEX = Pattern.compile(
//        "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,20}$",
        "^(?=.*[a-zA-Z])(?=.*[!@#$%^*+=-])(?=.*[0-9]).{8,20}$",
        Pattern.CASE_INSENSITIVE
    )

    val VALID_AUTH_CODE_REGEX = Pattern.compile(
        "^(?=.*[a-zA-Z])(?=.*?[0-9]).{6,6}$",
        Pattern.CASE_INSENSITIVE
    )

    enum class SignUpInputDataType {
            INSTITUTE_NAME,
            FIRST_NAME,
            LAST_NAME,
            EMAIL,
            VERIFICATION,
            PASSWORD,
            PASSWORD_CONFIRM,
        COUNTRY,
            PHONE_NUMBER,
            ADDRESS,
        INDUSTRY,
        INDUSTRY_DETAIL,
            BUSINESS_LICENSE,
            NURSING_INSTITUTION

    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)

    }

    private fun isEmailValidation(): Boolean {
        return VALID_EMAIL_ADDRESS_REGEX.matcher(entryEmail).find()
    }

    private fun isPasswordValidation(): Boolean {
        return VALID_PASSWORD_REGEX.matcher(entryPassword)
            .find() // || VALID_PASSWORD_REGEX.matcher(password2).find()
    }

    private fun isAuthCodeValidation(): Boolean {
        return VALID_AUTH_CODE_REGEX.matcher(entryVerificationCode)
            .find() // || VALID_PASSWORD_REGEX.matcher(password2).find()
    }

    fun refreshButtonEnabled(){

        entryInstituteBool = if(entryIndividualBool) {
            true
        } else {
            entryInstituteName.isNotEmpty()
        }

        buttonEnabled.value = entryInstituteBool &&
                entryFirstname.isNotEmpty() &&
                entryLastName.isNotEmpty() &&
                isEmailValidation() &&
                isPasswordValidation() &&
                entryPassword == entryPasswordConfirmation &&
                entryCountry.isNotEmpty() &&
                entryPhoneNumber.isNotEmpty() &&
                entryAddress.isNotEmpty() &&
                entryIndustryCategory.isNotEmpty() &&
                entryIndustryDetail.isNotEmpty()
    }

    fun validationSignUpEntry(){
        rejectedValidation.value = false // 검수 초기화

        //기관 이름 검수
        entryInstituteBool = if(entryIndividualBool) {
            true
        } else {
            entryInstituteName.isNotEmpty()
        }

        if(!entryInstituteBool){
            rejectedInstituteName.value = true
            rejectedValidation.value = true
        }else{
            rejectedInstituteName.value = false
        }

        // 대표 성명 - 이름 검수
        if(entryFirstname.isEmpty() || entryFirstname.contains(" ")){ // 공백 포함 X
            rejectedFirstname.value = true
            rejectedValidation.value = true
        }else{
            rejectedFirstname.value = false
        }
        //대표 성명 - 성 검수
        if(entryLastName.isEmpty()){
            rejectedLastName.value = true
            rejectedValidation.value = true
        }else{
            rejectedLastName.value = false
        }
        // 이메일 형식 검수
        if(!isEmailValidation() ){
            rejectedEmail.value = true
            rejectedValidation.value = true
        }else{
            rejectedEmail.value = false
        }
        // 인증번호 확인 검수
//        if(!entryVerificationBool){
        if(!isAuthCodeValidation()){
            rejectedVerification.value = true
            rejectedValidation.value = true
        }else{
            rejectedVerification.value = false
        }
        // 비밀번호 형식 검수
        if(!isPasswordValidation() ){
            rejectedPassword.value = true
            rejectedValidation.value = true
        }else{
            rejectedPassword.value = false
        }
        // 비밀번호 확인 검수
        if( entryPassword != entryPasswordConfirmation || entryPasswordConfirmation.isEmpty() ){
            rejectedPasswordConfirmation.value = true
            rejectedValidation.value = true
        }else{
            rejectedPasswordConfirmation.value = false
        }
        // 국가 선택 검수
        if(entryCountry.isEmpty()){
            rejectedCountry.value = true
            rejectedValidation.value = true
        }else{
            rejectedCountry.value = false
        }
        // 전화번호 검수
        if(entryPhoneNumber.isEmpty()){
            rejectedPhoneNumber.value = true
            rejectedValidation.value = true
        }else{
            rejectedPhoneNumber.value = false
        }
        // 주소 검수
        if(entryAddress.isEmpty()){
            rejectedAddress.value = true
            rejectedValidation.value = true
        }else{
            rejectedAddress.value = false
        }
        // 산업 선택 검수
        if(entryIndustryCategory.isEmpty()){
            rejectedIndustryCategory.value = true
            rejectedValidation.value = true
        }else{
            rejectedIndustryCategory.value = false
        }
        // 산업 상세 선택 검수
        if(entryIndustryDetail.isEmpty()){
            rejectedIndustryDetail.value = true
            rejectedValidation.value = true
        }else{
            rejectedIndustryDetail.value = false
        }

        // 하나라도 검수 통과 하지 못할 시 검수 실패.
        passedExamination.value = !rejectedValidation.value!!
    }

    // 산업 목록 조회 API
    fun requestIndustryList(depth:Int, parent:Int) {
        NetworkServiceHelper.requestIndustryList(depth, parent, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val baseModel = mapper.readValue(responseModel!!.resultBody, IndustryListModel::class.java)
                    if (baseModel != null) {
                        if(depth == 1){
                            _industryListModel.postValue(baseModel)
                        }else{
                            _industryDetailModel.postValue(baseModel)
                        }
                    }
                } catch (e: IOException) { }
            }

            override fun onNetworkConnectFailed() {}

            override fun onServerError(responseModel: ResponseModel?) {
                _errorResponseModel.postValue(responseModel)
            }

            override fun onUnAuthorization() {}

            override fun onFailure(e: Exception?) {}

            override fun onUnRefreshToken() {}
        })
    }

    // 국가 목록 조회 API
    fun requestCreatePatientGetCountryCode() {
        NetworkServiceHelper.requestGetCountryInfo(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mCountryCodeModel = mapper.readValue(responseModel!!.resultBody, CountryCodeListResponseModel::class.java)
                    if (mCountryCodeModel != null) {
                        _countryCodeListResponseModel.postValue(mCountryCodeModel)
                    }
                } catch (e: IOException) {}
            }

            override fun onNetworkConnectFailed() {}

            override fun onServerError(responseModel: ResponseModel?) {
                _errorResponseModel.postValue(responseModel)
            }

            override fun onUnAuthorization() {}

            override fun onFailure(e: Exception?) {}

            override fun onUnRefreshToken() {}
        })
    }

    // 이메일 중복 체크

    fun requestEmailDuplicateCheck(){ // requestCheckEmailDuplicates
        emailValidationFail.value = false
        if(isEmailValidation()){ // 이메일 형식 체크
            NetworkServiceHelper.requestCheckEmailDuplicates(entryEmail, object : NPResponseHandler() {
                override fun onSuccess(responseModel: ResponseModel?) {
                    val mapper = JacksonUtil.newInstanceObjectMapper()
                    try {
                        val baseModel = mapper.readValue(responseModel!!.resultBody, BaseModel::class.java)
                        if(baseModel.isSuccess){
                            requestEmailAuthCode()
                        }else{
                            _errorBaseModelV1.value = baseModel
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }

                override fun onNetworkConnectFailed() {}

                override fun onServerError(responseModel: ResponseModel?) {
                    _errorResponseModel.postValue(responseModel)
                }

                override fun onUnAuthorization() {}

                override fun onFailure(e: Exception?) {}

                override fun onUnRefreshToken() {}
            })
        }else{ // 이메일 형식에 어긋남
            emailValidationFail.value = true
        }
    }

    // 이메일 인증 코드 발송
    fun requestEmailAuthCode(){
        NetworkServiceHelper.requestEmailAuthCode(entryEmail, "J", "KO", object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                if (responseModel?.resultCode == 201) {
                    val emailAuthCodeModel = mapper.readValue(responseModel.resultBody, EmailAuthCodeMode::class.java)
                    if (emailAuthCodeModel != null) {
                        emailUUID.value = emailAuthCodeModel.uuid
                        _emailAuthResponseModel.postValue(emailAuthCodeModel)
                    }
                }else if(responseModel?.resultCode == 422){
                    val validation = mapper.readValue(responseModel.resultBody, ValidationErrorModel::class.java)
                    _errorValidationResponse.postValue(validation)
                }
            }

            override fun onNetworkConnectFailed() {}

            override fun onUnAuthorization() {}

            override fun onServerError(responseModel: ResponseModelV2?) {
                _errorResponseModelV2.postValue(responseModel)
            }

            override fun onFailure(e: Exception?) {}

            override fun onUnRefreshToken() {}
        })
    }

    // 이메일 인증 코드 - 인증
    fun requestVerificationEmailCode(){

        if(isAuthCodeValidation()){
            NetworkServiceHelper.requestConfirmEmailAuthCode(entryVerificationCode, emailUUID.value.toString(), object : NPResponseHandlerV2() {
                override fun onSuccess(responseModel: ResponseModelV2?) {
                    val mapper = JacksonUtil.newInstanceObjectMapper()
                    if (responseModel?.resultCode == 200) {
                        responseVerification.value = VerificationCode.SUCCESS
                    }else if(responseModel?.resultCode == 400) {
                        val verificationModel = mapper.readValue(responseModel.resultBody, ErrorBodyModel::class.java)
                        if(verificationModel.code == "100001"){
                            responseVerification.value = VerificationCode.EXPIRED
                        }else{
                            responseVerification.value = VerificationCode.FAIL
                        }
                    }else if(responseModel?.resultCode == 422){
                        val validation = mapper.readValue(responseModel.resultBody, ValidationErrorModel::class.java)
                        _errorValidationResponse.postValue(validation)
                    }else{
                        responseVerification.value = VerificationCode.FAIL
                    }
                }

                override fun onNetworkConnectFailed() {}

                override fun onUnAuthorization() {}

                override fun onServerError(responseModel: ResponseModelV2?) {
                    _errorResponseModelV2.postValue(responseModel)
                }

                override fun onFailure(e: Exception?) {}

                override fun onUnRefreshToken() {}
            })
        }else{
            responseVerification.value = VerificationCode.FAIL
        }


    }

    fun requestSignUp(){
        var rsaEmail = KeyCryptoUtil.getRSAEncryptString(entryEmail)
        rsaEmail = rsaEmail.replace("\n", "")
        var rsaPassword = KeyCryptoUtil.getRSAEncryptString(entryPassword)
        rsaPassword = rsaPassword.replace("\n", "")
        val industryList = ArrayList<IndustryRequestModel>()
        industryList.add(IndustryRequestModel(entryIndustryCategoryId,entryIndustryCategory))
        industryList.add(IndustryRequestModel(entryIndustryDetailId,entryIndustryDetail))

        NetworkServiceHelper.requestSignUpMaster(entryInstituteName,
            entryInstituteBool,
            entryFirstname,
            entryLastName,
            rsaEmail,
            rsaPassword,
            entryCountryId,
            entryAddress,
            entryPhoneNumber,
            industryList,
            entryBusinessLicenseNumber,
            entryNursingInstitutionNumber
            , object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                if (responseModel?.resultCode == 201) {
//                    responseVerification.value = VerificationCode.SUCCESS
                    signUpComplete.value = true
                }
                else if(responseModel?.resultCode == 400) {
                    val verificationModel = mapper.readValue(responseModel.resultBody, ErrorBodyModel::class.java)
                    _signUpFailResponseModel.postValue(verificationModel)
                }
                else if(responseModel?.resultCode == 422){
                    val validation = mapper.readValue(responseModel.resultBody, ValidationErrorModel::class.java)
                    _errorValidationResponse.postValue(validation)
                }else{
                    val verificationModel = mapper.readValue(responseModel?.resultBody, ErrorBodyModel::class.java)
                    _signUpFailResponseModel.postValue(verificationModel)
                }
            }

            override fun onNetworkConnectFailed() {}

            override fun onUnAuthorization() {}

            override fun onServerError(responseModel: ResponseModelV2?) {
                _errorResponseModelV2.postValue(responseModel)
            }

            override fun onFailure(e: Exception?) {}

            override fun onUnRefreshToken() {}
        })
    }
}