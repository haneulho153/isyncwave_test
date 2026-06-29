package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage

import android.content.Context
import android.util.Log
import com.google.gson.JsonObject
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.myInfo.AgencyInfoResponseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import org.json.JSONObject
import java.io.IOException

class ResultAnalysisPagePresenter(var mContext: Context, mView: ResultAnalysisPageContract.View) : ResultAnalysisPageContract.Presenter {
    var mView: ResultAnalysisPageContract.View?
    var mIsAlive = true
    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    override fun requestEEGResult(cardID: String?, requestId : String?, hrvrequestId :String?) {
        NetworkServiceHelper.requestGetSummaryResult(cardID, requestId, hrvrequestId, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                var mapper = JacksonUtil.newInstanceObjectMapper()
                val resultListModel = mapper.readValue(responseModel!!.resultBody, SummaryResultModel::class.java)
                if (resultListModel != null) {
                    if (mIsAlive && mView != null) {
                        mView!!.responseEEGResult(resultListModel)
                    }
                }
            }
            override fun onNetworkConnectFailed() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onServerError(responseModel: ResponseModel?) {
                if (mIsAlive && mView != null) {
                    mView!!.errorView(responseModel!!.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestEEGResultForAccessToken(cardID, requestId, hrvrequestId)
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView!!.refreshFail()
                }
            }
        })
    }

    override fun requestEEGResultForAccessToken(cardID: String?, requestId : String?, hrvRequest :String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestEEGResult(cardID, requestId,hrvRequest )
                        }
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                    if (mIsAlive && mView != null) {
                    }
                }
            }

            override fun onNetworkConnectFailed() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onServerError(responseModel: ResponseModel?) {
                if (mIsAlive && mView != null) {
                    mView!!.errorView(responseModel!!.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    mView!!.refreshFail()
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                    mView!!.refreshFail()
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView!!.refreshFail()
                }
            }
        })
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}