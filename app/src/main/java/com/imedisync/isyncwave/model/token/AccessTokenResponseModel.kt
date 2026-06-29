package com.imedisync.isyncwave.model.token

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class AccessTokenResponseModel : BaseModel() {
    val data: Result? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class Result {
        var accessToken: String? = null
    }
}