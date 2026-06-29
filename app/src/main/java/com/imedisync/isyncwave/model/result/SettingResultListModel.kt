package com.imedisync.isyncwave.model.result

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import java.io.Serializable
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class SettingResultListModel : BaseModel(), Serializable {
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
        var careDate: String? = null
        var careId: String? = null
        var requestId: String? = null
        var hrvRequestId: String? = null
        var uuid: String? = null

        var familyDoctor: String? = null
        var name: String? = null
        var operator: String? = null
        var status: String? = null
        var type: String? = null
        var chartNo: String? = null
        var message: String? = null
        var firstName: String? = null
        var lastName: String? = null
        var familyDoctorLastName: String? = null
        var familyDoctorFirstName: String? = null
        var birth: String? = null
        var frequency = 0
        var settingTime = 0
        var therapyTime = 0
        var recommender: String? = null
        var c3: String? = null
        var c4: String? = null
        var cz: String? = null
        var f3: String? = null
        var f4: String? = null
        var f7: String? = null
        var f8: String? = null
        var fp1: String? = null
        var fp2: String? = null
        var fz: String? = null
        var o1: String? = null
        var o2: String? = null
        var p3: String? = null
        var p4: String? = null
        var pz: String? = null
        var t3: String? = null
        var t4: String? = null
        var t5: String? = null
        var t6: String? = null
    }
}