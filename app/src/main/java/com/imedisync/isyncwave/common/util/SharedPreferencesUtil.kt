package com.imedisync.isyncwave.common.util

import android.content.Context
import android.content.SharedPreferences
import com.imedisync.isyncwave.common.application.GlobalApplication

object SharedPreferencesUtil {
    var preferences: SharedPreferences? = null
    var editor: SharedPreferences.Editor? = null
    const val SHAREDMEMORY_KEY = "NP"
    var SHAREDMEMORY_LOGIN_USER_AUTHORIZATION = "Authorization"
    var SHAREDMEMORY_LOGIN_USER_UUID = "uuid"
    var SHAREDMEMORY_LOGIN_USER_EMAIL = "email"
    private const val SHAREDMEMORY_SAVE_USER_EMAIL = SHAREDMEMORY_KEY + "_SHAREDMEMORY_SAVE_USER_EMAIL"
    private const val SHAREDMEMORY_USER_EMAIL = SHAREDMEMORY_KEY + "_USER_ID"
    private const val SHAREDMEMORY_USER_PASSWORD = SHAREDMEMORY_KEY + "_USER_PASSWORD"
    const val SHAREDMEMORY_PERMISSION_CHECK = SHAREDMEMORY_KEY + "_PERMISSION_CHECK" // 퍼미션 체크 확인
    private const val SHAREDMEMORY_CAMERA_PERMISSION_CHECK_COUNT = SHAREDMEMORY_KEY + "_CAMERA_PERMISSION_CHECK_COUNT"
    private const val SHAREDMEMORY_MICROPHONE_PERMISSION_CHECK_COUNT = SHAREDMEMORY_KEY + "_MICROPHONE_PERMISSION_CHECK_COUNT"
    private const val SHAREDMEMORY_STORAGE_PERMISSION_CHECK_COUNT = SHAREDMEMORY_KEY + "_STORAGE_PERMISSION_CHECK_COUNT"
    private const val SHAREDMEMORY_ACCESS_TOKEN = SHAREDMEMORY_KEY + "_ACCESS_TOKEN" //3분
    private const val SHAREDMEMORY_AUTH_SUB_TOKEN = SHAREDMEMORY_KEY + "_AUTH_SUB_TOKEN"
    private const val SHAREDMEMORY_AUTH_SUB_EMAIL = SHAREDMEMORY_KEY + "_AUTH_SUB_EMAIL"
    private const val SHAREDMEMORY_ADMIN_UID = SHAREDMEMORY_KEY + "_ADMIN_UID"
    private const val SHAREDMEMORY_SUB_DOCTOR_UID = SHAREDMEMORY_KEY + "_SUB_UID"
    private const val SHAREDMEMORY_REFRESH_TOKEN = SHAREDMEMORY_KEY + "_REFRESH_TOKEN" //365일
    private const val SHAREDMEMORY_MEASURE_PATIENT_ID = SHAREDMEMORY_KEY + "_MEASURE_PATIENT_ID"
    private const val SHAREDMEMORY_MEASURE_PATIENT_NAME = SHAREDMEMORY_KEY + "_MEASURE_PATIENT_NAME"
    private const val SHAREDMEMORY_MEASURE_PATIENT_FIRST_NAME = SHAREDMEMORY_KEY + "_MEASURE_PATIENT_FIRST_NAME"
    private const val SHAREDMEMORY_MEASURE_PATIENT_LAST_NAME = SHAREDMEMORY_KEY + "_MEASURE_PATIENT_LAST_NAME"

    private const val SHAREDMEMORY_MEASURE_PATIENT_CHART_NUMBER = SHAREDMEMORY_KEY + "_MEASURE_PATIENT_CHART_NUMBER"
    private const val SHAREDMEMORY_MEASURE_DOCTOR_UID = SHAREDMEMORY_KEY + "_MEASURE_DOCTOR_UID"
    private const val SHAREDMEMORY_SHOW_TUTORIAL = SHAREDMEMORY_KEY + "_SHOW_TUTORIAL" // 튜토리얼 보여주기

