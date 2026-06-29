package com.imedisync.isyncwave.model.patient

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class PointRemainModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var available: Boolean? = null
        var currentPoint = 0
        var eegPackage: String? = null
        var eegPackagePoint = 0
        var hrvPackage: String? = null
        var hrvPackagePoint = 0
    }
}