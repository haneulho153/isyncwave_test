package com.imedisync.isyncwave.model.login

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class DeviceVersionModel : BaseModel() {
    val data: Data? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Data {
        var deviceType: String? = null
        var minVersion: String? = null
        var curVersion: String? = null
        var minVersionName: String? = null
        var curVersionName: String? = null
    }
}