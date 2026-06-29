package com.imedisync.isyncwave.common.util

import android.content.Context
import android.os.Environment
import android.util.Log
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.model.room.RoomBaseModel
import java.io.*

object FileUtil {
    const val TAG = "FileUtil"
    const val MAKER_OUTPUT_FOLDER_NAME = "iMedisync"
    var STRSAVEPATH: String? = null
    var INTERNAL_ABSOLUTE_PATH: String? = null
    var EXTERNAL_ABSOLUTE_PATH: String? = null
    var EXTERNAL_ABSOLUTE_MOVIE_PATH: String? = null
    fun setDirEmpty(dirName: String) {
        val dir = File(dirName)
        val childFileList = dir.listFiles()
        if (dir.exists()) {
            for (childFile in childFileList) {
                if (childFile.isDirectory) {
                    setDirEmpty(childFile.absolutePath)
                } else {
                    childFile.delete()
                }
            }
            dir.delete()
        }
    }

    fun makeEEGDataFile(): String? {
        //todo hana make file
        val fileName = "output_" + System.currentTimeMillis() + ".txt"
        val savePath = STRSAVEPATH
        val dir = File(savePath)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return if (File("$savePath/$fileName").exists()) {
            "$savePath/$fileName"
        } else {
            null
        }
    }

    /**
     * 디렉토리 생성
     * @return dir
     */
    fun makeDirectory(dir_path: String?): File {
        val dir = File(dir_path)
        if (!dir.exists()) {
            dir.mkdirs()
            Log.i(TAG, "!dir.exists")
        } else {
            Log.i(TAG, "dir.exists")
        }
        return dir
    }

    /**
     * 파일 생성
     * @param dir
     * @return file
     */
    fun makeFile(dir: File, file_path: String?): File? {
        var file: File? = null
        var isSuccess = false
        if (dir.isDirectory) {
            file = File(file_path)
            if (file != null && !file.exists()) {
                Log.i(TAG, "!file.exists")
                try {
                    isSuccess = file.createNewFile()
                } catch (e: IOException) {
                    e.printStackTrace()
                } finally {
                    Log.i(TAG, "파일생성 여부 = $isSuccess")
                }
            } else {
                //todo hana remove file
                Log.i(TAG, "file.exists")
            }
        }
        return file
    }

    /**
     * (dir/file) 절대 경로 얻어오기
     * @param file
     * @return String
     */
    fun getAbsolutePath(file: File): String {
        return "" + file.absolutePath
    }

    /**
     * (dir/file) 삭제 하기
     * @param file
     */
    private fun deleteFile(file: File?): Boolean {
        val result: Boolean
        result = if (file != null && file.exists()) {
            file.delete()
            true
        } else {
            false
        }
        return result
    }

    /**
     * 파일여부 체크 하기
     * @param file
     * @return
     */
    fun isFile(file: File?): Boolean {
        val result: Boolean
        result = if (file != null && file.exists() && file.isFile) {
            true
        } else {
            false
        }
        return result
    }

    /**
     * 디렉토리 여부 체크 하기
     * @param dir
     * @return
     */
    fun isDirectory(dir: File?): Boolean {
        val result: Boolean
        result = if (dir != null && dir.isDirectory) {
            true
        } else {
            false
        }
        return result
    }

    /**
     * 파일 존재 여부 확인 하기
     * @param file
     * @return
     */
    fun isFileExist(file: File?): Boolean {
        val result: Boolean
        result = if (file != null && file.exists()) {
            true
        } else {
            false
        }
        return result
    }

    /**
     * 파일 이름 바꾸기
     * @param file
     */
    fun reNameFile(file: File?, new_name: File?): Boolean {
        val result: Boolean
        result = if (file != null && file.exists() && file.renameTo(new_name)) {
            true
        } else {
            false
        }
        return result
    }

    /**
     * 디렉토리에 안에 내용을 보여 준다.
     * @param dir
     * @return
     */
    fun getList(dir: File?): Array<String>? {
        return if (dir != null && dir.exists()) dir.list() else null
    }

