package com.imedisync.isyncwave.model.setting

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
class SettingTermsModel : BaseModel() {
    var data: String? = null
}