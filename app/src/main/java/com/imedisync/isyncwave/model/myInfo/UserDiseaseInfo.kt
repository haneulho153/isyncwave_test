package com.imedisync.isyncwave.model.myInfo

import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.io.Serializable

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class UserDiseaseInfo : Serializable {
    private val disease_name: String? = null
    private val disease_code = 0
    private val disease_weight = 0
}