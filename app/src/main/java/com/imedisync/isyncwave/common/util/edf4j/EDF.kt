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

import java.io.*
import java.text.MessageFormat
import java.util.*

//import javax.swing.JFileChooser;
object EDF {
    private var result: EDFParserResult? = null

    @Throws(IOException::class, ClassNotFoundException::class, InstantiationException::class, IllegalAccessException::class)
    @JvmStatic
    fun main(args: Array<String>) {
        val file: File
        file = File(args[0])
        File(file.parent + "/data").absoluteFile.mkdir()
        var `is`: InputStream? = null
        var fos: FileOutputStream? = null
        var format: InputStream? = null
        try {
            `is` = FileInputStream(file)
            fos = FileOutputStream(file.parent + "/" + file.name.replace("[.].*".toRegex(), "_header.txt"))
            format = EDFParser::class.java.getResourceAsStream("header.format")
            result = EDFParser.parseEDF(`is`)
            writeHeaderData(fos, getPattern(format))
        } finally {
            close(`is`)
            close(fos)
            close(format)
        }
        var channelFormat: String? = null
        format = null
        try {
            format = EDFParser::class.java.getResourceAsStream("channel_info.format")
            channelFormat = getPattern(format)
        } finally {
            close(format)
        }
        for (i in 0 until result!!.header!!.numberOfChannels) {
            try {
                fos = FileOutputStream(file.parent + "/"
                        + file.name.replace("[.].*".toRegex(), "_channel_info_$i.txt"))
                writeChannelData(fos, channelFormat, i)
            } finally {
                close(fos)
            }
            try {
                fos = FileOutputStream(file.parent + "/data/"
                        + file.name.replace("[.].*".toRegex(), "_$i.txt"))
                for (j in 0 until result!!.signal!!.valuesInUnits!![i].size) fos.write("""${result!!.signal!!.valuesInUnits!![i][j]}
""".toByteArray(charset("UTF-8")))
            } finally {
                close(fos)
            }
        }
        val annotations = result!!.annotations
        if (annotations == null || annotations.size == 0) return
        try {
            fos = FileOutputStream(file.parent + "/" + file.name.replace("[.].*".toRegex(), "_annotation.txt"))
            for (annotation in annotations) {
                if (annotation.getAnnotations().size != 0) {
                    val buffer = StringBuffer()
                    buffer.append(annotation.onSet).append(";").append(annotation.duration)
                    for (i in annotation.getAnnotations().indices) buffer.append(";").append(annotation.getAnnotations()[i])
                    buffer.append("\n")
                    fos.write(buffer.toString().toByteArray())
                }
            }
        } finally {
            close(fos)
        }
    }

    @Throws(IOException::class)
    private fun writeHeaderData(os: OutputStream, pattern: String) {
        val message = MessageFormat.format(pattern, result!!.header!!.idCode!!.trim { it <= ' ' }, result!!.header
                !!.subjectID!!.trim { it <= ' ' }, result!!.header!!.recordingID!!.trim { it <= ' ' }, result!!.header!!.startDate!!
                .trim { it <= ' ' }, result!!.header!!.startTime!!.trim { it <= ' ' }, result!!.header!!.bytesInHeader, result!!.header!!.formatVersion!!.trim { it <= ' ' }, result!!.header!!.numberOfRecords, result!!.header
                !!.durationOfRecords, result!!.header!!.numberOfChannels)
        os.write(message.toByteArray(charset("UTF-8")))
    }

    @Throws(IOException::class)
    private fun writeChannelData(os: OutputStream, pattern: String?, i: Int) {
        val message = MessageFormat.format(pattern, result!!.header!!.channelLabels!![i].trim { it <= ' ' }, result!!.header!!.transducerTypes!![i].trim { it <= ' ' }, result!!.header!!.dimensions!![i].trim { it <= ' ' }, result!!.header!!.minInUnits!![i], result!!.header!!.maxInUnits!![i], result!!.header
        !!.digitalMin!![i], result!!.header!!.digitalMax!![i], result!!.header!!.prefilterings!![i]
                .trim { it <= ' ' }, result!!.header!!.numberOfSamples!![i], String(result!!.header!!.reserveds!![i])
                .trim { it <= ' ' })
        os.write(message.toByteArray(charset("UTF-8")))
    }

    private fun getPattern(`is`: InputStream?): String {
        val str = StringBuilder()
        var scn: Scanner? = null
        try {
            scn = Scanner(`is`)
            while (scn.hasNextLine()) str.append(scn.nextLine()).append("\n")
        } finally {
            close(scn)
        }
        return str.toString()
    }

    private fun close(c: Closeable?) {
        try {
            c!!.close()
        } catch (e: Exception) {
            // do nothing
        }
    }
}