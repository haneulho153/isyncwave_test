package com.imedisync.isyncwave.model.pbm

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import lombok.Setter

/**
 * 처방 결과 업데이트.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
class TherapyPrescriptionStatusModel {

    var statusList: MutableList<Protocol> = emptyList<Protocol>().toMutableList()
    var therapyGroupId: String? = null
    var therapyMode: String? = "PRESCRIPTION"
    var uid: String? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    @Setter
    class Protocol {
        var status: String? = null
        var therapyDataId: String? = null
        var therapyTime: Int? = 0
    }

}


