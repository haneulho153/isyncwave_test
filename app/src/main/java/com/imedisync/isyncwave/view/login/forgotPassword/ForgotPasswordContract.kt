package com.imedisync.isyncwave.view.login.forgotPassword

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.login.ForgotPasswordResponseModel

class ForgotPasswordContract {
    interface View : BaseView<Presenter?> {
        fun responseForgotPasswordGetConfirmCode(mForgotPassResData: ForgotPasswordResponseModel?)
        fun responseForgotPasswordConfirmCode(mForgotPassResData: ForgotPasswordResponseModel?)
        fun responseForgotPassword(mForgotPassResData: ForgotPasswordResponseModel?)

        /** For Refresh Token  */
        fun refreshFail()

        /** For Access Token  */
        fun responseForgotPasswordGetConfirmCodeForAccessToken(mEmail: String?)
        fun responseForgotPasswordConfirmCodeForAccessToken(mEmail: String?, mVerifyCode: String?)
        fun responseForgotPasswordForAccessToken(mEmail: String?, mVerifyCode: String?)
    }

    interface Presenter : BasePresenter {
        fun requestForgotPasswordGetConfirmCode(mEmail: String?)
        fun requestForgotPasswordConfirmCode(mEmail: String?, mVerifyCode: String?)
        fun requestForgotPassword(mEmail: String?, mVerifyCode: String?)

        /** For Access Token  */
        fun requestForgotPasswordGetConfirmCodeForAccessToken(mEmail: String?)
        fun requestForgotPasswordConfirmCodeForAccessToken(mEmail: String?, mVerifyCode: String?)
        fun requestForgotPasswordForAccessToken(mEmail: String?, mVerifyCode: String?)
    }
}