package com.imedisync.isyncwave.view.settingMenu.serviceQnA.create

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel
import com.imedisync.isyncwave.model.setting.qna.QnATypeResponseModel

class ServiceQnAContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseCreateQuestion(qnaResponseModel: CreateQnaResponseModel?)
        fun responseGetType(model: QnATypeResponseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestCreateQuestion(title: String?, question: String?, selectType: String?)
        fun requestCreateQuestionForAccessToken(page: String?, uid: String?, selectType: String?)
        fun requestGetType()
        fun requestGetTypeForAccessToken()
    }
}