    private const val SHAREDMEMORY_AGENCY_INDUSTRY= SHAREDMEMORY_KEY + "_AGENCY_INDUSTRY" //산업
    private const val SHAREDMEMORY_AGENCY_DETAIL_INDUSTRY= SHAREDMEMORY_KEY + "_AGENCY_DETAIL_INDUSTRY" //산업 상세


    // 여부
    private const val SHAREDMEMORY_AUTO_LOGIN = SHAREDMEMORY_KEY + "_AUTO_LOGIN" // AUTO LOGIN
    private const val SHAREDMEMORY_SHOW_MAIN_USER_SELECT_LIST = SHAREDMEMORY_KEY + "_SHOW_MAIN_SELECT_LIST" // 최초 유저 선택 보여주기 여부
    private const val SHAREDMEMORY_EEG_MEASEURE_SET_VALUE = SHAREDMEMORY_KEY + "_EEG_MEASURE_SET_VALUE"
    private const val SHAREDMEMORY_EEG_MEASEURE_EYE_OPNE_TIME_VALUE = SHAREDMEMORY_KEY + "_EEG_MEASURE_EYE_OPNE_TIME_VALUE"
    private const val SHAREDMEMORY_EEG_MEASEURE_EYE_CLOSE_TIME_VALUE = SHAREDMEMORY_KEY + "_EEG_MEASURE_EYE_CLOSE_TIME_VALUE"
    private const val SHAREDMEMORY_EEG_MEASEURE_SET_CHECK_TIME_VALUE = SHAREDMEMORY_KEY + "_EEG_MEASEURE_SET_CHECK_TIME_VALUE" //시간선택 스위치여부
    private const val SHAREDMEMORY_AUTHORITY = SHAREDMEMORY_KEY + "_AUTHORITY" //유저 자격
    private const val SHAREDMEMORY_PUSH_TOKEN = SHAREDMEMORY_KEY + "_PUSH_TOKEN" //push token
    private const val SHAREDMEMORY_DEVICE_ID = SHAREDMEMORY_KEY + "DEVICE_ID" //핸드폰 디바이스 아이디
    private const val SHAREDMEMORY_REPORT_TYPE = SHAREDMEMORY_KEY + "REPORT_TYPE" // 서초 안심센터, 병// 의원 구분
    private const val SHAREDMEMORY_HRV_REPORT_TYPE = SHAREDMEMORY_KEY + "HRV_REPORT_TYPE" // 서초 안심센터, 병의원 구분
    private const val SHAREDMEMORY_MCI_REPORT_TYPE = SHAREDMEMORY_KEY + "MCI_REPORT_TYPE" // MCI
    private const val SHAREDMEMORY_FILTER_SELECT_COUNTRY = SHAREDMEMORY_KEY + "FILTER_COUNTRY" //필터 Hz
    const val SHAREDMEMORY_S3UPLOAD_PROGRESS_ID = SHAREDMEMORY_KEY + "_SHAREDMEMORY_S3UPLOAD_PROGRESS_ID" // 업로드 진행 상황.
    const val SHAREDMEMORY_S3UPLOAD_OBSERVER_ID = SHAREDMEMORY_KEY + "_SHAREDMEMORY_S3UPLOAD_OBSERVER_ID" // Obverser ID
    const val SHAREDMEMORY_S3UPLOAD_EEG_ID = SHAREDMEMORY_KEY + "_SHAREDMEMORY_S3UPLOAD_EEG_ID" // EEG File ID
    private const val SHAREDMEMORY_WAVE_BATTERY_INFO = SHAREDMEMORY_KEY + "_SHAREDMEMORY_WAVE_BATTERY_INFO" //WAVE Battery info


    private const val SHAREDMEMORY_USER_GUIDE_VERSION = SHAREDMEMORY_KEY + "_USER_GUIDE_VERSION"
    private const val SHAREDMEMORY_SAVE_PAYMENT_PRODUCT = SHAREDMEMORY_KEY + "_SHAREDMEMORY_SAVE_PAYMENT_PRODUCT" //이전에 선택했던 상품의 선택이 유지

