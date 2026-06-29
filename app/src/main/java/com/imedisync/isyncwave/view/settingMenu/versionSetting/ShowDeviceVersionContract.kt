package com.imedisync.isyncwave.view.settingMenu.versionSetting

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.login.DeviceVersionModel

class ShowDeviceVersionContract {
    interface View : BaseView<Presenter?> {
        fun responseVersionUpdate(mCountryCodeModel: DeviceVersionModel?)
        fun refreshFail()
        fun errorView(mResultCode: Int, mResultMessage: String?)
    }

    interface Presenter : BasePresenter {
        fun requestVersionUpdate()
        fun requestVersionUpdateForAccessToken()
    }
}