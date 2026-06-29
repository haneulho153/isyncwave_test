package com.imedisync.isyncwave.signal.viewmodels

import android.util.Log
import android.util.Size
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.signal.files.AnnotationChannel
import com.imedisync.isyncwave.signal.files.RealTimeMarker
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.models.TimeStampManager
import com.imedisync.isyncwave.signal.models.TimeStampModel
import com.imedisync.isyncwave.signal.models.TimeStampStoredSet
import java.io.File
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.arrayListOf
import kotlin.collections.first
import kotlin.collections.forEach
import kotlin.collections.isNotEmpty
import kotlin.collections.set
import kotlin.collections.toMutableList
import kotlin.math.max

class TimeStampEditingViewModel: ViewModel(), DefaultLifecycleObserver {

    private lateinit var timestampManager: TimeStampManager

    fun beginEditing() {

    }
}

// TimeStampEditingViewModel 이걸 상속 받도록 만들어 봐야함
class TimestampedViewModel : ViewModel(), DefaultLifecycleObserver {

    private val _markers = MutableLiveData<List<StreamMarker>>(ArrayList())
    val markers: LiveData<List<StreamMarker>> by this::_markers
    private val _stamps = MutableLiveData<List<TimeStampModel>>(ArrayList())
    val stamps: LiveData<List<TimeStampModel>> by this::_stamps
    private val _onGoingStamps = MutableLiveData<Set<String>>(mutableSetOf())
    val onGoingStamps: LiveData<Set<String>> by this::_onGoingStamps

    var ecRecordedSeconds = 0.0
    var eoRecordedSeconds = 0.0

    init {
        _stamps.value = arrayListOf(
            TimeStampModel("ic_icon_stamp_ec",  "ic_icon_stamp_eo", "EC", "EO"),
            TimeStampModel("ic_icon_stamp_reading", null,"Reading"),
            TimeStampModel("ic_icon_stamp_stimulation", null,"Stimulation"),
            TimeStampModel("ic_icon_stamp_photic_stimulation", null,"Photic stimuli"),
            TimeStampModel("ic_icon_stamp_hyperventilation", null,"Hyperventilation"),
            TimeStampModel("ic_icon_stamp_sleep", null,"Sleep")
        )
    }

    fun setDefaultStampEcFirst() {
        val m = _stamps.value!!.first()
        m.pressed = false
        initialName(m)
    }

    fun setDefaultStampEoFirst() {
        val m = _stamps.value!!.first()
        m.pressed = true
        initialName(m)
    }

    fun setDefaultStampSingleMode(boolean: Boolean) {
        _stamps.value!!.first().oneModeOnly = boolean
    }

    private var showSecondsSplit = true
    fun setNeedsSecondsSplit(isShow: Boolean) {
        showSecondsSplit = isShow
    }

    private var ref: FrameReference? = null

    fun setFrameReference(ref: FrameReference) {
        this.ref = ref
        // 보여지는 초의 단위를 주는 함수도 있어야 함
        val seconds = ref.visibleSeconds()
        val subLines = seconds * 4
        val total = seconds + subLines
        val list = (0 until total).toMutableList()
        _secondsSplits.value = list
    }

    private val _secondsSplits = MutableLiveData<List<Int>>(ArrayList())
    val secondsSplits: LiveData<List<Int>> by this::_secondsSplits

    // annotation channel도 여기서 관리 하는게 맞을듯
    private lateinit var timestampManager: TimeStampManager
    private lateinit var annotationChannel: AnnotationChannel

    fun getAnnotationChannel(): AnnotationChannel {
        return annotationChannel
    }

    // 녹화가 되기 전까진 스템프 셋을 변경 가능
    fun initTimeStampSet(set: TimeStampStoredSet) {
        timestampManager = TimeStampManager.loadsFromSet(set)
    }

    // 채널을 생성 하면 타임 스탬프 셋을 변경 할 수 없음, (recording 시 생성)
    fun initAnnotationChannel(file: File) {
        if (file.exists()) {
            file.delete()
        }
        annotationChannel = AnnotationChannel(file)
    }

    fun allStamps(): List<TimeStampModel> {
        return timestampManager.allStamps()
    }
    var holdingMarker: Boolean = true

    private val holdStamps = HashMap<TimeStampModel, RealTimeMarker>()
    private val holder = Object()

    fun addMarker(ref: Long, store: Long, marker: TimeStampModel) {
        val markerName = marker.currentName
        synchronized(holder) {
            val markers = _markers.value as MutableList
            val real = String.format(Locale.ENGLISH,"%.4f", ref * 0.001)
            val stored = String.format(Locale.ENGLISH,"%.4f", store * 0.001)
            val rm = RealTimeMarker(real, stored, arrayOf(markerName))
            markers.add(rm)
            _markers.value = markers
            holdStamps[marker] = rm
        }
    }

    fun clear(){
        val names = (_onGoingStamps.value as? MutableSet<String>) ?: return
        names.clear()
    }

    private fun initialName(marker: TimeStampModel) {
        val prev = _onGoingStamps.value as? MutableSet<String> ?: return
        prev.add(marker.currentName)
        _onGoingStamps.value = prev
    }

