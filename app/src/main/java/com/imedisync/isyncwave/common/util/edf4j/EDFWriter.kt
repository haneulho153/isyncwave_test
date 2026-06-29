/*
 * (The MIT license)
 *
 * Copyright (c) 2012 - 2015 Wolfgang Halbeisen (halbeisen.wolfgang@gmail.com) and Codemart (beniamin.oniga@codemart.ro, lia.domide@codemart.ro)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software
 * and associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE
 * AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.imedisync.isyncwave.common.util.edf4j

import android.util.Log
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

/**
 * This class is capable of writing EDF+ data structures.
 * Changed for fixing issue #3 from Github: https://github.com/MIOB/EDF4J/issues/3
 */
object EDFWriter {
    const val SHORT_DECIMAL_FORMAT = "#0.########"
    const val SHORT_DECIMAL_FORMAT_BIG = "#0.########"
    const val LONG_DECIMAL_FORMAT = "#0.0####"

    /**
     * Writes the EDFHeader into the OutputStream.
     *
     * @param header The header to write78
     * @param outputStream The OutputStream to write into
     * @throws IOException Will be thrown if it is not possible to write into the outputStream
     */
    @Throws(IOException::class)
    fun writeIntoOutputStream(header: EDFHeader, outputStream: OutputStream) {
        val dfs = DecimalFormatSymbols(Locale.US)
        dfs.decimalSeparator = '.'
        val shortFormatterBig = DecimalFormat(SHORT_DECIMAL_FORMAT_BIG, dfs)
        val shortFormatter = DecimalFormat(SHORT_DECIMAL_FORMAT, dfs)
        val longFormatter = DecimalFormat(LONG_DECIMAL_FORMAT, dfs)
        val bb = ByteBuffer.allocate(header.bytesInHeader)
        putIntoBuffer(bb, EDFConstants.IDENTIFICATION_CODE_SIZE, header.idCode!!)
        putIntoBuffer(bb, EDFConstants.LOCAL_SUBJECT_IDENTIFICATION_SIZE, header.subjectID!!)
        putIntoBuffer(bb, EDFConstants.LOCAL_REOCRDING_IDENTIFICATION_SIZE, header.recordingID!!)
        putIntoBuffer(bb, EDFConstants.START_DATE_SIZE, header.startDate!!)
        putIntoBuffer(bb, EDFConstants.START_TIME_SIZE, header.startTime!!)
        putIntoBuffer(bb, EDFConstants.HEADER_SIZE, header.bytesInHeader)
        putIntoBuffer(bb, EDFConstants.DATA_FORMAT_VERSION_SIZE, header.formatVersion!!)
        putIntoBuffer(bb, EDFConstants.NUMBER_OF_DATA_RECORDS_SIZE, header.numberOfRecords)
        putIntoBuffer(bb, EDFConstants.DURATION_DATA_RECORDS_SIZE, header.durationOfRecords, longFormatter)
        putIntoBuffer(bb, EDFConstants.NUMBER_OF_CHANELS_SIZE, header.numberOfChannels)
        putIntoBuffer(bb, EDFConstants.LABEL_OF_CHANNEL_SIZE, header.channelLabels!!)
        putIntoBuffer(bb, EDFConstants.TRANSDUCER_TYPE_SIZE, header.transducerTypes!!)
        putIntoBuffer(bb, EDFConstants.PHYSICAL_DIMENSION_OF_CHANNEL_SIZE, header.dimensions!!)
        putIntoBuffer(bb, EDFConstants.PHYSICAL_MIN_IN_UNITS_SIZE, header.minInUnits!!, shortFormatter)
        putIntoBuffer(bb, EDFConstants.PHYSICAL_MAX_IN_UNITS_SIZE, header.maxInUnits!!, shortFormatterBig)
        putIntoBuffer(bb, EDFConstants.DIGITAL_MIN_SIZE, header.digitalMin!!)
        putIntoBuffer(bb, EDFConstants.DIGITAL_MAX_SIZE, header.digitalMax!!)
        putIntoBuffer(bb, EDFConstants.PREFILTERING_SIZE, header.prefilterings!!)
        putIntoBuffer(bb, EDFConstants.NUMBER_OF_SAMPLES_SIZE, header.numberOfSamples!!)
        putIntoBuffer(bb, header.reserveds!!)
        outputStream.write(bb.array())
    }

