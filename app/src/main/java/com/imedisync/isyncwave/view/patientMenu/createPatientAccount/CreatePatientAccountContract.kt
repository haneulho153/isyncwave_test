package com.imedisync.isyncwave.view.patientMenu.createPatientAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.patient.CreateChartNumModel
import com.imedisync.isyncwave.model.patient.CreatePatientModel

class CreatePatientAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseCreatePatientAccount(userprofile: CreatePatientModel)
        fun responseCreatePatientGetCountryCode(mCountryCodeModel: CountryCodeListResponseModel)
        fun responseCreatePatientGetChartNum(createChartNumModel: CreateChartNumModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestCreatePatientGetCountryCode()
        fun requestCreatePatientGetChartNum()
        fun requestCreatePatientAccount(userProfile: CreatePatientModel?)
        fun requestCreatePatientAccountForAccessToken(userProfile: CreatePatientModel?)
        fun requestCreatePatientGetCountryCodeForAccessToken()
        fun requestCreatePatientGetChartNumForAccessToken()
    }
}