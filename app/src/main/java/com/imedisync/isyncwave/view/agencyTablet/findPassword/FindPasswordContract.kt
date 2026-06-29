package com.imedisync.isyncwave.view.agencyTablet.findPassword

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.FindPasswordConfirmCode

interface FindPasswordContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseFindPasswordAccount(model: BaseModel?)
        fun responseFindPasswordConfirmCode(findPasswordConfirmCode: FindPasswordConfirmCode?)
        fun responseFindPasswordChange(baseModel: BaseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestFindPasswordAccount(userMail: String?)
        fun requestFindPasswordForAccessToken(userMail: String?)
        fun requestFindPasswordConfirmCode(email: String?, verifyCode: String?)
        fun requestFindPasswordConfirmCodeForAccessToken(email: String?, verifyCode: String?)
        fun requestFindPasswordChange(email: String?, verifyCode: String?, password: String?)
        fun requestFindPasswordChangeForAccessToken(email: String?, verifyCode: String?, password: String?)
    }
}