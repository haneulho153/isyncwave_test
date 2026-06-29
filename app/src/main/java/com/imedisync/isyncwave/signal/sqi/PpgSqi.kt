package com.imedisync.isyncwave.signal.sqi

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import com.github.psambit9791.jdsp.signal.peaks.FindPeak
import com.github.psambit9791.jdsp.signal.peaks.Peak
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.edf4j.EDFParserResult
import java.nio.FloatBuffer
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.sqrt

class PpgSqi(private val ctx: Context) {
    companion object {

        private val C1lim = doubleArrayOf(-0.1699713, -0.169971)
        private val C2lim = doubleArrayOf(-0.1568974, -0.1568968)

        fun ppgArgument(
            edf: EDFParserResult, windowSize: Int = 4, fs: Int = 125, overlap: Double = 0.95
        ): Array<DoubleArray> {
            val rawSignal = edf.signal!!.valuesInUnits!!
            val rawData = (rawSignal.map { it.map { d -> d } }).first().toDoubleArray()
            val overlappedPoints = round(windowSize * fs * (1 - overlap)).toInt()
            val numWindows = ((rawData.size - windowSize * fs) / overlappedPoints) + 1
            val ppgWindows = Array(numWindows) { DoubleArray(windowSize * fs) }
            for (i in 0 until numWindows) {
                val b = i * overlappedPoints
                val e = b + windowSize * fs
                ppgWindows[i] = rawData.copyOfRange(b, e)
            }
            return ppgWindows
        }
    }

    private val ortEnvironment: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val ortSession: OrtSession

    init {
        ortSession = createManifoldSession(ortEnvironment)
    }

    private fun createManifoldSession(env: OrtEnvironment): OrtSession {
        val model = ctx.resources.openRawResource(R.raw.ppg_manifold_model).readBytes()
        return env.createSession(model)
    }

    private fun manifoldCheck(window: DoubleArray): Boolean {
        val inputName = ortSession.inputNames?.iterator()?.next() ?: return false

        val floatBufferInputs = FloatBuffer.wrap(window.map { it.toFloat() }.toFloatArray())
        val injected = OnnxTensor.createTensor(
            ortEnvironment, floatBufferInputs, longArrayOf(1, 1, window.size.toLong())
        )
        val results = ortSession.run(mapOf(inputName to injected))
        val value = results[0].value as Array<Array<FloatArray>>
        val res = value.first().first()
        return res[0] >= C1lim[0] && res[0] <= C1lim[1] && res[1] >= C2lim[0] && res[1] <= C2lim[1]
    }

    private fun peakCheck(window: DoubleArray): Boolean {
        val ppg = movingAverage(window)
        val peaks = peakDetection(ppg)
        val threshold = 2 * 0.000001
        val prominences = peaks[0]
        val c = prominences.filter { it < threshold }.size
        return (2 <= c).not()
    }

    private fun clipCheck(window: DoubleArray): Boolean {
        fun diff(window: DoubleArray): DoubleArray {
            val res = DoubleArray(window.size - 1)
            for (i in res.indices) {
                res[i] = window[i + 1] - window[i]
            }
            return res
        }

        val threshold = 5 * 0.0001
        val res = diff(window)
        for (i in res.indices) {
            if (threshold <= abs(res[i])) {
                return false
            }
        }
        return true
    }

    fun check(window: DoubleArray): BooleanArray {
        val norm = normalize(window)
        return booleanArrayOf(manifoldCheck(norm), peakCheck(norm), clipCheck(norm))
    }

    private fun movingAverage(window: DoubleArray, n: Int = 25): DoubleArray {
        val ret = window.cumSum()
        val r = window.size - n
        val arr1 = ret.takeLast(r)
        val arr2 = ret.take(r)
        val arr3 = arr1.mapIndexed { idx, f -> f - arr2[idx] }
        for (i in n until window.size) {
            ret[i] = arr3[i - n]
        }
        return ret.takeLast(r + 1).map { it / n }.toDoubleArray()
    }

    private fun peakDetection(window: DoubleArray): Array<DoubleArray> {
        val fp = FindPeak(window.map { it }.toDoubleArray())
        try {
            val out: Peak = fp.detectPeaks()
            val f = out.filterByPeakDistance(75) // 0.6 * 125
            val filtered = out.filterByProminence(f, 0.0, null)
            return out.findPeakProminence(filtered)
        } catch (e: Exception) {
//            Log.e("artcow", "e.. : ${e.localizedMessage}")
        }

        return arrayOf(doubleArrayOf(), doubleArrayOf(), doubleArrayOf())
    }

    private fun normalize(window: DoubleArray): DoubleArray {
        val normalized = window.copyOf()
        var norm = 0.0
        for (v in normalized) {
            norm += v * v
        }
        norm = sqrt(norm)
        for (i in normalized.indices) {
            normalized[i] = (normalized[i] / norm)
        }
        return normalized
    }
}

fun DoubleArray.cumSum(): DoubleArray {
    val arr1 = DoubleArray(size)
    val arr2 = DoubleArray(size)
    var temp = 0.0
    for (i in 0 until size) {
        arr1[i] = this[i]
        temp += arr1[i]
        arr2[i] = temp
    }
    return arr2
}

fun FloatArray.cumSum(): FloatArray {
    val arr1 = FloatArray(size)
    val arr2 = FloatArray(size)
    var temp = 0.0f
    for (i in 0 until size) {
        arr1[i] = this[i]
        temp += arr1[i]
        arr2[i] = temp
    }
    return arr2
}
