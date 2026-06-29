package com.imedisync.isyncwave.model.pbm

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import lombok.Data
import lombok.EqualsAndHashCode

/**
 * 처방 내용 요청.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class TherapyPrescriptionRequestModel {
    var dataset: List<TherapyReservationModel.PrescriptionSet> = emptyList()
    var reservationGroupId: Int? = 0
    var therapyMode: String? = "PRESCRIPTION"
    var recommender: String? = null
    var uid: String? = null
    var uuid: String? = null

}