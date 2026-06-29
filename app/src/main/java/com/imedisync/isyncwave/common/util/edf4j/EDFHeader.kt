/*
 * (The MIT license)
 *
 * Copyright (c) 2012 MIPT (mr.santak@gmail.com)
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

/**
 * This class represents the complete header of an EDF-File.
 */
class EDFHeader {
    @JvmField
    var idCode: String? = null
    @JvmField
    var subjectID: String? = null
    @JvmField
    var recordingID: String? = null
    @JvmField
    var startDate: String? = null
    @JvmField
    var startTime: String? = null
    @JvmField
    var bytesInHeader = 0
    @JvmField
    var formatVersion: String? = null
    @JvmField
    var numberOfRecords = 0
    @JvmField
    var durationOfRecords = 0.0
    @JvmField
    var numberOfChannels = 0
    @JvmField
    var channelLabels: Array<String>? = null
    @JvmField
    var transducerTypes: Array<String>? = null
    @JvmField
    var dimensions: Array<String>? = null
    @JvmField
    var minInUnits: Array<Double>? = null
    @JvmField
    var maxInUnits: Array<Double>? = null
    @JvmField
    var digitalMin: Array<Int>? = null
    @JvmField
    var digitalMax: Array<Int>? = null
    @JvmField
    var prefilterings: Array<String>? = null
    @JvmField
    var numberOfSamples: Array<Int>? = null
    @JvmField
    var reserveds: Array<ByteArray>? = null

}