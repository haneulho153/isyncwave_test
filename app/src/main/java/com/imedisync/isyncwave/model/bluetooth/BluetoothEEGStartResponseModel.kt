package com.imedisync.isyncwave.model.bluetooth

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.*

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class BluetoothEEGStartResponseModel : BaseModel() {
    val data: DataModel? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class DataModel {
        val measureId = 0
        val requests: ArrayList<Lists>? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class Lists {
        val dataType: String? = null
        val id = 0
        val s3Path: String? = null
    }
}