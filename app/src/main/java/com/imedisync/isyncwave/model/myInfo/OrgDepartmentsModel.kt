package com.imedisync.isyncwave.model.myInfo

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@Getter
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class OrgDepartmentsModel : BaseModel() {
    var list: ArrayList<Lists>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class Lists {
        var id = 0
        var name: String? = null
    }
}