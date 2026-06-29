package com.imedisync.isyncwave.model.doctor

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class UserInfoResponseModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var id = 0
        var uid =""
        var name: String? = null
        var firstName: String? = null
        var lastName: String? = null
        var email: String? = null
        var orgName: String? = null
        var deptName: String? = null
        var tel: String? = null
        var userType: String? = null
        var authority: String? = null
        var profile: String? = null
        var licenseNumber: String? = null
        var division : Division? = null
        var position : Position? = null
    }

    class Division {
        var id : Int? = null
        var depth : Int? = null
        var parent : Int? = null
        var title : String? = null
    }

    class Position {
        var id : Int? = null
        var depth : Int? = null
        var parent = 0
        var title : String? = null
    }
}