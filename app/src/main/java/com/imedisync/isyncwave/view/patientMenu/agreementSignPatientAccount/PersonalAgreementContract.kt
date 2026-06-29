package com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.patient.PointRemainModel
import com.imedisync.isyncwave.model.setting.SettingTermsModel
import java.io.File

interface PersonalAgreementContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseCreatePatientAccount(mAgreementData: BaseModel)
        fun responseGetTerms(model: SettingTermsModel)
        fun responseSearchRemainPointPatient(pointRemainModel: PointRemainModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestGetTerms(lang: String?, type: String?)
        fun requestGetTermsForAccessToken(lang: String?, type: String?)
        fun requestUploadPatientSign(mUserUUID: String?, mFile: File?)
        fun requestUploadPatientSignForAccessToken(mUserUUID: String?, mFile: File?)
        fun requestSearchRemainPointPatient()
        fun requestSearchRemainPointPatientForAccessToken()
    }
}