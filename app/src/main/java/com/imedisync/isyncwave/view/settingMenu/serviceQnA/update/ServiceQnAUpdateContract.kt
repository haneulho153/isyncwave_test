package com.imedisync.isyncwave.view.settingMenu.serviceQnA.update

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel
import com.imedisync.isyncwave.model.setting.qna.QnATypeResponseModel

class ServiceQnAUpdateContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseUpdateQuestion(qnaResponseModel: CreateQnaResponseModel?)
        fun responseGetType(model: QnATypeResponseModel?)
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestUpdateQuestion(id: Int, title: String?, question: String?, selectType: String?)
        fun requestUpdateQuestionForAccessToken(id: Int, page: String?, uid: String?, selectType: String?)
        fun requestGetType()
        fun requestGetTypeForAccessToken()
    }
}