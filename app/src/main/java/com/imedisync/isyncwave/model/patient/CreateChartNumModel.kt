package com.imedisync.isyncwave.model.patient

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class CreateChartNumModel : BaseModel() {
    var data: String? = null
}