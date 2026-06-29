package com.imedisync.isyncwave.model.setting

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
class SettingUserGuideModel : BaseModel() {
    var data: GuideLink? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class GuideLink {
        var link: String? = null
        var latestVersion = 0
    }
}