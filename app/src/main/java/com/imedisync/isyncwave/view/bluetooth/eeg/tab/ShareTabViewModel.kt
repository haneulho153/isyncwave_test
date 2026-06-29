package com.imedisync.isyncwave.view.bluetooth.eeg.tab

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.signal.models.MeasureCycleUnit
import com.imedisync.isyncwave.signal.status.EyeStatus
import com.imedisync.isyncwave.signal.status.Mode
import com.imedisync.isyncwave.signal.status.SettingTypeStatus

class ShareTabViewModel : ViewModel() {

    //tab 1 measure
    private val _changePPGMode by lazy { MutableLiveData<Boolean>(false) }
    val changePPGMode: LiveData<Boolean> by this::_changePPGMode

    private val _changeScale by lazy { MutableLiveData<Int>(100) }
    val changeScale: LiveData<Int> by this::_changeScale

    //설정 세팅 PPG측정
    private val _settingPPGTypeStatus = MutableLiveData<SettingTypeStatus?>(SettingTypeStatus.PPG)
    val settingPPGTypeStatus: LiveData<SettingTypeStatus?> by this::_settingPPGTypeStatus

    //설정 세팅 무한측정/시간설
    private val _settingTimeType = MutableLiveData<Boolean>(SharedPreferencesUtil.setMeasureType)
    val settingTimeType: LiveData<Boolean?> by this::_settingTimeType

    //EC 시간설정
    private val _ecTime = MutableLiveData<Int>()
    val ecTime: LiveData<Int> by this::_ecTime

    //EO 시간설정
    private val _eoTime = MutableLiveData<Int>()
    val eoTime: LiveData<Int> by this::_eoTime

    //반복횟수
    private val _intervalCount = MutableLiveData<Int>()
    val intervalCount: LiveData<Int> by this::_intervalCount

    val enableSettingButton = MutableLiveData<Boolean>(false)
    val showScaleDialog = MutableLiveData<Boolean>(false)
    val confirm = MutableLiveData<Boolean>(false)

    var localIntervalCount = 0

    private var _timeModel: MutableList<MeasureCycleUnit> = arrayListOf()
    val timeModel: MutableList<MeasureCycleUnit> by this::_timeModel

    private var _eoCheck = MutableLiveData<Boolean>()
    val eoCheck: MutableLiveData<Boolean> by this::_eoCheck

    private var _ecCheck = MutableLiveData<Boolean>()
    val ecCheck: MutableLiveData<Boolean> by this::_ecCheck

    private var _ecFirst = MutableLiveData<Boolean>(true)
    val ecFirst: MutableLiveData<Boolean> by this::_ecFirst

    init {
        _eoCheck.value = SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue > 0
        _ecCheck.value = SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue > 0
        _intervalCount.value = SharedPreferencesUtil.eEGMeasueSetValue
        _ecTime.value = SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue
        _eoTime.value = SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue
        _ecFirst.value = SharedPreferencesUtil.ecTypeCheck
        for (i in 0 until _intervalCount.value!!){
            if(SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue > 0) _timeModel.add(MeasureCycleUnit(Mode.EC, SharedPreferencesUtil.eEGMeasueEyeCloseTimeValue.toLong()))
            if(SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue > 0) _timeModel.add(MeasureCycleUnit(Mode.EO, SharedPreferencesUtil.eEGMeasueEyeOpenTimeValue.toLong()))
        }
    }

    fun showScaleDialog(boolean: Boolean) {
        showScaleDialog.value = true
    }

    fun setChangePPGMode(boolean: Boolean) {
        _changePPGMode.value = boolean
    }

    fun setChangeScale(scale: Int) {
        _changeScale.value = scale
    }

    fun setSettingPPGTypeStatus(eyeStatus: SettingTypeStatus?) {
        _settingPPGTypeStatus.value = eyeStatus
    }

    fun setSettingTimeType(boolean: Boolean) {
        _settingTimeType.value = boolean
    }

    fun setEcTime(time: Int) {
        _ecTime.value = time
    }

    fun setEoTime(time: Int) {
        Log.d("setEoTime", time.toString())
        _eoTime.value = time
    }

    fun setIntervalCount(count: Int) {
        _intervalCount.value = count
        localIntervalCount = 0
    }

    fun timeClear() {
        _timeModel.clear()
    }

    fun setTime(time: MeasureCycleUnit) {
        _timeModel.add(time)
    }

    fun setEcCheck(check: Boolean) {
        _ecCheck.value = check
    }

    fun setEoCheck(check: Boolean) {
        _eoCheck.value = check
    }

    fun setEcFirst(check: Boolean){
        SharedPreferencesUtil.ecTypeCheck = check
        _ecFirst.value = check
    }
}