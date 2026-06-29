package com.imedisync.isyncwave.model.pbm

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
class RecommendHistoryData : BaseModel() {
    var result: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class ResultData {
        var data: ArrayList<HistoryData>? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class HistoryData {
        var history_id = 0
        var recommandation_id = 0
        var title: String? = null
        var create_dtm: Long = 0
        var update_dtm = 0.0
        var measure_count = 0
        var therapy_dtms: ArrayList<Double>? = null
    }
}