package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.result.SummaryResultModel

class ResultAnalysisPageContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseEEGResult(mResultListModel: SummaryResultModel?)

        /** For Refresh Token  */
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestEEGResult(cardID: String?, reanalysisId : String?, mPatientHrvRequestId :String? )

        /** For Access Token  */
        fun requestEEGResultForAccessToken(cardID: String?, reanalysisId : String?, mPatientHrvRequestId :String?)
    }
}