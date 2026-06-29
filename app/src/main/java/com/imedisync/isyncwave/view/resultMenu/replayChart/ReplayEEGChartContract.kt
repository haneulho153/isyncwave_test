package com.imedisync.isyncwave.view.resultMenu.replayChart

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.result.EdfDownloadModel

class ReplayEEGChartContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseEdfDownload(edfDownloadModel: EdfDownloadModel?)

        /** For Refresh Token  */
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestEdfDownload(downloadType: String?, measureId: Int)

        /** For Access Token  */
        fun requestEdfDownloadForAccessToken(downloadType: String?, measureId: Int)
    }
}