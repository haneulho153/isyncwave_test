package com.imedisync.isyncwave.signal.files

import android.annotation.SuppressLint
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.DATA_FORMAT_VERSION_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.DIGITAL_MAX_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.DIGITAL_MIN_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.DURATION_DATA_RECORDS_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.HEADER_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.HEADER_SIZE_PER_CHANNEL
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.HEADER_SIZE_RECORDING_INFO
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.IDENTIFICATION_CODE_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.LABEL_OF_CHANNEL_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.LOCAL_REOCRDING_IDENTIFICATION_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.LOCAL_SUBJECT_IDENTIFICATION_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.NUMBER_OF_CHANELS_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.NUMBER_OF_DATA_RECORDS_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.NUMBER_OF_SAMPLES_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.PHYSICAL_DIMENSION_OF_CHANNEL_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.PHYSICAL_MAX_IN_UNITS_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.PHYSICAL_MIN_IN_UNITS_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.PREFILTERING_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.START_DATE_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.START_TIME_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFConstants.TRANSDUCER_TYPE_SIZE
import com.imedisync.isyncwave.common.util.edf4j.EDFHeader
import com.imedisync.isyncwave.common.util.negativeRegex
import com.imedisync.isyncwave.signal.SignalHeaderReference
import java.io.File
import java.io.RandomAccessFile
import java.math.BigInteger
import java.nio.ByteBuffer
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow

private const val SHORT_DECIMAL_FORMAT = "#0.########"
private const val SHORT_DECIMAL_FORMAT_BIG = "#0.########"
private const val LONG_DECIMAL_FORMAT = "#0.0####"

abstract class ASignalWriter protected constructor(builder: Builder) : SignalHeaderReference {
    protected val header: EDFHeader
    protected val reference: File
    protected val randomAccessFile: RandomAccessFile

    override fun headerMinMax(): Pair<Array<Double>, Array<Double>> {
        return Pair(header.minInUnits!!, header.maxInUnits!!)
    }

    override fun headerDate(): String? {
        return header.startDate ?: ""
    }

    override fun numberOfChannels(): Int {
        return header.numberOfChannels
    }

    companion object {

        const val ANNOTATION_SAMPLE_COUNT = 57
        const val ANNOTATION_CHANNEL_NAME = "EDF Annotations "

        @SuppressLint("SimpleDateFormat")
        private fun defaultHeader(channelSize: Int): EDFHeader {
            val header = EDFHeader()
            header.idCode = "0       "
            header.subjectID = "X X X X"

            // 편집인경우 시작일을 어떻게???
            header.recordingID =
                ("Startdate " + SimpleDateFormat("dd-MM-yyyy").format(System.currentTimeMillis())
                    .uppercase(Locale.getDefault()) + " X X X ").padEnd(80, ' ')
            header.startDate = SimpleDateFormat("dd.MM.yy").format(System.currentTimeMillis())
            header.startTime = SimpleDateFormat("HH.mm.ss").format(System.currentTimeMillis())

            header.formatVersion = "EDF+C".padEnd(44, ' ')
            header.durationOfRecords = 1.0

            header.numberOfChannels = channelSize
            header.transducerTypes = Array(channelSize) { "".padEnd(80, ' ') }
            header.dimensions = Array(channelSize) { "uV      " }
            header.minInUnits = Array(channelSize) { 0.0 }
            header.maxInUnits = Array(channelSize) { 0.0 }
            header.digitalMin = Array(channelSize) { -32768 }
            header.digitalMax = Array(channelSize) { 32767 }
            header.reserveds = Array(channelSize) { ByteArray(32) { 0 } }
            header.prefilterings = Array(channelSize) { "".padEnd(80, ' ') }
            header.bytesInHeader = HEADER_SIZE_RECORDING_INFO + HEADER_SIZE_PER_CHANNEL * channelSize
            return header
        }

        fun ppgHeader(): EDFHeader {
            val header = defaultHeader(1)
            header.channelLabels = arrayOf("ECG             ")
            header.numberOfSamples = Array(1) { 125 }
            return header
        }

        fun eegHeader(): EDFHeader {
            val header = defaultHeader(19)
            header.channelLabels = arrayOf(
                "Fp1             ", "Fp2             ", "F7              ", "F3              ",
                "Fz              ", "F4              ", "F8              ", "T3              ",
                "C3              ", "Cz              ", "C4              ", "T4              ",
                "T5              ", "P3              ", "Pz              ", "P4              ",
                "T6              ", "O1              ", "O2              "
            )
            header.numberOfSamples = Array(19) { 250 }
            return header
        }

        @JvmStatic
        protected fun pickEndPointsFloat(_min: Float, _max: Float): Pair<Double, Double> {
            val aMin = abs(_min)
            val aMax = abs(_max)
            return if (aMin < aMax) {
                val target = aMax.toString()
                if (target.length >= 8) {
                    Pair(target.substring(0, 7).toDouble() * -1, target.substring(0, 7).toDouble())
                } else {
                    Pair(target.toDouble() * -1, target.toDouble())
                }
            } else {
                val target = aMin.toString()
                if (target.length >= 8) {
                    Pair(target.substring(0, 7).toDouble() * -1, target.substring(0, 7).toDouble())
                } else {
                    Pair(target.toDouble() * -1, target.toDouble())
                }
            }
        }

        private val c1 = 4.548 / (2.0.pow(23.0) - 1)
        private const val c2 = 1000000.0 / 2496

        @JvmStatic
        protected fun convertToDouble(hex: String): Double {
            val isNegative = hex.contains(negativeRegex)
            val b = BigInteger(hex, 16)
            val res: Long = if (isNegative) {
                // Negative number
                b.subtract(BigInteger.ONE.shiftLeft(hex.length * 4)).toLong()
            } else {
                b.toLong()
            }
            return String.format(Locale.ENGLISH,"%.5f", res * c1 * c2).toDouble()
        }
    }

