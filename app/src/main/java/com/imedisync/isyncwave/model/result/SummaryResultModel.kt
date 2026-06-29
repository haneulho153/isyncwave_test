package com.imedisync.isyncwave.model.result

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class SummaryResultModel : BaseModel() {
    var data: ResultData? = null

    @Data
    @EqualsAndHashCode(callSuper = false)
    class ResultData {
        var ec: ECModel? = null
        var eo: ECModel? = null
        var hrv: HrvModel? = null
        var mci: MciModel? = null
        var customer: CustomerData? = null
        var ecStatus : String? = null
        var eoStatus : String? = null
        var hrvStatus : String? = null
        var mciStatus : String? = null
        var packageTitle : String? = null
        var requestId : String? = null
        var eoRequestId : String? = null
    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class CustomerData {
        var clientAge = 0
        var clientName: String? = null
        var clientGender: String? = null
        var clientFirstName: String? = null
        var clientLastName: String? = null
        var clientHand: String? = null
        var diseaseCode: String? = null
        var clientBirth: String? = null
        var clientEmail: String? = null
        var eceo: String? = null
        var treatmentAge = 0.0

    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class HrvModel {
        var id = 0
        var finalReportPath: String? = null
        var tableImage: String? = null
        var circularImage: String? = null
        var contourImage: String? = null
        var histogramImage: String? = null
        var contour = 0.0
        var histogram = 0.0
        var phase = 0.0
        var anxiety = 0.0
        var depression = 0.0
        var balanceOpinion: String? = null
        var reportType: String? = null
    }


    /**
     *  소아청소년 데이터 모델
     */
    @Data
    @EqualsAndHashCode(callSuper = false)
    class FrontalLobeDevelopment {
        var sensor_tbr_cz = 0.0
        var percentile = 0.0
    }
    @Data
    @EqualsAndHashCode(callSuper = false)
    class InformationProcessingSpeed {
        var occipital_alpha_peak_freq : Double? = null
        var percentile : Double? = null
    }
    @Data
    @EqualsAndHashCode(callSuper = false)
    class AlphaBandDevelopment {
        var eo_alpha_proportion_percentile: String? = null
        var eo_alpha_proportion_normal: Double = 0.0
        var eo_alpha_proportion: Double = 0.0
        var ec_alpha_proportion_percentile: String?= null
        var ec_alpha_proportion_normal: Double = 0.0
        var ec_alpha_proportion: Double = 0.0
    }
    @Data
    @EqualsAndHashCode(callSuper = false)
    class BrainAge{
        var avg: Double = 0.0
        var by_lobe: ByLobe ? = null
    }
    @Data
    @EqualsAndHashCode(callSuper = false)
    class ByLobe{
        var Occipital_RH: Double = 0.0
        var Parietal_RH: Double = 0.0
        var Temporal_RH: Double = 0.0
        var Occipital_LH: Double = 0.0
        var Parietal_LH: Double = 0.0
        var Frontal_RH: Double = 0.0
        var Temporal_LH: Double = 0.0
        var Frontal_LH: Double = 0.0
    }
    @Data
    @EqualsAndHashCode(callSuper = false)
    class BrainBalance{
        var RH: Float = 0f
        var LH: Float = 0f
    }


    @Data
    @EqualsAndHashCode(callSuper = false)
    class ECModel {
        var id = 0
        var roi: Roi? = null
        var lobe : LobeData? = null
        var finalReportPath: String? = null
        var threeDimensionImage: String? = null
        var contourImage: String? = null
        var total: String? = null
        var reportType: String? = null

        // 소아청소년 데이터 모델
        var frontalLobeDevelopment: FrontalLobeDevelopment? = null
        var frontalLobeDevelopmentGraph_image: String? = null
        var frontalLobeDevelopmentColorbarImage: String? = null
        var informationProcessingSpeed: InformationProcessingSpeed? = null
        var informationProcessingSpeedGraphImage: String? = null
        var informationProcessingSpeedColorbarImage: String? = null
        var alphaBandDevelopment: AlphaBandDevelopment? = null
        var alphaBandDevelopmentLineGraphImage: String? = null
        var alphaBandDevelopmentBarGraphImage: String? = null
        var brainAge: BrainAge? = null
        var brainAgeGraphImage: String? = null
        var brainBalance: BrainBalance? = null
        var brainBalance3dImage: String? = null
        var brainBalanceImage: String? = null
        var finalAnalysisYn: String? = null


    }

    @Data
    @EqualsAndHashCode(callSuper = false)
    class MciModel {
        var id = 0
        var imagePath: String? = null
        var probability: Double? = null
        var reportType: String? = null
        var finalReportPath: String? = null
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    class LobeData {
        @JsonProperty("frontal_LH")
        var Frontal_LH: String = ""
        @JsonProperty("frontal_RH")
        var Frontal_RH: String = ""
        @JsonProperty("occipital_LH")
        var Occipital_LH: String = ""
        @JsonProperty("occipital_RH")
        var Occipital_RH: String = ""
        @JsonProperty("parietal_LH")
        var Parietal_LH: String = ""
        @JsonProperty("parietal_RH")
        var Parietal_RH: String = ""
        @JsonProperty("temporal_LH")
        var Temporal_LH: String = ""
        @JsonProperty("temporal_RH")
        var Temporal_RH: String = ""
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    class Roi {
        @JsonProperty("rostral_Middle_Frontal_LH")
        var Rostral_Middle_Frontal_LH: String? = null
        @JsonProperty("paracentral_RH")
        var Paracentral_RH: String? = null
        @JsonProperty("superior_Parietal_RH")
        var Superior_Parietal_RH: String? = null
        @JsonProperty("inferior_Parietal_RH")
        var Inferior_Parietal_RH: String? = null
        @JsonProperty("insula_LH")
        var Insula_LH: String? = null
        @JsonProperty("posterior_Cingulate_LH")
        var Posterior_Cingulate_LH: String? = null
        @JsonProperty("superior_Temporal_LH")
        var Superior_Temporal_LH: String? = null
        @JsonProperty("temporal_Pole_LH")
        var Temporal_Pole_LH: String? = null
        @JsonProperty("inferior_Temporal_LH")
        var Inferior_Temporal_LH: String? = null
        @JsonProperty("superior_Frontal_LH")
        var Superior_Frontal_LH: String? = null
        @JsonProperty("supramarginal_LH")
        var Supramarginal_LH: String? = null
        @JsonProperty("pars_Triangularis_RH")
        var Pars_Triangularis_RH: String? = null
        @JsonProperty("banks_of_Superior_Temporal_Sulcus_RH")
        var Banks_of_Superior_Temporal_Sulcus_RH: String? = null
        @JsonProperty("lateral_Orbitofrontal_RH")
        var Lateral_Orbitofrontal_RH: String? = null
        @JsonProperty("postcentral_RH")
        var Postcentral_RH: String? = null
        @JsonProperty("precentral_LH")
        var Precentral_LH: String? = null
        @JsonProperty("parahippocampal_RH")
        var Parahippocampal_RH: String? = null
        @JsonProperty("lingual_LH")
        var Lingual_LH: String? = null
        @JsonProperty("caudal_Middle_Frontal_RH")
        var Caudal_Middle_Frontal_RH: String? = null
        @JsonProperty("pars_Opercularis_RH")
        var Pars_Opercularis_RH: String? = null
        @JsonProperty("cuneus_LH")
        var Cuneus_LH: String? = null
        @JsonProperty("rostral_Anterior_Cingulate_RH")
        var Rostral_Anterior_Cingulate_RH: String? = null
        @JsonProperty("transverse_Temporal_RH")
        var Transverse_Temporal_RH: String? = null
        @JsonProperty("entorhinal_LH")
        var Entorhinal_LH: String? = null
        @JsonProperty("frontal_Pole_LH")
        var Frontal_Pole_LH: String? = null
        @JsonProperty("precuneus_LH")
        var Precuneus_LH: String? = null
        @JsonProperty("middle_Temporal_RH")
        var Middle_Temporal_RH: String? = null
        @JsonProperty("caudal_Anterior_Cingulate_LH")
        var Caudal_Anterior_Cingulate_LH: String? = null
        @JsonProperty("pericalcarine_LH")
        var Pericalcarine_LH: String? = null
        @JsonProperty("lateral_Occipital_RH")
        var Lateral_Occipital_RH: String? = null
        @JsonProperty("fusiform_RH")
        var Fusiform_RH: String? = null
        @JsonProperty("pars_Orbitalis_LH")
        var Pars_Orbitalis_LH: String? = null
        @JsonProperty("lateral_Orbitofrontal_LH")
        var Lateral_Orbitofrontal_LH: String? = null
        @JsonProperty("paracentral_LH")
        var Paracentral_LH: String? = null
        @JsonProperty("medial_Orbitofrontal_LH")
        var Medial_Orbitofrontal_LH: String? = null
        @JsonProperty("inferior_Temporal_RH")
        var Inferior_Temporal_RH: String? = null
        @JsonProperty("superior_Temporal_RH")
        var Superior_Temporal_RH: String? = null
        @JsonProperty("superior_Parietal_LH")
        var Superior_Parietal_LH: String? = null
        @JsonProperty("banks_of_Superior_Temporal_Sulcus_LH")
        var Banks_of_Superior_Temporal_Sulcus_LH: String? = null
        @JsonProperty("inferior_Parietal_LH")
        var Inferior_Parietal_LH: String? = null
        @JsonProperty("temporal_Pole_RH")
        var Temporal_Pole_RH: String? = null
        @JsonProperty("insula_RH")
        var Insula_RH: String? = null
        @JsonProperty("posterior_Cingulate_RH")
        var Posterior_Cingulate_RH: String? = null
        @JsonProperty("superior_Frontal_RH")
        var Superior_Frontal_RH: String? = null
        @JsonProperty("precentral_RH")
        var Precentral_RH: String? = null
        @JsonProperty("rostral_Middle_Frontal_RH")
        var Rostral_Middle_Frontal_RH: String? = null
        @JsonProperty("parahippocampal_LH")
        var Parahippocampal_LH: String? = null
        @JsonProperty("pars_Opercularis_LH")
        var Pars_Opercularis_LH: String? = null
        @JsonProperty("pars_Triangularis_LH")
        var Pars_Triangularis_LH: String? = null
        @JsonProperty("postcentral_LH")
        var Postcentral_LH: String? = null
        @JsonProperty("fusiform_LH")
        var Fusiform_LH: String? = null
        @JsonProperty("supramarginal_RH")
        var Supramarginal_RH: String? = null
        @JsonProperty("precuneus_RH")
        var Precuneus_RH: String? = null
        @JsonProperty("transverse_Temporal_LH")
        var Transverse_Temporal_LH: String? = null
        @JsonProperty("caudal_Middle_Frontal_LH")
        var Caudal_Middle_Frontal_LH: String? = null
        @JsonProperty("rostral_Anterior_Cingulate_LH")
        var Rostral_Anterior_Cingulate_LH: String? = null
        @JsonProperty("pericalcarine_RH")
        var Pericalcarine_RH: String? = null
        @JsonProperty("caudal_Anterior_Cingulate_RH")
        var Caudal_Anterior_Cingulate_RH: String? = null
        @JsonProperty("cuneus_RH")
        var Cuneus_RH: String? = null
        @JsonProperty("middle_Temporal_LH")
        var Middle_Temporal_LH: String? = null
        @JsonProperty("entorhinal_RH")
        var Entorhinal_RH: String? = null
        @JsonProperty("pars_Orbitalis_RH")
        var Pars_Orbitalis_RH: String? = null
        @JsonProperty("lingual_RH")
        var Lingual_RH: String? = null
        @JsonProperty("frontal_Pole_RH")
        var Frontal_Pole_RH: String? = null
        @JsonProperty("lateral_Occipital_LH")
        var Lateral_Occipital_LH: String? = null
        @JsonProperty("medial_Orbitofrontal_RH")
        var Medial_Orbitofrontal_RH: String? = null
    }
}