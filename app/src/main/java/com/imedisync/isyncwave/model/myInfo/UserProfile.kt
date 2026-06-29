package com.imedisync.isyncwave.model.myInfo

import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.io.Serializable

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class UserProfile : Serializable {
    //Add Profile
    private val name: String? = null
    private val birthday: String? = null
    private val gender: String? = null
    private val photo: String? = null
    private val email: String? = null
}