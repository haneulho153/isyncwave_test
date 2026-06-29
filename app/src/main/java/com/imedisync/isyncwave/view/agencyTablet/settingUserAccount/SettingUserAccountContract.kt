package com.imedisync.isyncwave.view.agencyTablet.settingUserAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel

class SettingUserAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun refreshFail()
        fun responseSettingUserList(mData: UserListResponseModel?)
    }

    interface Presenter : BasePresenter {
        fun requestSettingUserList(page: Int, userType: String?, searchName: String?, searchValue: String?)
        fun requestSettingUserListForAccessToken(page: Int, userType: String?, searchName: String?, searchValue: String?)
    }
}