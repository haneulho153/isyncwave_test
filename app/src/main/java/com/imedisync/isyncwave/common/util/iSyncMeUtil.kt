package com.imedisync.isyncwave.common.util

import android.content.Context
import android.util.Log
import com.imedisync.isyncwave.common.Constants
import java.io.FileInputStream
import java.io.IOException
import java.math.BigInteger

object iSyncMeUtil {
    var ONE_SAMPLE_BYTE_COUNT = 56
    @JvmField
    var LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG = "EEG_FOR_OPEN_FILE.txt"
    @JvmField
    var LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG = "EEG_FOR_CLOSE_FILE.txt"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_OPEN_TEST = "EEG_REAL_OPEN_RESULT.txt"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_CLOSE_TEST = "EEG_REAL_CLOSE_RESULT.txt"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_PPG = "PPG_FOR_FILE.txt"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_PPG_TEST = "PPG_REAL_RESULT.txt"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_EDF_TEST = "EDF_RESULT.edf"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_EDF_TEST_EO = "EO.edf"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_EDF_TEST_EC = "EC.edf"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_EDF_TEST_PPG = "PPG.edf"
    @JvmField
    var LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG_ZIP = "EO.zip"
    @JvmField
    var LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_ZIP = "EC.zip"
    @JvmField
    var LOCATE_SAVE_DATA_FOR_PPG_ZIP = "PPG.zip"
    var LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG_PDF = "EEG_FOR_OPEN_FILE.pdf"
    var LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_PDF = "EEG_FOR_CLOSE_FILE.pdf"
    var LOCATE_SAVE_EYE_CLOSE_DATA_FOR_MCI_PDF = "EEG_FOR_MCI_FILE.pdf"
    var LOCATE_SAVE_DATA_FOR_PPG_PDF = "PPG_FOR_FILE.pdf"
    var LOCATE_SAVE_DATA_PDF_ZIP = "PDF_RESULT.pdf"

    @JvmField
    var LOCATE_SAVE_DATA_PDF = "PDF_RESULT"
    var LOCATE_SAVE_DFU_DATA = "ZIP_FILE"

    /**
     * ZScore 값을 RGB 값으로 변환
     *
     * @param mZScoreValue
     * @return
     */
    fun setZScoreToRgbColor(mZScoreValue: Double): String {
        // z-score -3미만 or 3초과 -3 & 3으로 초기화
        var mZScoreValue = mZScoreValue
        if (mZScoreValue < -3) {
            mZScoreValue = -3.0
        } else if (mZScoreValue > 3) {
            mZScoreValue = 3.0
        }

        // z-score [-3.0, -2.0, -1.0, 0.0, 1.0, 2.0, 3.0]
        // RGB color ['#000E62','#0000FF','#00FFFF','#00FF00','#FFFF00','#FF0000','#FF00FF']
        val z_trans: Double
        var colorR = 0.0
        var colorG = 0.0
        var colorB = 0.0
        if (mZScoreValue >= -3 && mZScoreValue < -2) {
            z_trans = mZScoreValue + 3
            colorR = 0.0
            colorG = 0.0549 - 0.0549 * z_trans
            colorB = 0.384 + (1 - 0.384) * z_trans
        } else if (mZScoreValue >= -2 && mZScoreValue < -1) {
            z_trans = mZScoreValue + 2
            colorR = 0.0
            colorG = z_trans
            colorB = 1.0
        }
//        else if (mZScoreValue >= -1 and mZScoreValue.toInt() < 0) {
//            z_trans = mZScoreValue + 1
//            colorR = 0.0
//            colorG = 1.0
//            colorB = 1 - z_trans
//        }
        else if (mZScoreValue >= 0 && mZScoreValue < 1) {
            z_trans = mZScoreValue
            colorR = z_trans
            colorG = 1.0
            colorB = 0.0
        } else if (mZScoreValue >= 1 && mZScoreValue < 2) {
            z_trans = mZScoreValue - 1
            colorR = 1.0
            colorG = 1 - z_trans
            colorB = 0.0
        } else if (mZScoreValue >= 2 && mZScoreValue < 3) {
            z_trans = mZScoreValue - 2
            colorR = 1.0
            colorG = 0.0
            colorB = z_trans
        } else if (mZScoreValue == 3.0) {
            z_trans = mZScoreValue - 3
            colorR = 1.0
            colorG = 0.0
            colorB = 1.0
        }
        var strR = Integer.toHexString(Math.floor(colorR * 255).toInt())
        var strG = Integer.toHexString(Math.floor(colorG * 255).toInt())
        var strB = Integer.toHexString(Math.floor(colorB * 255).toInt())
        if (strR.length <= 1) {
            strR = "0$strR"
        }
        if (strG.length <= 1) {
            strG = "0$strG"
        }
        if (strB.length <= 1) {
            strB = "0$strB"
        }
        return strR + strG + strB
    }

