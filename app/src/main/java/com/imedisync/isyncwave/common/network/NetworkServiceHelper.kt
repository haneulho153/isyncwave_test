package com.imedisync.isyncwave.common.network

import android.annotation.SuppressLint
import android.os.AsyncTask
import android.util.Log
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.convertValue
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PASSWORD_REGISTER
import com.imedisync.isyncwave.common.Constants.PASSWORD_UPDATE
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.network.NetworkConstants.API_CREATE_QNA_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_DELETE_USER
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_AVAILABLE_POINT
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_BRAIN_DOWNLOAD
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_CHART_NUMBER_CREATE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_COUNTRY_INFO
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_DEVICE_VERSION
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_DOCTOR_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_MEASURE_PATIENT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_ORG_DEPARTMENTS
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_PATIENT_EEG_HISTORY
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_PATIENT_INFO
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_PATIENT_THERAPY_HISTORY
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_PIN_STATUS
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_POINT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_QNA_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_QNA_TYPE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_QNA_VIEW
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_REQUEST_THERAPY
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_SELECT_PROFILE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_SELECT_USER_INFO
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_SETTING_USER_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_TERMS
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_THERAPY_PATIENT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_TREATMENT_ALL_PATIENT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_TREATMENT_IMPEDANCE_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_TREATMENT_ONE_PATIENT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_TREATMENT_THERAPY_PATIENT_LIST
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_UPDATE_QNA
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_USER_EMAIL_DUPLICATES
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_USER_GUIDE_DOWNLOAD_LINK
import com.imedisync.isyncwave.common.network.NetworkConstants.API_GET_WAVE_DEVICE_VERSION
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_ADD_PROFILE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_CHANGE_PASSWORD_CODE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_CREATE_PROFILE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_FIND_PASSWORD_CONFIRM_CODE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_FIND_PASSWORD_EMAIL
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_FIRST_PASSWORD_CHANGE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_FIRST_PASSWORD_REGISTER
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_FIRST_PASSWORD_RESET
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_LOGIN_V3
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_LOGOUT
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_MEASURE_UPLOAD_IMPEDANCE_DATA
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_MODIFY_PROFILE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_PERSONAL_AGREEMENT_SIGN
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_PIN_RETURN
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_QNA_DELETE
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_REGISTER
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_REQUEST_STATUS
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_REQUEST_STATUS_V2
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_REQUEST_THERAPY_MULTI
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_REQUEST_THERAPY_NEW
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_SUMMARY_RESULT
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_TOKEN_REFRESH
import com.imedisync.isyncwave.common.network.NetworkConstants.API_POST_USER_UPDATE
import com.imedisync.isyncwave.common.util.*
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.IndustryRequestModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.patient.CreatePatientModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionStatusModel
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.login.UserStartActivity
import com.imedisync.isyncwave.view.main.MainActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.File
import java.io.IOException
import java.net.ConnectException
import java.net.URLEncoder
import java.util.*
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException


object NetworkServiceHelper {
    // Headers value
    const val HEADER_CONTENT_TYPE_VALUE = "application/json; charset=UTF-8"
    private const val TIME_MILLI_SECOND = 1000L

    /**
     * header request type : json
     */
    private val REQUEST_MEDIA_TYPE : MediaType? = HEADER_CONTENT_TYPE_VALUE.toMediaTypeOrNull()
    private var sHttpClient: OkHttpClient? = null
    private val client: OkHttpClient?
        private get() {
            if (sHttpClient == null) sHttpClient = OkHttpClient()
            return sHttpClient
        }

    var count = 0
    /**
     * RequestBody 생성.
     *
     * @param bodyMap
     * @return
     * @throws
     */
    @Throws(Exception::class)
    private fun getRequestBody(bodyMap: Map<String, Any?>): RequestBody {
        val jsonBody = JacksonUtil.newInstanceObjectMapper().writeValueAsString(bodyMap)
        return RequestBody.create(REQUEST_MEDIA_TYPE, jsonBody)
    }

    /**
     * RequestBody 생성.
     *
     * @param jsonBody
     * @return
     * @throws
     */
    @Throws(Exception::class)
    private fun getRequestBody(jsonBody: String): RequestBody {
        return RequestBody.create(REQUEST_MEDIA_TYPE, jsonBody)
    }

