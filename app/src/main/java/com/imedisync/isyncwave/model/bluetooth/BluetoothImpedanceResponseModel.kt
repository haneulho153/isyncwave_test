package com.imedisync.isyncwave.model.bluetooth

import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class BluetoothImpedanceResponseModel {
    private var mImpedanceValue = 0
    private var mMode: StatusMode? = null

    enum class StatusMode {
        NONE, FAIL, MIDDLE, SUCCESS
    }

    fun getmImpedanceValue(): Double {
        return mImpedanceValue.toDouble()
    }

    fun getmMode(): StatusMode? {
        return mMode
    }

    fun setmImpedanceValue(mImpedanceValue: Int) {
        this.mImpedanceValue = mImpedanceValue
    }

    fun setmMode(mMode: StatusMode?) {
        this.mMode = mMode
    }
}