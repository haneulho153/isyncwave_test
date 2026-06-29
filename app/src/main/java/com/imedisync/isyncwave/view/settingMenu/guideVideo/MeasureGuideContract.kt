package com.imedisync.isyncwave.view.settingMenu.guideVideo

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel

class MeasureGuideContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun refreshFail()
        fun responseUserGuideLink(mSettingUserGuideModel: SettingUserGuideModel?)
    }

    interface Presenter : BasePresenter {
        fun requestUserGuideLink()
        fun requestUserGuideLinkForAccessToken()
    }
}