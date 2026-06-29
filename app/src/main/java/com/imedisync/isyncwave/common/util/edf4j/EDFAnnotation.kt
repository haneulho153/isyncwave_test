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

import java.util.*

class EDFAnnotation internal constructor(onSet: String, duration: String?, annotations: Array<String?>) {
    var onSet = 0.0
    var duration = 0.0
    private val annotations: MutableList<String?> = ArrayList()

    fun getAnnotations(): List<String?> {
        return annotations
    }

    override fun toString(): String {
        return "Annotation [onSet=$onSet, duration=$duration, annotations=$annotations]"
    }

    init {
        this.onSet = onSet.toDouble()
        if (duration != null && duration != "") this.duration = duration.toDouble()
        for (i in annotations.indices) {
            if (annotations[i] == null || annotations[i]!!.trim { it <= ' ' } == "") continue
            this.annotations.add(annotations[i])
        }
    }
}