package com.imedisync.isyncwave.model.pbm

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
class TherapyNewModel : BaseModel() {
    var data: String? = null
}