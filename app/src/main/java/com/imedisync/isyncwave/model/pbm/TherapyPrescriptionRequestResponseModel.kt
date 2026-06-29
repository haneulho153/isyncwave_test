package com.imedisync.isyncwave.model.pbm

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

/**
 * 처방 내용 수신.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
class TherapyPrescriptionRequestResponseModel : BaseModel() {
    var data: DataList? = null
    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class DataList {
        var dataIdList: List<String> = emptyList()
        var id: Int? = 0
    }
}