    private const val SHAREDMEMORY_DEVICE_VERSION = SHAREDMEMORY_KEY + "_SHAREDMEMORY_DEVICE_VERSION" //N110,N100 버전
    private const val SHAREDMEMORY_MEASURE_SETTING_TYPE = SHAREDMEMORY_KEY + "_SHAREDMEMORY_MEASURE_SETTING_TYPE" //연속측정 = true
    private const val SHAREDMEMORY_MEASURE_SETTING_EC_TYPE_CHECK = SHAREDMEMORY_KEY + "_SHAREDMEMORY_MEASURE_SETTING_EC_TYPE_CHECK" //ec타입 체크 여부
    private const val SHAREDMEMORY_MEASURE_SETTING_EO_TYPE_CHECK = SHAREDMEMORY_KEY + "_SHAREDMEMORY_MEASURE_SETTING_EO_TYPE_CHECK" //eo타입 체크 여부


    private const val SHAREDMEMORY_MEASURE_EDIT_GUIDE = SHAREDMEMORY_KEY + "_SHAREDMEMORY_MEASURE_EDIT_GUIDE"
    private const val SHAREDMEMORY_MEASURE_EC_FIRST = SHAREDMEMORY_KEY + "_SHAREDMEMORY_MEASURE_EC_FIRST"
    private const val SHAREDMEMORY_THERAPY_GUIDE = SHAREDMEMORY_KEY + "SHAREDMEMORY_THERAPY_GUIDE"



    /**
     * Set the string value
     */
    fun setString(key: String?, value: String?) {
        editor!!.putString(key, value)
        editor!!.apply()
    }

    /**
     * Get the string value
     */
    fun getString(key: String?): String? {
        return getString(key, "")
    }

    fun getString(key: String?, defaultValue: String?): String? {
        return preferences!!.getString(key, defaultValue)
    }

    var sharedmemoryLoginAuthorization: String?
        get() = getString(SHAREDMEMORY_LOGIN_USER_AUTHORIZATION)
        set(mToken) {
            setString(SHAREDMEMORY_LOGIN_USER_AUTHORIZATION, mToken)
        }

    var sharedmemoryLoginUserUuid: String?
        get() = getString(SHAREDMEMORY_LOGIN_USER_UUID)
        set(mUUID) {
            setString(SHAREDMEMORY_LOGIN_USER_UUID, mUUID)
        }

    var sharedmemoryLoginUserEmail: String?
        get() = getString(SHAREDMEMORY_LOGIN_USER_EMAIL)
        set(mEmail) {
            setString(SHAREDMEMORY_LOGIN_USER_EMAIL, mEmail)
        }

    /**
     * 퍼미션 확인 여부 반환
     *
     * @return
     */
    /**
     * 퍼미션 확인 여부 설정
     *
     * @param isCheck
     */
    var isPermissionCheck: Boolean
        get() = getBoolean(SHAREDMEMORY_PERMISSION_CHECK, false)
        set(isCheck) {
            setBoolean(SHAREDMEMORY_PERMISSION_CHECK, isCheck)
        }

    /**
     * 아이디 저장 반환
     *
     * @return
     */
    /**
     * 아이디 저장 설정
     *
     * @param isSave
     */
    var isSaveUserEmail: Boolean
        get() = getBoolean(SHAREDMEMORY_SAVE_USER_EMAIL, false)
        set(isSave) {
            setBoolean(SHAREDMEMORY_SAVE_USER_EMAIL, isSave)
        }

    /**
     * MicroPhone 퍼미션 체크 카운트 반환
     *
     * @return
     */
    /**
     * MicroPhone 퍼미션 체크 카운트 설정
     *
     * @param count
     */
    @JvmStatic
    var microPhonePermissionCheckCount: Int
        get() = getInt(SHAREDMEMORY_MICROPHONE_PERMISSION_CHECK_COUNT, 0)
        set(count) {
            setInt(SHAREDMEMORY_MICROPHONE_PERMISSION_CHECK_COUNT, count)
        }

