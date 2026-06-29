package com.imedisync.isyncwave.model.pbm

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter


@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class TherapyReservationModel : BaseModel() {
    var list: List<ReservationDto> = emptyList()

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class ReservationDto {
        var dataList: List<PrescriptionSet> = emptyList()//protocol list
        var id: String?  = null
        var label: String? = null
        var uid: String? = null
        var uuid: String? = null
    }

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class PrescriptionSet {
        var c3: String? = null
        var c4: String? = null
        var cz: String? = null
        var f3: String? = null
        var f4: String? = null
        var f7: String? = null
        var f8: String? = null
        var fp1: String? = null
        var fp2: String? = null
        var frequency: Int? = 0
        var fz: String? = null
        var label: String? = null
        var o1: String? = null
        var o2: String? = null
        var p3: String? = null
        var p4: String? = null
        var pz: String? = null
        var seq: Int? = 0
        var settingTime: Int? = 0
        var t3: String? = null
        var t4: String? = null
        var t5: String? = null
        var t6: String? = null
        var therapyMode: Any? = null

        //local custom
        var isEnable = false // 처방 중 세트는 true
    }
}