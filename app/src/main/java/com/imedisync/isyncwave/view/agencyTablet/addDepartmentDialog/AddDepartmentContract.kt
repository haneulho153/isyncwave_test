package com.imedisync.isyncwave.view.agencyTablet.addDepartmentDialog

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler

interface AddDepartmentContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseAddDepartment(baseModel: BaseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestAddDepartment(title:String)
        fun requestAddDepartmentForAccessToken(title:String)
    }
}