    /**
     * Camera 퍼미션 체크 카운트 반환
     *
     * @return
     */
    /**
     * Camera 퍼미션 체크 카운트 설정
     *
     * @param count
     */
    @JvmStatic
    var cameraPermissionCheckCount: Int
        get() = getInt(SHAREDMEMORY_CAMERA_PERMISSION_CHECK_COUNT, 0)
        set(count) {
            setInt(SHAREDMEMORY_CAMERA_PERMISSION_CHECK_COUNT, count)
        }

    /**
     * External Storage 퍼미션 체크 카운트 반환
     *
     * @return
     */
    /**
     * External Storage 퍼미션 체크 카운트 설정
     *
     * @param count
     */
    @JvmStatic
    var externalStoragePermissionCheckCount: Int
        get() = getInt(SHAREDMEMORY_STORAGE_PERMISSION_CHECK_COUNT, 0)
        set(count) {
            setInt(SHAREDMEMORY_STORAGE_PERMISSION_CHECK_COUNT, count)
        }

    /**
     * Set the boolean value
     */
    fun setBoolean(key: String?, value: Boolean) {
        editor!!.putBoolean(key, value)
        editor!!.apply()
    }

    /**
     * Get the boolean value
     */
    fun getBoolean(key: String?, defaultValue: Boolean): Boolean {
        return preferences!!.getBoolean(key, defaultValue)
    }

    /**
     * Set the integer value
     */
    fun setInt(key: String?, value: Int) {
        editor!!.putInt(key, value)
        editor!!.apply()
    }

    /**
     * Get the integer value
     */
    fun getInt(key: String?, defaultValue: Int): Int {
        return preferences!!.getInt(key, defaultValue)
    }

    /**
     * Set the long value
     */
    fun setLong(key: String?, value: Long) {
        editor!!.putLong(key, value)
        editor!!.apply()
    }

    /**
     * Get the long value
     */
    fun getLong(key: String?, defaultValue: Long): Long {
        return preferences!!.getLong(key, defaultValue)
    }

    /**
     * 튜토리얼 보기 여부 반환
     *
     * @return
     */
    /**
     * 튜토리얼 보기 여부 설정
     *
     * @param isShow
     */
    var isShowTutorial: Boolean
        get() = getBoolean(SHAREDMEMORY_SHOW_TUTORIAL, true)
        set(isShow) {
            setBoolean(SHAREDMEMORY_SHOW_TUTORIAL, isShow)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            userId = EncryptUtil.getDESEncrypt(userId);
//        } catch (Exception e) {
//            Logger.e("", e);
//            userId = "";
//        }//        try {

    /**
     * Set the email
     *
     * @param userId - email
     */
    /**
     * Get the pref userKey
     */
    var userEmail: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_USER_EMAIL)
        set(userId) {
//        try {
//            userId = EncryptUtil.getDESEncrypt(userId);
//        } catch (Exception e) {
//            Logger.e("", e);
//            userId = "";
//        }
            setString(SHAREDMEMORY_USER_EMAIL, userId)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            userPassword = EncryptUtil.getDESEncrypt(userPassword);
//        } catch (Exception e) {
//            Logger.e("", e);
//            userPassword = "";
//        }//        try {

    /**
     * Set the userId
     *
     * @param userPassword - 유저비밀번호
     */
    /**
     * Get the pref userKey
     */
    var userPassword: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_USER_PASSWORD)
        set(userPassword) {
//        try {
//            userPassword = EncryptUtil.getDESEncrypt(userPassword);
//        } catch (Exception e) {
//            Logger.e("", e);
//            userPassword = "";
//        }
            setString(SHAREDMEMORY_USER_PASSWORD, userPassword)
        }

    /**
     * Auto Login
     *
     * @return
     */
    /**
     * Auto Login
     *
     * @param isShow
     */
    var isAutoLogin: Boolean
        get() = getBoolean(SHAREDMEMORY_AUTO_LOGIN, false)
        set(isShow) {
            setBoolean(SHAREDMEMORY_AUTO_LOGIN, isShow)
        }//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            authToken = EncryptUtil.getDESEncrypt(refreshToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }//        try {

