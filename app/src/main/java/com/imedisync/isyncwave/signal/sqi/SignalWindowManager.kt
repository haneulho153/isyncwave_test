package com.imedisync.isyncwave.signal.sqi

import java.util.*
import kotlin.collections.ArrayList


class SignalWindowManager {

    private val ppgWindowData = LinkedList<ArrayList<Double>>()

    init {
        val numWindows = (500 - 25) / 25
        for (i in 0 until numWindows) {
            ppgWindowData.add(ArrayList(501))
        }
    }

    fun appendPpg(data: DoubleArray): DoubleArray? {
        // 들어오는 값은 2개씩
        for (i in 0 until ppgWindowData.size) {
            for (j in data.indices) {
                val w = ppgWindowData[i]
                val beforeSize = if (i != 0) ppgWindowData[i - 1].size else 28
                val append = 26 < beforeSize + j
                val d = data[j]
                if (append) {
                    w.add(d)
                }
            }
        }
        val firstArray = ppgWindowData.first
        return if (firstArray.size >= 500) {
            ppgWindowData.add(ArrayList(501))
            val ret = ppgWindowData.removeFirst()
            if (500 < ret.size) {
                ppgWindowData.last.add(ret.removeLast())
            }
            ret.toDoubleArray()
        } else null
    }
}
