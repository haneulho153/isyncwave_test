package com.imedisync.isyncwave.model.network

import java.io.IOException

interface INetworkCallbackV2 {
    @Throws(IOException::class)
    fun onSuccess(responseModel: ResponseModelV2?)
    fun onUnAuthorization()
    fun onServerError(responseModel: ResponseModelV2?)
    fun onNetworkConnectFailed()
    fun onFailure(e: Exception?)
    fun onUnRefreshToken()

    companion object {
        const val SUCCESS_STATUS = 1
        const val FAILURE_STATUS = 2
        const val FAILURE_STATUS_AUTH_TOKEN_INVALID = 3
        const val FAILURE_STATUS_SERVER_ERROR = 4
        const val FAILURE_NETWORK_CONNECT_FAILED = 5
    }
}