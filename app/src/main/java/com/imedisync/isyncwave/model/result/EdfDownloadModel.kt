package com.imedisync.isyncwave.model.result

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.json.JSONArray
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class EdfDownloadModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var fileList: ArrayList<FileResultData>? = null
        var noiseFilter = 0
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class FileResultData {
        var path: String? = null
        var type: String? = null
        var timestamp: JSONArray? = null
    }
}