package com.imedisync.isyncwave.view.myInfo.myInfoSelectUser

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.login.PinStatusModel
import java.util.*

class MyInfoUserSelectContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseUserSelectList(isSuccess: Boolean, mResData: ArrayList<iSyncMeProfileListResponseModel.List>?)
        fun responsePinStatus(model: PinStatusModel)
        fun responsePinReturn(model: BaseModel)

        /** For Refresh Token  */
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestUserSelectList()
        fun requestPinStatus(adminUId: String, uId: String)
        fun requestPinReturn()

        /** For Access Token  */
        fun requestUserSelectListForAccessToken()
        fun requestPinStatusForAccessToken(adminUId: String, uId: String)
        fun requestPinReturnForAccessToken()
    }
}