package com.imedisync.isyncwave.model.login

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class LoginResponseModel : BaseModel() {
    val data: DataModel? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class DataModel {
        val accessToken: String? = null
        val refreshToken: String? = null
        val firstLogin = false
        val uid: String? = null
        var authority: String? = null
    }
}