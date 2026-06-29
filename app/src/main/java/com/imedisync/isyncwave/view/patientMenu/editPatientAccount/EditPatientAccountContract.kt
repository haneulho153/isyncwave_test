package com.imedisync.isyncwave.view.patientMenu.editPatientAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.patient.CreatePatientModel
import com.imedisync.isyncwave.model.patient.ViewPatientModel

class EditPatientAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseGetDoctorList(model: iSyncMeProfileListResponseModel)
        fun responseGetPatientInfo(user: ViewPatientModel)
        fun responsePostPatientInfoModify(user: CreatePatientModel)
        fun responseCreatePatientGetCountryCode(mCountryCodeModel: CountryCodeListResponseModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestGetDoctorList()
        fun requestGetPatientInfo(uuid: String?)
        fun requestPostPatientInfoModify(doctorId: String?, uuid: String?, mUser: CreatePatientModel?)
        fun requestCreatePatientGetCountryCode()
        fun requestGetPatientInfoForAccessToken(uuid: String?)
        fun requestGetDoctorListForAccessToken()
        fun requestPostPatientInfoModifyForAccessToken(doctorId: String?, uuid: String?, mUser: CreatePatientModel?)
        fun requestCreatePatientGetCountryCodeForAccessToken()
    }
}