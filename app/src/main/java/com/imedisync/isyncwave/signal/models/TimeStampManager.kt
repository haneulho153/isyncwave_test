package com.imedisync.isyncwave.signal.models

import android.util.Log
import com.fasterxml.jackson.annotation.ObjectIdGenerators
import com.imedisync.isyncwave.signal.files.AnnotationChannelReference
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

private const val MAXIMUM_SET_SIZE = 10

class TimeStampModel(
    private var icon: String,
    private var icon2: String? = null,
    private var name: String,
    private var name2: String? = null
) {

    private val id = UUID.randomUUID().toString()
    // 기본 제공 스템프 중 EC/EO 등 수정 할 수 없는 모델을 구분
    private val canModified: Boolean = false
    var pressed = false
    var oneModeOnly = false

    // 현재 상태의 Annotation 명칭
    val currentName: String
        get() = if (!pressed) name else name2 ?: ""

    val currentIcon: String
        get() = if (!pressed) icon else icon2 ?: icon

    // 다음 상태의 Annotation 명칭
    val hideName: String?
        get() {
            return if (oneModeOnly) {
                null
            } else {
                if (!pressed) name2 else name
            }
        }

    val isToggleable: Boolean
        get() = !oneModeOnly && name2 != null

    var isDefaultModel: Boolean = false
        private set

    init {
        isDefaultModel = name == "EC" && name2 == "EO"
    }

    fun setIcon(icon: String) {
        this.icon = icon
    }

    fun getIcon(): String {
        return icon
    }

    fun setName(name: String) {
        this.name = name
    }

    fun setName2(name: String?) {
        this.name2 = name
    }

    override fun equals(other: Any?): Boolean {
        return other is TimeStampModel && other.id == this.id
    }

    override fun hashCode(): Int {
        var result = icon.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + id.hashCode()
        return result
    }
}

class TimestampSection {

    companion object {
        fun allStoredSections(): List<TimestampSection> {
            // todo: use database
            return listOf()
        }
    }

    private var sectionName: String = ""
    private val timestamps = ArrayList<TimeStampModel>()

    init {

    }

    fun setName(name: String) {
        sectionName = name
    }
}

class TimeStampStoredSet {
    companion object {
        private fun defaultSet(): TimeStampStoredSet {
            val set = TimeStampStoredSet()
            set.timestamps.addAll(
                listOf(
                    TimeStampModel("", "", "EC", "EO"),
                    TimeStampModel("", "", "Reading"),
                    TimeStampModel("", "","Stimulation"),
                )
            )
            return set
        }

        fun storedSets(): List<TimeStampStoredSet> {
            return listOf(defaultSet())
        }
    }

    private val timestamps = ArrayList<TimeStampModel>(MAXIMUM_SET_SIZE)

    fun reOrder(timeStamp: TimeStampModel, to: Int) {
        if (timestamps.contains(timeStamp)) {
            timestamps.remove(timeStamp)
            timestamps.add(to, timeStamp)
        }
    }

    fun allStamps(): List<TimeStampModel> {
        return timestamps.map { it }
    }
}

class TimeStampManager private constructor(private val stampSet: TimeStampStoredSet):
    AnnotationChannelReference {

    // set 에서 읽어오기,
    // 기본 폼 생성
    // 모두 추가 / 삭제 가능
    // set에서 읽어온거라면 별도의 셋을 저장 할 수 있게 하면 좋을듯
    //

    companion object {
        private const val TAG = "TimeStampManager"
        fun loadsFromSet(set: TimeStampStoredSet): TimeStampManager {
            return TimeStampManager(set)
        }
    }

    private val timestamps = ArrayList<TimeStampModel>(MAXIMUM_SET_SIZE)

    init {
        timestamps.addAll(stampSet.allStamps())
    }

    fun addStamp(timeStamp: TimeStampModel): Boolean {
        if (timestamps.size < MAXIMUM_SET_SIZE) {
            timestamps.add(timeStamp)
            return true
        }
        Log.d(TAG, "Can not exceed")
        return false
    }

    fun generateSet(): TimeStampStoredSet {
        // 현재 타겟팅 된 set을 저장 하기 위해 인스턴스를 생성.
        return TimeStampStoredSet()
    }

    fun stampFromIndex(index: Int): TimeStampModel {
        return timestamps[index]
    }

    fun allStamps(): List<TimeStampModel> {
        return timestamps.map { it }
    }

    // todo: 이름 바꿔야 함
    fun markerToString() {
        // press, one time 체크..
    }

    fun markerStatusHold(marker: TimeStampModel) {
        marker.pressed = !marker.pressed
    }

    override fun initialMarkers(): List<TimeStampModel> {
        return this.allStamps()
    }
}