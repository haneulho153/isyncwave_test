package com.imedisync.isyncwave.view.settingMenu.serviceQnA.view

import com.imedisync.isyncwave.common.layout.base.BasePresenter
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel

class ServiceQnAViewContract {
    interface View : BaseView<Presenter?> {
        fun errorView(mResultCode: Int, mResultMessage: String?)
        fun responseQnADetail(qnaResponseModel: CreateQnaResponseModel?)
        fun responseQnADelete(baseModel: BaseModel?)

        //        void responseQnAUpdate(BaseModel baseModel);
        fun refreshFail()
    }

    interface Presenter : BasePresenter {
        fun requestQnADetail(id: Int)
        fun requestQnADetailForAccessToken(id: Int)
        fun requestQnADelete(id: Int)
        fun requestQnADeleteForAccessToken(id: Int) //        void requestQnAUpdate(int id, String title, String content);
        //        void requestQnAUpdateForAccessToken(int id);
    }
}