package com.imedisync.isyncwave.common.application

import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class Global {
    companion object {
        var currentTab: Tab? = null
        var currentSubTab: SubTab? = null
    }

//    lateinit var instance: Global

    enum class Tab {
        MY, MY_SUB, EEG, PATIENT, THERAPY, SETTING
    }

    enum class SubTab {
        NONE, MEASURE_SIGNAL, MEASURE, THERAPY
    }



}
