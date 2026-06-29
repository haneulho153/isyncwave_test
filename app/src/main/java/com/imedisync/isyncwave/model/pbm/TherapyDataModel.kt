package com.imedisync.isyncwave.model.pbm

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import lombok.Getter
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

/**
 * 개인 측정 및 진료 정보
 */
@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
class TherapyDataModel : BaseModel() {
    override var code: String? = null
    var data: ResultData? = null


    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class ResultData {
        var careDate: String? = null //therapy 받은 날짜
        var firstName: String? = null //담당 의사 first name
        var lastName: String? = null //담당 의사 last name
        var recommender: String? = null //추천인
        var therapyId: Int = 0 //therapy id
        var therapyMode: String? = null //테라피 모드
        var dataList: List<PbmData> = emptyList()
    }


    @Data
    @EqualsAndHashCode(callSuper = false)
    @JsonIgnoreProperties(ignoreUnknown = true)
    class PbmData{
        var c3: String? = null
        var c4: String? = null
        var cz: String? = null
        var f3: String? = null
        var f4: String? = null
        var f7: String? = null
        var f8: String? = null
        var fp1: String? = null
        var fp2: String? = null
        var fz: String? = null
        var o1: String? = null
        var o2: String? = null
        var p3: String? = null
        var p4: String? = null
        var pz: String? = null
        var t3: String? = null
        var t4: String? = null
        var t5: String? = null
        var t6: String? = null
        var therapyTime = 0
        var frequency = 0
        var recommender: String? = null
        var settingTime = 0
        var status: String? = null
        var firstName: String? = null
        var lastName: String? = null
        var careDate: String? = null
    }


}