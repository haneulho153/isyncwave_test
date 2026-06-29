package com.imedisync.isyncwave.model.login

import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class ForgotPasswordResponseModel {
    var success = false
    private var result: Result? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class Result
}