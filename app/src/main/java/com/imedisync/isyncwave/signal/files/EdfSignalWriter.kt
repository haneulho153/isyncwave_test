package com.imedisync.isyncwave.signal.files

import android.util.Log
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants
import com.imedisync.isyncwave.signal.SignalHeaderReference
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min


class EdfSignalWriter private constructor(builder: Builder) : ASignalWriter(builder) {

    // for split save raw data
    /**
     * beginEdit : append begin split seconds for original date-time
     * */
    fun setHeaderInfo(beginEdit: LocalDateTime) {
        header.startDate = DateTimeFormatter.ofPattern("dd.MM.yy").format(beginEdit)
        header.startTime = DateTimeFormatter.ofPattern("HH.mm.ss").format(beginEdit)
    }

    fun syncHeaderInfo(info: SignalHeaderReference) {
        val (minInUnits, maxInUnits) = info.headerMinMax()
        for (i in minInUnits.indices) {
            this.header.minInUnits!![i] = minInUnits[i]
            this.header.maxInUnits!![i] = maxInUnits[i]
        }
        // todo begin date
        this.header.startDate = info.headerDate()
        writeHeader()
    }

    fun appendRaw(data: List<List<Short>>) {
        header.numberOfRecords += data.first().size / header.numberOfSamples!!.first()
        writeHeader()

        val annotationChannel = annotationChannel
        val numberOfSamples = header.numberOfSamples!!.first()
        val totalSeconds = data.first().size / numberOfSamples
        val markerSize = if (annotationChannel != null) totalSeconds * ANNOTATION_SAMPLE_COUNT else 0
        val totalDigits = data.size * data.first().size + markerSize
        val byteBuffer = ByteBuffer.allocate(totalDigits * Short.SIZE_BYTES)
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN)

        // 초당 샘플 수 만큼 반복 해야함
        for (second in 0 until totalSeconds) {
            // write to eeg or ppg
            for (channel in data.indices) {
                val digitalArray = data[channel]
                val beginIndex = second * numberOfSamples
                for (digit in 0 until numberOfSamples) {
                    byteBuffer.putShort(digitalArray[beginIndex + digit])
                }
            }
            // write to annotation
            if (annotationChannel != null) {
                val markerData = annotationChannel.toEDFData()
                for (mi in markerData.indices) {
                    byteBuffer.putShort(markerData[mi])
                }
            }
        }

        randomAccessFile.write(byteBuffer.array())
        randomAccessFile.setLength(randomAccessFile.filePointer)
    }

    private var annotationChannel: AnnotationChannel? = null

    fun activateAnnotationChannel(channel: AnnotationChannel) {
        header.numberOfChannels += 1
        header.bytesInHeader += EDFConstants.HEADER_SIZE_PER_CHANNEL
        addAnnotationChannelInfo()
        annotationChannel = channel
    }

    private fun addAnnotationChannelInfo() {
        val labels = header.channelLabels!!.toMutableList()
        val samples = header.numberOfSamples!!.toMutableList()
        val transducerTypes = header.transducerTypes!!.toMutableList()
        val dimensions = header.dimensions!!.toMutableList()
        val minInUnits = header.minInUnits!!.toMutableList()
        val maxInUnits = header.maxInUnits!!.toMutableList()
        val digitalMin = header.digitalMin!!.toMutableList()
        val digitalMax = header.digitalMax!!.toMutableList()
        val reserveds = header.reserveds!!.toMutableList()
        val prefilterings = header.prefilterings!!.toMutableList()

        labels.add(ANNOTATION_CHANNEL_NAME)
        samples.add(ANNOTATION_SAMPLE_COUNT)
        transducerTypes.add("".padEnd(80, ' '))
        dimensions.add("        ")
        minInUnits.add(-1.0)
        maxInUnits.add(1.0)
        digitalMin.add(-32768)
        digitalMax.add(32767)
        reserveds.add(ByteArray(32) { 0 })
        prefilterings.add("".padEnd(80, ' '))

        header.channelLabels = labels.toTypedArray()
        header.numberOfSamples = samples.toTypedArray()
        header.transducerTypes = transducerTypes.toTypedArray()
        header.dimensions = dimensions.toTypedArray()
        header.minInUnits = minInUnits.toTypedArray()
        header.maxInUnits = maxInUnits.toTypedArray()
        header.digitalMin = digitalMin.toTypedArray()
        header.digitalMax = digitalMax.toTypedArray()
        header.reserveds = reserveds.toTypedArray()
        header.prefilterings = prefilterings.toTypedArray()
    }

    class Builder : ASignalWriter.Builder() {
        override fun build() = EdfSignalWriter(this)
    }
}
