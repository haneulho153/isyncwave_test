package com.imedisync.isyncwave.model.department

import com.imedisync.isyncwave.model.BaseModel
import lombok.EqualsAndHashCode

class OrgDetailModel : BaseModel() {
    val data: Data? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Data {
        lateinit var detailIndustry: DetailIndustry
    }
    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class DetailIndustry {
        var id = 0
        var parent = 0
        var depth = 0
    }

}