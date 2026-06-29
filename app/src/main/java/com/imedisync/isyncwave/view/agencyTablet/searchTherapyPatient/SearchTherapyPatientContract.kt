package com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.patient.PatientListModel

interface SearchTherapyPatientContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseSearchMeasurePatientAccount(patientListModel: PatientListModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestSearchTherapyPatientAccount(page: Int, searchName: String?, searchValue: String?)
        fun requestSearchMeasurePatientAccountForAccessToken(page: Int, searchName: String?, searchValue: String?)
    }
}