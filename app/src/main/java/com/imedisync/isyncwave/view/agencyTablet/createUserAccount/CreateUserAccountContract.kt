package com.imedisync.isyncwave.view.agencyTablet.createUserAccount

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.IndustryListModel
import com.imedisync.isyncwave.model.department.OrgDetailModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile

interface CreateUserAccountContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseCreateUserAccount(baseModel: BaseModel?)

        fun responseOrgDepartments(isSuccess: Boolean, lists: OrgDepartmentsModel?)
        fun responseCheckEmailDuplicates(model:BaseModel)
        fun responseIndustryList(depth: Int, model:IndustryListModel)
        fun responseOrgDetail(model:OrgDetailModel) //회사 정보

        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestCreateUserAccount(userProfile: OrgUserProfile?)

        fun requestOrgDepartments()
        fun requestCheckEmailDuplicates(email : String)
        fun requestOrgDetail()
        fun requestIndustryList(depth:Int, parent:Int)

        fun requestCreateUserAccountForAccessToken(userProfile: OrgUserProfile?)
        fun requestOrgDepartmentsForAccessToken()
        fun requestCheckEmailDuplicatesAccountForAccessToken(email : String)
    }
}