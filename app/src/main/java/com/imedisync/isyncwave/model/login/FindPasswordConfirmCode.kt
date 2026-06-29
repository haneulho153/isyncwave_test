package com.imedisync.isyncwave.model.login

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class FindPasswordConfirmCode : BaseModel() {
    var data: Data? = null

    @lombok.Data
    @EqualsAndHashCode(callSuper = false)
    class Data {
        var verifyCode: String? = null
        var resultCode: String? = null
        var resultMsg: String? = null
    }
}