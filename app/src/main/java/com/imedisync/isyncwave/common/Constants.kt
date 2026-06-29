package com.imedisync.isyncwave.common

object Constants {
    const val LEDTxMODE = true

    //Notification
    const val ACTION_GET_NOTIFICATION = "com.imedisync.isyncwave.action.ACTION_GET_NOTIFICATION"
    const val NOTIFICATION_DATA_EXTRA_KEY = "notificationData"
    const val S3UPLOAD_RECEIVER_ACTION_NAME = "com.android.imedisync.s3uploadnetworkerrorreceiver"
    const val S3UPLOAD_RECEIVER_CODE = "S3UPLOAD_RECEIVER_CODE"
    const val S3UPLOAD_RECEIVER_CODE_ERROR = "S3UPLOAD_RECEIVER_CODE_ERROR"
    const val S3UPLOAD_RECEIVER_CODE_NETWORK_ERROR = "S3UPLOAD_RECEIVER_CODE_NETWORK_ERROR"
    const val OUTPUT_KEY_LENGTH = 256

    // Algorithm
    const val CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding"
    const val KEY_SPEC_ALGORITHM = "AES"
    const val SECRET_KEY = "SECRET_KEY"
    const val BLE_CONNECT_RESPONSE = 100
    const val PIN_NUMBER_ERROR_CODE = "6500"
    const val DEVICE_TYPE = "AOS"
    const val DEVICE_TYPE_WAVE = "WAVE"
    const val MENU_LAYOUT = 97

    //API
    var RIGHT_HAND = "RIGHT"
    var LEFT_HAND = "LEFT"
    var BOTH_HAND = "BOTH"
    var UNKNOWN_HAND = "UNKNOWN"
    var RIGHT_HAND_SIMPLE = "R"
    var LEFT_HAND_SIMPLE = "L"
    var BOTH_HAND_SIMPLE = "B"
    var UNKNOWN_HAND_SIMPLE = "U"
    var MAN = "M"
    var FEMALE = "F"
    var DOCTOR = "DOCTOR"
    var STAFF = "STAFF"
    var NOT_USE = 0
    var USE = 1
    var MEASURE = "MEASURE"
    var THERAPY = "THERAPY"

    var PASSWORD_UPDATE = "UPDATE"
    var PASSWORD_REGISTER = "REGISTER"

    //patient search
    @JvmField
    var CHART_NO = "CHART_NO"
    @JvmField
    var NAME = "NAME"
    @JvmField
    var BIRTH = "BIRTH"
    @JvmField
    var PHONE = "PHONE"

    //Doctor search
    @JvmField
    var DC_ALL = "ALL"
    @JvmField
    var DC_NAME = "NAME"
    @JvmField
    var DC_DEPART = "PART"
    var DC_EMAIL = "EMAIL"


    //Api param
    var LATEST_DATE = "LATEST_DATE"
    var DESC = "DESC"
    var ASC = "ASC"

    //ble
    const val BLE_PEAK_PROBLEM_INTERVAL = 3 * 1000 //1s
            .toLong()
    const val ISYNCWAVE_LOW_BATTERY_LEVEL = 10
    const val ISYNCWAVE_NIR_BATTERY_LEVEL = 30
    const val EXTRAS_DEVICE_NAME = "DEVICE_NAME"
    const val EXTRAS_DEVICE_ADDRESS = "DEVICE_ADDRESS"
    const val EXTRAS_MEASURE_WAVE_ID = "WAVE_ID"
    const val EXTRAS_DOCTOR_UID = "DOCTOR_UID"
    const val EXTRAS_PATIENT_UUID = "PATIENT_UUID"
    const val EXTRAS_PATIENT_NAME = "PATIENT_NAME"
    const val EXTRAS_PATIENT_CARE_ID = "PATIENT_CARE_ID"
    const val EXTRAS_PATIENT_CARE_DATE = "PATIENT_CARE_DATE"
    const val EXTRAS_PATIENT_REQUEST_ID = "PATIENT_REQUEST_ID"
    const val EXTRAS_PATIENT_HRV_REQUEST_ID = "PATIENT_HRV_REQUEST_ID"
    const val EXTRAS_PATIENT_FIRST_NAME = "PATIENT_FIRST_NAME"
    const val EXTRAS_PATIENT_LAST_NAME = "PATIENT_LAST_NAME"
    const val EXTRAS_PATIENT_CHART_NUMBER= "PATIENT_CHART_NUMBER"
    const val EXTRAS_PATIENT_MEASURE_PAIR= "PATIENT_MEASURE_PAIR"


    const val EXTRAS_PATIENT_IMPEDANCE_VALUE = "IMPEDANCE_VALUE"
    const val UUI_IMPEDANCE_DATA = "IMPEDANCE_DATA"
    const val EEG_MODE = "EEG_MODE"
    const val PBM_MODE = "PBM_MODE"
    const val GUIDE_MODE = "GUIDE_MODE"
    const val PROFILE_MODE = "PROFILE_MODE"
    const val BLE_SCAN_ENTER_MODE = "BLE_SCAN_ENTER_MODE"
    const val LOAD_FRAGMENT = "LOAD_FRAGMENT"
    const val CREATE_USER_MODE = "CREATE_USER_MODE"
    const val EDITOR_USER_MODE = "EDITOR_USER_MODE"
    const val DELETE_USER_MODE = "DELETE_USER_MODE"
    const val MOVE_MAIN_MODE = "MOVE_MAIN_MODE"
    const val PRIVACY_TERMS = "PRIVACY"
    const val SERVICE_TERMS = "SERVICE"
    const val SETTING_PATIENT = "SettingPatient"
    const val KoLang = "KO"
    const val EnLang = "EN"
    const val JaLang = "JP"
    const val PATIENT_NAME = "PATIENT_NAME"
    const val MEASURE_DATE = "MEASURE_DATE"
    const val USER_EMAIL = "USER_EMAIL"

