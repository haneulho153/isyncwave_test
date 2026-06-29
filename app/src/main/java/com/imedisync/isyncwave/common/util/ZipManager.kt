package com.imedisync.isyncwave.common.util

import android.util.Log
import java.io.*
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class ZipManager {
    fun unzip(_zipFile: String?, _targetLocation: String) {

        //create target location folder if not exist
        dirChecker(_targetLocation)
        try {
            val fin = FileInputStream(_zipFile)
            val zin = ZipInputStream(fin)
            var ze: ZipEntry? = null
            while (zin.nextEntry.also { ze = it } != null) {

                //create dir if required while unzipping
                if (ze!!.isDirectory) {
                    dirChecker(ze!!.name)
                } else {
                    val fout = FileOutputStream(_targetLocation + ze!!.name)
                    var c = zin.read()
                    while (c != -1) {
                        fout.write(c)
                        c = zin.read()
                    }
                    zin.closeEntry()
                    fout.close()
                }
            }
            zin.close()
        } catch (e: Exception) {
            println(e)
        }
    }

    /**
     * 폴더 압축
     * @param inputFolderPath : 압축할 폴더 경로
     * @param outZipPath : 저장될 경로의 파일 이름
     */
    @Throws(Exception::class)
    fun zipFolder(inputFolderPath: String?, outZipPath: String?) {
        // 압축 대상(sourcePath)이 디렉토리나 파일이 아니면 리턴한다.
        val sourceFile = File(inputFolderPath)
        if (!sourceFile.isFile && !sourceFile.isDirectory) {
            throw Exception("압축 대상의 파일을 찾을 수가 없습니다.")
        }
        var fos: FileOutputStream? = null
        var bos: BufferedOutputStream? = null
        var zos: ZipOutputStream? = null
        try {
            fos = FileOutputStream(outZipPath) // FileOutputStream
            bos = BufferedOutputStream(fos) // BufferedStream
            zos = ZipOutputStream(bos) // ZipOutputStream
            zos.setLevel(COMPRESSION_LEVEL) // 압축 레벨 - 최대 압축률은 9, 디폴트 8
            zipEntry(sourceFile, inputFolderPath, zos) // Zip 파일 생성
            zos.finish() // ZipOutputStream finish
        } finally {
            zos?.close()
            bos?.close()
            fos?.close()
        }
    }

    @Throws(Exception::class)
    fun zipEntry(sourceFile: File, sourcePath: String?, zos: ZipOutputStream) {
        // sourceFile 이 디렉토리인 경우 하위 파일 리스트 가져와 재귀호출
        if (sourceFile.isDirectory) {
            if (sourceFile.name.equals(".metadata", ignoreCase = true)) { // .metadata 디렉토리 return
                return
            }
            val fileArray = sourceFile.listFiles() // sourceFile 의 하위 파일 리스트
            for (i in fileArray.indices) {
                zipEntry(fileArray[i], sourcePath, zos) // 재귀 호출
            }
        } else { // sourcehFile 이 디렉토리가 아닌 경우
            var bis: BufferedInputStream? = null
            try {
                val sFilePath = sourceFile.path
                Log.i("aa", sFilePath)
                //String zipEntryName = sFilePath.substring(sourcePath.length() + 1, sFilePath.length());
                val tok = StringTokenizer(sFilePath, "/")
                var tok_len = tok.countTokens()
                var zipEntryName: String? = tok.toString()
                while (tok_len != 0) {
                    tok_len--
                    zipEntryName = tok.nextToken()
                }
                bis = BufferedInputStream(FileInputStream(sourceFile))
                val zentry = ZipEntry(zipEntryName)
                zentry.time = sourceFile.lastModified()
                zos.putNextEntry(zentry)
                val buffer = ByteArray(BUFFER_SIZE)
                var cnt = 0
                while (bis.read(buffer, 0, BUFFER_SIZE).also { cnt = it } != -1) {
                    zos.write(buffer, 0, cnt)
                }
                zos.closeEntry()
            } finally {
                bis?.close()
            }
        }
    }

    private fun dirChecker(dir: String) {
        val f = File(dir)
        if (!f.isDirectory) {
            f.mkdirs()
        }
    }

    companion object {
        private const val BUFFER = 80000
        private const val BUFFER_SIZE = 1024 * 2
        private const val COMPRESSION_LEVEL = 8

        /**
         * 파일 압축
         * @param _files : 압축할 파일 이름 경로 리스트
         * @param zipFileName : 저장될 경로의 파일 이름
         */
        @JvmStatic
        fun zip(_files: Array<String>, zipFileName: String?) {
            try {
                var origin: BufferedInputStream? = null
                val dest = FileOutputStream(zipFileName)
                val out = ZipOutputStream(BufferedOutputStream(
                        dest))
                val data = ByteArray(BUFFER)
                for (i in _files.indices) {
                    Log.v("Compress", "Adding: " + _files[i])
                    val fi = FileInputStream(_files[i])
                    origin = BufferedInputStream(fi, BUFFER)
                    val entry = ZipEntry(_files[i].substring(_files[i].lastIndexOf("/") + 1))
                    out.putNextEntry(entry)
                    var count: Int
                    while (origin.read(data, 0, BUFFER).also { count = it } != -1) {
                        out.write(data, 0, count)
                    }
                    origin.close()
                }
                out.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}