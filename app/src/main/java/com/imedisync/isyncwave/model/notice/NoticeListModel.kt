package com.imedisync.isyncwave.model.notice

import com.fasterxml.jackson.annotation.JsonProperty
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class NoticeListModel {
    var items: ArrayList<ResultData>? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var id = 0
        var order = 0

        @JsonProperty("isNotProceed")
        var isNotProceed = true
        var authorName : String? = null
        var begin: String? = null
        var end: String? = null
        var contents : MutableList<Contents>? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class Contents {
        var languageCode: String? = null
        var title: String? = null
        var content: String? = null
        var attachments: String? = null
    }
}