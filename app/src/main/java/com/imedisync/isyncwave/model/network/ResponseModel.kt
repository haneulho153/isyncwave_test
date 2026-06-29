package com.imedisync.isyncwave.model.network

import android.util.Log
import okhttp3.Headers
import okhttp3.Response
import okio.Buffer

class ResponseModel {
    var resultCode = -1
        private set
    var resultMessage: String = ""
        internal set
    var resultBody: String? = null
        protected set
    protected var mResultHeader: Headers? = null
    var exception: Exception? = null

    constructor() {}
    constructor(response: Response) {
        resultCode = response.code
        if (response.message!=null) resultMessage = response.message
        else resultMessage = ""
        resultBody = response.body!!.string()
        mResultHeader = response.headers

        //if (BuildConfig.DEBUG) {
        val request = response.request
        Log.d("ResponseModel", "Http")
        Log.d("ResponseModel", "Http <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<")
        Log.d("ResponseModel", "Http request url = " + request.toString() + " (" + request.method + ")")
        val copy = request.newBuilder().build()
        if (copy != null && copy.body != null) {
            val buffer = Buffer()
            if (copy.body!!.contentLength() < 1 * 1024 * 1024) {
                copy.body!!.writeTo(buffer)
                Log.d("ResponseModel", "Http request body = " + buffer.readUtf8())
            } else {
                Log.d("ResponseModel", "Http request body is too big size")
            }
        } else {
            Log.d("ResponseModel", "Http request body is null")
        }
        Log.d("ResponseModel", "Http response code = " + resultCode)
        Log.d("ResponseModel", "Http response message = " + resultMessage)
        Log.d("ResponseModel", "Http response body = " + resultBody)
        Log.d("ResponseModel", ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> Http")
        Log.d("ResponseModel", "Http")
        //}
    }

    fun getResultHeader(name: String?): String? {
        return if (mResultHeader!![name!!] != null) mResultHeader!![name] else " "
    }
}