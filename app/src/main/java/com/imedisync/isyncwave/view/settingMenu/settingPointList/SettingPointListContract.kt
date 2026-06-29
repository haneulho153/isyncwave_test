package com.imedisync.isyncwave.view.settingMenu.settingPointList

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.SettingPointModel

class SettingPointListContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseGetPointList(settingTermsModel: SettingPointModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestGetPointList(page: Int, organizationId: String?)
        fun requestGetPointListForAccessToken(page: Int, organizationId: String?)
    }
}