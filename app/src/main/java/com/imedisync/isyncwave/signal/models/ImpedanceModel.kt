package com.imedisync.isyncwave.signal.models

class ImpedanceModel {
    private val impedanceValues = (0 until 19).map { ArrayList<Int>(10) }

    fun restore() {
        impedanceValues.forEach { it.clear() }
    }

    fun addImpedance(value: String) {
        val mImpedanceData = value.split("\\s+".toRegex()).toMutableList()
        impedanceValues.forEach { it.add(mImpedanceData.removeFirst().toInt(16)) }
    }

    val averages: List<Int>
        get() = impedanceValues.map { it.reduce { acc, i -> acc + i } / it.size }
}