    /**
     * 파일에 내용 쓰기
     * @param file
     * @param file_content
     * @return
     */
    fun writeFile(file: File?, file_content: ByteArray?): Boolean {
        val result: Boolean
        val fos: FileOutputStream
        if (file != null && file.exists() && file_content != null) {
            try {
                fos = FileOutputStream(file)
                try {
                    fos.write(file_content)
                    fos.flush()
                    fos.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
            }
            result = true
        } else {
            result = false
        }
        return result
    }

    /**
     * 파일 읽어 오기
     * @param filePath
     */
    fun readFile(filePath: String?): ByteArray {
        val contents: ByteArray
        val file = File(filePath)
        val size = file.length().toInt()
        contents = ByteArray(size)
        try {
            val buf = BufferedInputStream(
                    FileInputStream(file))
            try {
                buf.read(contents)
                buf.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
        return contents
    }

    /**
     * 파일 복사
     * @param file
     * @param save_file
     * @return
     */
    fun copyFile(file: File?, save_file: String?): Boolean {
        val result: Boolean
        if (file != null && file.exists()) {
            try {
                val fis = FileInputStream(file)
                val newfos = FileOutputStream(save_file)
                var readcount = 0
                val buffer = ByteArray(1024)
                while (fis.read(buffer, 0, 1024).also { readcount = it } != -1) {
                    newfos.write(buffer, 0, readcount)
                }
                newfos.close()
                fis.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            result = true
        } else {
            result = false
        }
        return result
    }

    fun saveFile(encodedBytes: ByteArray?, path: String?) {
        try {
            val file = File(path)
            Log.d(TAG, "file save PATH:" + file.path)
            val bos = BufferedOutputStream(FileOutputStream(file))
            bos.write(encodedBytes)
            bos.flush()
            bos.close()
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getDirPath(context: Context): String {
        return context.getDir("books", Context.MODE_PRIVATE).absolutePath
    }

    fun getFilePath(context: Context, fileName: String): String {
        return getDirPath(context) + File.separator + fileName
    }

    fun deleteUploadFile(context: Context, file: RoomBaseModel) {
        val filePPG = context.getFileStreamPath(file.fileNamePPG)
        val fileEO = context.getFileStreamPath(file.fileNameEO)
        val fileEC = context.getFileStreamPath(file.fileNameEC)

        if (filePPG.exists()) {
            if (filePPG.delete()) Log.i("FileUtils", "PPG File Deleted.")
        }
        if (fileEO.exists()) {
            if (fileEO.delete()) Log.i("FileUtils", "EO File Deleted.")
        }
        if (fileEC.exists()) {
            if (fileEC.delete()) Log.i("FileUtils", "EC File Deleted.")
        }
    }


    fun deleteDownloadedFile(context: Context, fileName: String?) {
        val file = context.getFileStreamPath(fileName)
        if (file.exists()) {
            if (file.delete()) Log.i("FileUtils", fileName + " File Deleted.")
        }
    }

    fun checkEEGEDFFileDelete(mContext: Context, mUploadType: String, fileECName: String?, fileEOName: String?, filePPGName: String) {
        try {
            val file_close = mContext.getFileStreamPath(fileECName)
            val file_open = mContext.getFileStreamPath(fileEOName)
            val file_ppg = mContext.getFileStreamPath(filePPGName)
            if (mUploadType == "AL") {
                if (file_close.exists()) {
                    if (file_close.delete()) Log.i("FileUtils", "EC File Deleted.")
                }
                if (file_open.exists()) {
                    if (file_open.delete()) Log.i("FileUtils", "EO File Deleted.")
                }
                if (file_ppg.exists()) {
                    if (file_ppg.delete()) Log.i("FileUtils", "PPG File Deleted.")
                }
            } else if (mUploadType == "EO") {
                if (file_open.exists()) {
                    if (file_open.delete()) Log.i("FileUtils", "EO File Deleted.")
                }
                if (file_ppg.exists()) {
                    if (file_ppg.delete()) Log.i("FileUtils", "PPG File Deleted.")
                }
            } else if (mUploadType == "EC") {
                if (file_close.exists()) {
                    if (file_close.delete()) Log.i("FileUtils", "EC File Deleted.")
                }
                if (file_ppg.exists()) {
                    if (file_ppg.delete()) Log.i("FileUtils", "PPG File Deleted.")
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    fun getNameFromUrl(url: String): String {
        return url.substring(url.lastIndexOf("/") + 1)
    }

    init {
        INTERNAL_ABSOLUTE_PATH = GlobalApplication.instance!!.getFilesDir().getAbsolutePath()
        EXTERNAL_ABSOLUTE_PATH = GlobalApplication.instance!!.getExternalFilesDir(null)!!.getAbsolutePath()
        EXTERNAL_ABSOLUTE_MOVIE_PATH = GlobalApplication.instance!!.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)!!.getAbsolutePath()
        STRSAVEPATH = INTERNAL_ABSOLUTE_PATH
    }
}