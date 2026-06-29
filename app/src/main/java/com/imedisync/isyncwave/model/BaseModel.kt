package com.imedisync.isyncwave.model

import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
open class BaseModel {
    open var isSuccess = false
    var message: String? = null
    open var code: String? = null
}