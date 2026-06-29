package com.imedisync.isyncwave.view.agencyTablet.secureNewPassword

import android.content.Context
import com.imedisync.isyncwave.common.Constants.PASSWORD_REGISTER
import com.imedisync.isyncwave.common.Constants.PASSWORD_UPDATE
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestAccessToken
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestCreateSecurePassword
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestResetPassword
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SecureNewPasswordPresenter(private val mContext: Context, mView: SecureNewPasswordContract.View) : SecureNewPasswordContract.Presenter {
    private val mView: SecureNewPasswordContract.View?
    private var mIsAlive = true
    override fun requestFirstResetPassword(uid: String?, password: String?) {
        requestResetPassword(uid!!, "", password!!, PASSWORD_REGISTER, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val baseModel = mapper.readValue(responseModel!!.resultBody, BaseModel::class.java)
                    if (baseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseFirstResetPassword(baseModel)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage!!)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestFirstResetPasswordForAccessToken(uid, password)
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

    override fun requestFirstResetPasswordForAccessToken(uid: String?, password: String?) {
        requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestFirstResetPassword(uid, password)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage!!)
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

    override fun requestUpdatePassword(uid: String?, presentPassword: String?, newPassword: String?) {
        requestResetPassword(uid!!, presentPassword!!, newPassword!!, PASSWORD_UPDATE, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val baseModel = mapper.readValue(responseModel!!.resultBody, BaseModel::class.java)
                    if (baseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseFirstResetPassword(baseModel)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage!!)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestUpdatePasswordForAccessToken(uid, presentPassword, newPassword)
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

    override fun requestUpdatePasswordForAccessToken(uid: String?, presentPassword: String?, newPassword: String?) {
        requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestUpdatePassword(uid, presentPassword, newPassword)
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
                    mView.errorView(responseModel!!.resultCode, responseModel.resultMessage!!)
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