    /**
     * Write the signals in output stream
     *
     * @param edfSignal     The signals to write
     * @param header        The header of EDF file
     * @param outputStream  The OutputStream to write into
     * @throws IOException  Will be thrown if it is not possible to write into the outputStream
     */
    @Throws(IOException::class)
    fun writeIntoOutputStream(edfSignal: EDFSignal, header: EDFHeader, outputStream: OutputStream) {
        val data = buildDataArray(edfSignal.digitalValues!!, header)
        writeIntoOutputStream(data, outputStream)
    }

    /**
     * Write signals data in output stream
     *
     * @param data          The signals in edf short array format
     * @param outputStream  The OutputStream to write into
     * @throws IOException  Will be thrown if it is not possible to write into the outputStream
     */
    @Throws(IOException::class)
    fun writeIntoOutputStream(data: DoubleArray, outputStream: OutputStream) {
        val bb = ByteBuffer.allocate(data.size * 2)
        Log.d("writeIntoOutputStream data ", data.size.toString() + " ");

        bb.order(ByteOrder.LITTLE_ENDIAN)
        putIntoBuffer(bb, data)
        outputStream.write(bb.array())
    }

    /**
     * Convert data signals from two dimensions format ( {channels} {time, samples} ) to one
     * dimension format ( channels {samples for each channel} grouped by time )
     *
     * @param valuesInUnits         The signals data in two dimensions format
     * @param header                The header of edf format
     * @return                      The signals data in one dimensions format
     */
    fun buildDataArray(valuesInUnits: Array<DoubleArray>, header: EDFHeader): DoubleArray {
        var index: Int
        var totalDataLength = 0
        var previousSamples = 0
        var timeChunkLength = 0

        // compute the total length of the new short array
        for (valuesInUnit in valuesInUnits) {
            totalDataLength += valuesInUnit.size
        }
        val signalsData = DoubleArray(totalDataLength)
        for (sample in header.numberOfSamples!!) {
            timeChunkLength += sample
        }

        // build the signals array, which is a short one
        for (channel in valuesInUnits.indices) {
            val channelValues = valuesInUnits[channel]
            val noOfSamples = header.numberOfSamples!![channel] // 250num
            for (t in 0 until header.numberOfRecords) { //30s
                for (sample in 0 until noOfSamples)  {
                    var shortValue = channelValues[t * noOfSamples + sample]
                    shortValue = shortValue / ((header.maxInUnits!![channel] - header.minInUnits!![channel]) / (header.digitalMax!![channel] - header.digitalMin!![channel]))
                    index = t * timeChunkLength + previousSamples + sample
                    signalsData[index] = shortValue
                }
            }
            previousSamples += noOfSamples
        }
        return signalsData
    }

    private fun putIntoBuffer(bb: ByteBuffer, lengthPerValue: Int, values: Array<Double>, df: DecimalFormat) {
        for (value in values) {
            putIntoBuffer(bb, lengthPerValue, value, df)
        }
    }

    private fun putIntoBuffer(bb: ByteBuffer, length: Int, value: Double, df: DecimalFormat) {
        if (Math.floor(value) == value) {
            putIntoBuffer(bb, length, value.toInt())
        } else {
            putIntoBuffer(bb, length, df.format(value))
        }
    }

    private fun putIntoBuffer(bb: ByteBuffer, lengthPerValue: Int, values: Array<Int>) {
        for (value in values) {
            putIntoBuffer(bb, lengthPerValue, value)
        }
    }

    private fun putIntoBuffer(bb: ByteBuffer, length: Int, value: Int) {
        putIntoBuffer(bb, length, value.toString())
    }

    private fun putIntoBuffer(bb: ByteBuffer, lengthPerValue: Int, values: Array<String>) {
        for (value in values) {
            putIntoBuffer(bb, lengthPerValue, value)
        }
    }

    private fun putIntoBuffer(bb: ByteBuffer, length: Int, value: String) {
        val valueBuffer = ByteBuffer.allocate(length)
        valueBuffer.put(value.toByteArray(EDFConstants.CHARSET))
        while (valueBuffer.remaining() > 0) {
            valueBuffer.put(" ".toByteArray())
        }
        valueBuffer.rewind()
        bb.put(valueBuffer)
    }

    private fun putIntoBuffer(bb: ByteBuffer, values: Array<ByteArray>) {
        for (`val` in values) {
            bb.put(`val`)
        }
    }

    private fun putIntoBuffer(bb: ByteBuffer, values: DoubleArray) {
        for (i in values) {
            bb.putShort(i.toInt().toShort())
        }
    }
}