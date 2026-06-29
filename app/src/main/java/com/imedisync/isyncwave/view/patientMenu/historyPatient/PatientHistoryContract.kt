package com.imedisync.isyncwave.view.patientMenu.historyPatient

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.result.SettingResultListModel

interface PatientHistoryContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseEEGHistory(model: SettingResultListModel)
        fun responseTherapyHistory(model: SettingResultListModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestEEGHistory(uuid: String?, page: Int)
        fun requestEEGHistoryForAccessToken(uuid: String?, page: Int)
        fun requestTherapyHistory(uuid: String?, page: Int)
        fun requestTherapyHistoryForAccessToken(uuid: String?, page: Int)
    }
}