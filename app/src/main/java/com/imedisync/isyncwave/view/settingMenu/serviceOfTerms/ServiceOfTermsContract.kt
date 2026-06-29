package com.imedisync.isyncwave.view.settingMenu.serviceOfTerms

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.SettingTermsModel

interface ServiceOfTermsContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseGetTerms(settingTermsModel: SettingTermsModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestGetTerms(type: String?, lang: String?)
        fun requestGetTermsForAccessToken(type: String?, lang: String?)
    }
}