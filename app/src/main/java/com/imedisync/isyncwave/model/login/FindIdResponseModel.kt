package com.imedisync.isyncwave.model.login

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class FindIdResponseModel : BaseModel() {

    var email:String? = null
}