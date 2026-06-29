package com.imedisync.isyncwave.signal.loaders

import com.imedisync.isyncwave.signal.FileSignalLoader

class DisplayedLegacy(
    private val channelData: List<FileSignalLoader.SignalContainer>,
    private var limitSize: Int = 1250,
) {

    fun addLegacy(data: List<FileSignalLoader.SignalContainer>) {
        for (channel in channelData.indices) {
            val c = channelData[channel]
            val diff = (c.signals.size + data[channel].signals.size) - limitSize
            if (0 < diff) {
                for (i in 0 until diff) {
                    channelData[channel].signals.removeFirst()
                }
            }
            c.signals.addAll(data[channel].signals)
        }
    }

    fun setLimitSize(size: Int) {
        limitSize = size
    }

    fun getLegacies(): List<FileSignalLoader.SignalContainer> {
        return channelData
    }
}