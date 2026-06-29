package com.imedisync.isyncwave.view.resultMenu.treatmentEEGResultList

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.result.ImpedanceResultModel
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SettingResultEEGListPresenter(private val mContext: Context, mView: SettingResultEEGListContract.View) : SettingResultEEGListContract.Presenter {
    private val mView: SettingResultEEGListContract.View?
    private var mIsAlive = true
    override fun requestResultAllUserList(page: Int, mStartDate: String?, mEndDate: String?) {
        NetworkServiceHelper.requestResultAllUserList(page, mStartDate!!, mEndDate!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val settingResultListModel = mapper.readValue(responseModel!!.resultBody, SettingResultListModel::class.java)
                    if (settingResultListModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseResultAllUserList(settingResultListModel)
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
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestResultUserListForAccessToken(page, mStartDate, mEndDate)
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }
        })
    }

    override fun requestResultUserListForAccessToken(page: Int, mStartDate: String?, mEndDate: String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestResultAllUserList(page, mStartDate, mEndDate)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }
        })
    }

    override fun requestResultImpedanceValue(mCareId: String?) {
        NetworkServiceHelper.requestResultImpedanceValue(mCareId!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mImpedanceResultModel = mapper.readValue(responseModel!!.resultBody, ImpedanceResultModel::class.java)
                    if (mImpedanceResultModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseResultImpedanceValue(mImpedanceResultModel)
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
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestResultImpedanceValueForAccessToken(mCareId)
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }
        })
    }

    override fun requestResultImpedanceValueForAccessToken(mCareId: String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestResultImpedanceValue(mCareId)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }
        })
    }

    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}