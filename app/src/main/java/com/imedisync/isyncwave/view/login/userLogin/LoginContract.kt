package com.imedisync.isyncwave.view.login.userLogin

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.login.LoginResponseModel

class LoginContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseLoginEmail(mLoginResData: LoginResponseModel)
        fun responseUserList(loginResponseModel: iSyncMeProfileListResponseModel)
        fun responsePushRegister(model: BaseModel)

        /** For Refresh Token  */
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestPushRegister(token: String?)
        fun requestLoginEmail(mEmail: String?, mPassword: String?)
        fun requestUserList()

        /** For Access Token  */
        fun requestUserListForAccessToken()
    }
}