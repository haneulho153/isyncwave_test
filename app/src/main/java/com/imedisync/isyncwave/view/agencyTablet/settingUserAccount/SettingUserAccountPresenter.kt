package com.imedisync.isyncwave.view.agencyTablet.settingUserAccount

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestAccessToken
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestSettingUserList
import com.imedisync.isyncwave.common.network.NetworkServiceHelper.requestUserGuideLink
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil.newInstanceObjectMapper
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SettingUserAccountPresenter(private val mContext: Context, mView: SettingUserAccountContract.View) : SettingUserAccountContract.Presenter {
    private val mView: SettingUserAccountContract.View?
    private var mIsAlive = true
    override fun requestSettingUserList(page: Int, userType: String?, searchName: String?, searchValue: String?) {
        requestSettingUserList(page, userType!!, searchName!!, searchValue!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = newInstanceObjectMapper()
                try {
                    val userListModel = mapper.readValue(responseModel!!.resultBody, UserListResponseModel::class.java)
                    if (userListModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseSettingUserList(userListModel)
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
                    requestSettingUserListForAccessToken(page, userType, searchName, searchValue)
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

    override fun requestSettingUserListForAccessToken(page: Int, userType: String?, searchName: String?, searchValue: String?) {
        requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestSettingUserList(page, userType, searchName, searchValue)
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