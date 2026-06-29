package com.imedisync.isyncwave.common.util

import android.os.AsyncTask
import android.os.Environment
import android.util.Log
import com.imedisync.isyncwave.common.application.GlobalApplication
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class ZipDownload(var fileDownLoad: FileDownLoad) : AsyncTask<String?, Int?, String?>() {
    private val fileName = "ZIP_FILE"
    var savePath = GlobalApplication.instance!!.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).toString() + "/"

    interface FileDownLoad {
        fun onDownLoadDoneEvent(fileName: File?)
    }

    override fun onPreExecute() {
        super.onPreExecute()
    }

    protected override fun doInBackground(vararg fileInfo: String?): String? {
        val dir = File(savePath)

        //상위 디렉토리가 존재하지 않을 경우 생성
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val fileUrl = fileInfo[0]
        val localPath = "$savePath$fileName.zip"
        Log.d("localPath = ", localPath)
        try {
            val imgUrl = URL(fileUrl.toString())
            //서버와 접속하는 클라이언트 객체 생성
            val conn = imgUrl.openConnection() as HttpURLConnection
            val response = conn.responseCode
            val file = File(localPath)
            val `is` = conn.inputStream
            val outStream: OutputStream = FileOutputStream(file)
            val buf = ByteArray(1024)
            var len = 0
            while (`is`.read(buf).also { len = it } > 0) {
                outStream.write(buf, 0, len)
            }
            outStream.close()
            `is`.close()
            conn.disconnect()
        } catch (e: Exception) {
            Log.d("localPath print = ", localPath)
            e.printStackTrace()
        }
        Log.d("localPath end = ", localPath)
        return null
    }

    override fun onPostExecute(obj: String?) {
        val file = File("$savePath/$fileName.zip")
        fileDownLoad.onDownLoadDoneEvent(file)
        super.onPostExecute(obj)
    }

}