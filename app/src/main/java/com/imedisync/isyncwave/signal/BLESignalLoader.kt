package com.imedisync.isyncwave.signal

import android.util.Log
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import com.imedisync.isyncwave.signal.loaders.DisplayedLegacy
import com.imedisync.isyncwave.signal.sqi.BadEpochListener
import com.imedisync.isyncwave.signal.sqi.PpgSqi
import com.imedisync.isyncwave.signal.sqi.SignalWindowManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.*
import kotlin.collections.ArrayList

private const val TAG = "BLESignalLoader"

class BLESignalLoader internal constructor(builder: Builder) : BLEAdapter.BioSignalListener {

    private var timestamp: Long = 0
    private fun timeGoesBy(ms: Long) {
        timestamp += ms
    }

    fun timestampNow(): Long {
        if (this.eegStoreListener != null) {
            return timestamp
        }
        return -1
    }

    enum class SignalType {
        EEG, PPG ,PPG_RAW
    }

    interface RealTimeStoreSignalListener {
        fun onRealTimeStore(data: List<List<Byte>>)
    }

    private var eegStoreListener: RealTimeStoreSignalListener? = null
    private var ppgStoreListener: RealTimeStoreSignalListener? = null

    fun setStoreListeners(e: RealTimeStoreSignalListener?, p: RealTimeStoreSignalListener?) {
        eegStoreListener = e
        ppgStoreListener = p
    }

    private val eegLegacy = DisplayedLegacy(
        (0 until 19).map { FileSignalLoader.SignalContainer(it, LinkedList()) }
            .toList()
    )
    private val ppgLegacy = DisplayedLegacy(
        (0 until 1).map { FileSignalLoader.SignalContainer(it, LinkedList()) }
            .toList()
    )
    private val ppgRaw = DisplayedLegacy(
        (0 until 1).map { FileSignalLoader.SignalContainer(it, LinkedList()) }
            .toList()
    )

    interface SignalListener {
        fun listen(
            containers: Array<FileSignalLoader.SignalContainer>, signalType: SignalType,
            referenceTime: Long
        )
    }

    private val packetConverter = PacketConverter.realTimeConverter()
    private val waveDevice: WaveDevice
    private var frequency: NoiseFrequency
    private var listener: SignalListener? = null
    private var badEpochListener: BadEpochListener? = null
    var signalType: SignalType = SignalType.EEG
        private set

    fun setListener(listener: SignalListener) {
        this.listener = listener
    }

    fun setBadEpochListener(l: BadEpochListener?) {
        badEpochListener = l
    }

    fun setFrequency(freq: NoiseFrequency) {
        frequency = freq
    }

    fun getConverter(): PacketConverter.RealTimePacketConverter {
        return packetConverter
    }

    fun changeSignalType(type: SignalType) {
        signalType = type
        if (eegLegacy.getLegacies().first().signals.isNotEmpty() ||
            ppgLegacy.getLegacies().first().signals.isNotEmpty()
        ) {
            convertChannel.trySend(Triple(eegLegacy.getLegacies(), ppgLegacy.getLegacies(), ppgLegacy.getLegacies()))
        }
    }

    private val filteredData = (0 until 19).map { LinkedList<Double>() }.toTypedArray()
    private val rawData = (0 until 19).map { LinkedList<Double>() }.toTypedArray()

    // maximum elements 36
    private val ppgData = LinkedList<Double>()
    private val ppgRawData = LinkedList<Double>()

    private fun onEEGData(data: List<List<Double>>): List<FileSignalLoader.SignalContainer> {
        val result: ArrayList<FileSignalLoader.SignalContainer> = ArrayList(19)
        for (channel in data.indices) {

            val channelData = data[channel].toMutableList()
            val raw = rawData[channel]
            val filtered = filteredData[channel]
            val deliveryChannelData = ArrayList<Float>(channelData.size)
            for (i in 0 until channelData.size) {
                val d = channelData.removeFirst() // raw data

                val thresholdFiltering = 5 <= raw.size
                if (thresholdFiltering) {
                    raw.removeFirst()
                }
                raw.add(d)
                val filteredData: Double = if (thresholdFiltering) {
                    notchFilter(filtered, raw).toDouble()
                } else {
                    d
                }
                if (4 <= filtered.size) {
                    filtered.removeFirst()
                }

                filtered.add(filteredData)
                deliveryChannelData.add(filteredData.toFloat())
            }
            result.add(FileSignalLoader.SignalContainer(channel, deliveryChannelData))
        }

        eegLegacy.addLegacy(result)
        return result
    }

    var temp = 0
    private fun onPPGData(data: List<Double>): Pair< List<FileSignalLoader.SignalContainer> ,List<FileSignalLoader.SignalContainer> > {
        if (15 < ppgData.size) {
            val signals = ArrayList<Float>(data.size)
            val avg = ppgAvg(ppgData)
            var tempPPG =  ArrayList<Float>(data.size)//ppg raw 데이타 수집용.

            for (i in data.indices) {
                val currentData = data[i]
                signals.add(((currentData - avg) * 100).toFloat() * -1f)
                ppgData.add(currentData)
                tempPPG.add(currentData.toFloat())
            }
            if (16 < ppgData.size) {
                for (i in data.indices) {
                    ppgData.removeFirst()
                }
            }
            val result = arrayListOf(FileSignalLoader.SignalContainer(0, signals))
            ppgLegacy.addLegacy(result)

            return Pair (result , arrayListOf(FileSignalLoader.SignalContainer(0, tempPPG) ) )
        } else {
            if (temp > 3) {
                // 처음에 4개는 왜 버리는지 모르겠음
                ppgData.addAll(data)
            }
        }
        temp++
        return Pair (ArrayList() , ArrayList())
    }

