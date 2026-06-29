package com.imedisync.isyncwave.common.network

import com.imedisync.isyncwave.common.Constants
import java.util.*
import com.imedisync.isyncwave.BuildConfig

object NetworkConstants {
    // http://
    private val PEFIX_SERVER_HTTP_DOMAIN = "http://"

    // https://
    private val PREFIX_SERVER_HTTPS_DOMAIN = "https://"

    //Develop Server
    private const val ISYNCME_SERVER_DEV_DOMAIN = "temp-api.isyncbrain.com"

    //Production Server
    private const val ISYNCME_SERVER_PRODUCTION_DOMAIN = "wave.isyncbrain.com"

    //Stage Server
    private const val ISYNCME_SERVER_STAGE_DOMAIN = "stage.isyncbrain.com"

    // Api 서비스 명
    private const val API_SERVICE_NAME = "/api/v1"
    private const val SERVICE_USER_NAME = "user"
    private const val SERVICE_ORG_NAME = "org"
    private const val SERVICE_PATIENT_NAME = "patient"
    private const val SERVICE_TREATMENT_NAME = "treatment"
    private const val SERVICE_TERMS_NAME = "common"
    private const val SERVICE_PIN = "/pin"
    private const val SERVICE_ANALYSIS = "analysis"
    private const val SERVICE_WAVE = "wave"
    private const val INDIVIDUAL = "individual"
    private const val SERVICE_PUSH = "push/user"
    private const val SERVICE_QNA = "qna"
    private const val SERVICE_POINT = "point"
    private const val SERVICE_CHARGE = "charge"
    private const val SERVICE_DEVICE = "device"
    private const val SERVICE_THERAPY = "therapy"
    private const val SERVICE_PAYMENTS = "payments"
    private const val SERVICE_ORGANIZATION = "organization"
    private const val SERVICE_AUTHENTICATE = "authenticate"
    private const val SERVICE_PAYMENTS_VERSION = "v1.0"
    private const val ISYNCME_API_SERVICE_NAME_V2 = "/api/$SERVICE_ORG_NAME/v2"
    private const val ISYNCME_API_SERVICE_NAME_V3 = "/api/$SERVICE_ORG_NAME/v3"


    private const val ISYNCME_API_SERVICE_NAME = "/api/$SERVICE_ORG_NAME/v1"
    private const val ISYNCME_API_USER_SERVICE_NAME = "/api/$SERVICE_USER_NAME/v1"
    private const val ISYNCME_API_ORG_USER_SERVICE_NAME = "/api/$SERVICE_ORG_NAME/$SERVICE_USER_NAME/v1"
    private const val ISYNCME_API_ORG_USER_SERVICE_NAME_V2 = "/api/$SERVICE_ORG_NAME/$SERVICE_USER_NAME/v2"

    private const val ISYNCME_API_ANALYSIS = "/api/$SERVICE_ANALYSIS/v1"
    private const val ISYNCME_API_ANALYSIS_WAVE = "/api/$SERVICE_ANALYSIS/v1/$SERVICE_WAVE"
    private const val ISYNCME_API_ANALYSIS_WAVE_V2 = "/api/$SERVICE_ANALYSIS/v2/$SERVICE_WAVE"
    private const val ISYNCME_API_ANALYSIS_WAVE_V3 = "/api/$SERVICE_ANALYSIS/v3/$SERVICE_WAVE"
    private const val ISYNCME_API_ANALYSIS_INDIVIDUAL_V2 = "/api/$SERVICE_ANALYSIS/v2/$INDIVIDUAL"
    private const val ISYNCME_API_ENCRYPT_KEY = "/api/edf/v1/Encryption"

    private const val ISYNCME_API_ORG_SERVICE_NAME = "/api/$SERVICE_ORG_NAME/v1"
    private const val ISYNCME_API_PATIENT_SERVICE_NAME = "/api/$SERVICE_PATIENT_NAME/v1"
    private const val ISYNCME_API_PATIENT_SERVICE_NAME_V2 = "/api/$SERVICE_PATIENT_NAME/v2"
    private const val ISYNCME_API_PATIENT_SERVICE_NAME_V3 = "/api/$SERVICE_PATIENT_NAME/v3"


