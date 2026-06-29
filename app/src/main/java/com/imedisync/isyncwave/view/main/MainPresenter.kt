package com.imedisync.isyncwave.view.main

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.NPResponseHandlerV2
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.network.ResponseModelV2
import com.imedisync.isyncwave.model.result.EEGUploadSuccessModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class MainPresenter(private val mContext: Context, mView: MainContract.View) : MainContract.Presenter {
    private val mView: MainContract.View?
    private var mIsAlive = true
    fun requestSymptomSize() {}
    fun requestSymptomSizeForAccessToken() {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestSymptomSize()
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

    override fun requestUploadMeasureData(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String) {
        NetworkServiceHelper.requestEEGUploadDataV1(filePPG, fileEC, fileEO, eoTime, ecTime, doctorId, patientId, mUploadType, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mResponseModel = mapper.readValue(responseModel!!.resultBody, EEGUploadSuccessModel::class.java)
                    if (mResponseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseUploadData(mResponseModel)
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
                    mView.networkConnectFail()
                }
            }

            override fun onServerError(responseModel: ResponseModel?) {
                if (mIsAlive && mView != null) {
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage!!)
                    else mView.networkConnectFail()
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestUploadMeasureDataForAccessToken(filePPG, fileEC, fileEO, eoTime, ecTime, doctorId, patientId, mUploadType)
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

    override fun requestUploadMeasureDataForAccessToken(filePPG: String, fileEC: String?, fileEO: String?, eoTime: String, ecTime: String, doctorId: String, patientId: String, mUploadType: String) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestUploadMeasureData(filePPG,fileEC,fileEO,eoTime,ecTime,doctorId, patientId, mUploadType)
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

    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }
}