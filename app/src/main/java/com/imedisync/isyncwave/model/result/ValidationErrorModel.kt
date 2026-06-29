package com.imedisync.isyncwave.model.result

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import lombok.Data
import lombok.EqualsAndHashCode

class ValidationErrorModel {

    val detail:ArrayList<DetailItem>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class DetailItem {
        val loc: ArrayList<Any>? = null
        val msg: String? = null
        val type = false
    }
}