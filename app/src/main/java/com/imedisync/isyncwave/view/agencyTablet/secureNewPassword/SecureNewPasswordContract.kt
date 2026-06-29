package com.imedisync.isyncwave.view.agencyTablet.secureNewPassword

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel

class SecureNewPasswordContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseFirstResetPassword(baseModel: BaseModel)
        fun responseUpdatePassword(baseModel: BaseModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestFirstResetPassword(uid: String?, password: String?)
        fun requestUpdatePassword(uid: String?, presentPassword: String?, newPassword: String?)
        fun requestFirstResetPasswordForAccessToken(uid: String?, password: String?)
        fun requestUpdatePasswordForAccessToken(uid: String?, presentPassword: String?, newPassword: String?)
    }
}