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

import java.text.SimpleDateFormat
import java.util.*

/**
 * This builder is capable of building an EDFHeader for an EDF+ file
 * which will contain annotations.
 *
 * The annotations has to be available in an array according to the EDF+ specification.
 * Changed for issue #3 from Github: https://github.com/MIOB/EDF4J/issues/3
 */
class EDFAnnotationFileHeaderBuilder {
    private var recordingId: String? = null
    private var recordingStartDate: String? = null
    private var startDate: String? = null
    private var startTime: String? = null
    private var durationOfRecord = 0.0
    private var numberOfChannels: Int? = null
    private var numberOfRecords: Int? = null
    private var patientCode = "X"
    private var patientSex = "X"
    private var patientBirthdate = "X"
    private var patientName = "X"
    private var recordingHospital = "X"
    private var recordingTechnician = "X"
    private var recordingEquipment = "X"
    private val simpleDateFormat = SimpleDateFormat("dd.MM.yy")
    private val simpleTimeFormat = SimpleDateFormat("HH.mm.ss")
    private lateinit var channelLabels: Array<String>
    private lateinit var transducerTypes: Array<String>
    private lateinit var dimensions: Array<String>
    private lateinit var minInUnits: Array<Double>
    private lateinit var maxInUnits: Array<Double>
    private lateinit var digitalMin: Array<Int>
    private lateinit var digitalMax: Array<Int>
    private lateinit var prefilterings: Array<String>
    private lateinit var numberOfSamples: Array<Int>
    private lateinit var reserveds: Array<ByteArray>
    fun recordingId(recordingId: String?): EDFAnnotationFileHeaderBuilder {
        assert(recordingId != null)
        this.recordingId = nonSpaceString(recordingId)
        return this
    }

    fun startOfRecording(startOfRecording: Date?): EDFAnnotationFileHeaderBuilder {
        assert(startOfRecording != null)
        recordingStartDate = SimpleDateFormat("dd-MMM-yyyy").format(startOfRecording).toUpperCase()
        startDate = simpleDateFormat.format(startOfRecording)
        startTime = simpleTimeFormat.format(startOfRecording)
        return this
    }

    fun durationOfRecord(`val`: Double): EDFAnnotationFileHeaderBuilder {
        assert(`val` > 0)
        durationOfRecord = `val`
        return this
    }

    fun patientCode(`val`: String?): EDFAnnotationFileHeaderBuilder {
        assert(`val` != null)
        patientCode = nonSpaceString(`val`)
        return this
    }

    fun patientIsMale(`val`: Boolean): EDFAnnotationFileHeaderBuilder {
        patientSex = if (`val`) "M" else "F"
        return this
    }

    fun patientBirthdate(birthdate: Date?): EDFAnnotationFileHeaderBuilder {
        assert(birthdate != null)
        patientBirthdate = SimpleDateFormat("dd-MMM-yyyy").format(birthdate).toUpperCase()
        return this
    }

    fun patientName(`val`: String?): EDFAnnotationFileHeaderBuilder {
        assert(`val` != null)
        patientName = nonSpaceString(`val`)
        return this
    }

    fun recordingHospital(`val`: String?): EDFAnnotationFileHeaderBuilder {
        assert(`val` != null)
        recordingHospital = nonSpaceString(`val`)
        return this
    }

    fun recordingTechnician(`val`: String?): EDFAnnotationFileHeaderBuilder {
        assert(`val` != null)
        recordingTechnician = nonSpaceString(`val`)
        return this
    }

    fun recordingEquipment(`val`: String?): EDFAnnotationFileHeaderBuilder {
        assert(`val` != null)
        recordingEquipment = nonSpaceString(`val`)
        return this
    }

    fun numberOfChannels(`val`: Int) {
        assert(`val` > 0)
        numberOfChannels = `val`
    }

    fun numberOfRecords(`val`: Int) {
        assert(`val` > 0)
        numberOfRecords = `val`
    }

    fun channelLabels(channelLabels: Array<String>): EDFAnnotationFileHeaderBuilder {
        this.channelLabels = channelLabels
        return this
    }

    fun transducerTypes(transducerTypes: Array<String>): EDFAnnotationFileHeaderBuilder {
        this.transducerTypes = transducerTypes
        return this
    }

