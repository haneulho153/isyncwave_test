package com.imedisync.isyncwave.model.doctor

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class CountryCodeListResponseModel : BaseModel() {
    var list: ArrayList<List>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class List {
        var id: Int? = -1
        var code: String? = null
        var name: String? = null
        val flagImgUrl: String? = null
        var number: String? = null
        var check = false
    }
}