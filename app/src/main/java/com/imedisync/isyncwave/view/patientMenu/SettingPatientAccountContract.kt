package com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.patient.PatientListModel

class SettingPatientAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseSettingPatientAccount(patientListModel: PatientListModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestSettingPatientAccount(page: Int, searchName: String?, searchValue: String?)
        fun requestSettingPatientAccountForAccessToken(page: Int, searchName: String?, searchValue: String?)
    }
}