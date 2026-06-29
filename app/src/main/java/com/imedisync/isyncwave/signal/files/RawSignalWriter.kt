package com.imedisync.isyncwave.signal.files

import com.imedisync.isyncwave.signal.BLESignalLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*
import kotlin.math.max
import kotlin.math.min

// raw 데이터는 wave에서 받아온 3byte 그대로 사용
private const val BYTES_OF_RAW_DATA = 3
private const val BYTES_OF_STORE_DATA = 4
private const val EXPORT_DEFAULT_SECONDS = 60 * 20 // 60 * 5 (seconds)

/**
 * 전달받은 데이터를 실시간으로 저장해주고, 함께 누적된 데이터의 정보를 헤더에 갱신 해주는 역할
 */
class RawSignalWriter private constructor(builder: Builder) : ASignalWriter(builder),
    BLESignalLoader.RealTimeStoreSignalListener {

    private val rawData: List<LinkedList<Byte>>
    private val storeThreshold: Int

    init {
        val size = header.numberOfChannels
        rawData = (0 until size).map { LinkedList<Byte>() }.toList()
        storeThreshold = if (size == 19) 250 * 3 else 125 * 3
    }

    fun recordingTimes(): Int {
        return header.numberOfRecords
    }

    private lateinit var scales: Array<Double>
    fun prepareToEdf() {
        randomAccessFile.seek(header.bytesInHeader.toLong())
        val channels = header.numberOfChannels
        val maxIn = header.maxInUnits!!
        val minIn = header.minInUnits!!
        val digMax = header.digitalMax!!
        val digMin = header.digitalMin!!
        scales = Array(channels) { (maxIn[it] - minIn[it]) / (digMax[it] - digMin[it]) }
    }

    fun toEDFData(): List<List<Short>> {
        // 혹시 헤더사이즈 보다 앞에 파일 포인터가 있다면 0점을 조정해 준다
        if (randomAccessFile.filePointer < header.bytesInHeader.toLong()) {
            randomAccessFile.seek(header.bytesInHeader.toLong())
        }

        val samples = header.numberOfSamples!!.first()
        val channels = header.numberOfChannels
        val diff = randomAccessFile.length() - randomAccessFile.filePointer
        var records = EXPORT_DEFAULT_SECONDS
        var memSize = samples * channels * BYTES_OF_STORE_DATA * records
        while (diff < memSize) {//todo: 메모리 차이 확인.
            memSize = samples * channels * BYTES_OF_STORE_DATA * --records
        }
        if (records == 0) {
            return ArrayList()
        }

        val byteArray = ByteArray(memSize)
        val byteBuffer = ByteBuffer.allocate(memSize)
        byteBuffer.order(ByteOrder.BIG_ENDIAN)

        randomAccessFile.readFully(byteArray)
        byteBuffer.rewind()
        byteBuffer.put(byteArray)
        byteBuffer.rewind()

        val fb = byteBuffer.asFloatBuffer()
        val res = Array(channels) { ArrayList<Short>(samples) }.toMutableList()
        for (r in 0 until records) {
            for (ch in 0 until channels) {
                val channelData = res[ch]
                for (d in 0 until samples) {
                    val floatValue = fb.get()
                    val digital = floatValue.toDouble()
                    channelData.add((digital / scales[ch]).toInt().toShort())
                }
            }
        }
        return res
    }

    var timestamp: Long = 0
        private set

    override fun onRealTimeStore(data: List<List<Byte>>) {
        for (c in rawData.indices) {
            rawData[c].addAll(data[c])
        }
        // ppg 인 경우는 의미 없는 처리
        timestamp += data.first().size / BYTES_OF_RAW_DATA * 4

        // Ensure sufficient data has been collected for store
        if (storeThreshold <= rawData.first().size) {
            val storeData = ArrayList<ByteArray>()
            for (element in rawData) {
                val temp = ArrayList<Byte>(storeThreshold)
                for (idx in 0 until storeThreshold) {
                    temp.add(element.removeFirst())
                }
                storeData.add(temp.toByteArray())
            }

            storeRawData(storeData)
        }
    }

    private fun storeRawData(data: List<ByteArray>) {
        CoroutineScope(Dispatchers.IO).launch {
            val sb = StringBuilder()
            val convertedValues = ArrayList<ArrayList<Float>>()
            for (channel in data.indices) {
                val channelValues = ArrayList<Float>()
                val arr = LinkedList(data[channel].map { String.format(Locale.ENGLISH,"%02X", it) })
                for (j in 0 until arr.size / BYTES_OF_RAW_DATA) {
                    for (i in 0 until BYTES_OF_RAW_DATA) {
                        sb.append(arr.removeFirst())
                    }
                    val value = convertToDouble(sb.toString())
                    sb.clear()
                    channelValues.add(String.format(Locale.ENGLISH,"%.5f", value).toFloat())
                }
                convertedValues.add(channelValues)
            }

            for (channel in data.indices) {
                val _min =
                    min(header.minInUnits!![channel].toFloat(), convertedValues[channel].min())
                val _max =
                    max(header.maxInUnits!![channel].toFloat(), convertedValues[channel].max())
                val endPoints = pickEndPointsFloat(_min, _max)
                header.minInUnits!![channel] = endPoints.first
                header.maxInUnits!![channel] = endPoints.second
            }
            header.numberOfRecords += convertedValues[0].size / header.numberOfSamples!![0]
            writeHeader()

            val digits = convertedValues.size * convertedValues.first().size * BYTES_OF_STORE_DATA
            val byteBuffer = ByteBuffer.allocate(digits)
            byteBuffer.order(ByteOrder.BIG_ENDIAN)
            val fb = byteBuffer.asFloatBuffer()

            for (channel in convertedValues.indices) {
                fb.put(convertedValues[channel].toFloatArray())
            }

            randomAccessFile.write(byteBuffer.array())
            randomAccessFile.setLength(randomAccessFile.filePointer)
        }
    }

    class Builder : ASignalWriter.Builder() {
        override fun build() = RawSignalWriter(this)
    }
}