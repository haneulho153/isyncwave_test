package com.imedisync.isyncwave.signal.models

import com.imedisync.isyncwave.R

class BatteryModel {

    companion object {
        private const val CRITICAL_POINT_HIGH = 80
        private const val CRITICAL_POINT_MIDDLE = 60
        private const val CRITICAL_POINT_LOW = 20
    }

    var backgroundResourceId: Int = 0
        private set
    var level = 0
        private set

    var onGoing = true

    fun setBatteryLevel(level: Int) {
        this.level = level

        backgroundResourceId = if (this.level > CRITICAL_POINT_HIGH) {
            R.drawable.icon_battery
        } else if (this.level > CRITICAL_POINT_MIDDLE) {
            R.drawable.battery_80
        } else if (this.level > CRITICAL_POINT_LOW) {
            R.drawable.battery_60
        } else {
            R.drawable.battery_20
        }
    }
}