    private const val ISYNCME_API_TREATMENT_SERVICE_NAME = "/api/$SERVICE_TREATMENT_NAME/v1"
    private const val ISYNCME_API_TREATMENT_SERVICE_NAME_V2 = "/api/$SERVICE_TREATMENT_NAME/v2"
    private const val ISYNCME_API_TREATMENT_SERVICE_NAME_V3 = "/api/$SERVICE_TREATMENT_NAME/v3"

    private const val ISYNCME_API_TERMS_SERVICE_NAME = "/api/$SERVICE_TERMS_NAME/v1"
    private const val ISYNCME_API_TERMS_SERVICE_NAME_V2 = "/api/$SERVICE_TERMS_NAME/v2"
    private const val ISYNCME_API_PUSH_SERVICE_NAME = "/api/$SERVICE_PUSH/v1"
    private const val ISYNCME_API_QNA_SERVICE_NAME = "/api/$SERVICE_QNA/v1"
    private const val ISYNCME_API_POINT_SERVICE_NAME = "/api/$SERVICE_POINT/v1"
    private const val ISYNCME_API_DEVICE_SERVICE_NAME = "/api/$SERVICE_DEVICE/v1"
    private const val ISYNCME_API_THERAPY_SERVICE_NAME = "/api/$SERVICE_THERAPY/v1"
    private const val ISYNCME_API_THERAPY_SERVICE_NAME_v2 = "/api/$SERVICE_THERAPY/v2"
    private const val ISYNCME_API_PAYMENTS_SERVICE_NAME = "$SERVICE_PAYMENTS/$SERVICE_PAYMENTS_VERSION"
    private const val ISYNCME_API_AUTHENTICATE_SERVICE_NAME = "$SERVICE_AUTHENTICATE/$SERVICE_PAYMENTS_VERSION"
    private const val ISYNCME_API_ORGANIZATION_SERVICE_NAME = "$SERVICE_ORGANIZATION/$SERVICE_PAYMENTS_VERSION"
    private const val ISYNCME_API_USER_SERVICE_NAME_V2 = "$SERVICE_USER_NAME/$SERVICE_PAYMENTS_VERSION"
    private val PRIVACY_TERMS: String? = null

    fun getDisplayLanguage(): String {
        val lang = Locale.getDefault(Locale.Category.DISPLAY).language.toString().lowercase()
        return if (lang.contains("ja")) {
            Constants.JaLang
        } else if (lang.contains("ko")) {
            Constants.KoLang
        } else {
            Constants.EnLang
        }
    }

    //     Production Api 서버 주소
    val ISYNC_API_SERVER_ADDRESS = PREFIX_SERVER_HTTPS_DOMAIN + BuildConfig.SERVER_DOMAIN
    val ISYNC_API_NEW_SERVER_ADDRESS = "https://wave.isyncbrain.com:442/"


    // Stage Api 서버 주소
//    val ISYNC_API_SERVER_ADDRESS = PREFIX_SERVER_HTTPS_DOMAIN + ISYNCME_SERVER_STAGE_DOMAIN;
//    val ISYNC_API_NEW_SERVER_ADDRESS = "https://stage.isyncbrain.com:442/" // stage

    // Develop Api 서버 주소
//    val ISYNC_API_SERVER_ADDRESS = PREFIX_SERVER_HTTPS_DOMAIN + ISYNCME_SERVER_DEV_DOMAIN
//    val ISYNC_API_NEW_SERVER_ADDRESS = "https://dev.isyncbrain.com/"//에러가 나서 사용 하지 말자

    // HTTP Status Code

    /**
     * 성공
     */
    const val HTTP_STATUS_CODE_OK = 200

    /**
     * 데이터 생성 후 성공
     */
    const val HTTP_STATUS_CREATED_CODE_OK = 201

    /**
     * 데이터 정합성 관련 에러
     */
    const val HTTP_400_BAD_REQUEST = 400

    /**
     * 인증에러
     */
    const val HTTP_401_UNAUTHORIZIED = 401

    /**
     * 이미 데이터 처리가 된 경우
     */
    const val HTTP_403_FORBIDDEN = 403

    /**
     * 유저 데이터와 정합성이 맞지 않은 경우
     */
    const val HTTP_406_NOT_ACCEPTABLE = 406

