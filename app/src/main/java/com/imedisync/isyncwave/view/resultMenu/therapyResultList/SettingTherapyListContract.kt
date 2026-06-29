package com.imedisync.isyncwave.view.resultMenu.therapyResultList

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.pbm.TherapyDataModel
import com.imedisync.isyncwave.model.result.SettingResultListModel

class SettingTherapyListContract {
    interface View : BaseView<Presenter?> {
        fun errorView(resultCode: Int, resultMessage: String?)
        fun responseResultAllUserList(string: SettingResultListModel?)
        fun responseResultTherapyList(string: TherapyDataModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestResultAllUserList(page: Int, mStartDate: String?, mEndDate: String?)
        fun requestResultTherapyList(uid: String?, careId: Int)
        fun requestResultTherapyListForAccessToken(uid: String?, careId: Int)
        fun requestResultUserListForAccessToken(page: Int, mStartDate: String?, mEndDate: String?)
    }
}