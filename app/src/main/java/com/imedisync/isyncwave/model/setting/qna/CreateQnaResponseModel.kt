package com.imedisync.isyncwave.model.setting.qna

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class CreateQnaResponseModel : BaseModel() {
    var data: ResultList? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultList {
        var id = 0
        var title: String? = null
        var content: String? = null
        var name: String? = null
        var answerName: String? = null
        var answer: String? = null
        var answerTime: String? = null
        var dateTime: String? = null
        var qnaType: String? = null
        var confirmedYn: String? = null
    }
}