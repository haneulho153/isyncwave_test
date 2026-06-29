package com.imedisync.isyncwave.view.settingMenu.iSyncWaveUpgradeSetting

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.ISyncWaveUpdateModel

class ISyncWaveUpgradeContract {
    interface View : BaseView<Presenter?> {
        fun responseVersionUpdate(mCountryCodeModel: ISyncWaveUpdateModel?)
        fun refreshFail()
        fun errorView(mResultCode: Int, mResultMessage: String?)
    }

    interface Presenter : BasePresenter {
        fun requestVersionUpdate()
        fun requestVersionUpdateForAccessToken()
    }
}