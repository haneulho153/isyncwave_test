package com.imedisync.isyncwave.view.agencyTablet.addDepartment

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.DepartmentModel
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel

class AddDepartmentContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun refreshFail()
        fun responseDepartmentList(mData: DepartmentModel?)
        fun responseDeleteDepartment(model : BaseModel?)
    }

    interface Presenter : BasePresenter {
        fun requestGetDepartment()
        fun requestGetDepartmentForAccessToken()

        fun requestDeleteDepartment(id : Int)
        fun requestDeleteDepartmentForAccessToken(id : Int)
    }
}