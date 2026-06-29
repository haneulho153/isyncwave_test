package com.imedisync.isyncwave.common.util

import android.os.AsyncTask
import android.util.Log
import com.imedisync.isyncwave.common.application.GlobalApplication
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class PDFDownload(fileDownLoad: FileDownLoad) : AsyncTask<String?, Int?, String?>() {
    private var fileName: String? = null
    var savePath = GlobalApplication.instance!!.filesDir.toString() + "/"
    var fileDownLoad: FileDownLoad
    var downMode: String? = null
    var mSuccess = false

    interface FileDownLoad {
        fun onDownLoadDoneEvent(fileName: File?, mode: String?, mPreDownloadSuccess: Boolean?)
    }

    override fun onPreExecute() {
        super.onPreExecute()
    }

    protected override fun doInBackground(vararg p0: String?): String? {
        val dir = File(savePath)

        //상위 디렉토리가 존재하지 않을 경우 생성
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val fileUrl = p0[0]
        downMode = p0[1]
        fileName = p0[2]
        Log.d("doInBackground", "downMode $downMode filename=$fileName")
        val localPath = "$savePath/$fileName"
        try {
            val imgUrl = URL(fileUrl)
            //서버와 접속하는 클라이언트 객체 생성
            val conn = imgUrl.openConnection() as HttpURLConnection
            val response = conn.responseCode
            val file = File(localPath)
            val `is` = conn.inputStream
            val outStream: OutputStream = FileOutputStream(file, false)
            val buf = ByteArray(1024)
            var len = 0
            while (`is`.read(buf).also { len = it } > 0) {
                outStream.write(buf, 0, len)
            }
            outStream.close()
            `is`.close()
            conn.disconnect()
            mSuccess = true
        } catch (e: Exception) {
            mSuccess = false
            e.printStackTrace()
        }
        return null
    }

    override fun onPostExecute(obj: String?) {
        var file: File? = null
        if (mSuccess) file = File("$savePath/$fileName")
        fileDownLoad.onDownLoadDoneEvent(file, downMode, mSuccess)
        super.onPostExecute(obj)
    }

    init {
        mSuccess = false
        this.fileDownLoad = fileDownLoad
    }
}