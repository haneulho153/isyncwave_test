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
class RecommendData : BaseModel() {
    var result: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var data: PbmData? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class PbmData {
        var recommandation: ArrayList<Recommandation>? = null
        var basic: ArrayList<Basic>? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class Recommandation {
        var recommandation_id = 0
        var recommandation_name: String? = null
        lateinit var location_types: Array<String>
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Getter
    class Basic {
        var recommandation_id = 0
        var recommandation_name: String? = null
        lateinit var location_types: Array<String>
    }
}