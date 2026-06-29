package com.imedisync.isyncwave.model.patient

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class ViewPatientModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var chartNo: String? = null
        var docNo: Long = 0
        var countryCode: CountryCode? = null
        var name: String? = null
        var firstName: String? = null
        var lastName: String? = null
        var birth: String? = null
        var gender: String? = null
        var phone: String? = null
        var hand: String? = null
        var uid: String? = null
        var uuid: String? = null
        var terms: String? = null
        var email: String? = null
        var primaryId: Long = 0
        var primaryName: String? = null
        var primaryFirstName: String? = null
        var primaryLastName: String? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class CountryCode {
        var code: String? = null
        var name: String? = null
        var number: String? = null
        var flagImgUrl : String? = null
    }
}