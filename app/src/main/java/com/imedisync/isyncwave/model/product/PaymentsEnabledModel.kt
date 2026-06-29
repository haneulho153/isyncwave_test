package com.imedisync.isyncwave.model.product

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
 class PaymentsEnabledModel() {
    var estimatedTerminated: String? = null
    var status: Int? = null
    var code: String? = null
    var msg: String? = null
    var detail: String? = null
}