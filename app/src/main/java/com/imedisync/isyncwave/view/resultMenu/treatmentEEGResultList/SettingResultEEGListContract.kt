package com.imedisync.isyncwave.view.resultMenu.treatmentEEGResultList

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.result.ImpedanceResultModel
import com.imedisync.isyncwave.model.result.SettingResultListModel

class SettingResultEEGListContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun responseResultAllUserList(string: SettingResultListModel?)
        fun responseResultImpedanceValue(mImpedanceResultModel: ImpedanceResultModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestResultAllUserList(page: Int, mStartDate: String?, mEndDate: String?)
        fun requestResultImpedanceValue(mCareId: String?)
        fun requestResultUserListForAccessToken(page: Int, mStartDate: String?, mEndDate: String?)
        fun requestResultImpedanceValueForAccessToken(mCareId: String?)
    }
}