    /**
     * ZScore 값을 Grade 값으로 변환
     *
     * @param mZScoreValue
     * @return
     */
    fun setZxocreToGrade(mZScoreValue: Double): Double {
        // z-score를 입력시 등수를 소수점 2자리까지 출력
        var mZScoreValue = mZScoreValue
        if (mZScoreValue < 0) {
            mZScoreValue = -mZScoreValue
        }
        val z_scaled = mZScoreValue / Math.pow(2.0, 0.5)
        val f1 = 1 + 0.278393 * z_scaled + 0.230389 * Math.pow(z_scaled, 2.0) + 0.000972 * Math.pow(z_scaled, 3.0) + 0.078108 * Math.pow(z_scaled, 4.0)
        val f2 = Math.pow(f1, 4.0)
        val erf = 1 - 1 / f2
        var result = 0.5 * (1 + erf)
        result = (result * 100 - 50) * 2
        return Math.round(result * 100) / 100.0
    }

    /**
     * ZScore 값을 점수값으로 변환
     *
     * @param mZScoreValue
     * @return
     */
    fun setZxocreToScore(mZScoreValue: Double): Double {
        // z-score를 입력시 점수를 소수점 2자리까지 출
        var mZScoreValue = mZScoreValue
        if (mZScoreValue < 0) {
            mZScoreValue = -mZScoreValue
        }
        val z_scaled = Math.pow(2.0, -mZScoreValue) * 100
        return Math.round(z_scaled * 100) / 100.0
    }