    fun dimensions(dimensions: Array<String>): EDFAnnotationFileHeaderBuilder {
        this.dimensions = dimensions
        return this
    }

    fun minInUnits(minInUnits: Array<Double>): EDFAnnotationFileHeaderBuilder {
        this.minInUnits = minInUnits
        return this
    }

    fun maxInUnits(maxInUnits: Array<Double>): EDFAnnotationFileHeaderBuilder {
        this.maxInUnits = maxInUnits
        return this
    }

    fun digitalMin(digitalMin: Array<Int>): EDFAnnotationFileHeaderBuilder {
        this.digitalMin = digitalMin
        return this
    }

    fun digitalMax(digitalMax: Array<Int>): EDFAnnotationFileHeaderBuilder {
        this.digitalMax = digitalMax
        return this
    }

    fun prefilterings(prefilterings: Array<String>): EDFAnnotationFileHeaderBuilder {
        this.prefilterings = prefilterings
        return this
    }

    fun numberOfSamples(numberOfSamples: Array<Int>): EDFAnnotationFileHeaderBuilder {
        this.numberOfSamples = numberOfSamples
        return this
    }

    fun reserveds(reserveds: Array<ByteArray>): EDFAnnotationFileHeaderBuilder {
        this.reserveds = reserveds
        return this
    }

    private fun nonSpaceString(`val`: String?): String {
        return `val`!!.replace(" ".toRegex(), "_")
    }

    fun build(): EDFHeader {
        assert(recordingStartDate != null)
        assert(startDate != null)
        assert(startTime != null)
        assert(durationOfRecord > 0)
        val header = EDFHeader()
        header.idCode = createStringWithSpaces(0.toString(), EDFConstants.IDENTIFICATION_CODE_SIZE)
        header.subjectID = createStringWithSpaces(buildPatientString(), EDFConstants.LOCAL_SUBJECT_IDENTIFICATION_SIZE)
        header.recordingID = if (recordingId != null) recordingId else createStringWithSpaces(buildRecordingString(), EDFConstants.LOCAL_REOCRDING_IDENTIFICATION_SIZE)
        header.startDate = if (startDate != null) startDate else simpleDateFormat.format(Date())
        header.startDate = appendSpacesToString(header.startDate!!, EDFConstants.START_DATE_SIZE - header.startDate!!.length)
        header.startTime = if (startTime != null) startTime else simpleTimeFormat.format(Date())
        header.startTime = appendSpacesToString(header.startTime!!, EDFConstants.START_TIME_SIZE - header.startTime!!.length)
        header.formatVersion = createStringWithSpaces("", EDFConstants.DATA_FORMAT_VERSION_SIZE)
        header.numberOfRecords = if (numberOfRecords != null) numberOfRecords!! else 1
        header.durationOfRecords = durationOfRecord
        header.numberOfChannels = if (numberOfChannels != null) numberOfChannels!! else 1
        header.bytesInHeader = EDFConstants.HEADER_SIZE_RECORDING_INFO +
                header.numberOfChannels * EDFConstants.HEADER_SIZE_PER_CHANNEL
        header.channelLabels = channelLabels
        header.transducerTypes = transducerTypes
        header.dimensions = dimensions
        header.minInUnits = minInUnits
        header.maxInUnits = maxInUnits
        header.digitalMin = digitalMin
        header.digitalMax = digitalMax
        header.prefilterings = prefilterings
        header.numberOfSamples = numberOfSamples
        header.reserveds = reserveds
        return header
    }

    private fun createStringWithSpaces(root: String, totalSize: Int): String {
        return appendSpacesToString(root, totalSize - root.length)
    }

    private fun appendSpacesToString(original: String, times: Int): String {
        val repeat = CharArray(times)
        Arrays.fill(repeat, ' ')
        return original + String(repeat)
    }

    private fun buildPatientString(): String {
        return "$patientCode $patientSex $patientBirthdate $patientName"
    }

    private fun buildRecordingString(): String {
        return "Startdate" + " " + recordingStartDate + " " + recordingHospital + " " + recordingTechnician +
                " " + recordingEquipment
    }
}