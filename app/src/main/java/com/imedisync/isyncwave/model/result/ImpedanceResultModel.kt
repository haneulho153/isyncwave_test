package com.imedisync.isyncwave.model.result

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class ImpedanceResultModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var c3 = 0
        var c4 = 0
        var cz = 0
        var f3 = 0
        var f4 = 0
        var f7 = 0
        var f8 = 0
        var fp1 = 0
        var fp2 = 0
        var fz = 0
        var o1 = 0
        var o2 = 0
        var p3 = 0
        var p4 = 0
        var pz = 0
        var t3 = 0
        var t4 = 0
        var t5 = 0
        var t6 = 0
    }
}