    /**
     * 그 밖의 서버 에러
     */
    const val HTTP_500_INTERNAL_SERVER_ERROR = 500
    const val NO_AUTH_TOKEN = "1001"

    /**
     * 이미 유저가 생성된 경우.
     */
    const val ALREADY_CREATED_USER = "1002"

    /**
     * token 인증 실패시에 발생.
     */
    const val INVALID_AUTH_TOKEN = "1003"

    /**
     * 인증코드 인증 실패 시 발생.
     */
    const val INVALID_VERIFY_CODE = "1004"

    /**
     * 계정 인증 실패 시 발생.
     */
    const val NOT_ACCEPTABLE_ACCOUNT = "1005"

    /**
     * 이미 해당 이름이 생성된 경우 발생
     */
    const val ALREADY_CREATED_NAME = "1006"

    /**
     * 인증코드가 유효하지 않은 코드일 경우 발생.
     */
    const val NOT_VERIFIED_VERIFY_CODE = "1007"

    /**
     * 이미 사용된 시리얼 번호일 경우 발생.
     */
    const val ALREADY_REGISTER_SERIAL_NUMBER = "1008"

    /**
     * 해당 시리얼 번호가 인증이 안된 경우 발생.
     */
    const val NOT_VERIFIED_SERIAL_NUMBER = "1009"

    /**
     * 이메일 정보가 중복된 경우.
     */
    const val ALREADY_REGISTER_EMAIL_NUMBER = "1010"

    /**
     * app version이 유효하지 않은 경우 발생.
     */
    const val NOT_PERMITTED_VERSION = "2001"

    /**
     * 데이터조회시에 없을 경우 발생.
     */
    const val NOT_EXISTED_DATA = "2002"

    /**
     * 데이터가 정확하지 않은 경우
     */
    const val INVALID_REQUEST_DATA = "2003"

    /**
     * 해당 시리얼번호를 이미 사용 중일 경우.
     */
    const val ALREADY_USED_SERIAL_NUMBER = "2004"

    /**
     * 알 수 없는 에러가 발생될 때일 경우
     */
    const val UNKNOWN_ERROR = "2005"

    /**
     * 서버 점검일 경우
     */
    const val MAINTENANCE_MESSAGE = "2006"

    /**
     * 이미 app 푸쉬를 보낸 경우.
     */
    const val ALREADY_SEND_PUSH = "3001"

    /**
     * 이미 해당 상품을 구매한 경우.
     */
    const val ALREADY_PURCHASE_PRODUCT = "4001"
    /** token때 정보 없을 시 */
    /**
     * ACCESS TOKEN 만료
     */
    const val ACCESS_TOKEN_EXPIRE = "1013"

    /**
     * REFRESH TOKEN 만료
     */
    const val REFRESH_TOKEN_EXPIRE = "1014"

    /**
     * 비밀번호가 현재 비밀번호와 다른경우
     */
    const val PASSWORD_IS_INCORRECT = "1015"

    /**
     * 기관용 Tablet API
     */
    //1. 인증 Auth Controller
    //POST API CREATE USER EMAIL DUPLICATES
    @JvmStatic
    fun API_GET_USER_EMAIL_DUPLICATES(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/checkEmailDuplicates"
    }

    //POST API LIST
    @JvmStatic
    fun API_POST_LOGIN(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/login?lang=" + getDisplayLanguage()
    }

    //POST API LIST
    @JvmStatic
    fun API_POST_LOGIN_V2(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME_V2/auth/login?lang=" + getDisplayLanguage()
    }

    //POST API LIST
    @JvmStatic
    fun API_POST_LOGIN_V3(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME_V3/auth/login?lang=" + getDisplayLanguage()
    }

    //POST API TOKEN REFRESH
    @JvmStatic
    fun API_POST_TOKEN_REFRESH(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/refresh?lang=" + getDisplayLanguage()
    }