    /**
     * Set the Refresh-token
     *
     * @param refreshToken - 토큰
     */
    /**
     * Get the pref Refresh-token  3분
     */
    var refreshToken: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_REFRESH_TOKEN, null)
        set(refreshToken) {
//        try {
//            authToken = EncryptUtil.getDESEncrypt(refreshToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }
            setString(SHAREDMEMORY_REFRESH_TOKEN, refreshToken)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }

    /**
     * Set the auth-token
     *
     * @param authToken - 토큰
     */
    /**
     * Get the pref auth-token
     */
    @JvmStatic
    var accessToken: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_ACCESS_TOKEN, null)
        set(authToken) {
//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }
            setString(SHAREDMEMORY_ACCESS_TOKEN, authToken)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }//        try {

    /**
     * Set the auth-sub-token
     *
     * @param authToken - 토큰
     */
    /**
     * Get the pref auth-sub-token
     */
    @JvmStatic
    var authSubToken: Int
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getInt(SHAREDMEMORY_AUTH_SUB_TOKEN, 0)
        set(authToken) {
//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }
            setInt(SHAREDMEMORY_AUTH_SUB_TOKEN, authToken)
        }

    /**
     * uid 조회
     */
    /**
     * Admin uid 설정
     *
     * @param uid - email
     */
    var adminUUID: String?
        get() = getString(SHAREDMEMORY_ADMIN_UID, null)
        set(uid) {
            setString(SHAREDMEMORY_ADMIN_UID, uid)
        }

    /**
     * uid 조회
     */
    /**
     * Sub uid 설정
     *
     * @param uid - email
     */
    @JvmStatic
    var subDoctorUID: String?
        get() = getString(SHAREDMEMORY_SUB_DOCTOR_UID, null)
        set(uid) {
            setString(SHAREDMEMORY_SUB_DOCTOR_UID, uid)
        }

    /**
     * 푸쉬토큰 조회
     */
    /**
     * 핸드폰 디바이스 아이디
     *
     * @param authority
     */
    var deviceId: String?
        get() = getString(SHAREDMEMORY_DEVICE_ID, null)
        set(authority) {
            setString(SHAREDMEMORY_DEVICE_ID, authority)
        }

    /**
     * 푸쉬토큰 조회
     */
    /**
     * 푸쉬토큰 설정
     *
     * @param authority
     */
    var pushToken: String?
        get() = getString(SHAREDMEMORY_PUSH_TOKEN, null)
        set(authority) {
            setString(SHAREDMEMORY_PUSH_TOKEN, authority)
        }

    /**
     * 계정 자격 조회
     */
    /**
     * 계정 자격 설정
     *
     * @param authority - email
     */
    @JvmStatic
    var authority: String?
        get() = getString(SHAREDMEMORY_AUTHORITY, null)
        set(authority) {
            setString(SHAREDMEMORY_AUTHORITY, authority)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }//        try {

    /**
     * Set the auth-sub-email
     *
     * @param authEmail - email
     */
    /**
     * Get the pref auth-sub-token
     */
    var authSubEmail: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_AUTH_SUB_EMAIL, null)
        set(authEmail) {
//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }
            setString(SHAREDMEMORY_AUTH_SUB_EMAIL, authEmail)
        }

    /**
     * Get the pref MeasurePatientId
     */
    /**
     * Set the MeasurePatientId
     *
     * @param patientId - 토큰
     */
    var measureDoctorUID: String?
        get() = getString(SHAREDMEMORY_MEASURE_DOCTOR_UID, null)
        set(patientId) {
            setString(SHAREDMEMORY_MEASURE_DOCTOR_UID, patientId)
        }

    //            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }//        try {

    /**
     * Set the MeasurePatientId
     *
     * @param patientId - 토큰
     */
    /**
     * Get the pref MeasurePatientId
     */
    @JvmStatic
    var measurePatientId: String?
        get() =//        try {
