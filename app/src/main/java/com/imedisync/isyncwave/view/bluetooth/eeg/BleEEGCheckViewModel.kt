package com.imedisync.isyncwave.view.bluetooth.eeg

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.*
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.*
import com.imedisync.isyncwave.measure.PanelFlexibleLayoutGuide
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.model.room.RoomBaseModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import com.imedisync.isyncwave.signal.status.EyeStatus
import com.imedisync.isyncwave.signal.status.Mode
import com.imedisync.isyncwave.signal.status.PlayStatus
import com.imedisync.isyncwave.signal.status.RecodingStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.*
import kotlin.collections.ArrayList

class BleEEGCheckViewModel : ViewModel(), DefaultLifecycleObserver {

    companion object {
        private val TAG = BleEEGCheckViewModel::class.java.simpleName
    }

    private val chartSize = 19
    private var eegOriginAll = arrayOfNulls<ArrayList<Double>>(chartSize)
    private var eegFilteringAll = arrayOfNulls<ArrayList<Double>>(chartSize)
    private val commonIndexArr = arrayOf(17,9,18,2,1,0,10,15,13,12,11,6,16,5,4,3,7,14,8)
    private val addIndexArr = arrayOf(3,4,5,13,14,15,11,16,18,1,6,10,9,8,17,7,12,0,2)
    private val addIndexArrN110 = arrayOf(6,1,0,2,15,14,13,11,10,9,8,7,5,4,3,16,18,17,12)
    private val electrodeArrN100 = arrayOf("F3","Fz","F4","P3","Pz","P4","T4","T6","O2","FP2","F8","C4","Cz","C3","O1","T3","T5","FP1","F7")

    //                             arrayOf("01", "02",  "03", "04", "05", "06", "07", "08", "09", "10", "11", "12", "13", "14", "15", "16" ,"17", "18", "19")
    private val electrodeArrN110 = arrayOf("F8","FP2","FP1","F7","P4","Pz","P3","T4","C4","Cz","C3","T3","F4","Fz","F3","T6","O2","O1","T5")

    private val _timerText by lazy { MutableLiveData<Int>() }

    private val _eegEyeMode by lazy { MutableLiveData<EyeStatus>() }
    val eegEyeMode: LiveData<EyeStatus> by this::_eegEyeMode


    private val _eegDrawMode by lazy { MutableLiveData<EEG_DRAW_MODE>() }
    val eegDrawMode: LiveData<EEG_DRAW_MODE> by this::_eegDrawMode

    private val _convertMode by lazy { MutableLiveData<ConvertModes>() }
    val convertMode: LiveData<ConvertModes> by this::_convertMode

    private val _showErrorMessage by lazy { MutableLiveData<String>() }
    val showErrorMessage: LiveData<String> by this::_showErrorMessage

    private val _isWide = MutableLiveData(true)
    val isWide: LiveData<Boolean> by this::_isWide

    private val _flexibleGuide = MutableLiveData(PanelFlexibleLayoutGuide.wideGuide())
    val flexibleLayoutGuide: LiveData<PanelFlexibleLayoutGuide> by this::_flexibleGuide

    enum class ConvertModes(val mode: Int) {
        NORMAL(0), EDF_ALL_EC_DONE(11), EDF_EO_DONE(12), FAIL(1), UPLOAD(2), ERROR(3), REFRESH_FAIL(
            4
        ),
        CONVERT_FAIL(5)
    }

    private val _mResponseModel by lazy { MutableLiveData<ResponseModel>() }
    val mResponseModel: LiveData<ResponseModel> by this::_mResponseModel

    var milliLeftProgress: Long = 0

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var currentVolume = 0
    var mUploadType = "AL"

    private val ppgDrawData: MutableList<Double> = ArrayList()
    private val ppgSaveData: MutableList<String> = ArrayList()
    val eegEOSaveData: MutableList<String> = ArrayList()
    val eegECSaveData: MutableList<String> = ArrayList()
    lateinit var databaseDb: RoomBaseDB
    lateinit var dbData: RoomBaseModel

