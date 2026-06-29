package com.imedisync.isyncwave.view.agencyTablet.patientMedicalHistory

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.result.SettingResultListModel

interface PatientMedicalHistoryContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun responsePatientMedicalHistoryUserList(string: SettingResultListModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestPatientMedicalHistoryUserList(mPage: Int, mUuid: String?)
        fun requestPatientMedicalHistoryUserListForAccessToken(mPage: Int, mUuid: String?)
    }
}