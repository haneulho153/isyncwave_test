package com.imedisync.isyncwave.model.department

import com.imedisync.isyncwave.model.BaseModel
import lombok.EqualsAndHashCode

class DepartmentModel : BaseModel() {
    var list: ArrayList<Data>? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Data {
        var id: Int? = null
        var name: String? = null
    }
}