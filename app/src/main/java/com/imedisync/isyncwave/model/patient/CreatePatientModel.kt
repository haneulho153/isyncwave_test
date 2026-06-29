package com.imedisync.isyncwave.model.patient

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import lombok.Setter

@Data@Getter@Setter
@EqualsAndHashCode(callSuper = false)
class CreatePatientModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @Getter
    @Setter
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var chartNo: String? = null
        var docNo: Long = 0
        var countryCode: String? = null
        var birth: String? = null
        var email: String? = null
        var gender: String? = null
        var phone: String? = null
        var hand: String? = null
        var uuid: String? = null
        var terms: String? = null
        var registrarEmail: String? = null
        var primaryName: String? = null
        var lastName: String? = null
        var firstName: String? = null
        var uid: String? = null
    }
}