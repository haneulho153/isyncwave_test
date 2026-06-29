package com.imedisync.isyncwave.model.doctor

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class UserListResponseModel : BaseModel() {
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
        var deptName: String? = null
        var email: String? = null
        var id = 0
        var uid: String? = null
        var name: String? = null
        var orgName: String? = null
        var salesName: String? = null
        var userType: String? = null
        var licenseNumber: String? = null
        var firstName: String? = null
        var lastName: String? = null
    }
}