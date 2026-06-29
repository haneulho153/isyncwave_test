package com.imedisync.isyncwave.view.main.selectMain

import android.content.Context
import android.util.Log
import com.imedisync.isyncwave.common.network.NetworkConstants
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.AgencyInfoResponseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class AgencyMainPresenter(private val mContext: Context, mView: AgencyMainContract.View) : AgencyMainContract.Presenter {
    private val mView: AgencyMainContract.View?
    private var mIsAlive = true
    override fun requestGetInfo() {
        NetworkServiceHelper.requestSelectUserInfo(SharedPreferencesUtil.subDoctorUID!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val result = mapper.readValue(responseModel!!.resultBody, UserInfoResponseModel::class.java)
                    mView!!.responseGetInfo(result)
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
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage!!)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestGetInfoForAccessToken()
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

    override fun requestGetAgencyInfo() {
        NetworkServiceHelper.requestOrgDetail(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                val result = mapper.readValue(responseModel!!.resultBody, AgencyInfoResponseModel::class.java)
                mView!!.responseGetAgencyInfo(result)

            }

            override fun onNetworkConnectFailed() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onServerError(responseModel: ResponseModel?) {
                if (mIsAlive && mView != null) {
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage!!)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestGetInfoForAccessToken()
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

    override fun requestGetIsEnabledService() {
        Log.d("fdsafdsa", NetworkConstants.API_GET_PAYMENTS_IS_ENABLED_SERVICE().toString());
        NetworkServiceHelper.requestIsEnabledService(object : NPResponseHandlerV2() {
            override fun onSuccess(responseModel: ResponseModelV2?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
//                val result = mapper.readValue(responseModel!!.resultBody, PaymentsEnabledModel::class.java)
                mView!!.responseGetIsEnabledService(responseModel!!)

            }

            override fun onNetworkConnectFailed() {
                if (mIsAlive && mView != null) {
                }
            }

            override fun onServerError(responseModel: ResponseModelV2?) {
                if (mIsAlive && mView != null) {
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage!!)
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestGetIsEnabledServiceForAccessToken()
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
//                    mView.refreshFail()
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
//                    mView.refreshFail()
                }
            }
        })
    }

    override fun requestGetAgencyInfoForAccessToken() {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestGetIsEnabledService()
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

    override fun requestGetInfoForAccessToken() {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestGetInfo()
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

    override fun requestGetIsEnabledServiceForAccessToken() {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestGetIsEnabledService()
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