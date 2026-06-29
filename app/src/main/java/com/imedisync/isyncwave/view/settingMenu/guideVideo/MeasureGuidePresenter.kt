package com.imedisync.isyncwave.view.settingMenu.guideVideo

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class MeasureGuidePresenter(private val mContext: Context, mView: MeasureGuideContract.View) : MeasureGuideContract.Presenter {
    private val mView: MeasureGuideContract.View?
    private var mIsAlive = true
    override fun requestUserGuideLink() {
        NetworkServiceHelper.requestUserGuideLink(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mSettingUserGuideModel = mapper.readValue(responseModel!!.resultBody, SettingUserGuideModel::class.java)
                    if (mSettingUserGuideModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseUserGuideLink(mSettingUserGuideModel)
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
                    requestUserGuideLinkForAccessToken()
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

    override fun requestUserGuideLinkForAccessToken() {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestUserGuideLink()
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