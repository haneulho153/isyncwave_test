package com.imedisync.isyncwave.view.patientMenu.searchMeasurePatient

import android.content.Context
import com.imedisync.isyncwave.common.network.NetworkServiceHelper
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.JacksonUtil
import com.imedisync.isyncwave.model.network.NPResponseHandler
import com.imedisync.isyncwave.model.network.ResponseModel
import com.imedisync.isyncwave.model.patient.PatientListModel
import com.imedisync.isyncwave.model.patient.PointRemainModel
import com.imedisync.isyncwave.model.token.AccessTokenResponseModel
import java.io.IOException

class SearchMeasurePatientPresenter(private val mContext: Context, mView: SearchMeasurePatientContract.View) : SearchMeasurePatientContract.Presenter {
    private val mView: SearchMeasurePatientContract.View?
    private var mIsAlive = true
    override fun requestSearchMeasurePatientAccount(page: Int, searchName: String?, searchValue: String?) {
        NetworkServiceHelper.requestGetMeasurePatientList(page, searchName!!, searchValue!!, object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val patientListModel = mapper.readValue(responseModel!!.resultBody, PatientListModel::class.java)
                    if (patientListModel != null) {
                        if (mIsAlive && mView != null) {
                            mView.responseSearchMeasurePatientAccount(patientListModel)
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
                    requestSearchMeasurePatientAccountForAccessToken(page, searchName, searchValue)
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

    override fun requestSearchMeasurePatientAccountForAccessToken(page: Int, searchName: String?, searchValue: String?) {
        NetworkServiceHelper.requestAccessToken(object : NPResponseHandler() {
            override fun onSuccess(responseModel: ResponseModel?) {

                val mapper = JacksonUtil.newInstanceObjectMapper()
                try {
                    val mData = mapper.readValue(responseModel!!.resultBody, AccessTokenResponseModel::class.java)
                    if (mData.isSuccess) {
                        if (mIsAlive && mView != null) {
                            CommonUtil.setAccessToken(mData)
                            requestSearchMeasurePatientAccount(page, searchName, searchValue)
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