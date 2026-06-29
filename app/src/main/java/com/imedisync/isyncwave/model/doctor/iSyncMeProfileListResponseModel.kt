package com.imedisync.isyncwave.model.doctor

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class iSyncMeProfileListResponseModel : BaseModel() {
    var list: ArrayList<List>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class List {
        var id = 0
        var name: String? = null
        var profile : String? = null
        var authority: String? = null
        var email: String? = null
        var isPasswordEnabled: String? = null
        var uid: String? = null
        var firstName: String? = null
        var lastName: String? = null
    }
}