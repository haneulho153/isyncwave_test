package com.imedisync.isyncwave.view.main

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.myInfo.iSyncMeSymptomListResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel

interface MainContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseUploadData(mResponseModel: EEGUploadSuccessModel)
        fun responseAppNotice(model : ResponseModelV2)

        fun refreshFail()
        fun networkConnectFail()

    }

    interface Presenter : BasePresenter {
        fun requestAppNotice()

        fun requestUploadMeasureData(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String)
        fun requestUploadMeasureDataForAccessToken(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String)
    }
}