package com.imedisync.isyncwave.view.main.selectMain

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.AgencyInfoResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.product.PaymentsEnabledModel
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel

interface AgencyMainContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String)
        fun responseGetInfo(isSuccess: UserInfoResponseModel)
        fun responseGetAgencyInfo(model : AgencyInfoResponseModel)
        fun responseGetIsEnabledService(model : ResponseModelV2)
        fun refreshFail()
        fun networkConnectFail()
    }

    interface Presenter : BasePresenter {
        fun requestGetInfo()
        fun requestGetAgencyInfo()
        fun requestGetIsEnabledService()

        fun requestGetAgencyInfoForAccessToken()
        fun requestGetInfoForAccessToken()
        fun requestGetIsEnabledServiceForAccessToken()


    }
}