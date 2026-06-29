package com.imedisync.isyncwave.view.therapyMenu.detail

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestModel
import com.imedisync.isyncwave.model.pbm.TherapyDetailData
import com.imedisync.isyncwave.model.pbm.TherapyNewModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestResponseModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionStatusModel
import com.imedisync.isyncwave.model.pbm.TherapyReservationModel

class TherapyDetailContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseTherapyDetailList(success: Boolean, data: TherapyDetailData?)
        fun responseTherapyNewRequest(mTherapyNewModel: TherapyNewModel?)
        fun responseTherapyMultiRequest(mTherapyPrescriptionRequestResponseModel: TherapyPrescriptionRequestResponseModel?)
        fun responseTherapyStatus(mTherapyNewModel: TherapyNewModel?)
        fun responseTherapyDoctorMode(model : TherapyReservationModel)//의사처방모드 정보

        /** For Refresh Token  */
        fun refreshFail()

        /** For Access Token  */
        fun responseTherapyDetailListForAccessToken(id: Int, mDetailType: String?)

        fun loadingStart()
        fun loadingEnd()
    }

    interface Presenter : BasePresenter {
        fun requestTherapyNewRequest(mChannelList: Map<*, *>?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String)
        fun requestTherapyMultiRequest(therapyPrescriptionRequestModel: TherapyPrescriptionRequestModel?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String)
        fun requestTherapyStatus(mTherapyID: String?, mStatus: String?, time: Int)
        fun requestTherapyStatusV2(therapyPrescriptionStatusModel: TherapyPrescriptionStatusModel, mStatus: String?, time: Int)
        fun requestTherapyDetailList(id: Int, mDetailType: String?)
        fun requestAddHistoryList(id: Int, title: String?)
        fun requestTherapyReservation(uuid : String)


        /** For Access Token  */
        fun requestTherapyNewRequestForAccessToken(mChannelList: Map<*, *>?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String)
        fun requestTherapyMultiRequestForAccessToken(therapyPrescriptionRequestModel: TherapyPrescriptionRequestModel?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String)
        fun requestTherapyStatusForAccessToken(mTherapyID: String?, mStatus: String?, time: Int)
        fun requestTherapyStatusForAccessTokenV2(therapyPrescriptionStatusModel: TherapyPrescriptionStatusModel, mStatus: String?, time: Int)
        fun requestTherapyDetailListForAccessToken(id: Int, mDetailType: String?)
        fun requestAddHistoryListForAccessToken(id: Int, title: String?)
        fun requestTherapyReservationForAccessToken(uuid : String)
    }
}