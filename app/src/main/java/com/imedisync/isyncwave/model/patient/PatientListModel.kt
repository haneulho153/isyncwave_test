package com.imedisync.isyncwave.model.patient

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
class PatientListModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var content: ArrayList<Content>? = null
        var last = false
        var totalPages = 0
        var totalElements = 0
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class Content {
        @JvmField
        var name: String? = null
        @JvmField
        var chartNo: String? = null
        var phone: String? = null
        var gender: String? = null
        var primary_name: String? = null
        var birth: String? = null
        var latestDate: String? = null
        @JvmField
        var uuid: String? = null
        @JvmField
        var terms: String? = null
        @JvmField
        var uid: String? = null
        var firstName: String? = null
        var lastName: String? = null
        var phoneNo: String? = null

    }
}