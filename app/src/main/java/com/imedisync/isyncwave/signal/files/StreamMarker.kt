package com.imedisync.isyncwave.signal.files

import java.util.ArrayList

interface TimeStampDataSource {
    fun setX(x: Float)
    fun setW(w: Float)
    fun getL(): Float
    fun getR(): Float
    fun getName(): String
}

open class StreamMarker(onSet: String, duration: String?, annotations: Array<String?>) {
    var onSet: Double
        private set
    var duration = 0.0
        protected set

    var isHighlight = false

    private val annotations: MutableList<String?> = ArrayList()

    fun getAnnotations(): List<String?> {
        return annotations
    }

    override fun toString(): String {
        return "Annotation [onSet=$onSet, duration=$duration, annotations=$annotations]"
    }

    init {
        this.onSet = onSet.toDouble()
        if (duration != null && duration != "") this.duration = duration.toDouble()
        for (i in annotations.indices) {
            if (annotations[i] == null || annotations[i]!!.trim { it <= ' ' } == "") continue
            this.annotations.add(annotations[i])
        }
    }

    open fun addDuration(d: Double) {
        this.duration += d
    }

    fun update(onSet: Double, duration: Double) {
        this.onSet = onSet
        this.duration = duration
    }

}

class RealTimeMarker(
    onSet: String,
    private val storeSet: String,
    private val annotations: Array<String?>
) : StreamMarker(onSet, "", annotations), TimeStampDataSource {

    fun toStoreMarker(): StreamMarker {
        return StreamMarker(storeSet, duration.toString(), annotations)
    }

    private var durationHold = 0.0
    private var isTemporary = true

    override fun addDuration(d: Double) {
        if (isTemporary) {
            durationHold += d
        } else {
            duration += d
        }
    }

    fun applyDuration() {
        isTemporary = false
        duration = durationHold
    }

    private var x: Float = 0f
    private var w: Float = 0f
    override fun setX(x: Float) {
        this.x = x
    }

    override fun setW(w: Float) {
        this.w = w
    }

    override fun getL(): Float {
        return x
    }

    override fun getR(): Float {
        return w + x
    }

    override fun getName(): String {
        return annotations.first() ?: ""
    }
}