package com.imedisync.isyncwave.model.product

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class PaymentProductCheckModel(mPosition: Int, mCheck: Boolean) {
    var position: Int? = null
    var check = false

    init {
        position = mPosition
        check = mCheck
    }
}