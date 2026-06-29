package com.imedisync.isyncwave.model.setting

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
class SettingPointModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var orgName: String? = null
        var currentPoint: String? = null
        var chargeList: ArrayList<ChargeList>? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ChargeList {
        var chargeTime: String? = null
        var amount = 0
        var currency: String? = null
        var chargePoint: String? = null
        var remainPoint: String? = null
    }
}