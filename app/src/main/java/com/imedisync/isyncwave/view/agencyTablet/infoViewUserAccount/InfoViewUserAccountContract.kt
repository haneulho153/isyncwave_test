package com.imedisync.isyncwave.view.agencyTablet.infoViewUserAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import java.util.*

class InfoViewUserAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseOrgDepartments(isSuccess: Boolean, lists: ArrayList<OrgDepartmentsModel.Lists>?)
        fun responseSelectUserInfo(userInfoResponseModel: UserInfoResponseModel?)
        fun responseLogout(model: BaseModel)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestOrgDepartments()
        fun requestSelectUserInfo(mEmail: String?)
        fun requestLogout()

        fun requestSelectUserInfoForAccessToken(mEmail: String?)
        fun requestOrgDepartmentsForAccessToken()
        fun requestLogoutForAccessToken()

    }
}