package com.imedisync.isyncwave.model.setting.qna

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
class QnaListResponseModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var content: ArrayList<ResultList>? = null
        var totalPages = 0
        var totalElements = 0
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultList {
        var answer: String? = null
        var content: String? = null
        var dateTime: String? = null
        var id = 0
        var name: String? = null
        var title: String? = null
        var confirmedYn: String? = null
        var qnaType: String? = null
    }
}