    //2. 사용자 공통 User Controller
    //POST FIND PASSWORD confirm code
    @JvmStatic
    fun API_POST_CHANGE_PASSWORD_CODE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/changePassword?lang=" + getDisplayLanguage()
    }

    //POST FIND PASSWORD confirm code
    @JvmStatic
    fun API_POST_FIND_PASSWORD_CONFIRM_CODE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/checkVerifyCode?lang=" + getDisplayLanguage()
    }

    //POST FIND PASSWORD EMAIL
    @JvmStatic
    fun API_POST_FIND_PASSWORD_EMAIL(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/auth/findPassword?lang=" + getDisplayLanguage()
    }

    //GET API USER LIST
    fun API_GET_USER_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/list?size=10%1\$s&lang=" + getDisplayLanguage()
    }

    //3. 기관사용 Organization Controller
    //GET API ORG DEPARTMENT
    @JvmStatic
    fun API_GET_ORG_DEPARTMENTS(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/department/list?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API PROFILE SELECT USER
    @JvmStatic
    fun API_GET_SELECT_PROFILE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/simple-list?lang=" + getDisplayLanguage()
    }

    //POST API_GET_DOCTOR_LIST
    @JvmStatic
    fun API_GET_DOCTOR_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/simple-list?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API_GET_DOCTOR_LIST
    @JvmStatic
    fun API_GET_SETTING_USER_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/list?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API_GET_GUIDE_DOWNLOAD_LINK
    @JvmStatic
    fun API_GET_USER_GUIDE_DOWNLOAD_LINK(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TERMS_SERVICE_NAME/guide?%1\$s&guideLang=" + getDisplayLanguage() + "&lang=" + getDisplayLanguage()
    }

    //POST API DELETE USER
    @JvmStatic
    fun API_DELETE_USER(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/delete?lang=" + getDisplayLanguage()
    }

    //GET API PIN STATUS
    @JvmStatic
    fun API_GET_PIN_STATUS(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME$SERVICE_PIN/status?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API FIRST PASSWORD REGISTER
    @JvmStatic
    fun API_POST_FIRST_PASSWORD_REGISTER(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME$SERVICE_PIN/register?lang=" + getDisplayLanguage()
    }

    //POST API FIRST PASSWORD CHANGE
    @JvmStatic
    fun API_POST_FIRST_PASSWORD_CHANGE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME$SERVICE_PIN/login?lang=" + getDisplayLanguage()
    }

    //POST API FIRST PASSWORD RESET
    @JvmStatic
    fun API_POST_FIRST_PASSWORD_RESET(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_USER_SERVICE_NAME/auth/password/update?lang=" + getDisplayLanguage()
    }

    //POST API USER LOGOUT
    @JvmStatic
    fun API_POST_LOGOUT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME$SERVICE_PIN/logout?lang=" + getDisplayLanguage()
    }

    //4. 분석 요청 Wave Controller
    //POST API MEASURE UPLOAD DATA
    @JvmStatic
    fun API_POST_MEASURE_UPLOAD_DATA(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS_WAVE_V2/request?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_MEASURE_UPLOAD_DATA_V3(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS_WAVE_V3/request?lang=" + getDisplayLanguage()
    }

    //POST API MEASURE UPLOAD IMPEDANCE DATA
    @JvmStatic
    fun API_POST_MEASURE_UPLOAD_IMPEDANCE_DATA(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS/impedance?lang=" + getDisplayLanguage()
    }

    //POST API GET BRAIN DOWNLOAD
    @JvmStatic
    fun API_GET_BRAIN_DOWNLOAD(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS_WAVE/file/download?downloadType=%1\$s&measureId=%2\$d&lang=" + getDisplayLanguage()
    }

    //POST API GET SUMMARY RESULT
    @JvmStatic
    fun API_POST_SUMMARY_RESULT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS_WAVE_V2/summary-report?type=ALL&careId=%1\$s&uid=%2\$s&summaryLang="+getDisplayLanguage()+"&lang="+getDisplayLanguage()
    }

    //4.환자관리
    //GET API PATIENT CHART NUMBER CREATE
    @JvmStatic
    fun API_GET_CHART_NUMBER_CREATE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME/chart-no/create?%1\$s&lang=" + getDisplayLanguage()
    }

    //5. 환자 관리 Patient Controller
    //GET API MEASURE PATIENT LIST
    @JvmStatic
    fun API_GET_PATIENT_EEG_HISTORY(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME_V2/list/one?size=10%1\$s&lang="+getDisplayLanguage()

    }

    @JvmStatic
    fun API_GET_PATIENT_THERAPY_HISTORY(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME/therapy/list/one?size=10%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API CREATE PATIENT
    @JvmStatic
    fun API_POST_CREATE_PROFILE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME/create?lang=" + getDisplayLanguage()
    }

    //GET API PATIENT INFO
    @JvmStatic
    fun API_GET_PATIENT_INFO(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME_V2/detail?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API MEASURE PATIENT LIST
    @JvmStatic
    fun API_GET_MEASURE_PATIENT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME_V3/checkup-list?size=10%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API THERAPY PATIENT LIST
    @JvmStatic
    fun API_GET_THERAPY_PATIENT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME_V2/$SERVICE_THERAPY/latest-list?size=10%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API CHECK AVAILABLE POINT
    @JvmStatic
    fun API_GET_AVAILABLE_POINT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_POINT_SERVICE_NAME/available?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API PERSONAL AGREEMENT
    @JvmStatic
    fun API_POST_PERSONAL_AGREEMENT_SIGN(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME/upload/terms?%1\$s"
    }

    //POST API MODIFY PATIENT
    @JvmStatic
    fun API_POST_MODIFY_PROFILE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME_V2/modify?lang=" + getDisplayLanguage()
    }

    //6. 기관 사용 Org User Controller
    //POST API ADD USER
    @JvmStatic
    fun API_POST_ADD_PROFILE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/create?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API ADD PROFILE GET CONFIRM CODE
    fun API_POST_BRAIN_WAVE_END(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/brain_wave/analysis/upload/complete/?lang=" + getDisplayLanguage()
    }

    //GET SELECT USER INFO
    @JvmStatic
    fun API_GET_SELECT_USER_INFO(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/selectUserInfo?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET SELECT USER INFO
    @JvmStatic
    fun API_POST_USER_UPDATE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME_V2/update?%1\$s&lang=" + getDisplayLanguage()
    }

    //7. 진료 관리 Patient Care Controller
    //GET API MEASURE PATIENT LIST
    @JvmStatic
    fun API_GET_TREATMENT_ALL_PATIENT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME_V3/list?size=10%1\$s&lang=" + getDisplayLanguage() + "&type=TREATMENT"
    }

    //7. 진료 관리 Patient Care Controller
    //GET API MEASURE PATIENT LIST
    @JvmStatic
    fun API_GET_TREATMENT_THERAPY_PATIENT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME_V3/list?size=10%1\$s&lang=" + getDisplayLanguage() + "&type=THERAPY"
    }

    //GET API MEASURE IMPEDANCE LIST
    @JvmStatic
    fun API_GET_TREATMENT_IMPEDANCE_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS/impedance?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API MEASURE PATIENT LIST
    @JvmStatic
    fun API_GET_TREATMENT_ONE_PATIENT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME_V2/list/one?size=10%1\$s&lang="+getDisplayLanguage()
    }

    //GET DEVICE VERSION
    @JvmStatic
    fun API_GET_DEVICE_VERSION(): String {
        return ISYNC_API_SERVER_ADDRESS + ISYNCME_API_DEVICE_SERVICE_NAME + "/version?type=" + Constants.DEVICE_TYPE + "&lang=" + getDisplayLanguage()
    }

    //GET DEVICE VERSION
    @JvmStatic
    fun API_GET_WAVE_DEVICE_VERSION(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_DEVICE_SERVICE_NAME/firmware/version?type=%1\$s"
    }

    //9.  약관 관련 API Terms Controller
    //국작 정보 API
    @JvmStatic
    fun API_GET_COUNTRY_INFO(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TERMS_SERVICE_NAME_V2/country?lang=" + getDisplayLanguage()
    }

    //개인정보 수집 이용 제공 동의서, 서비스이용약관 API
    @JvmStatic
    fun API_GET_TERMS(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TERMS_SERVICE_NAME/terms?lang=%1\$s&type=%2\$s&ver=%3\$d&termsLang=" + getDisplayLanguage()
    }

    //10. 커뮤니티
    //POST API QNA UPDATE
    @JvmStatic
    fun API_GET_UPDATE_QNA(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/update?lang=" + getDisplayLanguage()
    }

    //GET API QNA TYPE
    @JvmStatic
    fun API_GET_QNA_TYPE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/type?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API QNA DELETE
    @JvmStatic
    fun API_POST_QNA_DELETE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/delete?lang=" + getDisplayLanguage()
    }

    //GET API QNA View
    @JvmStatic
    fun API_GET_QNA_VIEW(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/detail?%1\$s&lang=" + getDisplayLanguage()
    }

    //GET API QNA LIST
    @JvmStatic
    fun API_GET_QNA_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/list?size=10%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API QNA LIST
    @JvmStatic
    fun API_CREATE_QNA_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_QNA_SERVICE_NAME/create?lang=" + getDisplayLanguage()
    }

    //12. User Push 관리
    @JvmStatic
    fun API_POST_REGISTER(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PUSH_SERVICE_NAME/register?lang=" + getDisplayLanguage()
    }

    //13. Therapy  관리
    @JvmStatic
    fun API_POST_REQUEST_THERAPY_NEW(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME/request?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_REQUEST_THERAPY_MULTI(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME_v2/request?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_REQUEST_STATUS(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME/status?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_REQUEST_STATUS_V2(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME_v2/status?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_REQUEST_THERAPY(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME_v2/history?%1\$s&lang=" + getDisplayLanguage()
    }

    //103. 기관사용자
    @JvmStatic
    fun API_POST_PIN_RETURN(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/pin/return?lang=" + getDisplayLanguage()
    }

    //GET API POINT LIST
    @JvmStatic
    fun API_GET_POINT_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_POINT_SERVICE_NAME/charge/list?%1\$s&lang=" + getDisplayLanguage()
    }

    //POST API Therapy PW
    @JvmStatic
    fun API_POST_THERAPY_PW(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_THERAPY_SERVICE_NAME/available?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_DEPARTMENT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/department/create?%1\$s&lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_DEPARTMENT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/department/list?%1\$s&lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_DELETE_DEPARTMENT(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/department/%1\$d?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_INDUSTRY_LIST(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/industry/list/?%1\$s&lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_ORG_DETAIL(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_SERVICE_NAME/detail?%1\$s&lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_USER_DETAIL(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ORG_USER_SERVICE_NAME/detail?%1\$s&lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_POST_PATIENT_DELETE(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_PATIENT_SERVICE_NAME/delete/uuid?lang=" + getDisplayLanguage()
    }

    @JvmStatic
    fun API_GET_PAYMENTS_IS_ENABLED_SERVICE(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_PAYMENTS_SERVICE_NAME/is-enabled-service/"
    }

    @JvmStatic
    fun API_GET_PAYMENTS_ORG_PACKAGES(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_PAYMENTS_SERVICE_NAME/org-packages/"
    }

    @JvmStatic

    fun API_POST_EMAIL_AUTH_CODE(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_AUTHENTICATE_SERVICE_NAME/request-email-auth/"
    }

    @JvmStatic
    fun API_POST_CONFIRM_EMAIL_AUTH(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_AUTHENTICATE_SERVICE_NAME/confirm-email-auth/%1\$s/"
    }

    @JvmStatic
    fun API_POST_SIGN_UP_V2(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_ORGANIZATION_SERVICE_NAME/join/"
    }

    @JvmStatic
    fun API_POST_FIND_ID_V2(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS$ISYNCME_API_USER_SERVICE_NAME_V2/forgot/id"
    }

    /**
     * 멀티 Therapy 예약 처방 조회 리스트
     */
    fun API_GET_THERAPY_RESERVATION_PRESCRIPTION(): String {
        return "$ISYNC_API_SERVER_ADDRESS/api/therapy/v2/reservation/prescription/list?%1\$s&lang=" + getDisplayLanguage()

    }
    //공지사항
    @JvmStatic
    fun API_GET_EMERGENCY_NOTIFY(): String {
        return "$ISYNC_API_NEW_SERVER_ADDRESS"+"emergency-notify"
    }

    @JvmStatic
    fun API_POST_EMAIL_SEND(): String {
        return "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_TREATMENT_SERVICE_NAME/email/send"
    }

    @JvmStatic
    fun API_GET_ANALYSIS_INDIVIDUAL(): String = "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ANALYSIS_INDIVIDUAL_V2/result"

    @JvmStatic
    fun API_GET_ENCRYPT_KEY(): String = "$ISYNC_API_SERVER_ADDRESS$ISYNCME_API_ENCRYPT_KEY"
//

}