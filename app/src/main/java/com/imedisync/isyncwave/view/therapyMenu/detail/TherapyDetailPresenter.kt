package com.imedisync.isyncwave.view.therapyMenu.detail

import android.content.Context
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestModel
import com.imedisync.isyncwave.model.pbm.TherapyNewModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionRequestResponseModel
import com.imedisync.isyncwave.model.pbm.TherapyPrescriptionStatusModel
import com.imedisync.isyncwave.model.pbm.TherapyReservationModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class TherapyDetailPresenter(private val mContext: Context, mView: TherapyDetailContract.View)
    : TherapyDetailContract.Presenter {
    private val mView: TherapyDetailContract.View?
    private var mIsAlive = true

    init {
        this.mView = mView
        mView.setmPresenter(this)
    }


    override fun setViewAlive(isAlive: Boolean) {
        mIsAlive = isAlive
    }

    override fun requestTherapyMultiRequest(therapyPrescriptionRequestModel: TherapyPrescriptionRequestModel?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String) {
        NetworkServiceHelper.requestTherapyMultiRequest(therapyPrescriptionRequestModel!!, mFreq, mDurationTime, mRcommender, therapyMode, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val therapyPrescriptionRequestResponseModel = mapper.readValue(responseModel!!.resultBody, TherapyPrescriptionRequestResponseModel::class.java)
                    if (therapyPrescriptionRequestResponseModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseTherapyMultiRequest(therapyPrescriptionRequestResponseModel)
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
                    requestTherapyMultiRequestForAccessToken(therapyPrescriptionRequestModel, mFreq, mDurationTime, mRcommender, therapyMode)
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





    override fun requestTherapyNewRequest(mChannelList: Map<*, *>?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String) {
        NetworkServiceHelper.requestTherapyNewRequest(mChannelList!!, mFreq, mDurationTime, mRcommender, therapyMode, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mTherapyNewModel = mapper.readValue(responseModel!!.resultBody, TherapyNewModel::class.java)
                    if (mTherapyNewModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseTherapyNewRequest(mTherapyNewModel)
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
                    requestTherapyNewRequestForAccessToken(mChannelList, mFreq, mDurationTime, mRcommender, therapyMode)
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

    override fun requestTherapyNewRequestForAccessToken(mChannelList: Map<*, *>?, mFreq: Int, mDurationTime: Int, mRcommender: String?, therapyMode : String) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyNewRequest(mChannelList, mFreq, mDurationTime, mRcommender, therapyMode)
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

    override fun requestTherapyMultiRequestForAccessToken(
        therapyPrescriptionRequestModel: TherapyPrescriptionRequestModel?,
        mFreq: Int,
        mDurationTime: Int,
        mRcommender: String?,
        therapyMode: String
    ) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyMultiRequest(therapyPrescriptionRequestModel, mFreq, mDurationTime, mRcommender, therapyMode)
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

    override fun requestTherapyStatusV2(therapyPrescriptionStatusModel: TherapyPrescriptionStatusModel, mStatus: String?, therapyTime: Int) {
        NetworkServiceHelper.requestTherapyStatusV2(therapyPrescriptionStatusModel!!, mStatus, therapyTime, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mTherapyNewModel = mapper.readValue(responseModel!!.resultBody, TherapyNewModel::class.java)
                    if (mTherapyNewModel != null) {
                        if (mIsAlive && mView != null) {
                            if (mStatus.equals(Constants.RESULT_SUCCESS)) {
                                mView.responseTherapyStatus(mTherapyNewModel)
                            }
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
                    requestTherapyStatusForAccessTokenV2(therapyPrescriptionStatusModel, mStatus, therapyTime)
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
    override fun requestTherapyStatusForAccessTokenV2(therapyPrescriptionStatusModel: TherapyPrescriptionStatusModel, mStatus: String?, therapyTime: Int) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyStatusV2(therapyPrescriptionStatusModel, mStatus, therapyTime)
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


    override fun requestTherapyStatus(mTherapyID: String?, mStatus: String?, therapyTime: Int) {
        NetworkServiceHelper.requestTherapyStatus(mTherapyID!!, mStatus, therapyTime, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mTherapyNewModel = mapper.readValue(responseModel!!.resultBody, TherapyNewModel::class.java)
                    if (mTherapyNewModel != null) {
                        if (mIsAlive && mView != null) {
                            if (mStatus.equals(Constants.RESULT_SUCCESS)) {
                                mView.responseTherapyStatus(mTherapyNewModel)
                            }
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
                    requestTherapyStatusForAccessToken(mTherapyID, mStatus, therapyTime)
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

    override fun requestTherapyStatusForAccessToken(mTherapyID: String?, mStatus: String?, therapyTime: Int) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyStatus(mTherapyID, mStatus, therapyTime)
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

    override fun requestTherapyDetailList(id: Int, mDetailType: String?) {}
    override fun requestAddHistoryList(id: Int, title: String?) {}

    /**
     * 처방 모드
     */
    override fun requestTherapyReservation(uuid: String) {

        mView?.loadingStart()

        NetworkServiceHelper.requestTherapyReservation(uuid, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                val model = mapper.readValue(responseModel!!.resultBody, TherapyReservationModel::class.java)
                if (model != null) {
                    if (mIsAlive && mView != null) {
                        mView.responseTherapyDoctorMode(model)
                        mView.loadingEnd()
                    }
                }
            }

            override fun onNetworkConnectFailed() {
                if (mIsAlive && mView != null) {
                    mView.loadingEnd()
                }
            }

            override fun onServerError(responseModel: ResponseModel?) {
                if (mIsAlive && mView != null) {
                    if (responseModel != null) mView.errorView(responseModel.resultCode, responseModel.resultMessage)
                    mView.loadingEnd()
                }
            }

            override fun onUnAuthorization() {
                if (mIsAlive && mView != null) {
                    requestTherapyReservationForAccessToken(uuid)
                }
            }

            override fun onFailure(e: Exception?) {
                if (mIsAlive && mView != null) {
                    mView.loadingEnd()
                }
            }

            override fun onUnRefreshToken() {
                if (mIsAlive && mView != null) {
                    mView.refreshFail()
                    mView.loadingEnd()
                }
            }
        })
    }

    override fun requestTherapyDetailListForAccessToken(id: Int, mDetailType: String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyDetailList(id, mDetailType)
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

    override fun requestAddHistoryListForAccessToken(id: Int, title: String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestAddHistoryList(id, title)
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

    override fun requestTherapyReservationForAccessToken(uuid: String) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {
                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestTherapyReservation(uuid)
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
}