    init {
        header = builder.header
        reference = builder.reference
        randomAccessFile = RandomAccessFile(reference, "rw")
        if (builder.restore) {
            // 하나의 파일명을 여러번 중복해서 쓰는 경우가 있기 때문에 필요시 초기화를 해준다.
            restore()
        }
    }

    fun restore() {
        randomAccessFile.setLength(0)
    }

    fun close() {
        randomAccessFile.close()
    }


    protected fun writeHeader() {
        val headerSize = header.bytesInHeader
        val dfs = DecimalFormatSymbols(Locale.US)
        dfs.decimalSeparator = '.'
        val shortFormatterBig = DecimalFormat(SHORT_DECIMAL_FORMAT_BIG, dfs)
        val shortFormatter = DecimalFormat(SHORT_DECIMAL_FORMAT, dfs)
        val longFormatter = DecimalFormat(LONG_DECIMAL_FORMAT, dfs)
        val bb = ByteBuffer.allocate(headerSize)

        WriteHelper.put(bb, IDENTIFICATION_CODE_SIZE, header.idCode!!)
        WriteHelper.put(bb, LOCAL_SUBJECT_IDENTIFICATION_SIZE, header.subjectID!!)
        WriteHelper.put(bb, LOCAL_REOCRDING_IDENTIFICATION_SIZE, header.recordingID!!)
        WriteHelper.put(bb, START_DATE_SIZE, header.startDate!!)
        WriteHelper.put(bb, START_TIME_SIZE, header.startTime!!)
        WriteHelper.put(bb, HEADER_SIZE, headerSize)
        WriteHelper.put(bb, DATA_FORMAT_VERSION_SIZE, header.formatVersion!!)
        WriteHelper.put(bb, NUMBER_OF_DATA_RECORDS_SIZE, header.numberOfRecords)
        WriteHelper.put(bb, DURATION_DATA_RECORDS_SIZE, header.durationOfRecords, longFormatter)
        WriteHelper.put(bb, NUMBER_OF_CHANELS_SIZE, header.numberOfChannels)
        WriteHelper.put(bb, LABEL_OF_CHANNEL_SIZE, header.channelLabels!!)
        WriteHelper.put(bb, TRANSDUCER_TYPE_SIZE, header.transducerTypes!!)
        WriteHelper.put(bb, PHYSICAL_DIMENSION_OF_CHANNEL_SIZE, header.dimensions!!)
        WriteHelper.put(bb, PHYSICAL_MIN_IN_UNITS_SIZE, header.minInUnits!!, shortFormatter)
        WriteHelper.put(bb, PHYSICAL_MAX_IN_UNITS_SIZE, header.maxInUnits!!, shortFormatterBig)
        WriteHelper.put(bb, DIGITAL_MIN_SIZE, header.digitalMin!!)
        WriteHelper.put(bb, DIGITAL_MAX_SIZE, header.digitalMax!!)
        WriteHelper.put(bb, PREFILTERING_SIZE, header.prefilterings!!)
        WriteHelper.put(bb, NUMBER_OF_SAMPLES_SIZE, header.numberOfSamples!!)
        WriteHelper.put(bb, header.reserveds!!)

        val beforePointer = max(randomAccessFile.filePointer, headerSize.toLong())
        randomAccessFile.seek(0)
        randomAccessFile.write(bb.array())
        randomAccessFile.seek(beforePointer)
    }

    abstract class Builder {
        lateinit var header: EDFHeader private set
        lateinit var reference: File private set
        var restore = false

        fun header(header: EDFHeader) = apply { this.header = header }
        fun reference(reference: File) = apply { this.reference = reference }
        fun restore(restore: Boolean) = apply { this.restore = restore }
        abstract fun build(): ASignalWriter
    }
}