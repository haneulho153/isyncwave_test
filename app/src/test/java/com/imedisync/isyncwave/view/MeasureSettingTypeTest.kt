package com.imedisync.isyncwave.view


import android.util.Log
import com.imedisync.isyncwave.signal.status.EyeStatus
import com.imedisync.isyncwave.signal.status.SettingTypeStatus
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.*

class MeasureSettingTypeTest {
    var titleState = HashMap<SettingTypeStatus, Boolean>()
    var title = ""

    @Before
    fun setUp() {
        titleState[SettingTypeStatus.EEG] = true
        titleState[SettingTypeStatus.EC] = true
        titleState[SettingTypeStatus.EO] = true
        titleState[SettingTypeStatus.PPG] = true
    }

    @Test
    fun allListType() {
        list()
        assertEquals(title, "EEG EC & PPG")
    }

    @Test
    fun eoPpgListType() {
        titleState[SettingTypeStatus.EEG] = true
        titleState[SettingTypeStatus.EC] = false
        titleState[SettingTypeStatus.EO] = true
        titleState[SettingTypeStatus.PPG] = true
        list()
        assertEquals(title, "EEG EO & PPG")
    }

    @Test
    fun ecppgListType() {
        titleState[SettingTypeStatus.EEG] = true
        titleState[SettingTypeStatus.EC] = true
        titleState[SettingTypeStatus.EO] = false
        titleState[SettingTypeStatus.PPG] = true
        list()
        assertEquals(title, "EEG EC & PPG")
    }

    @Test
    fun ppgListType() {
        titleState[SettingTypeStatus.EEG] = false
        titleState[SettingTypeStatus.EC] = false
        titleState[SettingTypeStatus.EO] = true
        titleState[SettingTypeStatus.PPG] = true
        list()
        assertEquals(title, "PPG")
    }

    @Test
    fun afeg(){
        var time = 0
        val array : ArrayList<HashMap<EyeStatus,Int>> = ArrayList()

        for (i in 1..5) {
            val hashMap: HashMap<EyeStatus, Int> = HashMap()
            Log.d("recordingEcTime recordingEoTime " , 50.toString()  + "     " + 30.toInt())

            if (50 > 0) { // EC 설정시간이 0 이상일 때
                hashMap[EyeStatus.CLOSE] = 50.toInt() + time
                time += 50.toInt()
                Log.d("array111??? " , array.toString() + time)
            }
            if (30 > 0) {
                hashMap[EyeStatus.OPEN] = 30 + time
                time += 30.toInt()
                Log.d("array222??? " , array.toString() + time)
            }
            array.add(hashMap)

            //            else if (dataSource.settingTypeStatus()[SettingTypeStatus.EO] == true) { //시작하는 타입이 EO
            //                if (dataSource.recordingEoTime()!! > 0) { // EO 설정시간이 0 이상일 때
            //                    hashMap[EyeStatus.OPEN] = dataSource.recordingEoTime()!!.toInt() + time
            //                    time += dataSource.recordingEcTime()!!.toInt()
            //                }
            //                if (dataSource.recordingEcTime()!! > 0) { // EC 설정시간이 0 이상일 때
            //                    hashMap[EyeStatus.CLOSE] = dataSource.recordingEcTime()!!.toInt() + time
            //                    time += dataSource.recordingEoTime()!!.toInt()
            //                }
            //                array.add(hashMap)
            //            }

            //            [{CLOSE=60, OPEN=180}, {CLOSE=240, OPEN=360}, {CLOSE=420, OPEN=540}, {CLOSE=600, OPEN=720}, {CLOSE=780, OPEN=900}]

        }
    }
    @Test
    fun list() {
        if (titleState[SettingTypeStatus.EEG] == true) {
            if (titleState[SettingTypeStatus.EC] == true) {
                title += "EEG EC"
            } else if (titleState[SettingTypeStatus.EO] == true) {
                title += "EEG EO"
            }
            if (titleState[SettingTypeStatus.PPG] == true) {
                title += " & PPG"
            }
        } else if (titleState[SettingTypeStatus.PPG] == true) {
            title += "PPG"
        }
        return
    }
}