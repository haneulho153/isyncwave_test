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

import java.io.IOException
import java.io.InputStream
import java.util.*

internal object ParseUtils {
    @JvmStatic
    @Throws(IOException::class)
    fun readBulkASCIIFromStream(`is`: InputStream, size: Int, length: Int): Array<String?> {
        val result = arrayOfNulls<String>(length)
        for (i in 0 until length) {
            result[i] = readASCIIFromStream(`is`, size)
        }
        return result
    }

    @JvmStatic
    @Throws(IOException::class)
    fun readBulkDoubleFromStream(`is`: InputStream, size: Int, length: Int): Array<Double?> {
        var result = arrayOfNulls<Double>(length)
        for (i in 0 until length) result[i] = readASCIIFromStream(`is`, size).trim { it <= ' ' }.toDouble()
        return result
    }

    @JvmStatic
    @Throws(IOException::class)
    fun readBulkIntFromStream(`is`: InputStream, size: Int, length: Int): Array<Int?> {
        var result = arrayOfNulls<Int>(length)
        for (i in 0 until length) result[i] = readASCIIFromStream(`is`, size).trim { it <= ' ' }.toInt()
        return result
    }

    @JvmStatic
    @Throws(IOException::class)
    fun readASCIIFromStream(`is`: InputStream, size: Int): String {
        val len: Int
        val data = ByteArray(size)
        len = `is`.read(data)
        if (len != data.size) throw EDFParserException()
        return String(data, EDFConstants.CHARSET)
    }

    @JvmStatic
    fun <T> removeElement(array: Array<T>, i: Int): Array<T> {
        if (i < 0) return array
        if (i == 0) return Arrays.copyOfRange(array, 1, array.size)
        val result = Arrays.copyOfRange(array, 0, array.size - 1)
        System.arraycopy(array, i + 1, result, i + 1 - 1, array.size - (i + 1))
        return result
    }
}