    const val STORAGE_FILE_NAME = "STORAGE_FILE_NAME"
    const val STORAGE_FILE_PATH = "STORAGE_FILE_PATH"
    const val STORAGE_FILE_MODE = "STORAGE_FILE_MODE"

    const val STORAGE_NOISE = "STORAGE_NOISE"


    //권한
    const val ROLE_COMPANY_ADMIN = "ROLE_COMPANY_ADMIN"
    const val ROLE_ORG_ADMIN = "ROLE_ORG_ADMIN"
    const val ROLE_ORG_USER = "ROLE_ORG_USER"
    const val ROLE_ADMIN = "ADMIN"

    //분석결과
    const val RESULT_SUCCESS = "SUCCESS"
    const val RESULT_ERROR = "ERROR"
    const val RESULT_PROGRESS = "PROGRESS"
    const val RESULT_PROCESSING = "PROCESSING"
    const val RESULT_READY = "READY"
    const val RESULT_EDF_SUCCESS = "EDF_SUCCESS"
    const val RESULT_NONE = "-"

    //MODE
    const val MODE_ALL = "ALL"
    const val MODE_EC = "EC"
    const val MODE_EO = "EO"
    const val MODE_PPG = "PPG"
    const val MODE_ZIP = "ZIP"
    const val MODE_MCI = "MCI"

    //SUMMARY REPORT TYPE
    const val REPORT_TYPE_N1 = "N1" // Non-Profit Organization(공공기관(서초치매))
    const val REPORT_TYPE_P1 = "P1" // Clinic
    const val REPORT_TYPE_P2 = "P2" // Hospital

    //PPG REPORT TYPE
    const val HRV_REPORT_TYPE_N1 = "N1" // Non-Profit Organization(공공기관(서초치매))
    const val HRV_REPORT_TYPE_P1 = "P1" // Hospital

    //MCI REPORT TYPE
    const val MCI_REPORT_TYPE_C1 = "C1" // Clinic

    //PUSH
    const val PUSH_ANALYSIS = "PUSH_ANALYSIS"
    const val PUSH_ANALYSIS_OTHER = "PUSH_ANALYSIS_OTHER"
    const val PUSH_LOGIN = "PUSH_LOGIN"
    const val PUSH_LOGIN_OTHER = "PUSH_LOGIN_OTHER"
    const val PUSH_TYPE_ANALYSIS = "ANALYSIS"
    const val PUSH_TYPE_LOGIN = "LOGIN"
    const val LIST_TYPE_TREATMENT = "TREATMENT"
    const val LIST_TYPE_THERAPY = "THERAPY"
    const val PIN_TYPE_REGISTERED = "REGISTERED"
    const val COUNTRY_CODE_ALL = "KR,US,CA,PH,SA,VN,AU,JP,CN,TH,NL,DE,RU,CH,ES,GB,AT,CZ,PL,FR,SY,OM,JO,IQ,IR,IL,QA,KW,TR,JP"
    const val COUNTRY_CODE_JP = "JP"
    const val COUNTRY_CODE_50 = "VN,AU,JP,CN,TH,NL,DE,RU,CH,ES,GB,AT,CZ,PL,FR,SY,OM,JO,IQ,IR,IL,QA,KW,TR"
    const val COUNTRY_CODE_60 = "KR,US,CA,PH,SA"
    const val COUNTRY_NAME_50 = "Tokyo,Kawasaki,Sapporo,Yokohama,Sendai"
    const val COUNTRY_NAME_60 = "Okinawa,Osaka,Kyoto,Kobe,Nagoya,Hiroshima"
    const val JP_COUNTRY_NAME_ALL = "Tokyo,Kawasaki,Sapporo,Yokohama,Sendai,Okinawa,Osaka,Kyoto,Kobe,Nagoya,Hiroshima"
    const val LANG_KO = "ko"
    const val LANG_JA = "ja"
    const val FIND_FILE = "FIND_FILE"
    const val APP_NOTICE = "APP_NOTICE"

    const val START = "START"
    const val SOUND = "SOUND"
    const val COUNTDOWN = "COUNTDOWN"
    const val MEASURE_EEG = "MEASURE_EEG"
    const val RESUME_PPG = "RESUME_PPG"

    const val PAYMENTS = "PRE"

    const val SELF_THERAPY = "SELF"
    const val PRESCRIPTION_THERAPY = "PRESCRIPTION"

    const val NOTCH50 = 50
    const val NOTCH60 = 60

    const val N100Device = "N100"
    const val N110Device = "N110"

    const val M_TYPE_EO = "OPEN"
    const val M_TYPE_EC = "CLOSE"


}