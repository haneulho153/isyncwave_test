package com.imedisync.isyncwave.model.setting.qna

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
class QnATypeResponseModel : BaseModel() {
    var list: ArrayList<String>? = null
}