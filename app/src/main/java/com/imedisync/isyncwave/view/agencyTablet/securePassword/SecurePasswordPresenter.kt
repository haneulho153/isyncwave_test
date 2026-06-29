package com.imedisync.isyncwave.view.agencyTablet.securePassword

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestAccessToken
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil.newInstanceObjectMapper
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SecurePasswordPresenter(private val mContext: Context, mView: SecurePasswordContract.View) : SecurePasswordContract.Presenter {
    private val mView: SecurePasswordContract.View?
    private var mIsAlive = true

    override fun requestDeleteUser(uid: String?, password: String?) {
        NetworkServiceHelper.requestDeleteUser(uid!!, password!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = newInstanceObjectMapper()
                try {
                    val baseModel = mapper.readValue(responseModel!!.resultBody, BaseModel::class.java)
                    if (baseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseDeleteUser(baseModel)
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
                    requestDeleteUserForAccessToken(uid, password)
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

    override fun requestDeleteUserForAccessToken(uid: String?, password: String?) {
        requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestDeleteUser(uid, password)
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

    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}