//            ret = EncryptUtil.getDESDecrypt(ret);
//        } catch (Exception e) {
//            Logger.e("", e);
//            ret = "";
//        }
            getString(SHAREDMEMORY_MEASURE_PATIENT_ID, null)
        set(patientId) {
//        try {
//            authToken = EncryptUtil.getDESEncrypt(authToken);
//        } catch (Exception e) {
//            Logger.e("", e);
//            authToken = "";
//        }
            setString(SHAREDMEMORY_MEASURE_PATIENT_ID, patientId)
        }

    /**
     * Get the pref MeasurePatientName
     */
    /**
     * Set the MeasurePatient Name
     *
     * @param patientName -이름
     */
    @JvmStatic
    var measurePatientName: String?
        get() = getString(SHAREDMEMORY_MEASURE_PATIENT_NAME, null)
        set(patientName) {
            setString(SHAREDMEMORY_MEASURE_PATIENT_NAME, patientName)
        }

    @JvmStatic
    var measurePatientFirstName: String?
        get() = getString(SHAREDMEMORY_MEASURE_PATIENT_FIRST_NAME, null)
        set(patientName) {
            setString(SHAREDMEMORY_MEASURE_PATIENT_FIRST_NAME, patientName)
        }
    @JvmStatic
    var measurePatientLastName: String?
        get() = getString(SHAREDMEMORY_MEASURE_PATIENT_LAST_NAME, null)
        set(patientName) {
            setString(SHAREDMEMORY_MEASURE_PATIENT_LAST_NAME, patientName)
        }
    /**
     * Get the pref MeasurePatient ChartNumber
     */
    /**
     * Set the MeasurePatient ChartNumber
     *
     * @param patientChartNumber -Chart number
     */
    @JvmStatic
    var measurePatientChartNumber: String?
        get() = getString(SHAREDMEMORY_MEASURE_PATIENT_CHART_NUMBER, null)
        set(patientChartNumber) {
            setString(SHAREDMEMORY_MEASURE_PATIENT_CHART_NUMBER, patientChartNumber)
        }

    /**
     * 최초 유저 선택 보기 여부 반환
     *
     * @return
     */
    /**
     * 최초 유저 선택 보기 여부 설정
     *
     * @param isShow
     */
    var isShowMainUserSelect: Boolean
        get() = getBoolean(SHAREDMEMORY_SHOW_MAIN_USER_SELECT_LIST, true)
        set(isShow) {
            setBoolean(SHAREDMEMORY_SHOW_MAIN_USER_SELECT_LIST, isShow)
        }

    /**
     * Get eeg measure SET
     */
    /**
     * Set eeg measure SET
     *
     * @param mTimeSet - eeg measure time
     */
    var eEGMeasueSetValue: Int
        get() = getInt(SHAREDMEMORY_EEG_MEASEURE_SET_VALUE, 1)
        set(mTimeSet) {
            setInt(SHAREDMEMORY_EEG_MEASEURE_SET_VALUE, mTimeSet)
        }

    /**
     * Get eeg measure eye close time SET
     */
    /**
     * Set eeg measure eye close time SET
     *
     * @param mTimeSet - eeg measure eye close time
     */
    var eEGMeasueEyeCloseTimeValue: Int
        get() = getInt(SHAREDMEMORY_EEG_MEASEURE_EYE_CLOSE_TIME_VALUE, 210)
        set(mTimeSet) {
            setInt(SHAREDMEMORY_EEG_MEASEURE_EYE_CLOSE_TIME_VALUE, mTimeSet)
        }

    /**
     * Get eeg measure eye open time SET
     */
    /**
     * Set eeg measure eye open time SET
     *
     * @param mTimeSet - eeg measure eye open time
     */
    var eEGMeasueEyeOpenTimeValue: Int
        get() = getInt(SHAREDMEMORY_EEG_MEASEURE_EYE_OPNE_TIME_VALUE, 210)
        set(mTimeSet) {
            setInt(SHAREDMEMORY_EEG_MEASEURE_EYE_OPNE_TIME_VALUE, mTimeSet)
        }

    /**
     * get eeg measure check time set value
     *
     */
    /**
     * Set eeg measure check time set value
     *
     * @param timeValue - eeg measure check time set value
     */
    var eEGMeasureTimeSetValue: Boolean
        get() = getBoolean(SHAREDMEMORY_EEG_MEASEURE_SET_CHECK_TIME_VALUE, false)
        set(timeValue) {
            setBoolean(SHAREDMEMORY_EEG_MEASEURE_SET_CHECK_TIME_VALUE, timeValue)
        }

    var mciReportType: String?
        get() = getString(SHAREDMEMORY_MCI_REPORT_TYPE, null)
        set(mReportType) {
            setString(SHAREDMEMORY_MCI_REPORT_TYPE, mReportType)
        }

    var hrvReportType: String?
        get() = getString(SHAREDMEMORY_HRV_REPORT_TYPE, null)
        set(mReportType) {
            setString(SHAREDMEMORY_HRV_REPORT_TYPE, mReportType)
        }

    var reportType: String?
        get() = getString(SHAREDMEMORY_REPORT_TYPE, null)
        set(mReportType) {
            setString(SHAREDMEMORY_REPORT_TYPE, mReportType)
        }

    var filterValue: Int
        get() = getInt(SHAREDMEMORY_FILTER_SELECT_COUNTRY, 0)
        set(value) {
            setInt(SHAREDMEMORY_FILTER_SELECT_COUNTRY, value)
        }

    var waveBatteryInfo: Int
        get() = getInt(SHAREDMEMORY_WAVE_BATTERY_INFO, 0)
        set(value) {
            setInt(SHAREDMEMORY_WAVE_BATTERY_INFO, value)
        }

    var agencyIndustry: Int?
        get() = getInt(SHAREDMEMORY_AGENCY_INDUSTRY, 0)
        set(industry) {
            setInt(SHAREDMEMORY_AGENCY_INDUSTRY, industry!!)
        }

    var agencyDetailIndustry: Int?
        get() = getInt(SHAREDMEMORY_AGENCY_DETAIL_INDUSTRY, 0)
        set(detailIndustry) {
            setInt(SHAREDMEMORY_AGENCY_DETAIL_INDUSTRY, detailIndustry!!)
        }

    @JvmStatic
    var sharedmemoryUserGuideVersion: Int
        get() = getInt(SHAREDMEMORY_USER_GUIDE_VERSION, 60)
        set(value) {
            setInt(SHAREDMEMORY_USER_GUIDE_VERSION, value)
        }

    var savePaymentProductCode: String?
        get() = getString(SHAREDMEMORY_SAVE_PAYMENT_PRODUCT, null)
        set(product) {
            setString(SHAREDMEMORY_SAVE_PAYMENT_PRODUCT, product)
        }

    var setMeasureType: Boolean // 연속측정 TRUE
        get() = getBoolean(SHAREDMEMORY_MEASURE_SETTING_TYPE, true)
        set(bool) {
            setBoolean(SHAREDMEMORY_MEASURE_SETTING_TYPE, bool)
        }

    var isEditGuide: Boolean
        get() = getBoolean(SHAREDMEMORY_MEASURE_EDIT_GUIDE, true)
        set(bool) {
            setBoolean(SHAREDMEMORY_MEASURE_EDIT_GUIDE, bool)
        }

    var ecTypeCheck: Boolean
        get() = getBoolean(SHAREDMEMORY_MEASURE_EC_FIRST, true)
        set(bool) {
            setBoolean(SHAREDMEMORY_MEASURE_EC_FIRST, bool)
        }

    var isTherapyGuide: Boolean
        get() = getBoolean(SHAREDMEMORY_THERAPY_GUIDE, true)
        set(bool) {
            setBoolean(SHAREDMEMORY_THERAPY_GUIDE, bool)
        }


    @JvmStatic
    fun clear() {
        accessToken = ""
        authSubToken = 0
        isAutoLogin = false
        isPermissionCheck = false
        userEmail = ""
        userPassword = ""
        isShowMainUserSelect = true
        subDoctorUID = null
        isTherapyGuide = true
    }

    init {
        if (preferences == null) {
            preferences = GlobalApplication.instance!!.getSharedPreferences(SHAREDMEMORY_KEY, Context.MODE_PRIVATE)
        }
        if (editor == null) {
            editor = preferences!!.edit()
        }
    }
}