    private fun sendChartData(
        result: List<FileSignalLoader.SignalContainer>,
        signalType: SignalType
    ) {
        if (listener == null) {
            Log.e(TAG, "success get the data, but can't delivery.")
        } else {
            timeGoesBy(packetConverter.samplePerPacket().toLong() * 4)
            val containers: Array<FileSignalLoader.SignalContainer> = result.toTypedArray()
            listener!!.listen(containers, signalType, timestamp)
        }
    }

    private fun notchFilter(
        notchSampleData: List<Double>,
        realSampleData: List<Double>
    ): Float {
        val (ACoef, BCoef) = frequency.coefSet()
        return ACoef[0] * realSampleData[4].toFloat() + ACoef[1] * realSampleData[3].toFloat() + ACoef[2] * realSampleData[2].toFloat() + ACoef[3] * realSampleData[1].toFloat() + ACoef[4] * realSampleData[0].toFloat() - BCoef[1] * notchSampleData[3].toFloat() - BCoef[2] * notchSampleData[2].toFloat() - BCoef[3] * notchSampleData[1].toFloat() - BCoef[4] * notchSampleData[0].toFloat()
    }

    private val mainScope: Job
    private val storeScope: Job

    private val convertChannel: Channel<
            Triple<List<FileSignalLoader.SignalContainer>, List<FileSignalLoader.SignalContainer>, List<FileSignalLoader.SignalContainer> >
            > = Channel(20, BufferOverflow.DROP_OLDEST)
    private val storeChannel: Channel<ByteArray> = Channel(20, BufferOverflow.DROP_OLDEST)

    init {
        frequency = builder.frequency
        listener = builder.listener
        waveDevice = builder.waveDevice

        mainScope = CoroutineScope(Dispatchers.Default).launch {
            notifyChartData()
        }
        storeScope = CoroutineScope(Dispatchers.Default).launch {
            notifyStore()
        }
    }

    class Builder {
        var listener: SignalListener? = null
            private set
        var frequency: NoiseFrequency = NoiseFrequency.FREQUENCY_60
            private set

        lateinit var waveDevice: WaveDevice


        fun listener(listener: SignalListener) = apply { this.listener = listener }
        fun frequency(frequency: NoiseFrequency) = apply { this.frequency = frequency }
        fun waveDevice(waveDevice: WaveDevice) = apply { this.waveDevice = waveDevice }

        fun build() = BLESignalLoader(this)
    }

    companion object {
        private fun ppgAvg(data: List<Double>): Double {
            // 아무리 생각해도 < 32 인거 같은데.. 추후 확인해서 주석 보강 하던지, 내용 고쳐야 함
            // jungbae.kim
            return if (data.size < 16) {
                0.0
            } else {
                data.takeLast(16).reduce { acc, d -> acc + d } / 16
            }
        }
    }

    private val eegRawData = (0 until 19).map { ArrayList<Byte>() }.toList()

    lateinit var sqi: PpgSqi
    private val windowManager = SignalWindowManager()
    override fun onBioSignal(data: ByteArray) {
        val (eeg, ppg) = packetConverter.convertSignal(data, waveDevice)
        // 모인건 바로 보내준다
        var pairData = onPPGData(ppg)
        convertChannel.trySend(Triple(onEEGData(eeg), pairData.first, pairData.second))
        storeChannel.trySend(data)

        val window = windowManager.appendPpg(ppg.map { it }.toDoubleArray())
        val epochListener = badEpochListener ?: return
        if (window != null) {
            val res = sqi.check(window)
            if (!res[0] || !res[1] || !res[2]) {
                epochListener.onPpgBadEpoch(res)
                Log.e("PPG_EPOCH", "res : ${res.joinToString { it.toString() }}")
            } else {
                Log.d("PPG_EPOCH", "")
            }
        }
    }

    private fun deliveryStoreData(data: ByteArray) {
        val storeEEG = eegStoreListener != null
        val storePPG = ppgStoreListener != null
        if (!storeEEG && !storePPG) {
            return
        }

        val bytes = LinkedList(data.toMutableList())
        val per = packetConverter.samplePerPacket().toInt()
        for (s in 0 until per) {
            for (i in waveDevice.eegChannelIndices.iterator()) {
                val pkBuffer = ArrayList<Byte>(3)
                for (b in 0 until 3) {
                    pkBuffer.add(bytes.removeFirst())
                }
                if (storeEEG) {
                    eegRawData[i].addAll(pkBuffer)
                }
            }
        }
        if (storeEEG) {
            eegStoreListener?.onRealTimeStore(eegRawData)
            for (e in eegRawData.iterator()) {
                e.clear()
            }
        }
        if (storePPG) {
            ppgStoreListener?.onRealTimeStore(arrayListOf(bytes))
        }
    }

    private suspend fun notifyChartData() {
        while (mainScope.isActive) {
            val v = convertChannel.receiveCatching().getOrNull()
            if (v != null) {
                if (signalType == SignalType.EEG) {
                    sendChartData(v.first, signalType)
                } else {
                    sendChartData(v.second, signalType)
                    sendChartData(v.third, SignalType.PPG_RAW)
                }
            }
        }
    }

    private suspend fun notifyStore() {
        while (storeScope.isActive) {
            val v = storeChannel.receiveCatching().getOrNull() ?: break
            deliveryStoreData(v)
        }
    }
}
