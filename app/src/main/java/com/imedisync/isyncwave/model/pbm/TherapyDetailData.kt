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
class TherapyDetailData : BaseModel() {
    var result: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class ResultData {
        var data: PbmDetailData? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class PbmDetailData {
        lateinit var location_types: Array<String>
        var frequency = 10
        var therapy_time = 30
    }
}