package com.imedisync.isyncwave.model.myInfo

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class iSyncMeSymptomListResponseModel : BaseModel() {
    var result: Data? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    inner class Data {
        var data: ArrayList<UserDiseaseInfo>? = null
    }
}