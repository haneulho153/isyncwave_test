package com.imedisync.isyncwave.model.myInfo

import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class DeviceOpenLicenseModel {
    var name: String? = null
    var address: String? = null
    var description: String? = null
}