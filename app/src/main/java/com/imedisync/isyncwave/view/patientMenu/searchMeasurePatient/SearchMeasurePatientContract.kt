package com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.patient.PatientListModel
import com.imedisync.isyncwave.model.patient.PointRemainModel

interface SearchMeasurePatientContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseSearchMeasurePatientAccount(patientListModel: PatientListModel)
        fun responseSearchRemainPointPatient(pointRemainModel: PointRemainModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestSearchMeasurePatientAccount(page: Int, searchName: String?, searchValue: String?)
        fun requestSearchMeasurePatientAccountForAccessToken(page: Int, searchName: String?, searchValue: String?)
    }
}