    /**
     * Change Byte Data To EEG Real Data For Only Test
     *
     * @param mContext, mFileName
     * @return
     */
    fun changeByteEEGDataToRealEEGData(mContext: Context, mFileName: String) {
        val file = mContext.getFileStreamPath(mFileName)
        val fis: FileInputStream
        try {
            fis = FileInputStream(file)
            val buffer = ByteArray(fis.available())
            fis.read(buffer)
            val readedStr = String(buffer)
            val arr = readedStr.split("\\s+".toRegex()).toTypedArray()
            var count = 0
            var mData: String? = null
            var i = 0
            while (i < arr.size) {
                mData = hexToDec(arr[i + 51] + arr[i + 52] + arr[i + 53]).toString() + " " //01    18  mData += hexToDec(arr[i + 51] + arr[i + 52] + arr[i + 53]).toString() + " ";
                mData += hexToDec(arr[i + 27] + arr[i + 28] + arr[i + 29]).toString() + " " //02    10  mData += hexToDec(arr[i + 27] + arr[i + 28] + arr[i + 29]).toString() + " ";
                mData += hexToDec(arr[i + 54] + arr[i + 55] + arr[i + 56]).toString() + " " //03    19  mData += hexToDec(arr[i + 54] + arr[i + 55] + arr[i + 56]).toString() + " ";
                mData += hexToDec(arr[i] + arr[i + 1] + arr[i + 2]).toString() + " " //04    01  mData = hexToDec(arr[i] + arr[i + 1] + arr[i + 2]).toString() + " ";
                mData += hexToDec(arr[i + 3] + arr[i + 4] + arr[i + 5]).toString() + " " //05    02  mData += hexToDec(arr[i + 3] + arr[i + 4] + arr[i + 5]).toString() + " ";
                mData += hexToDec(arr[i + 6] + arr[i + 7] + arr[i + 8]).toString() + " " //06    03  mData += hexToDec(arr[i + 6] + arr[i + 7] + arr[i + 8]).toString() + " ";
                mData += hexToDec(arr[i + 30] + arr[i + 31] + arr[i + 32]).toString() + " " //07    11  mData += hexToDec(arr[i + 30] + arr[i + 31] + arr[i + 32]).toString() + " ";
                mData += hexToDec(arr[i + 45] + arr[i + 46] + arr[i + 47]).toString() + " " //08    16  mData += hexToDec(arr[i + 45] + arr[i + 46] + arr[i + 47]).toString() + " ";
                mData += hexToDec(arr[i + 39] + arr[i + 40] + arr[i + 41]).toString() + " " //09    14  mData += hexToDec(arr[i + 39] + arr[i + 40] + arr[i + 41]).toString() + " ";
                mData += hexToDec(arr[i + 36] + arr[i + 37] + arr[i + 38]).toString() + " " //10    13  mData += hexToDec(arr[i + 36] + arr[i + 37] + arr[i + 38]).toString() + " ";
                mData += hexToDec(arr[i + 33] + arr[i + 34] + arr[i + 35]).toString() + " " //11    12  mData += hexToDec(arr[i + 33] + arr[i + 34] + arr[i + 35]).toString() + " ";
                mData += hexToDec(arr[i + 18] + arr[i + 19] + arr[i + 20]).toString() + " " //12    07  mData += hexToDec(arr[i + 18] + arr[i + 19] + arr[i + 20]).toString() + " ";
                mData += hexToDec(arr[i + 48] + arr[i + 49] + arr[i + 50]).toString() + " " //13    17  mData += hexToDec(arr[i + 48] + arr[i + 49] + arr[i + 50]).toString() + " ";
                mData += hexToDec(arr[i + 9] + arr[i + 10] + arr[i + 11]).toString() + " " //14    04  mData += hexToDec(arr[i + 9] + arr[i + 10] + arr[i + 11]).toString() + " ";
                mData += hexToDec(arr[i + 12] + arr[i + 13] + arr[i + 14]).toString() + " " //15    05  mData += hexToDec(arr[i + 12] + arr[i + 13] + arr[i + 14]).toString() + " ";
                mData += hexToDec(arr[i + 15] + arr[i + 16] + arr[i + 17]).toString() + " " //16    06  mData += hexToDec(arr[i + 15] + arr[i + 16] + arr[i + 17]).toString() + " ";
                mData += hexToDec(arr[i + 21] + arr[i + 22] + arr[i + 23]).toString() + " " //17    08  mData += hexToDec(arr[i + 21] + arr[i + 22] + arr[i + 23]).toString() + " ";
                mData += hexToDec(arr[i + 42] + arr[i + 43] + arr[i + 44]).toString() + " " //18    15  mData += hexToDec(arr[i + 42] + arr[i + 43] + arr[i + 44]).toString() + " ";
                mData += hexToDec(arr[i + 24] + arr[i + 25] + arr[i + 26]).toString() + " " //19    09  mData += hexToDec(arr[i + 24] + arr[i + 25] + arr[i + 26]).toString() + " ";
                mData += "\n"
                if (mFileName == LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG) {
                    writeEEGDataOpenToFile(mContext, mData)
                } else {
                    writeEEGDataCloseToFile(mContext, mData)
                }
                count++
                i = if (count % 4 == 0) {
                    i + ONE_SAMPLE_BYTE_COUNT + 6
                } else {
                    i + ONE_SAMPLE_BYTE_COUNT
                }
                i++
            }
            //iSyncMeFileCopy(mContext, LOCATE_SAVE_DATA_FOR_TEST);
        } catch (e: IOException) {
            Log.e(FileUtil.TAG, "Fail to Read File" + e.message)
        } catch (ex: ArrayIndexOutOfBoundsException) {
            Log.e(FileUtil.TAG, "array out of bounce:" + ex.message)
        }
    }

