package com.imedisync.isyncwave.view.agencyTablet.editUserAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.IndustryListModel
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import java.util.*

class EditUserAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseOrgDepartments(isSuccess: Boolean, lists: ArrayList<OrgDepartmentsModel.Lists>?)
        fun responseEditUser(baseModel: BaseModel?)
        fun responseSelectUserInfo(userInfoResponseModel: UserInfoResponseModel?)
        fun responseIndustryList(depth: Int, model: IndustryListModel)

        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestOrgDepartments()
        fun requestSelectUserInfo(mEmail: String?)
        fun requestEditUser(profile: OrgUserProfile?, email: String?)
        fun requestIndustryList(depth:Int, parent:Int)


        fun requestSelectUserInfoForAccessToken(mEmail: String?)
        fun requestOrgDepartmentsForAccessToken()
        fun requestEditUserForAccessToken(profile: OrgUserProfile?, email: String?)

    }
}