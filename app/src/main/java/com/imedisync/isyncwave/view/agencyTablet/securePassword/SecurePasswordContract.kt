package com.imedisync.isyncwave.view.agencyTablet.securePassword

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler

interface SecurePasswordContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseDeleteUser(baseModel: BaseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestDeleteUser(uid: String?, password: String?)
        fun requestDeleteUserForAccessToken(uid: String?, password: String?)
    }
}