    private fun hexToDec(hex: String): Number {
        var hex = hex
        val mReturnValue = 0.0
        hex = hex.toUpperCase()

        // Check if high bit is set.
        val isNegative = hex.startsWith("8") || hex.startsWith("9") ||
                hex.startsWith("A") || hex.startsWith("B") ||
                hex.startsWith("C") || hex.startsWith("D") ||
                hex.startsWith("E") || hex.startsWith("F")
        var temp: BigInteger
        return if (isNegative) {
            // Negative number
            temp = BigInteger(hex, 16)
            val subtrahend = BigInteger.ONE.shiftLeft(hex.length * 4)
            temp = temp.subtract(subtrahend)

            var returnValue = temp.toLong()
            returnValue * (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
        } else {
            // Positive number
            temp = BigInteger(hex, 16)

            var returnValue = temp.toLong()
            returnValue * (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000 / 2496)
        }
    }

    fun changeBytePPGDataToRealPPGData(mContext: Context, mFileName: String?) {
        val file = mContext.getFileStreamPath(mFileName)
        val fis: FileInputStream
        try {
            fis = FileInputStream(file)
            val buffer = ByteArray(fis.available())
            fis.read(buffer)
            val readedStr = String(buffer)
            val arr = readedStr.split("\\s+".toRegex()).toTypedArray()
            val count = 0
            var mData: String? = null
            for (i in arr.indices) {
                //Log.d(TAG,"hexToDecPPG : "+arr[i].toString());
                mData = hexToDecPPG(arr[i]).toString() + " "
                writePPGDataToFile(mContext, mData)
            }
            //iSyncMeFileCopy(mContext, LOCATE_SAVE_DATA_FOR_TEST);
        } catch (e: IOException) {
            Log.e(FileUtil.TAG, "Fail to Read File" + e.message)
        } catch (ex: ArrayIndexOutOfBoundsException) {
            Log.e(FileUtil.TAG, "array out of bounce:" + ex.message)
        }
    }

    fun writeEEGDataOpenToFile(mContext: Context, mData: String) {
        try {
            val fos = mContext.openFileOutput(LOCATE_SAVE_DATA_FOR_OPEN_TEST, Context.MODE_APPEND)
            fos.write(mData.toByteArray())
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d(FileUtil.TAG, "EEG_DATA_SAVE file write fail")
        }
    }

    fun writeEEGDataCloseToFile(mContext: Context, mData: String) {
        try {
            val fos = mContext.openFileOutput(LOCATE_SAVE_DATA_FOR_CLOSE_TEST, Context.MODE_APPEND)
            fos.write(mData.toByteArray())
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d(FileUtil.TAG, "EEG_DATA_SAVE file write fail")
        }
    }

    @JvmStatic
    fun writePPGDataToFile(mContext: Context, mData: String) {
        try {
            val fos = mContext.openFileOutput(LOCATE_SAVE_DATA_FOR_PPG_TEST, Context.MODE_APPEND)
            fos.write(mData.toByteArray())
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
            Log.d(FileUtil.TAG, "EEG_DATA_SAVE file write fail")
        }
    }

    //    public static Number hexToDec(String hex) {
    //        hex = hex.toUpperCase();
    //
    //        // Check if high bit is set.
    //        boolean isNegative =
    //                hex.startsWith("8") || hex.startsWith("9") ||
    //                        hex.startsWith("A") || hex.startsWith("B") ||
    //                        hex.startsWith("C") || hex.startsWith("D") ||
    //                        hex.startsWith("E") || hex.startsWith("F");
    //
    //        BigInteger temp;
    //
    //        if (isNegative) {
    //            // Negative number
    //            temp = new BigInteger(hex, 16);
    //            BigInteger subtrahend = BigInteger.ONE.shiftLeft(hex.length() * 4);
    //            temp = temp.subtract(subtrahend);
    //
    //            return (temp.longValue() * (4.548 / (pow(2, 24) - 1)))*(1000000/2496);
    //
    //        } else {
    //            // Positive number
    //            temp = new BigInteger(hex, 16);
    //
    //            return (temp.longValue() * (4.548 / (pow(2, 24) - 1)))*(1000000/2496);
    //        }
    //    }
    fun hexToDecPPG(hex: String): Number {
        var hex = hex
        hex = hex.toUpperCase()

        // Check if high bit is set.
        val isNegative = hex.startsWith("8") || hex.startsWith("9") ||
                hex.startsWith("A") || hex.startsWith("B") ||
                hex.startsWith("C") || hex.startsWith("D") ||
                hex.startsWith("E") || hex.startsWith("F")
        var temp: BigInteger
        return if (isNegative) {
            // Negative number
            temp = BigInteger(hex, 16)
            val subtrahend = BigInteger.ONE.shiftLeft(hex.length * 4)
            temp = temp.subtract(subtrahend)
            temp
            //return (temp.longValue() * (2.5 / (pow(2, 23) - 1)))*(1000000/2496);
        } else {
            // Positive number
            temp = BigInteger(hex, 16)
            temp
            //return (temp.longValue() * (2.048 / (pow(2, 23) - 1)))*(1000000/2496);
        }
    }

    fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        try {
            var i = 0
            while (i < len) {
                data[i / 2] = ((Character.digit(s[i], 16) shl 4)
                        + Character.digit(s[i + 1], 16)).toByte()
                i += 2
            }
        } catch (e: StringIndexOutOfBoundsException) {
        }
        return data
    }