    var countUpFlag = false

    lateinit var mChannelList: Map<String?, Any?>

    enum class EEG_DRAW_MODE {
        START_COUNT_DOWN_MODE, EEG_MEASURE_MODE, EEG_CHART_GRAPH_MODE, EEG_MEASURE_END_MODE, EEG_CHART_GRAPH_END_MODE
    }

    private var mIsAlive = true

    private var dbMeasureId = 0L
    private var mMeasureDate = ""

    private val _openTime = MutableLiveData(0)
    val openTime: LiveData<Int> by this::_openTime

    private val _closeTime = MutableLiveData(0)
    val closeTime: LiveData<Int> by this::_closeTime

    /// 새로 정의
    private val _playStatus = MutableLiveData(PlayStatus.STOP)
    val playStatus: LiveData<PlayStatus> by this::_playStatus

    private val _recordingStatus = MutableLiveData(RecodingStatus.STOP)
    val recordingStatus: LiveData<RecodingStatus> by this::_recordingStatus

    //반복횟수
    private val _intervalCount = MutableLiveData<Int>()

    val forceQuit = MutableLiveData<Boolean>(false)
    val enableSettingButton = MutableLiveData<Boolean>(false)
    val enablePlayButtonStatus = MutableLiveData<Boolean>(true)

    var bluetoothStatus = MutableLiveData<Boolean>(true)


    fun setBluetoothStatus(boolean: Boolean) {
        bluetoothStatus.value = boolean
    }

    //측정 중지 버튼
    fun endMeasure() {
        if (_recordingStatus.value == RecodingStatus.RECODE) {
            toggleRecordingStatus()
        }
        if (_playStatus.value == PlayStatus.PLAYING) {
            togglePlayStatus()
        }
        Log.e("forceQuit", forceQuit.value.toString())
        forceQuit.postValue(true)
    }

    fun setInterval(interval: Int) {
        _intervalCount.value = interval
    }

    fun setEoTime(time: Int) {
        _openTime.value = time
    }

    fun setEcTime(time: Int) {
        _closeTime.value = time
    }

    fun setEegEyeMode(eye: EyeStatus) {
        _eegEyeMode.postValue(eye)
    }

    fun setEyeModeDialog(eye: EyeStatus) {
        _eegEyeMode.value = eye
    }


    fun toggleRecordingStatus() {
        val v = _recordingStatus.value ?: return

        when (v) {
            RecodingStatus.STOP -> {
                _recordingStatus.postValue(RecodingStatus.RECODE)
            }
            RecodingStatus.RECODE -> {
                _recordingStatus.postValue(RecodingStatus.PAUSE)
            }
            RecodingStatus.PAUSE -> {
                _recordingStatus.postValue(RecodingStatus.RECODE)
            }
        }
    }

    fun togglePlayStatus() {
        val v = _playStatus.value ?: return

        when (v) {
            PlayStatus.STOP -> {// 처음시작
                _playStatus.postValue(PlayStatus.PLAYING)
                enableSettingButton.postValue(true)
            }
            PlayStatus.PLAYING -> {
                _playStatus.postValue(PlayStatus.PAUSE)
            }
            PlayStatus.PAUSE -> {
                _playStatus.postValue(PlayStatus.PLAYING)
            }
        }
    }

    fun allStopPlayAndRecord() {
        endMeasure()
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)

        for (i in 0 until chartSize) {
            eegOriginAll[i] = ArrayList<Double>()
            eegFilteringAll[i] = ArrayList<Double>()
        }

        iSyncMeSoundPlayer.initSounds(GlobalApplication.globalContext!!)
        audioManager =
            GlobalApplication.globalContext!!.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        currentVolume = audioManager!!.getStreamVolume(AudioManager.STREAM_MUSIC)
        setSound(true) // 소리 강제 50%

