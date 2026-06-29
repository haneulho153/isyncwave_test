package com.imedisync.isyncwave.model.myInfo

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class AgencyInfoResponseModel : BaseModel() {
    var data : ResponseModel? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class ResponseModel {
        var industry : Industry? = null
        var detailIndustry : DetailIndustry? = null
    }

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Industry {
        var id : Int? = null
        var depth : Int? = null
        var parent : Int? = null
        var title : String? = null
    }

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class DetailIndustry {
        var id : Int? = null
        var depth : Int? = null
        var parent = 0
        var title : String? = null
    }
}