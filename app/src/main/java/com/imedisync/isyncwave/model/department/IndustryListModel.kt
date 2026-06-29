package com.imedisync.isyncwave.model.department

import com.imedisync.isyncwave.model.BaseModel
import lombok.EqualsAndHashCode

class IndustryListModel : BaseModel() {
    val list: ArrayList<Data>? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Data {
        var id: Int = 0
        var depth: Int = 0
        var title: String = ""
        var parent: Int = 0
    }
}