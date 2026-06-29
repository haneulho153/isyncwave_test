package com.imedisync.isyncwave.view.agencyTablet.therapyPasswordDialog

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler

interface TherapyPasswordContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responsePostTherapyPw(baseModel: BaseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestPostTherapyPw(uid: String?, password: String?)
        fun requestPostTherapyPwForAccessToken(uid: String?, password: String?)
    }
}