package com.imedisync.isyncwave.model.myInfo

import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.io.Serializable

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class OrgUserProfile : Serializable {
    //Add Profile
    var name: String? = null
    var profile: String? = null
    var email: String? = null
    var licenseNumber: String? = null
    var deptId: String? = null
    var userType: String? = null
    var deptName: String? = null
    var lastName: String? = null
    var firstName: String? = null
    var tel: String? = null
    var division: ArrayList<String>? = null
    var position: ArrayList<String>? = null
    var divisionId : Int? = null
    var positionId : Int? = null

}