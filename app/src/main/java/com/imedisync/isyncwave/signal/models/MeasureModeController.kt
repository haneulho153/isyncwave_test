package com.imedisync.isyncwave.signal.models

import android.util.Log
import com.imedisync.isyncwave.common.util.toTimeString
import com.imedisync.isyncwave.signal.models.ModeMeasureController.Companion.REMAIN_INFINITE
import com.imedisync.isyncwave.signal.status.Mode


private const val TAG = "ModeMeasureController"

interface ModeMeasureController {
    fun timeGoesBy(ms: Long): Boolean
    val currentUnitMode: Mode?
    val appearanceTime: String
    val firstResponderMode : Mode?
    val remainUnitTime: Long
    val countUnits: Int

    fun initialUnits(cycleUnits: List<MeasureCycleUnit>) = run { }
    fun skip() = run { }

    companion object {
        const val SKIP_SOON = 3000L
        const val REMAIN_INFINITE = -1L
    }
}

class InfiniteModeMeasureController : ModeMeasureController {
    private var accMs = 0L
    override val currentUnitMode: Mode? = null
    override val appearanceTime: String
        get() = accMs.toTimeString()

    override val firstResponderMode: Mode?
        get() = null

    override val remainUnitTime: Long = REMAIN_INFINITE
    override val countUnits: Int
        get() = 0

    override fun timeGoesBy(ms: Long): Boolean {
        accMs += ms
        return true
    }
}

interface MeasureModeChangeCallback {
    fun onMeasureModeChanged(mode: Mode?, playSound: Boolean)
}

class TimerModeMeasureController : ModeMeasureController {

    private val units = arrayListOf<MeasureCycleUnit>()
    private var callback: MeasureModeChangeCallback? = null
    private var firstResponder: MeasureCycleUnit? = null

    override val currentUnitMode: Mode?
        get() = if (units.isNotEmpty()) {
            units.first().mode
        }

        else null


    override val countUnits: Int
        get() = units.size

    override val firstResponderMode: Mode?
        get() {
            synchronized(this) {
                return firstResponder?.mode
            }
        }

    override val appearanceTime: String
        get() {
            synchronized(this) {
                return firstResponder?.remainDuration?.toTimeString() ?: "00:00"
            }
        }

    override val remainUnitTime: Long
        get() = firstResponder?.remainDuration ?: 0

    override fun timeGoesBy(ms: Long): Boolean {
        synchronized(this) {
            val r = firstResponder ?: return false
            r.timeDiscount(ms)
            if (!r.hasRemain) {
                return if (units.size != 0) {
                    val resp = units.removeFirst()
                    firstResponder = resp

                    this.callback?.onMeasureModeChanged(resp.mode, true)
                    true
                } else { //측정 끝
                    this.callback?.onMeasureModeChanged(null, false)
                    false
                }
            }
            return true
        }
    }

    override fun initialUnits(cycleUnits: List<MeasureCycleUnit>) {
        synchronized(this) {
            units.clear()
            units.addAll(cycleUnits)
            for (i in 0 until units.size){
                Log.d("artcow",  "units???" + i.toString() + "   "+ units[i].mode.toString() + "  "+units[i].duration.toString())
            }
            firstResponder = units.removeFirst()
        }
    }

    fun setModeChangeCallback(c: MeasureModeChangeCallback) {
        callback = c
    }

    override fun skip() {
        if (remainUnitTime < 500L) {
            // 남은 시간이 0.5초 이내라면 컨펌창을 최종적으로 누른 시간이 정상적으로 스킵 되는 시간과
            // 혼선이 생길 가능성이 있다. 따라서 해당 처리 무시
            Log.d(TAG, "0.5초 미만 skip 무시")
            return
        }
        synchronized(this) {
            if (units.size != 0) {
                // 스킵을 해서 상태를 변화 시키면 사운느 안내가 불필요 할것 같은 예상이나, 시나리오의 흐름을 맞추기 위해
                // 계속해서 플레이 하도록 함
                this.callback?.onMeasureModeChanged(units.first().mode, true)
                val resp = units.removeFirst()
                firstResponder = resp
            } else {
                this.callback?.onMeasureModeChanged(null, false)
            }
        }
    }
}