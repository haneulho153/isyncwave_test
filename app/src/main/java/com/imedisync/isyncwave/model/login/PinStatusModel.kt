package com.imedisync.isyncwave.model.login

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class PinStatusModel : BaseModel() {
    var data: DataModel? = null

    @Data
    class DataModel {
        var status: String? = null
        var message: String? = null
    }
}