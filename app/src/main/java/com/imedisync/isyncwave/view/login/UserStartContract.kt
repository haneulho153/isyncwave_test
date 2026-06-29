package com.imedisync.isyncwave.view.login

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.DeviceVersionModel
import com.imedisync.isyncwave.model.login.LoginResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.notice.NoticeListModel

class UserStartContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseLoginEmail(mLoginResData: LoginResponseModel)
        fun responsePushRegister(model: BaseModel)
        fun responseDeviceVersion(model: DeviceVersionModel)
        fun responseAppNotice(model : ResponseModelV2)

        /** For Refresh Token  */
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestLoginEmail(mEmail: String?, mPassword: String?)
        fun requestDeviceVersion()
        fun requestPushRegister(token: String?)
        fun requestAppNotice()

    }
}