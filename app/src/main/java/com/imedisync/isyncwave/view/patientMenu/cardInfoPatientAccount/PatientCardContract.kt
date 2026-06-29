package com.imedisync.isyncwave.view.patientMenu.cardInfoPatientAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.patient.ViewPatientModel

interface PatientCardContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responsePatientCard(model: ViewPatientModel)
        fun responseDeletePatient(model : BaseModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestPatientCard(uuid: String?)
        fun requestPatientCardForAccessToken(uuid: String?)
        fun requestDeletePatientCard(uuid: String?)
        fun requestDeletePatientCardForAccessToken(uuid: String?)
    }
}