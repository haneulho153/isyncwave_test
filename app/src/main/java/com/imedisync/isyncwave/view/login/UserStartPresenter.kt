package com.imedisync.isyncwave.view.login

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.DeviceVersionModel
import com.imedisync.isyncwave.model.login.LoginResponseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import java.io.IOException

class UserStartPresenter(private val mContext: Context, mView: UserStartContract.View) : UserStartContract.Presenter {
    private val mView: UserStartContract.View?
    private var mIsAlive = true
    override fun requestPushRegister(token: String?) {
        NetworkServiceHelper.requestPushRegister(token, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val loginResponseModel = mapper.readValue(responseModel!!.resultBody, BaseModel::class.java)
                    if (loginResponseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responsePushRegister(loginResponseModel)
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
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                }
            }
        })
    }

    override fun requestAppNotice() {
        NetworkServiceHelper.requestAppNotice(object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val model = mapper.readValue(responseModel!!.resultBody, ResponseModelV2::class.java)
                    if (model != null) {
                        if (mIsAlive && mView != null) {
                            mView!!.responseAppNotice(responseModel!!)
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

            override fun onServerError(responseModel: ResponseModelV2?) {
                if (mIsAlive && mView != null) {
                    mView.errorView(if(responseModel==null) {0} else {responseModel!!.resultCode}, responseModel?.resultMessage.toString())
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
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

    override fun requestLoginEmail(mEmail: String?, mPassword: String?) {
        NetworkServiceHelper.requestLoginEmail(mEmail, mPassword, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val loginResponseModel = mapper.readValue(responseModel!!.resultBody, LoginResponseModel::class.java)
                    if (loginResponseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseLoginEmail(loginResponseModel)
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

    override fun requestDeviceVersion() {
        NetworkServiceHelper.requestDeviceVersion(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val deviceVersionModel = mapper.readValue(responseModel!!.resultBody, DeviceVersionModel::class.java)
                    if (deviceVersionModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseDeviceVersion(deviceVersionModel)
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

                    if(responseModel != null){
                        mView.errorView(responseModel!!.resultCode, responseModel.resultMessage)

                    }else{//서버 타임아웃 나오면 앱 죽음.
                        mView.errorView(500, "")

                    }
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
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

    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}