    /**
     * * 기관용 Tablet API
     * *
     * //9. 공통 기능 API
     */
    fun requestDeviceFirmwareVersion(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .addHeader("Content-Type", "application/json")
                            .url(String.format(API_GET_WAVE_DEVICE_VERSION(), Constants.DEVICE_TYPE_WAVE + "&uid=" + SharedPreferencesUtil.adminUUID + "&kind=ONE"))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestDeviceVersion(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .url(API_GET_DEVICE_VERSION())
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetCountryInfo(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
//                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_COUNTRY_INFO()))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestGetTerms(type: String?, lang: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_TERMS(), type, lang, 2))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestEdfDownload(downloadType: String?, measureId: Int,
                           npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val bodyMap: Map<String, Any?> = HashMap()
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_BRAIN_DOWNLOAD(), downloadType, measureId))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestDeleteUser(uid: String, password: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val valueList = LinkedList<String>()
                valueList.add(uid)
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["uid"] = SharedPreferencesUtil.adminUUID
                bodyMap["password"] = password
                bodyMap["uidList"] = valueList
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_DELETE_USER())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestSelectUserInfo(uid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_SELECT_USER_INFO(), "uid=$uid"))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestCheckEmailDuplicates(email: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["email"] = email
//                    bodyMap["uid"] = SharedPreferencesUtil.adminUUID
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
//                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_GET_USER_EMAIL_DUPLICATES())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestPinLogout(uid: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = uid
                    bodyMap["token"] = SharedPreferencesUtil.pushToken
                    bodyMap["deviceId"] = SharedPreferencesUtil.deviceId
                    bodyMap["deviceType"] = Constants.DEVICE_TYPE
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_LOGOUT())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestSecurePassword(adminUid: String, uid: String, password: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["adminUid"] = adminUid
                    bodyMap["uid"] = uid
                    bodyMap["pin"] = password
                    bodyMap["token"] = SharedPreferencesUtil.pushToken
                    bodyMap["deviceId"] = SharedPreferencesUtil.deviceId
                    bodyMap["deviceType"] = "AOS"
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_FIRST_PASSWORD_CHANGE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestCreateSecurePassword(adminUid: String, uid: String, password: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["adminUid"] = adminUid
                    bodyMap["uid"] = uid
                    bodyMap["pin"] = password
                    bodyMap["deviceId"] = SharedPreferencesUtil.deviceId
                    bodyMap["deviceType"] = "AOS"
                    bodyMap["token"] = SharedPreferencesUtil.pushToken
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_FIRST_PASSWORD_REGISTER())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestResetPassword(uid: String, password: String, newPassWord : String, updateType : String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    if(updateType.equals(PASSWORD_UPDATE)){
                        bodyMap["uid"] = uid
                        bodyMap["currentPwd"] = password
                        bodyMap["newPwd"] = newPassWord
                        bodyMap["pwdType"] = PASSWORD_UPDATE
                    }else{
                        bodyMap["uid"] = uid
                        bodyMap["newPwd"] = newPassWord
                        bodyMap["pwdType"] = PASSWORD_REGISTER
                    }

                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_FIRST_PASSWORD_RESET())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPushRegister(pushToken: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["token"] = pushToken
                    bodyMap["type"] = Constants.DEVICE_TYPE
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_REGISTER())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestLoginEmail(mEmail: String?, mPassword: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["token"] = SharedPreferencesUtil.pushToken
                    bodyMap["deviceId"] = SharedPreferencesUtil.deviceId
                    bodyMap["deviceType"] = "AOS"
                    bodyMap["email"] = mEmail
                    bodyMap["password"] = mPassword

                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .url(API_POST_LOGIN_V3())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestAccessToken(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: Map<String, Any?> = HashMap()
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.refreshToken)
                            .url(String.format(API_POST_TOKEN_REFRESH()))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPinReturn(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["deviceType"] = "AOS"
                    bodyMap["token"] = SharedPreferencesUtil.accessToken
                    bodyMap["deviceId"] = SharedPreferencesUtil.deviceId
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.refreshToken)
                            .url(String.format(API_POST_PIN_RETURN()))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /2. 사용자 공통 User Controller
     */
    @JvmStatic
    fun requestUserFindPasswordChange(mEmail: String?, code: String?, password: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["email"] = mEmail
                    bodyMap["verifyCode"] = code
                    bodyMap["password"] = password
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .url(API_POST_CHANGE_PASSWORD_CODE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestUserFindPasswordConfirmCode(mEmail: String?, code: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["email"] = mEmail
                    bodyMap["code"] = code
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .url(API_POST_FIND_PASSWORD_CONFIRM_CODE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestUserFindPasswordEmail(mEmail: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["email"] = mEmail
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .url(API_POST_FIND_PASSWORD_EMAIL())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestSettingUserList(page: Int, userType: String, searchName: String, searchValue: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    var param = ("&page=" + page
                            + "&type=" + userType
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID
                            + "&size=" + 10)
                    if (searchValue.trim { it <= ' ' }.length != 0) param += "&searchValue=$searchValue&searchName=$searchName"
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_SETTING_USER_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestUserGuideLink(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    var param: String? = null
                    if (SharedPreferencesUtil.sharedmemoryUserGuideVersion != 0) {
//                        param = "&ver=" + SharedPreferencesUtil.sharedmemoryUserGuideVersion
                    }
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_USER_GUIDE_DOWNLOAD_LINK(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /3. 사용자 조직 조회 Organization Controller
     */
    @JvmStatic
    fun requestOrgDepartments(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_ORG_DEPARTMENTS(), "uid=" + SharedPreferencesUtil.subDoctorUID))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestUserProfileList(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: Map<String, Any?> = HashMap()
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_SELECT_PROFILE()))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPinStatus(adminUid: String, uid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: Map<String, Any?> = HashMap()
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_PIN_STATUS(), "adminUid=$adminUid&uid=$uid"))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetDoctorList(type: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_DOCTOR_LIST(), "type=$type"))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /4. 분석 요청 Wave Controller
     */

    fun requestEEGUploadDataLocalV1(filePPG: String?, fileEC: String?, fileEO: String?, eotTimestamp: String, ecTimestamp: String, mDoctorId: String?, mPatientId: String, mUploadType: String, notch : String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                Log.d("TEST_EEG", "eotimestamp = $eotTimestamp")
                Log.d("TEST_EEG", "ectimestamp = $ecTimestamp")
                Log.d("TEST_EEG", "TEST_EEG AUTH ID:" + SharedPreferencesUtil.measureDoctorUID)
                Log.d("TEST_EEG", "TEST_EEG AUTH mPatientId:$mPatientId")
                Log.d("TEST_EEG", "uploadType : "+ mUploadType)
                Log.d("TEST_EEG", "noiseFilter : "+ SharedPreferencesUtil.filterValue.toString())
                Log.d("TEST_EEG", "addFormDataPart : "+ SharedPreferencesUtil.filterValue.toString())

                val deviceAddress = BLEAdapter.getLastConnectedDevice()

                return try {
                    val requestBody: RequestBody
                    requestBody = if (mUploadType == "EO") {
                        val mType = "EO"
                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)

                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mEOfiles.lastModified().toString())
                            .build()
                    } else if (mUploadType == "EC") {
                        val mType = "EC"
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        Log.d("EC", "EC : " + mECfiles.name + " " +  " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    } else if(mUploadType == "EC,EO"){
                        val mType = "EC,EO"
                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        Log.d("ECEO ",  "mECfiles : " + mECfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        Log.d("TEST_EEG", "mECfiles = " + mECfiles.path + "/" + mECfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    }else if(mUploadType == "PPG") {
                        val mType = "PPG"
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("ECEO ",  "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mPPGfiles.lastModified().toString())
                            .build()
                    } else if (mUploadType == "EC,PPG") {
                        val mType = mUploadType
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        Log.d("ECEO ",  "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    } else if (mUploadType == "EO,PPG") {
                        val mType = mUploadType
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)
                        Log.d("ECEO ",  "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", notch)
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mEOfiles.lastModified().toString())
                            .build()
                    } else {
                        val mType = "EC,EO,PPG"
                        Log.d("ECEO ", "EC 1321312: " + fileEC+ " " +"EO"+fileEO + "PPG : " +filePPG + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)

                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("ECEO ", "EC : " + mECfiles.name + " " +"EO"+ mEOfiles.name + "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)

                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        Log.d("TEST_EEG", "mEOfiles = " + mEOfiles.path + "/" + mEOfiles.name)
                        Log.d("TEST_EEG", "mECfiles = " + mECfiles.path + "/" + mECfiles.name)


                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", SharedPreferencesUtil.filterValue.toString())
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eotTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    }
                    val request = Request.Builder()
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(NetworkConstants.API_POST_MEASURE_UPLOAD_DATA_V3())
                        .post(requestBody)
                        .build()
                    val client = OkHttpClient.Builder()
                        .connectTimeout(5, TimeUnit.MINUTES)
                        .readTimeout(5, TimeUnit.MINUTES)
                        .writeTimeout(5, TimeUnit.MINUTES)
                        .build()
                    try{
                        val response = client.newCall(request).execute()
                        responseModel = ResponseModel(response)
                        responseModel
                    } catch (e: TimeoutException){
                        val errorResponseModel = ResponseModel()
                        errorResponseModel.exception = e
                        errorResponseModel
                    }
                }catch (e: ConnectException) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestEEGUploadDataV1(filePPG: String?, fileEC: String?, fileEO: String?, eoTimestamp: String, ecTimestamp: String, mDoctorId: String?, mPatientId: String, mUploadType: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                Log.d("TEST_EEG", "eotimestamp = $eoTimestamp")
                Log.d("TEST_EEG", "ectimestamp = $ecTimestamp")
                Log.d("TEST_EEG", "TEST_EEG AUTH ID:" + SharedPreferencesUtil.measureDoctorUID)
                Log.d("TEST_EEG", "TEST_EEG AUTH mPatientId:$mPatientId")
                Log.d("TEST_EEG", "uploadType : "+ mUploadType)
                Log.d("TEST_EEG", "noiseFilter : "+ SharedPreferencesUtil.filterValue.toString())

                val deviceAddress = BLEAdapter.getLastConnectedDevice()

                return try {
                    val requestBody: RequestBody
                    requestBody = if (mUploadType == "EO") {
                        val mType = "EO,PPG"
                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("noiseFilter", SharedPreferencesUtil.filterValue.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("eoTimestamp", eoTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mEOfiles.lastModified().toString())
                            .build()
                    } else if (mUploadType == "EC") {
                        val mType = "EC,PPG"
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        Log.d("EC", "EC : " + mECfiles.name + " " + "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("noiseFilter", SharedPreferencesUtil.filterValue.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("eoTimestamp", eoTimestamp.toString())
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    }  else if (mUploadType == "PPG") {
                        val mType = "PPG"
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("TEST_EEG", "PPG   = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("noiseFilter", SharedPreferencesUtil.filterValue.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("eoTimestamp", eoTimestamp.toString())
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mPPGfiles.lastModified().toString())
                            .build()
                    }else {
                        val mType = "EC,EO,PPG"
                        Log.d("ECEO ", "EC 1321312: " + fileEC+ " " +"EO"+fileEO + "PPG : " +filePPG + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)

                        val mEOfiles = File(GlobalApplication.instance!!.filesDir, fileEO)
                        val mECfiles = File(GlobalApplication.instance!!.filesDir, fileEC)
                        val mPPGfiles = File(GlobalApplication.instance!!.filesDir, filePPG)
                        Log.d("ECEO ", "EC : " + mECfiles.name + " " +"EO"+ mEOfiles.name + "PPG : " + mPPGfiles.name + " uuid : " + mPatientId + "uid : " + SharedPreferencesUtil.measureDoctorUID + "uploadType : " + mType)

                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        Log.d("TEST_EEG", "mEOfiles = " + mEOfiles.path + "/" + mEOfiles.name)
                        Log.d("TEST_EEG", "mECfiles = " + mECfiles.path + "/" + mECfiles.name)


                        Log.d("TEST_EEG", "mPPGfiles = " + mPPGfiles.path + "/" + mPPGfiles.name)
                        MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("EC", mECfiles.name, RequestBody.create(MultipartBody.FORM, mECfiles))
                            .addFormDataPart("EO", mEOfiles.name, RequestBody.create(MultipartBody.FORM, mEOfiles))
                            .addFormDataPart("PPG", mPPGfiles.name, RequestBody.create(MultipartBody.FORM, mPPGfiles))
                            .addFormDataPart("uuid", mPatientId)
                            .addFormDataPart("uid", SharedPreferencesUtil.measureDoctorUID.toString())
                            .addFormDataPart("uploadType", mType)
                            .addFormDataPart("noiseFilter", SharedPreferencesUtil.filterValue.toString())
                            .addFormDataPart("ecTimestamp", ecTimestamp.toString())
                            .addFormDataPart("eoTimestamp", eoTimestamp.toString())
                            .addFormDataPart("battery", SharedPreferencesUtil.waveBatteryInfo.toString())
                            .addFormDataPart("deviceId", deviceAddress.toString())
                            .addFormDataPart("measureTime",  mECfiles.lastModified().toString())
                            .build()
                    }
                    val request = Request.Builder()
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(NetworkConstants.API_POST_MEASURE_UPLOAD_DATA_V3())
                        .post(requestBody)
                        .build()
                    val client = OkHttpClient.Builder()
                        .connectTimeout(5, TimeUnit.MINUTES)
                        .readTimeout(5, TimeUnit.MINUTES)
                        .writeTimeout(5, TimeUnit.MINUTES)
                        .build()
                    try{
                        val response = client.newCall(request).execute()
                        responseModel = ResponseModel(response)
                        responseModel
                    } catch (e: TimeoutException){
                        val errorResponseModel = ResponseModel()
                        errorResponseModel.exception = e
                        errorResponseModel
                    }
                }catch (e: ConnectException) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestEEGUploadImpedanceData(mChannelList: Map<String?, Any?>, careId: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["careId"] = careId
                    bodyMap["fp1"] = mChannelList["fp1"]
                    bodyMap["fp2"] = mChannelList["fp2"]
                    bodyMap["f7"] = mChannelList["f7"]
                    bodyMap["f4"] = mChannelList["f4"]
                    bodyMap["fz"] = mChannelList["fz"]
                    bodyMap["f3"] = mChannelList["f3"]
                    bodyMap["f8"] = mChannelList["f8"]
                    bodyMap["t3"] = mChannelList["t3"]
                    bodyMap["c3"] = mChannelList["c3"]
                    bodyMap["cz"] = mChannelList["cz"]
                    bodyMap["c4"] = mChannelList["c4"]
                    bodyMap["t4"] = mChannelList["t4"]
                    bodyMap["t5"] = mChannelList["t5"]
                    bodyMap["p3"] = mChannelList["p3"]
                    bodyMap["pz"] = mChannelList["pz"]
                    bodyMap["p4"] = mChannelList["p4"]
                    bodyMap["t6"] = mChannelList["t6"]
                    bodyMap["o1"] = mChannelList["o1"]
                    bodyMap["o2"] = mChannelList["o2"]
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_MEASURE_UPLOAD_IMPEDANCE_DATA())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetSummaryResult(mPatientCareID: String?, requestId: String? , hrvRequestId: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: Map<String, Any?> = HashMap()
                    val requestBody = getRequestBody(bodyMap)
                    var url = if (requestId != null) "&requestId=" + requestId else ""
                    url += if(hrvRequestId != null) "&hrvRequestId=" + hrvRequestId else ""

                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_POST_SUMMARY_RESULT(), mPatientCareID,
                                SharedPreferencesUtil.subDoctorUID + url))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /5. 환자 관리 Patient Controller
     */
    fun requestPostCreatePatient(user: CreatePatientModel, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["chartNo"] = user.data!!.chartNo.toString()
                    bodyMap["docNo"] = user.data!!.docNo
                    bodyMap["lastName"] = user.data!!.lastName
                    bodyMap["firstName"] = user.data!!.firstName
                    bodyMap["birth"] = user.data!!.birth.toString()
                    bodyMap["gender"] = user.data!!.gender.toString()
                    bodyMap["phone"] = user.data!!.phone.toString()
                    bodyMap["hand"] = user.data!!.hand.toString()
                    bodyMap["countryCode"] = user.data!!.countryCode.toString()
                    bodyMap["email"] = user.data!!.email
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_CREATE_PROFILE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPatientEEGHistory(uuid: String, page: Int, type: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val param = ("&page=" + page
                        + "&uuid=" + uuid
                        + "&uid=" + SharedPreferencesUtil.subDoctorUID
                        + "&type=" + type)
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_PATIENT_EEG_HISTORY(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPatientTherapyHistory(uuid: String, page: Int, type: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val param = ("&page=" + page
                        + "&uuid=" + uuid
                        + "&uid=" + SharedPreferencesUtil.subDoctorUID
                        + "&type=" + type)
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_PATIENT_THERAPY_HISTORY(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPatientCard(uuid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_PATIENT_INFO(), "uuid=" + uuid + "&uid=" + SharedPreferencesUtil.subDoctorUID))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetMeasurePatientList(page: Int, searchName: String, searchValue: String,
                                     npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    var param = "&page=" + page + "&uid=" + SharedPreferencesUtil.subDoctorUID
                    if (searchValue.trim { it <= ' ' }.length != 0) param += "&searchValue=$searchValue&searchName=$searchName"
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_MEASURE_PATIENT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestGetTherapyPatientList(page: Int, searchName: String, searchValue: String,
                                     npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    var param = ("&page=" + page
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    if (searchValue.trim { it <= ' ' }.length != 0) param += "&searchValue=$searchValue&searchName=$searchName"
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_THERAPY_PATIENT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestSearchRemainPointPatient(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_AVAILABLE_POINT(), "uid=" + SharedPreferencesUtil.subDoctorUID))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPostPersonalAgreement(mUSerUUID: String, mFile: File, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val requestBody: RequestBody = MultipartBody.Builder()
                            .setType(MultipartBody.FORM)
                            .addFormDataPart("file", mFile.name, RequestBody.create(MultipartBody.FORM, mFile))
                            .build()
                    val request = Request.Builder()
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_POST_PERSONAL_AGREEMENT_SIGN(), "uid=" + SharedPreferencesUtil.subDoctorUID + "&uuid=" + mUSerUUID))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestPatientInfoModify(doctorId: String?, uuid: String?, mUser: CreatePatientModel, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = doctorId
                    bodyMap["uuid"] = uuid
                    bodyMap["phone"] = mUser.data!!.phone.toString()
                    bodyMap["hand"] = mUser.data!!.hand.toString()
                    bodyMap["lastName"] = mUser.data!!.lastName.toString()
                    bodyMap["firstName"] = mUser.data!!.firstName.toString()
                    bodyMap["countryCode"] = mUser.data!!.countryCode.toString()
                    bodyMap["birth"] = mUser.data!!.birth.toString()
                    bodyMap["gender"] = mUser.data!!.gender.toString()
                    bodyMap["email"] = mUser.data!!.email.toString()
                    if (mUser.data!!.docNo != 0L) {
                        bodyMap["docNo"] = mUser.data!!.docNo
                    }
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_MODIFY_PROFILE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /6. 기관 사용 Org User Controller
     */
    @JvmStatic
    fun requestOrgUserAdd(mData: OrgUserProfile, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val requestBody: RequestBody
                    requestBody = if (mData.profile != null) {
                        MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("profile", mData.profile, RequestBody.create(MultipartBody.FORM, File(mData.profile)))
                                .build()
                    } else {
                        val bodyMap: Map<String, Any?> = HashMap()
                        getRequestBody(bodyMap)
                    }

                    var urlString = ("deptId=" + mData.deptId + "&email=" + mData.email + "&firstName=" + mData.firstName + "&lastName=" + mData.lastName
                            +"&uid=" + SharedPreferencesUtil.subDoctorUID+"&userType=DOCTOR")
                    if(mData.division!!.size!=0){
                        urlString += "&division="+mData.division!!.get(0)+","+ mData.division!!.get(1)+","+ URLEncoder.encode(mData.division!!.get(2), "UTF-8")+","+mData.division!!.get(3)
                    }
                    if (mData.position!!.size!=0){
                        urlString +="&position="+ mData.position!!.get(0)+","+mData.position!!.get(1)+","+URLEncoder.encode(mData.position!!.get(2), "UTF-8")+","+mData.position!!.get(3)
                    }
                    if(!mData.tel.equals("")){
                        urlString += "&tel="+mData.tel
                    }
                     val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_POST_ADD_PROFILE(), urlString))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestEditUser(mData: OrgUserProfile, uid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val requestBody: RequestBody
                    requestBody = if (mData.profile !== "") {
                        MultipartBody.Builder()
                                .setType(MultipartBody.FORM)
                                .addFormDataPart("profile", mData.profile, RequestBody.create(MultipartBody.FORM, File(mData.profile)))
                                .build()
                    } else {
                        val bodyMap: Map<String, Any?> = HashMap()
                        getRequestBody(bodyMap)
                    }
                    var urlString: String
                    urlString = "deptName=" + mData.deptName +"&lastName=" + mData.lastName + "&firstName=" + mData.firstName +
                                "&userType=" + mData.userType + "&uid=" + uid + "&email="+mData.email+ "&tel="+mData.tel
                    if (mData.divisionId!=null) urlString = urlString+"&divisionId="+mData.divisionId
                    if (mData.positionId!=null) urlString = urlString+"&positionId="+mData.positionId

                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_POST_USER_UPDATE(), urlString))
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /**
     * 기관용 Tablet API
     *
     *
     * /7. 진료 관리 Patient Care Controller
     */
    fun requestResultAllUserList(page: Int, mStartDate: String, mEndDate: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&page=" + page
                            + "&startDate=" + mStartDate
                            + "&endDate=" + mEndDate
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_TREATMENT_ALL_PATIENT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestResultTherapyUserList(page: Int, mStartDate: String, mEndDate: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&page=" + page
                            + "&startDate=" + mStartDate
                            + "&endDate=" + mEndDate
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_TREATMENT_THERAPY_PATIENT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestResultTherapyData(uid: String, caredId: Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("uid=" + uid
                            + "&careId=" + caredId)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_REQUEST_THERAPY(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestResultImpedanceValue(mCareId: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&careId=" + mCareId
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_TREATMENT_IMPEDANCE_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestResultOneUserList(page: Int, mUuid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&page=" + page
                            + "&uuid=" + mUuid
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_TREATMENT_ONE_PATIENT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    /***
     * /10. 커뮤니티
     */
    fun requestQnADelete(id: Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                //                ArrayList ids = new ArrayList<Integer>();
//                ids.add(id);
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["id"] = id
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_QNA_DELETE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestQnaView(id: Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&id=" + id
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_QNA_VIEW(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestQnaList(page: Int, uid: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = ("&page=" + page
                            + "&uid=" + SharedPreferencesUtil.subDoctorUID)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_QNA_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestCreateQnaList(title: String?, content: String?, selectType: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["title"] = title
                    bodyMap["content"] = content
                    bodyMap["qnaType"] = selectType
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_CREATE_QNA_LIST())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetQnAType(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val param = "uid=" + SharedPreferencesUtil.subDoctorUID
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_QNA_TYPE(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestCreatePatientGetChartNum(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: Map<String, Any> = HashMap()
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_CHART_NUMBER_CREATE(), "uid=" + SharedPreferencesUtil.subDoctorUID))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestQnAUpdate(id: Int, title: String?, content: String?, selectType: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["id"] = id
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["title"] = title
                    bodyMap["content"] = content
                    bodyMap["qnaType"] = selectType
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_GET_UPDATE_QNA())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestApiPostTherapyPw(password:String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()

                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["password"] = password
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(NetworkConstants.API_POST_THERAPY_PW())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetPointList(page: Int, organizationId: String?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = "uid=" + SharedPreferencesUtil.subDoctorUID
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(API_GET_POINT_LIST(), param))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestTherapyMultiRequest(therapyPrescriptionRequestModel: TherapyPrescriptionRequestModel?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode:String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val objectMapper = ObjectMapper()
                    val bodyMap: Map<String, Any?> = objectMapper.convertValue(therapyPrescriptionRequestModel!!)

                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(API_POST_REQUEST_THERAPY_MULTI())
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }


    /**
     * /api/therapy/v2/status 멀티 Therapy 상태 업데이트
     */
    fun requestTherapyStatusV2(therapyPrescriptionStatusModel: TherapyPrescriptionStatusModel?, mStatus: String?, therapyTime: Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null

                val objectMapper = ObjectMapper()
                var bodyMap: Map<String, Any?> = objectMapper.convertValue(therapyPrescriptionStatusModel!!)

                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(API_POST_REQUEST_STATUS_V2())
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }



    fun requestTherapyNewRequest(mChannelList: Map<*, *>, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode:String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["uuid"] = SharedPreferencesUtil.measurePatientId
                    bodyMap["frequency"] = mFreq
                    bodyMap["settingTime"] = mDurationTime
                    bodyMap["recommender"] = mRcommender
                    bodyMap["therapyMode"] = therapyMode

                    bodyMap["fp1"] = if (mChannelList["fp1"].toString() == "Y") "Y" else "N"
                    bodyMap["fp2"] = if (mChannelList["fp2"].toString() == "Y") "Y" else "N"
                    bodyMap["f7"] = if (mChannelList["f7"].toString() == "Y") "Y" else "N"
                    bodyMap["f4"] = if (mChannelList["f4"].toString() == "Y") "Y" else "N"
                    bodyMap["fz"] = if (mChannelList["fz"].toString() == "Y") "Y" else "N"
                    bodyMap["f3"] = if (mChannelList["f3"].toString() == "Y") "Y" else "N"
                    bodyMap["f8"] = if (mChannelList["f8"].toString() == "Y") "Y" else "N"
                    bodyMap["t3"] = if (mChannelList["t3"].toString() == "Y") "Y" else "N"
                    bodyMap["c3"] = if (mChannelList["c3"].toString() == "Y") "Y" else "N"
                    bodyMap["cz"] = if (mChannelList["cz"].toString() == "Y") "Y" else "N"
                    bodyMap["c4"] = if (mChannelList["c4"].toString() == "Y") "Y" else "N"
                    bodyMap["t4"] = if (mChannelList["t4"].toString() == "Y") "Y" else "N"
                    bodyMap["t5"] = if (mChannelList["t5"].toString() == "Y") "Y" else "N"
                    bodyMap["p3"] = if (mChannelList["p3"].toString() == "Y") "Y" else "N"
                    bodyMap["pz"] = if (mChannelList["pz"].toString() == "Y") "Y" else "N"
                    bodyMap["p4"] = if (mChannelList["p4"].toString() == "Y") "Y" else "N"
                    bodyMap["t6"] = if (mChannelList["t6"].toString() == "Y") "Y" else "N"
                    bodyMap["o1"] = if (mChannelList["o1"].toString() == "Y") "Y" else "N"
                    bodyMap["o2"] = if (mChannelList["o2"].toString() == "Y") "Y" else "N"
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_REQUEST_THERAPY_NEW())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }





    fun requestTherapyStatus(mTherapyID: String, mStatus: String?, therapyTime: Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["therapyId"] = mTherapyID.toInt()
                    bodyMap["status"] = mStatus
                    bodyMap["therapyTime"] = therapyTime
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(API_POST_REQUEST_STATUS())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestGetDepartment(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(NetworkConstants.API_GET_DEPARTMENT(), "uid="+SharedPreferencesUtil.adminUUID))
                            .get()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestAddDepartment(title : String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["title"] = title
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(NetworkConstants.API_POST_DEPARTMENT())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestDeleteDepartment(id : Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(String.format(NetworkConstants.API_DELETE_DEPARTMENT(), id))
                            .delete()
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestIndustryList(depth:Int, parent:Int, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val param = "depth="+depth+"&parent="+parent
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
//                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(String.format(NetworkConstants.API_GET_INDUSTRY_LIST(), param))
                            .get()
                            .build()
                            val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestUserInfo(uid: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(String.format(NetworkConstants.API_GET_USER_DETAIL(), "uid=$uid"))
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestOrgDetail(npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val param = "uid="+ SharedPreferencesUtil.adminUUID
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(String.format(NetworkConstants.API_GET_ORG_DETAIL(), param))
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestDeletePatient(uuid:String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val bodyMap: MutableMap<String, Any?> = HashMap()
                    bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                    bodyMap["uuid"] = uuid

                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(NetworkConstants.API_POST_PATIENT_DELETE())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestIsEnabledService(npResponseHandler: NPResponseHandlerV2) {
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(NetworkConstants.API_GET_PAYMENTS_IS_ENABLED_SERVICE())
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestPaymentsOrgPackages(npResponseHandler: NPResponseHandlerV2) {
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(NetworkConstants.API_GET_PAYMENTS_ORG_PACKAGES())
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestTherapyReservation(uuid:String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val param = "uid="+ SharedPreferencesUtil.subDoctorUID+"&uuid="+uuid

                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(String.format(NetworkConstants.API_GET_THERAPY_RESERVATION_PRESCRIPTION(), param))
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    fun requestAppNotice(npResponseHandler: NPResponseHandlerV2) {
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .url(NetworkConstants.API_GET_EMERGENCY_NOTIFY())
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }


    fun onPostExecute(responseHandler: NPResponseHandler, responseModel: ResponseModel?) {
        if (responseModel != null) {
//            Message msg = responseHandler.obtainMessage();
            val mapper = JacksonUtil.newInstanceObjectMapper()
            var baseModel: BaseModel? = null
            try {
//                    responseModel.resultBody = "<html>\n" +
//                            "    <head><title>502 Bad Gateway</title></head>\n" +
//                            "    <body>\n" +
//                            "    <center><h1>502 Bad Gateway</h1></center>\n" +
//                            "    <hr><center>nginx/1.18.0</center>\n" +
//                            "    </body>\n" +
//                            "    </html>"
                mapper.readValue(responseModel.resultBody, BaseModel::class.java)
            } catch (e: Exception) {
                Log.d("NetworkServiceHelper", "baseModel Exception")
                Logger.e("", e)
//                responseHandler.onServerError(responseModel)
                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(UserStartActivity::class.java, arrayOf<Any>(Constants.APP_NOTICE))
                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(MainActivity::class.java, arrayOf<Any>(Constants.APP_NOTICE))
                GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(ConnectActivity::class.java, arrayOf<Any>(Constants.APP_NOTICE))
                return
            }
            if (responseModel.resultCode == NetworkConstants.HTTP_STATUS_CODE_OK || responseModel.resultCode == NetworkConstants.HTTP_STATUS_CREATED_CODE_OK) {
                try {
                    responseHandler.onSuccess(responseModel)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            } else if (responseModel.resultCode == NetworkConstants.HTTP_401_UNAUTHORIZIED) { //401 auth token 1013
                responseHandler.onUnAuthorization()
            } else if (responseModel.resultCode == NetworkConstants.HTTP_401_UNAUTHORIZIED && (baseModel?.code == NetworkConstants.REFRESH_TOKEN_EXPIRE || baseModel?.code == NetworkConstants.INVALID_AUTH_TOKEN)) { //401 auth token  1014
                responseHandler.onUnRefreshToken()
            } else {
                Log.d("NetworkServiceHelper", "onPostExecute onServerError")
                responseHandler.onServerError(responseModel)
            }
        }
    }

    fun onFailure(responseHandler: NPResponseHandler, e: Exception) {
        Logger.e("", e)
        if (CommonUtil.checkWifiConnect()) {
            if (e.message!!.contains("No such file or directory")) {
                val errorResponseModel = ResponseModel()
                errorResponseModel.exception = e
                responseHandler.onServerError(errorResponseModel)
            } else {
                responseHandler.onServerError(null)
            }
        } else {
            responseHandler.onNetworkConnectFailed()
        }
    }

    fun onPostExecuteV2(responseHandler: NPResponseHandlerV2, responseModel: ResponseModelV2?) {
        if (responseModel != null) {
            responseHandler.onSuccess(responseModel)

            if (responseModel.resultCode == 401) {
                responseHandler.onUnAuthorization()
            }
//            Message msg = responseHandler.obtainMessage();
//            val mapper = JacksonUtil.newInstanceObjectMapper()
//            var baseModel: BaseModel? = null
//            baseModel = try {
//                mapper.readValue(responseModel.resultBody, BaseModel::class.java)
//            } catch (e: Exception) {
//                Log.d("NetworkServiceHelper", "baseModel Exception")
//                Logger.e("", e)
//                responseHandler.onServerError(responseModel)
//                return
//            }
//            if (responseModel.resultCode == NetworkConstants.HTTP_STATUS_CODE_OK || responseModel.resultCode == NetworkConstants.HTTP_STATUS_CREATED_CODE_OK) {
//                try {
//                    responseHandler.onSuccess(responseModel)
//                } catch (e: IOException) {
//                    e.printStackTrace()
//                }
//            } else if (responseModel.resultCode == NetworkConstants.HTTP_401_UNAUTHORIZIED) { //401 auth token 1013
//                responseHandler.onUnAuthorization()
//            } else if (responseModel.resultCode == NetworkConstants.HTTP_401_UNAUTHORIZIED && (baseModel?.code == NetworkConstants.REFRESH_TOKEN_EXPIRE || baseModel?.code == NetworkConstants.INVALID_AUTH_TOKEN)) { //401 auth token  1014
//                responseHandler.onUnRefreshToken()
//            } else {
//                Log.d("NetworkServiceHelper", "onPostExecute onServerError")
//                responseHandler.onServerError(responseModel)
//            }
        }
    }

    fun onFailureV2(responseHandler: NPResponseHandlerV2, e: Exception) {
        Logger.e("", e)
        if (CommonUtil.checkWifiConnect()) {
            if (e.message!!.contains("No such file or directory")) {
                val errorResponseModel = ResponseModelV2()
                errorResponseModel.exception = e
                responseHandler.onServerError(errorResponseModel)
            } else {
                responseHandler.onServerError(null)
            }
        } else {
            responseHandler.onNetworkConnectFailed()
        }
    }

    /**
     * 이메일 인증 코드 발송 요청
     * */
    @JvmStatic
    fun requestEmailAuthCode(email:String, type:String, language:String, npResponseHandler: NPResponseHandlerV2) {
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["email"] = email
                bodyMap["requestType"] = type
                bodyMap["languageCode"] = language
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .url(NetworkConstants.API_POST_EMAIL_AUTH_CODE())
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestConfirmEmailAuthCode(code:String, uuid:String, npResponseHandler: NPResponseHandlerV2) {
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["code"] = code
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .url(String.format(NetworkConstants.API_POST_CONFIRM_EMAIL_AUTH(), uuid))
                        .patch(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestSignUpMaster(name:String,
                            isPersonal:Boolean,
                            chiefFirstName:String,
                            chiefLastName:String,
                            email:String,
                            password:String,
                            countryId:Int,
                            address:String,
                            tel:String,
                            industries:List<IndustryRequestModel>,
                            businessNo:String,
                            nursingNo:String,
                            npResponseHandler: NPResponseHandlerV2
    ){
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["name"] = name
                bodyMap["isPersonal"] = isPersonal
                bodyMap["chiefFirstName"] = chiefFirstName
                bodyMap["chiefLastName"] = chiefLastName
                bodyMap["email"] = email
                bodyMap["password"] = password
                bodyMap["countryId"] = countryId
                bodyMap["address"] = address
                bodyMap["tel"] = tel
                bodyMap["industries"] = industries
                bodyMap["businessNo"] = businessNo
                bodyMap["nursingNo"] = nursingNo
                bodyMap["isAgreePrivacy"] = true
                bodyMap["isAgreeTerms"] = true
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .url(String.format(NetworkConstants.API_POST_SIGN_UP_V2()))
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @JvmStatic
    fun requestFindId(orgName:String?, firstName:String, lastName:String, tel:String, encKey:String, npResponseHandler: NPResponseHandlerV2){
        object : AsyncTask<Void?, Void?, ResponseModelV2>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModelV2 {
                var responseModel: ResponseModelV2? = null
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["orgName"] = null
                bodyMap["firstName"] = firstName
                bodyMap["lastName"] = lastName
                bodyMap["tel"] = tel
                bodyMap["encKey"] = encKey
                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .url(String.format(NetworkConstants.API_POST_FIND_ID_V2()))
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModelV2(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModelV2()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModelV2) {
                if (responseModel.exception == null) {
                    onPostExecuteV2(npResponseHandler, responseModel)
                } else onFailureV2(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }

    @SuppressLint("StaticFieldLeak")
    fun requestEncKey(id: String, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                return try {
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url("${NetworkConstants.API_GET_ENCRYPT_KEY()}/?id=$id")
                        .get()
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel

                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }
            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else {
                    onFailure(npResponseHandler, responseModel.exception!!)
                }
            }
        }.execute()
    }

    @SuppressLint("StaticFieldLeak")
    fun requestIndividualEEG(individualIds: List<Long>, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                val lang = if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") Constants.KoLang else Constants.KoLang
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["lang"] = lang
                bodyMap["individualRequestIds"] = individualIds
                bodyMap["codeType"] = "I"
                bodyMap["codeTypeDivision"] = "EEG"
                bodyMap["locale"] = lang
                bodyMap["codeVersion"] = "3.0"
                bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID

                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                        .url(NetworkConstants.API_GET_ANALYSIS_INDIVIDUAL())
                        .post(requestBody)
                        .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else {
                    onFailure(npResponseHandler, responseModel.exception!!)
                }
            }

        }.execute()
    }

    fun requestEmilShareResult(careList: Array<String>?, npResponseHandler: NPResponseHandler) {
        object : AsyncTask<Void?, Void?, ResponseModel>() {
            protected override fun doInBackground(vararg params: Void?): ResponseModel {
                var responseModel: ResponseModel? = null
                var lang = if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") Constants.KoLang else Constants.KoLang
                val bodyMap: MutableMap<String, Any?> = HashMap()
                bodyMap["lang"] = lang
                bodyMap["uid"] = SharedPreferencesUtil.subDoctorUID
                bodyMap["careList"] = careList

                return try {
                    val requestBody = getRequestBody(bodyMap)
                    val request = Request.Builder()
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Authorization", "Bearer " + SharedPreferencesUtil.accessToken)
                            .url(NetworkConstants.API_POST_EMAIL_SEND())
                            .post(requestBody)
                            .build()
                    val client = client
                    val response = client!!.newCall(request).execute()
                    //Log.d("TEST_CLIENT", "response:" + response);
                    responseModel = ResponseModel(response)
                    responseModel
                } catch (e: Exception) {
                    //onFailure(responseHandler, e);
                    val errorResponseModel = ResponseModel()
                    errorResponseModel.exception = e
                    errorResponseModel
                }
                //return null;
            }

            override fun onPostExecute(responseModel: ResponseModel) {
                if (responseModel.exception == null) {
                    onPostExecute(npResponseHandler, responseModel)
                } else onFailure(npResponseHandler, responseModel.exception!!)
            }
        }.execute()
    }


}