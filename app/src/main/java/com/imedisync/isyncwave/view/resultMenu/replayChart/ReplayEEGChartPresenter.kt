package com.imedisync.isyncwave.view.resultMenu.replayChart

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.EdfDownloadModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class ReplayEEGChartPresenter(var mContext: Context, mView: ReplayEEGChartContract.View) : ReplayEEGChartContract.Presenter {
    var mView: ReplayEEGChartContract.View?
    var mIsAlive = true
    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    override fun requestEdfDownload(downloadType: String?, measureId: Int) {
        NetworkServiceHelper.requestEdfDownload(downloadType, measureId, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val edfDownloadModel = mapper.readValue(responseModel!!.resultBody, EdfDownloadModel::class.java)
                    if (edfDownloadModel != null) {
                        if (mIsAlive && mView != null) {
                            mView!!.responseEdfDownload(edfDownloadModel)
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
                    requestEdfDownloadForAccessToken(downloadType, measureId)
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

    override fun requestEdfDownloadForAccessToken(downloadType: String?, measureId: Int) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestEdfDownload(downloadType, measureId)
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