    fun setPPGDataAve(mPPGData: List<Double>): Double {
        var sum = 0.0
        var ave = 0.0
        if (mPPGData.size > 32) {
            for (i in 16 downTo 1) {
                sum += mPPGData[mPPGData.size - i]
            }
        }
        return sum / 16.also { ave = it.toDouble() }
    }

    fun checkEEGEDFFileExisted(mContext: Context, mUploadType: String, fileECName : String?, fileEOName : String?, filePPGName : String): Boolean {
        var mReturnValue = false
        try {
            val file_close = mContext.getFileStreamPath(fileECName)
            val file_open = mContext.getFileStreamPath(fileEOName)
            val file_ppg = mContext.getFileStreamPath(filePPGName)
            if (mUploadType == "AL") {
                if (file_close.exists() && file_open.exists() && file_ppg.exists()) mReturnValue = true
            } else if (mUploadType == "EO" && file_ppg.exists()) {
                if (file_open.exists()) mReturnValue = true
            } else if (mUploadType == "EC" && file_ppg.exists()) {
                if (file_close.exists()) mReturnValue = true
            }
        } catch (e: NullPointerException) {
        }
        return mReturnValue
    }

    fun checkEEGFileExisted(mContext: Context, mUploadType: String): Boolean {
        var mReturnValue = false
        try {
            val file_close = mContext.getFileStreamPath(LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG)
            val file_open = mContext.getFileStreamPath(LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG)
            val file_ppg = mContext.getFileStreamPath(LOCATE_SAVE_DATA_FOR_PPG)
            if (mUploadType == "AL") {
                if (file_close.exists() && file_open.exists() && file_ppg.exists()) mReturnValue = true
            } else if (mUploadType == "EO" && file_ppg.exists()) {
                if (file_open.exists()) mReturnValue = true
            } else if (mUploadType == "EC" && file_ppg.exists()) {
                if (file_close.exists()) mReturnValue = true
            }
        } catch (e: NullPointerException) {
        }
        return mReturnValue
    }

    @JvmStatic
    fun checkGuideFileExisted(mContext: Context): String? {
        val fileType = if (CommonUtil.userLocale.language == "ko") Constants.KoLang else Constants.EnLang
        val fileName = "guide_$fileType.mp4"
        val mReturnValue = false
        try {
            val fileGuide = mContext.getFileStreamPath(fileName)
            if (fileGuide.exists()) {
                return fileGuide.toString() //mReturnValue = true;
            }
        } catch (e: NullPointerException) {
        }
        return null
    }
}