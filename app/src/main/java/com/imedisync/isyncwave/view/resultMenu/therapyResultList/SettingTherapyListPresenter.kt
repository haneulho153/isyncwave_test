package com.imedisync.isyncwave.view.resultMenu.therapyResultList

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.pbm.TherapyDataModel
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SettingTherapyListPresenter(private val mContext: Context, mView: SettingTherapyListContract.View) : SettingTherapyListContract.Presenter {
    private val mView: SettingTherapyListContract.View?
    private var mIsAlive = true
    override fun requestResultAllUserList(page: Int, mStartDate: String?, mEndDate: String?) {
        NetworkServiceHelper.requestResultTherapyUserList(page, mStartDate!!, mEndDate!!, object : NPResponseHandler() {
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

    override fun requestResultTherapyList(uid: String?, careId: Int) {
        NetworkServiceHelper.requestResultTherapyData(uid!!, careId, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val settingResultListModel = mapper.readValue(responseModel!!.resultBody, TherapyDataModel::class.java)
                    if (settingResultListModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseResultTherapyList(settingResultListModel)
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
                    requestResultTherapyListForAccessToken(uid, careId)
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

    override fun requestResultTherapyListForAccessToken(uid: String?, careId: Int) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestResultTherapyList(uid, careId)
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
                    mView.refreshFail()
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

    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}