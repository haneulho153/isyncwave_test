package com.imedisync.isyncwave.model.result

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class SendEmailResultModel : BaseModel() {
    var status_code: Int? = 0
    var msg: String? = null
    var detail: String? = null
//    var list : ArrayList<>
}