    fun setOngoing(marker: TimeStampModel, isOn: Boolean) {
        val markerName = marker.currentName
        val nextName = marker.hideName
        synchronized(holder) {
            val rm = holdStamps[marker] ?: return
            if (isOn) {
                rm.applyDuration()
                val prev = _onGoingStamps.value as? MutableSet<String> ?: return
                if (marker.isDefaultModel) {
                    prev.remove(markerName)
                    prev.remove(nextName ?: "")
                }
                prev.add(markerName)
                _onGoingStamps.value = prev
            } else {
                holdStamps.remove(marker)
                annotationChannel.addMarker(rm.toStoreMarker())
            }
        }
    }

    fun stopDuration(marker: TimeStampModel) {
        val markerName = marker.currentName
        val nextName = marker.hideName
        synchronized(holder) {
            val rm = holdStamps[marker] ?: return
            holdStamps.remove(marker)
            annotationChannel.addMarker(rm.toStoreMarker())

            val names = (_onGoingStamps.value as? MutableSet<String>) ?: return
            if (marker.isDefaultModel && !names.contains(nextName)) {
                // ec / eo 중 하나는 항상 있어야 한다.
                return
            }
            if (names.indexOf(markerName) != -1) {
                names.remove(markerName)
                _onGoingStamps.postValue(names)
            }
        }
    }

    fun setInitialOngoingByNext(marker: TimeStampModel) {
        val name = marker.hideName
        if (marker.isDefaultModel && name != null) {
            val names = (_onGoingStamps.value as? MutableSet<String>) ?: return
            names.remove(marker.currentName)
            names.remove(name)
            names.add(name)
            _onGoingStamps.postValue(names)
            holdingMarker = true
        }
    }

    fun closeMarkers() {
        synchronized(holder) {
            val stamps = _stamps.value ?: return
            stamps.forEach { stopDuration(it) }
        }
    }

    fun initialMarkers(markers: List<StreamMarker>) {
        _markers.value = markers
    }

    fun timeGoesBy(t: Long) {
        synchronized(holder) {
            val d = t * 0.001

            for (s in holdStamps.values) {
                s.addDuration(d)
                val ann = s.getAnnotations().first()
                if (ann == "EC") {
                    ecRecordedSeconds += d
                }
                if (ann == "EO") {
                    eoRecordedSeconds +=  d
                }
            }
        }
    }

    fun needsLayout() {
        offsetTimestamps()
        if (showSecondsSplit) {
            offsetSplits()
        }
    }

    private fun offsetTimestamps() {
        val ref = ref ?: return
        val x = ref.offsetsX().toLong()
        val w = ref.boundsWidth() //x 픽셀수
        synchronized(holder) {
            val markers = _markers.value as List<StreamMarker>
            if (markers.isNotEmpty()) {
                val vm = ArrayList<Pair<Size, StreamMarker>>()
                for (m in markers) {
                    val i = m.onSet * 250
                    // todo duration 범위까지 적용 해야 함
                    val d = if (m.isHighlight) m.duration * 250 else 0.0
                    val li = (i * ref.samplesInSecond()).toInt()
                    val ld = (d * ref.samplesInSecond()).toInt()
                    if (x < 0) {
                        vm.add(Pair(Size(li, ld), m))
                    } else {
                        // todo 마커가 앞으로 지나가도 duration 이 남아있는 경우 x를 앞으로 밀어도 될듯
//                    val a = li - x >= 0
//                    val b = li < x + w
//                    if (a && b) {
//                        val fx = li - x.toInt()
//                        vm.add(Pair(Size(fx, ld), m))
//                    }
                        val a1 = li - x >= 0
                        val b1 = li < x + w
                        val a2 = (li + ld) - x >= 0
                        val b2 = (li + ld) < x + w
                        if ((a1 && b1) || (a2 && b2)) {
                            val fx = li - x.toInt()
                            val fd = ld - x.toInt()
                            vm.add(Pair(Size(fx, fd), m))
                        }
                    }
                }
                _visibleMarkers.postValue(vm)
            }
        }
    }

    private fun offsetSplits() {
        val splits = _secondsSplits.value ?: return
        val ref = ref ?: return
        val numberOfPixelsInSecond = ref.numberOfSecondsInFrame()
        if (numberOfPixelsInSecond == 0) {
            return
        }
        val bounds = ref.boundsWidth()
        val x = max(0f, ref.offsetsX())
        val newPositions = splits.toMutableList()
        val visibleSecs = ref.visibleSeconds()
        val unit = numberOfPixelsInSecond / 5f

        for (i in 0 until visibleSecs) {
            val v = numberOfPixelsInSecond * i - (x.toInt() % numberOfPixelsInSecond)
            val index = i * 5
            newPositions[index] = if (v < 0) bounds + v else v
            for (j in 1..4) {
                val sub = (newPositions[index] + (unit * j).toInt())
                val fixed = if (bounds <= sub) sub - bounds else sub
                newPositions[index + j] = fixed * -1
            }
        }
        _secondsSplits.postValue(newPositions)
    }

    fun setHighlight(m: StreamMarker) {
        val before = m.isHighlight
        for (marker in _markers.value as List<StreamMarker>) {
            marker.isHighlight = false
        }
        if (!before) {
            m.isHighlight = true
        }
    }

    private val _visibleMarkers = MutableLiveData<List<Pair<Size, StreamMarker>>>(ArrayList())
    val visibleMarkers: LiveData<List<Pair<Size, StreamMarker>>> by this::_visibleMarkers

}