        databaseDb = GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!
    }

    fun eegCheckFragmentBack() {
        ppgDrawData.clear()
        ppgSaveData.clear()
        eegEOSaveData.clear()
        eegECSaveData.clear()
        mIsAlive = false
        setSound(false) //소리 원래대로
        try {
            if (mediaPlayer != null) {
                if (mediaPlayer!!.isPlaying) mediaPlayer!!.stop()
            }
        } catch (e: IllegalStateException) {
        }
    }

    //  // fragment function ///////////////////////////////////////////////////////////////////////////////////////////////////////////

    private fun setSound(measure: Boolean) {
        if (measure) {
            audioManager!!.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                audioManager!!.getStreamMaxVolume(AudioManager.STREAM_MUSIC) / 2,
                0
            )
        } else {
            audioManager!!.setStreamVolume(AudioManager.STREAM_MUSIC, currentVolume, 0)
        }
    }


    fun initValue() {
        _closeTime.value = SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue
        _openTime.value = SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue

        milliLeftProgress = _closeTime.value!! * 1000L
        _timerText.value = _closeTime.value
    }

    //  // presenter function    ///////////////////////////////////////////////////////////////////////////////////////////////////////////



    fun setChannelList(list: Map<String?, Any?>) {
        mChannelList = list
    }


    fun writeDataForUploadS3() {
        viewModelScope.launch(Dispatchers.IO) {
//            mMeasureDate = OffsetDateTime.now().toString()
//            dbData = RoomBaseModel() //            dbData.date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(System.currentTimeMillis())
//            dbData.date = mMeasureDate
//            dbData.fileNamePPG = fileNamePPG
//            dbData.fileNameEC = fileNameEC
//            dbData.fileNameEO = fileNameEO
//            dbData.ecTimeStampTime = null
//            dbData.eoTimeStampTime = null
//            dbData.mDoctorID = SharedPreferencesUtil.measureDoctorUID.toString()
//            dbData.mPatientID = SharedPreferencesUtil.measurePatientId
//            dbData.mUploadType = "EC"
//            dbData.mPatientFirstName = SharedPreferencesUtil.measurePatientFirstName
//            dbData.mPatientLastName = SharedPreferencesUtil.measurePatientLastName
//            dbData.mChartNumber = SharedPreferencesUtil.measurePatientChartNumber
//
//            dbMeasureId = databaseDb.roomBaseDBDao().insert(dbData)
//
//            delay(1000)
//            isEEGUplosdMode = true
//            mConverData!!.makePPGEdfFile(0,ppgSaveData)
        }
    }


    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        RoomBaseDB.destroyInstance()
    }

    fun startSound(mode: Mode) {
        enablePlayButtonStatus.postValue(false)

        val sound = when (mode) {
            Mode.EC -> if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") R.raw.st_record_ec else R.raw.eng_st_record_ec
            Mode.EO -> if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") R.raw.st_record_eo else R.raw.eng_st_record_eo
            else -> if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") R.raw.end_measure_helmtoff else R.raw.eng_end_measure_helmtoff
        }

        if (mediaPlayer != null) {
            mediaPlayer?.release()
            mediaPlayer = null
        }

        mediaPlayer = MediaPlayer.create(GlobalApplication.globalContext, sound)
        mediaPlayer!!.start()
        mediaPlayer?.run {
            setOnCompletionListener(MediaPlayer.OnCompletionListener {
                it.release()
                if (mode != Mode.END) {
                    if (_recordingStatus.value == RecodingStatus.PAUSE || _recordingStatus.value == RecodingStatus.STOP) {
                        enablePlayButtonStatus.postValue(true)
                        toggleRecordingStatus()
                    }
                }

            })
            start()
        }
    }

    fun toggleWidePanel() {
        val next = _isWide.value?.not() ?: return
        _isWide.value = next
        _flexibleGuide.value = if (next) {
            PanelFlexibleLayoutGuide.wideGuide()
        } else {
            PanelFlexibleLayoutGuide.narrowGuide()
        }
    }
}