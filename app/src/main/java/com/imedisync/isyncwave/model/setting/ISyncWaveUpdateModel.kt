package com.imedisync.isyncwave.model.setting

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
class ISyncWaveUpdateModel : BaseModel() {
    var list: ArrayList<ResultList>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultList {
        var downloadUrl: String? = null
        var version = 0
        var versionName: String? = null
        var useYn: String? = null
    }
}