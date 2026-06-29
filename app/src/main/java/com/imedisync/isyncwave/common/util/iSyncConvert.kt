package com.imedisync.isyncwave.common.util

import android.content.Context
import android.os.Environment
import android.util.Log
import com.github.mikephil.charting.data.Entry
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.measurePatientChartNumber
import com.imedisync.isyncwave.common.util.ZipManager.Companion.zip
import com.imedisync.isyncwave.common.util.edf4j.EDFHeader
import com.imedisync.isyncwave.common.util.edf4j.EDFSignal
import com.imedisync.isyncwave.common.util.edf4j.EDFWriter
import com.imedisync.isyncwave.common.util.iSyncConvert
import com.imedisync.isyncwave.common.util.iSyncMeUtil.writePPGDataToFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.*
import java.math.BigInteger
import java.text.SimpleDateFormat
import java.util.*

class iSyncConvert {
    private var mContext: Context
    private var mOnConvertDoneEvent: OniSynConvertListener? = null
    private var mConvetMode = 0

    //    String savePath = Environment.getExternalStorageDirectory() + File.separator + "temp/";
    var savePath = GlobalApplication.instance!!.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS).toString() + File.separator + "temp/"
    var convertEdfData = Array<DoubleArray>(19, { doubleArrayOf() })
    var convertPPGEdfData = DoubleArray(1)
    val dateTime = CommonUtil.currentDateAndTime

    external fun stringFromJNI(d: String): Array<DoubleArray>

    interface OniSynConvertListener {
        //for EM-Tech
        fun onItemConvertEdfDoneEvent(mode: Int, name: String)
        fun onItemConvertDoneEvent(mode: Int)
        fun onItemConvertFail(mode: Int)
        fun onItemAllDelete()
    }

    constructor(context: Context) {
        mContext = context
    }

    constructor(context: Context, itemConvert: OniSynConvertListener?) {
        mContext = context
        mOnConvertDoneEvent = itemConvert
    }


    fun makeCppEegEdfFile(mUploadType: Int, eegSaveData: MutableList<String>){
        var header = EDFHeader()
        var signal = EDFSignal()
        lateinit var outputFile: File
        lateinit var name: String

        Log.d("makecppEdfFile", "dateTime : " + dateTime)
        if (mUploadType == 11) {  //ALL, EC
            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EC
            outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + name)
        } else if (mUploadType == 12) { // EO
            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EO
            outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + name)
        }

        var eegSaveStringData = ""
        eegSaveStringData = eegSaveData.toString().substring(1)
        eegSaveStringData = eegSaveStringData.replace("]".toRegex(), "")

        var cppData: Array<DoubleArray> = stringFromJNI(eegSaveStringData)

        convertEdfData[0] = cppData[0]
        convertEdfData[1] = cppData[1]
        convertEdfData[2] = cppData[2]
        convertEdfData[3] = cppData[3]
        convertEdfData[4] = cppData[4]
        convertEdfData[5] = cppData[5]
        convertEdfData[6] = cppData[6]
        convertEdfData[7] = cppData[7]
        convertEdfData[8] = cppData[8]
        convertEdfData[9] = cppData[9]
        convertEdfData[10] = cppData[10]
        convertEdfData[11] = cppData[11]
        convertEdfData[12] = cppData[12]
        convertEdfData[13] = cppData[13]
        convertEdfData[14] = cppData[14]
        convertEdfData[15] = cppData[15]
        convertEdfData[16] = cppData[16]
        convertEdfData[17] = cppData[17]
        convertEdfData[18] = cppData[18]
        Log.d("makecppEdfFile", "convertEdfData done")

        signal.digitalValues = convertEdfData

        var fos: FileOutputStream? = null
        fos = FileOutputStream(outputFile)

        header.idCode = "0       "
        header.subjectID = "X X X X"
        header.recordingID = "Startdate " + SimpleDateFormat("dd-MM-yyyy").format(System.currentTimeMillis()).toUpperCase() + " X X X                                                     "
        header.startDate = SimpleDateFormat("dd.MM.yy").format(System.currentTimeMillis())
        header.startTime = SimpleDateFormat("HH.mm.ss").format(System.currentTimeMillis())
        header.bytesInHeader = 5120

        header.formatVersion = "                                            "
        header.numberOfRecords = convertEdfData[0].size/250

        header.durationOfRecords = 1.0
        header.numberOfChannels = 19
        header.channelLabels = arrayOf(
                "Fp1             ", "Fp2             ", "F7              ", "F3              ", "Fz              ", "F4              ",
                "F8              ", "T3              ", "C3              ", "Cz              ", "C4              ", "T4              ",
                "T5              ", "P3              ", "Pz              ", "P4              ", "T6              ", "O1              ",
                "O2              ")

        header.transducerTypes = Array(19, { "                                                                                " })
        header.dimensions = Array(19, { "uV      " })

        var arrayMin = DoubleArray(19)
        var arrayMax = DoubleArray(19)

        for (i in 0..18) {
            if (Math.abs(convertEdfData[i].min()!!) < Math.abs(convertEdfData[i].max()!!)) {
                if (convertEdfData[i].max()!!.toString().length >= 8) {
                    arrayMin[i] = (convertEdfData[i].max()!!.toString().substring(0, 7)).toDouble() * -1
                    arrayMax[i] = (convertEdfData[i].max()!!.toString().substring(0, 8)).toDouble()
                } else {
                    arrayMin[i] = convertEdfData[i].max()!! * -1
                    arrayMax[i] = convertEdfData[i].max()!!
                }

            } else if (Math.abs(convertEdfData[i].min()!!) > Math.abs(convertEdfData[i].max()!!)) {
                var min = Math.abs(convertEdfData[i].min()!!).toString()
                if (min.length >= 8) {
                    arrayMin[i] = (min.substring(0, 7)).toDouble() * -1
                    arrayMax[i] = (min.substring(0, 8)).toDouble()
                } else {
                    arrayMin[i] = convertEdfData[i].min()!!
                    arrayMax[i] = Math.abs(convertEdfData[i].min()!!)
                }
            } else {
                if (Math.abs(convertEdfData[i].min()!!).toString().length >= 8) {
                    arrayMin[i] = (Math.abs(convertEdfData[i].min()!!).toString().substring(0, 7)).toDouble() * -1
                } else
                    arrayMin[i] = convertEdfData[i].min()!!
                if (convertEdfData[i].max()!!.toString().length >= 8)
                    arrayMax[i] = (convertEdfData[i].max()!!.toString().substring(0, 8)).toDouble()
                else
                    arrayMax[i] = convertEdfData[i].max()!!
            }
        }

        header.minInUnits = arrayMin.toTypedArray()
        header.maxInUnits = arrayMax.toTypedArray()

        header.digitalMin = Array(19, { -32768 })
        header.digitalMax = Array(19, { 32767 })
        header.numberOfSamples = Array(19, { 250 })
        header.reserveds = Array(19, { ByteArray(19, { 32 }) })
        header.prefilterings = Array(19, { "                                                                                " })


        EDFWriter.writeIntoOutputStream(header, fos)
        EDFWriter.writeIntoOutputStream(signal, header, fos)

        Log.d("makecppEdfFile", "edf done")
        mOnConvertDoneEvent!!.onItemConvertEdfDoneEvent(mUploadType, name)

    }

    fun makeEdfFile(mUploadType: Int, eegSaveData: MutableList<String>) {
        CoroutineScope(Dispatchers.IO).launch {
            var header = EDFHeader()
            var signal = EDFSignal()
            lateinit var outputFile: File
            lateinit var name: String

            Log.d("makeEdfFile", "dateTime : " + dateTime +"    mUploadType" +mUploadType)

            if (mUploadType == 11) {  //ALL, EC
                name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EC
                outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + name)
            } else if (mUploadType == 12) { // EO
                name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EO
                outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + name)
            }

            signal.digitalValues = convertEDF(eegSaveData, mUploadType)

            var fos: FileOutputStream? = null
            fos = FileOutputStream(outputFile)

            header.idCode = "0       "
            header.subjectID = "X X X X"
            header.recordingID = "Startdate " + SimpleDateFormat("dd-MM-yyyy").format(System.currentTimeMillis()).toUpperCase() + " X X X                                                     "
            header.startDate = SimpleDateFormat("dd.MM.yy").format(System.currentTimeMillis())
            header.startTime = SimpleDateFormat("HH.mm.ss").format(System.currentTimeMillis())
            header.bytesInHeader = 5120

            header.formatVersion = "                                            "
            header.numberOfRecords = (eegSaveData.size / 62.5).toInt()

            header.durationOfRecords = 1.0
            header.numberOfChannels = 19
            header.channelLabels = arrayOf(
                    "Fp1             ", "Fp2             ", "F7              ", "F3              ", "Fz              ", "F4              ",
                    "F8              ", "T3              ", "C3              ", "Cz              ", "C4              ", "T4              ",
                    "T5              ", "P3              ", "Pz              ", "P4              ", "T6              ", "O1              ",
                    "O2              ")

            header.transducerTypes = Array(19, { "                                                                                " })
            header.dimensions = Array(19, { "uV      " })

            var arrayMin = DoubleArray(19)
            var arrayMax = DoubleArray(19)

            for (i in 0..18) {
                if (Math.abs(convertEdfData[i].min()!!) < Math.abs(convertEdfData[i].max()!!)) {
                    if (convertEdfData[i].max()!!.toString().length >= 8) {
                        arrayMin[i] = (convertEdfData[i].max()!!.toString().substring(0, 7)).toDouble() * -1
                        arrayMax[i] = (convertEdfData[i].max()!!.toString().substring(0, 8)).toDouble()
                    } else {
                        arrayMin[i] = convertEdfData[i].max()!! * -1
                        arrayMax[i] = convertEdfData[i].max()!!
                    }

                } else if (Math.abs(convertEdfData[i].min()!!) > Math.abs(convertEdfData[i].max()!!)) {
                    var min = Math.abs(convertEdfData[i].min()!!).toString()
                    if (min.length >= 8) {
                        arrayMin[i] = (min.substring(0, 7)).toDouble() * -1
                        arrayMax[i] = (min.substring(0, 8)).toDouble()
                    } else {
                        arrayMin[i] = convertEdfData[i].min()!!
                        arrayMax[i] = Math.abs(convertEdfData[i].min()!!)
                    }
                } else {
                    if (Math.abs(convertEdfData[i].min()!!).toString().length >= 8) {
                        arrayMin[i] = (Math.abs(convertEdfData[i].min()!!).toString().substring(0, 7)).toDouble() * -1
                    } else
                        arrayMin[i] = convertEdfData[i].min()!!
                    if (convertEdfData[i].max()!!.toString().length >= 8)
                        arrayMax[i] = (convertEdfData[i].max()!!.toString().substring(0, 8)).toDouble()
                    else
                        arrayMax[i] = convertEdfData[i].max()!!
                }
            }


            header.minInUnits = arrayMin.toTypedArray()
            header.maxInUnits = arrayMax.toTypedArray()

            header.digitalMin = Array(19, { -32768 })
            header.digitalMax = Array(19, { 32767 })
            header.numberOfSamples = Array(19, { 250 })
            header.reserveds = Array(19, { ByteArray(19, { 32 }) })
            header.prefilterings = Array(19, { "                                                                                " })

            EDFWriter.writeIntoOutputStream(header, fos)
            EDFWriter.writeIntoOutputStream(signal, header, fos)

            mOnConvertDoneEvent!!.onItemConvertEdfDoneEvent(mUploadType, name)
        }
    }

    fun makePPGEdfFile(mUploadType: Int, ppgSaveData: MutableList<String>) {
        CoroutineScope(Dispatchers.IO).launch {
            var header = EDFHeader()
            var signal = EDFSignal()
            lateinit var outputFile: File
            lateinit var name: String

            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_PPG
            outputFile = File(GlobalApplication.instance!!.filesDir.toString() + "/" + name)

            Log.d("ppgSaveData. size ? ", ppgSaveData.size.toString() + " ");
            signal.digitalValues = convertPPGEDF(ppgSaveData)

            var fos: FileOutputStream? = null
            fos = FileOutputStream(outputFile)

            header.bytesInHeader = 512
            header.channelLabels = arrayOf("ECG             ")
            header.digitalMin = Array(1, { -32768 })
            header.digitalMax = Array(1, { 32767 })
            header.dimensions = Array(1, { "uV      " })
            header.durationOfRecords = 1.0
            header.formatVersion = "                                            "
            header.idCode = "0       "
            header.numberOfChannels = 1
            header.numberOfRecords = (ppgSaveData.size / 125).toInt()
            header.numberOfSamples = Array(1, { 125 })
            header.prefilterings = Array(1, { "                                                                                " })
            header.reserveds = Array(1, { ByteArray(1, { 32 }) })


            header.subjectID = "X X X X"
            header.recordingID = "Startdate " + SimpleDateFormat("dd-MM-yyyy").format(System.currentTimeMillis()).toUpperCase() + " X X X                                                     "
            header.startDate = SimpleDateFormat("dd.MM.yy").format(System.currentTimeMillis())
            header.startTime = SimpleDateFormat("HH.mm.ss").format(System.currentTimeMillis())
            header.transducerTypes = Array(1, { "                                                                                " })


            var arrayMin = DoubleArray(1)
            var arrayMax = DoubleArray(1)

            if (Math.abs(convertPPGEdfData.min()!!) < Math.abs(convertPPGEdfData.max()!!)) {
                if (convertPPGEdfData.max()!!.toString().length >= 8) {
                    arrayMin[0] = (convertPPGEdfData.max()!!.toString().substring(0, 7)).toDouble() * -1
                    arrayMax[0] = (convertPPGEdfData.max()!!.toString().substring(0, 8)).toDouble()
                } else {
                    arrayMin[0] = convertPPGEdfData.max()!! * -1
                    arrayMax[0] = convertPPGEdfData.max()!!
                }

            } else if (Math.abs(convertPPGEdfData.min()!!) > Math.abs(convertPPGEdfData.max()!!)) {
                var min = Math.abs(convertPPGEdfData.min()!!).toString()
                if (min.length >= 8) {
                    arrayMin[0] = (min.substring(0, 7)).toDouble() * -1
                    arrayMax[0] = (min.substring(0, 8)).toDouble()
                } else {
                    arrayMin[0] = convertPPGEdfData.min()!!
                    arrayMax[0] = Math.abs(convertPPGEdfData.min()!!)
                }
            } else {
                if (Math.abs(convertPPGEdfData.min()!!).toString().length >= 8) {
                    arrayMin[0] = (Math.abs(convertPPGEdfData.min()!!).toString().substring(0, 7)).toDouble() * -1
                } else
                    arrayMin[0] = convertPPGEdfData.min()!!
                if (convertPPGEdfData.max()!!.toString().length >= 8)
                    arrayMax[0] = (convertPPGEdfData.max()!!.toString().substring(0, 8)).toDouble()
                else
                    arrayMax[0] = convertPPGEdfData.max()!!
            }

            header.minInUnits = arrayMin.toTypedArray()
            header.maxInUnits = arrayMax.toTypedArray()

            EDFWriter.writeIntoOutputStream(header, fos)
            EDFWriter.writeIntoOutputStream(signal, header, fos)

            mOnConvertDoneEvent!!.onItemConvertEdfDoneEvent(mUploadType, name)
        }
    }


    fun convertPPGEDF(data: MutableList<String>): Array<DoubleArray> {

        convertPPGEdfData = DoubleArray(data.size.toInt(),  { item -> 0.0 })

        Log.d("convertPPGEDF. size ? ", data.size.toString() + " " + convertPPGEdfData.size.toString())
        try {
            for (i in 0 until convertPPGEdfData.size) {
                convertPPGEdfData[i] = convertHexToDec(data[i].toString().trim()).toDouble()
            }
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(0)
        }

        var arr = Array<DoubleArray>(1, { doubleArrayOf() })
        arr[0] = convertPPGEdfData
        return arr
    }


    private fun convertEDF(data: MutableList<String>, mUploadType: Int): Array<DoubleArray> = runBlocking {
        // Logger.d("artcow", "data.raw : [${data.size}], first.sample : [${data.first().first()}]")
        for (size in 0..18) {
            convertEdfData[size] = DoubleArray(data.size.toInt()*4,  { item -> 0.0 })
        }

        var position = 0
        var count = 0
        var dataPosition = 0
        try {
            while (dataPosition < data.size) {
                count = 0
                val arr = data.get(dataPosition).split("\\s+".toRegex()).toTypedArray()
                while (count + 56 < arr.size) {
                    if (position < convertEdfData[0].size) {
                        // jfd
                        convertEdfData[0][position] = String.format("%.5f", convertHexToDec(arr[count + 51] + arr[count + 52] + arr[count + 53])).toDouble()
                        convertEdfData[1][position] = String.format("%.5f", convertHexToDec(arr[count + 27] + arr[count + 28] + arr[count + 29])).toDouble()
                        convertEdfData[2][position] = String.format("%.5f", convertHexToDec(arr[count + 54] + arr[count + 55] + arr[count + 56])).toDouble()
                        convertEdfData[3][position] = String.format("%.5f", convertHexToDec(arr[count + 6] + arr[count + 7] + arr[count + 8])).toDouble()
                        convertEdfData[4][position] = String.format("%.5f", convertHexToDec(arr[count + 3] + arr[count + 4] + arr[count + 5])).toDouble()

                        convertEdfData[5][position] = String.format("%.5f", convertHexToDec(arr[count] + arr[count + 1] + arr[count + 2])).toDouble()
                        convertEdfData[6][position] = String.format("%.5f", convertHexToDec(arr[count + 30] + arr[count + 31] + arr[count + 32])).toDouble()
                        convertEdfData[7][position] = String.format("%.5f", convertHexToDec(arr[count + 45] + arr[count + 46] + arr[count + 47])).toDouble()
                        convertEdfData[8][position] = String.format("%.5f", convertHexToDec(arr[count + 39] + arr[count + 40] + arr[count + 41])).toDouble()
                        convertEdfData[9][position] = String.format("%.5f", convertHexToDec(arr[count + 36] + arr[count + 37] + arr[count + 38])).toDouble()

                        convertEdfData[10][position] = String.format("%.5f", convertHexToDec(arr[count + 33] + arr[count + 34] + arr[count + 35])).toDouble()
                        convertEdfData[11][position] = String.format("%.5f", convertHexToDec(arr[count + 18] + arr[count + 19] + arr[count + 20])).toDouble()
                        convertEdfData[12][position] = String.format("%.5f", convertHexToDec(arr[count + 48] + arr[count + 49] + arr[count + 50])).toDouble()
                        convertEdfData[13][position] = String.format("%.5f", convertHexToDec(arr[count + 15] + arr[count + 16] + arr[count + 17])).toDouble()
                        convertEdfData[14][position] = String.format("%.5f", convertHexToDec(arr[count + 12] + arr[count + 13] + arr[count + 14])).toDouble()

                        convertEdfData[15][position] = String.format("%.5f", convertHexToDec(arr[count + 9] + arr[count + 10] + arr[count + 11])).toDouble()
                        convertEdfData[16][position] = String.format("%.5f", convertHexToDec(arr[count + 21] + arr[count + 22] + arr[count + 23])).toDouble()
                        convertEdfData[17][position] = String.format("%.5f", convertHexToDec(arr[count + 42] + arr[count + 43] + arr[count + 44])).toDouble()
                        convertEdfData[18][position] = String.format("%.5f", convertHexToDec(arr[count + 24] + arr[count + 25] + arr[count + 26])).toDouble()

                        Logger.d("artcow", "0:[${convertEdfData[0][position]}]")
                        Logger.d("artcow", "1:[${convertEdfData[1][position]}]")
                    }
                    count = count + 56
                    count++
                    position++
                }
                dataPosition++
            }
        }catch (e : java.lang.Exception){
            return@runBlocking convertEdfData
        }
        return@runBlocking convertEdfData
    }


    fun convertEEGData(mContext: Context, mFileName: String, mode: Int) {
        mConvetMode = mode
        val file = mContext.getFileStreamPath(mFileName)
        val fis: FileInputStream
        try {
            fis = FileInputStream(file)
            val buffer = ByteArray(fis.available())
            fis.read(buffer)
            val readedStr = String(buffer)
            val arr = readedStr.split("\\s+".toRegex()).toTypedArray()
            var count = 0
            var i = 0
            while (i + 56 < arr.size) {
                var mData = convertHexToDec(arr[i + 51] + arr[i + 52] + arr[i + 53]).toString() + " " //01    18  mData += hexToDec(arr[i + 51] + arr[i + 52] + arr[i + 53]).toString() + " ";
                mData += convertHexToDec(arr[i + 27] + arr[i + 28] + arr[i + 29]).toString() + " " //02    10  mData += hexToDec(arr[i + 27] + arr[i + 28] + arr[i + 29]).toString() + " ";
                mData += convertHexToDec(arr[i + 54] + arr[i + 55] + arr[i + 56]).toString() + " " //03    19  mData += hexToDec(arr[i + 54] + arr[i + 55] + arr[i + 56]).toString() + " ";
                mData += convertHexToDec(arr[i + 6] + arr[i + 7] + arr[i + 8]).toString() + " " //06    03  mData += hexToDec(arr[i + 6] + arr[i + 7] + arr[i + 8]).toString() + " ";
                mData += convertHexToDec(arr[i + 3] + arr[i + 4] + arr[i + 5]).toString() + " " //05    02  mData += hexToDec(arr[i + 3] + arr[i + 4] + arr[i + 5]).toString() + " ";
                mData += convertHexToDec(arr[i] + arr[i + 1] + arr[i + 2]).toString() + " " //04    01  mData = hexToDec(arr[i] + arr[i + 1] + arr[i + 2]).toString() + " ";
                mData += convertHexToDec(arr[i + 30] + arr[i + 31] + arr[i + 32]).toString() + " " //07    11  mData += hexToDec(arr[i + 30] + arr[i + 31] + arr[i + 32]).toString() + " ";
                mData += convertHexToDec(arr[i + 45] + arr[i + 46] + arr[i + 47]).toString() + " " //08    16  mData += hexToDec(arr[i + 45] + arr[i + 46] + arr[i + 47]).toString() + " ";
                mData += convertHexToDec(arr[i + 39] + arr[i + 40] + arr[i + 41]).toString() + " " //09    14  mData += hexToDec(arr[i + 39] + arr[i + 40] + arr[i + 41]).toString() + " ";
                mData += convertHexToDec(arr[i + 36] + arr[i + 37] + arr[i + 38]).toString() + " " //10    13  mData += hexToDec(arr[i + 36] + arr[i + 37] + arr[i + 38]).toString() + " ";
                mData += convertHexToDec(arr[i + 33] + arr[i + 34] + arr[i + 35]).toString() + " " //11    12  mData += hexToDec(arr[i + 33] + arr[i + 34] + arr[i + 35]).toString() + " ";
                mData += convertHexToDec(arr[i + 18] + arr[i + 19] + arr[i + 20]).toString() + " " //12    07  mData += hexToDec(arr[i + 18] + arr[i + 19] + arr[i + 20]).toString() + " ";
                mData += convertHexToDec(arr[i + 48] + arr[i + 49] + arr[i + 50]).toString() + " " //13    17  mData += hexToDec(arr[i + 48] + arr[i + 49] + arr[i + 50]).toString() + " ";
                mData += convertHexToDec(arr[i + 15] + arr[i + 16] + arr[i + 17]).toString() + " " //14    06  mData += hexToDec(arr[i + 9] + arr[i + 10] + arr[i + 11]).toString() + " ";
                mData += convertHexToDec(arr[i + 12] + arr[i + 13] + arr[i + 14]).toString() + " " //15    05  mData += hexToDec(arr[i + 12] + arr[i + 13] + arr[i + 14]).toString() + " ";
                mData += convertHexToDec(arr[i + 9] + arr[i + 10] + arr[i + 11]).toString() + " " //16    04  mData += hexToDec(arr[i + 15] + arr[i + 16] + arr[i + 17]).toString() + " ";
                mData += convertHexToDec(arr[i + 21] + arr[i + 22] + arr[i + 23]).toString() + " " //17    08  mData += hexToDec(arr[i + 21] + arr[i + 22] + arr[i + 23]).toString() + " ";
                mData += convertHexToDec(arr[i + 42] + arr[i + 43] + arr[i + 44]).toString() + " " //18    15  mData += hexToDec(arr[i + 42] + arr[i + 43] + arr[i + 44]).toString() + " ";
                mData += convertHexToDec(arr[i + 24] + arr[i + 25] + arr[i + 26]).toString() + " " //19    09  mData += hexToDec(arr[i + 24] + arr[i + 25] + arr[i + 26]).toString() + " ";
                mData += "\n"
                if (mFileName == iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG) {
                    convertWriteEEGDataOpenToFile(mContext, mData)
                } else {
                    convertWriteEEGDataCloseToFile(mContext, mData)
                }
                count++
                i = if (count % 4 == 0) {
                    i + 56 + 6
                } else {
                    i + 56
                }
                i++
            }
            fis.close()
            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
        } catch (e: IOException) {
            Log.e(TAG, "Fail to Read File" + e.message)
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        } catch (ex: ArrayIndexOutOfBoundsException) {
            Log.e(TAG, "array out of bounce:" + ex.message)
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        }
    }

    fun convertPPGData(mContext: Context, mFileName: String?, mode: Int) {
        mConvetMode = mode
        val file = mContext.getFileStreamPath(mFileName)
        val fis: FileInputStream
        try {
            fis = FileInputStream(file)
            val buffer = ByteArray(fis.available())
            fis.read(buffer)
            val readedStr = String(buffer)
            val arr = readedStr.split("\\s+".toRegex()).toTypedArray()

            var i = 0
            while (i < arr.size - 1) {
                var mData = convertHexToDec(arr[i]).toString() + " "
                mData += "\n"

                writePPGDataToFile(mContext, mData)

                i++
            }
            fis.close()
            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
        } catch (e: IOException) {
            Log.e(TAG, "Fail to Read File" + e.message)
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        } catch (ex: ArrayIndexOutOfBoundsException) {
            Log.e(TAG, "array out of bounce:" + ex.message)
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        }
    }

    fun writePPGLowData(mContext: Context?, mPPGData: List<String?>, mode: Int): String? {
        var name: String? = null
        mConvetMode = mode
        try {
            var mPPG = ""
            mPPG = mPPGData.toString().substring(1)
            mPPG = mPPG.replace("]".toRegex(), "")
            mPPG = mPPG.replace(",".toRegex(), "")
            val fos = GlobalApplication.instance!!.openFileOutput(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG, Context.MODE_APPEND)
            fos.write(mPPG.toByteArray())
            fos.close()

            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG_ZIP
            zip(arrayOf(GlobalApplication.instance!!.filesDir.toString() + "/" + iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG), GlobalApplication.instance!!.filesDir.toString() + "/" + name)

            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        } catch (e: IOException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        }
        return name
    }

    fun writeEEGEOLowData(mContext: Context?, mEEGData: List<String?>, mode: Int): String? {
        var name: String? = null
        mConvetMode = mode
        if (mEEGData.size == 0) {
            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
            return null
        }
        try {
            val fos = GlobalApplication.instance!!.openFileOutput(iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG, Context.MODE_APPEND)
            var mEEG = ""
            mEEG = mEEGData.toString().substring(1)
            mEEG = mEEG.replace("]".toRegex(), "")
            mEEG = mEEG.replace(",\\s".toRegex(), "")
            fos.write(mEEG.toByteArray())
            fos.close()

            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG_ZIP
            zip(arrayOf(GlobalApplication.instance!!.filesDir.toString() + "/" + iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG), GlobalApplication.instance!!.filesDir.toString() + "/" + name)

            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        } catch (e: IOException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        }
        return name
    }

    fun writeEEGECLowData(mContext: Context?, mEEGData: List<String?>, mode: Int): String? {
        var name: String? = null
        mConvetMode = mode
        if (mEEGData.size == 0) {
            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
            return null
        }
        try {
            var mEEG = ""
            mEEG = mEEGData.toString().substring(1)
            mEEG = mEEG.replace("]".toRegex(), "")
            mEEG = mEEG.replace(",\\s".toRegex(), "")
            val fos = GlobalApplication.instance!!.openFileOutput(iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG, Context.MODE_APPEND)
            fos.write(mEEG.toByteArray())
            fos.close()

            name = measurePatientChartNumber + "_" + dateTime + "_" + iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG_ZIP
//            zip(arrayOf(GlobalApplication.instance!!.filesDir.toString() + "/" + iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG), GlobalApplication.instance!!.filesDir.toString() + "/" + name)

            mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        } catch (e: IOException) {
            e.printStackTrace()
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
        }
        return name
    }

    fun convertFileCopy(mContext: Context, mFileName: String?, mode: Int) {
        mConvetMode = mode
        val readFile = mContext.getFileStreamPath(mFileName)
        val fis: FileInputStream
        var fw: FileWriter? = null
        try {
            fis = FileInputStream(readFile)
            val buffer = ByteArray(fis.available())
            fis.read(buffer)
            val readedStr = String(buffer)
            val writeFile = File(mContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), getFileName(readFile.name) + "_" + currentDate + ".txt")
            println("load FILE : " + writeFile.absolutePath)
            fw = FileWriter(writeFile)
            fw.write(readedStr)
        } catch (e: Exception) {
            mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
            e.printStackTrace()
        }
        if (fw != null) {
            // catch Exception here or throw.
            try {
                fw.close()
                mOnConvertDoneEvent!!.onItemConvertDoneEvent(mConvetMode)
            } catch (e: Exception) {
                mOnConvertDoneEvent!!.onItemConvertFail(mConvetMode)
                e.printStackTrace()
            }
        }
    }

    fun deleteECEDFFile() {

        val file_open = mContext.getFileStreamPath(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EC)

        if (file_open.exists()) {
            if (file_open.delete()) Log.i("FileUtils", "EO File Deleted.")
        }
    }
    fun deleteEOEDFFile() {
        val file_open = mContext.getFileStreamPath(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_EO)

        if (file_open.exists()) {
            if (file_open.delete()) Log.i("FileUtils", "EO File Deleted.")
        }
    }
    fun deletePPGEDFFile() {

        val file_ppg = mContext.getFileStreamPath(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST_PPG)

        if (file_ppg.exists()) {
            if (file_ppg.delete()) Log.i("FileUtils", "PPG File Deleted.")
        }
    }

    fun deleteEDFFile() {
        try {
            val data = mContext.filesDir
            Log.d("TEST_FILE_DELETE", "deleteEDFFile:" + data.absolutePath.toString())

            val files = data.listFiles()
            for (i in files.indices) {
                if (files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_EDF_TEST)) {
                    if (files[i].delete()) {
                        println(files[i].name + " 삭제성공" + i + files.size)
                        if (i == files.size - 1) mOnConvertDoneEvent!!.onItemAllDelete()
                    } else {
                        println(files[i].name + " 삭제실패")
                    }
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    fun deletePDFFile() {
        try {
            val data = File(savePath)
            val files = data.listFiles()
            for (i in files.indices) {
                if (files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_PDF)) {
                    if (files[i].delete()) {
                        println(files[i].name + " 삭제성공" + i + files.size)
                        if (i == files.size - 1) mOnConvertDoneEvent!!.onItemAllDelete()
                    } else {
                        println(files[i].name + " 삭제실패")
                    }
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    fun deleteALLFile() {
        try {
            val data = mContext.filesDir
            Log.d("TEST_FILE_DELETE", "TEST_FILE_DELETE:" + data.absolutePath.toString())
            val files = data.listFiles()
            for (i in files.indices) {
                if (files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_EYE_OPEN_DATA_FOR_EEG) || files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_EYE_CLOSE_DATA_FOR_EEG)
                        || files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_OPEN_TEST) || files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_CLOSE_TEST)
                        || files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG) || files[i].name.contains(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_PPG_TEST)) {
                    if (files[i].delete()) {
                        println(files[i].name + " 삭제성공")
                    } else {
                        println(files[i].name + " 삭제실패")
                    }
                }
            }
        } catch (e: NullPointerException) {
        }
    }

    companion object {
        private val TAG = iSyncConvert::class.java.simpleName
        fun convertHexToDec(hex: String): Number {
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

                //return (temp.longValue() * (2.5 / (pow(2, 23) - 1)))*(1000000/2496);   //1248
                var returnValue = temp.toLong()
                returnValue * (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000.0 / 2496)
            } else {
                // Positive number
                temp = BigInteger(hex, 16)

                //return (temp.longValue() * (2.048 / (pow(2, 23) - 1)))*(1000000/2496);   //1248
                var returnValue = temp.toLong()
                returnValue * (4.548 / (Math.pow(2.0, 23.0) - 1)) * (1000000.0 / 2496)
            }
        }

        fun converHexToDecPPG(hex: String): Number {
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

        private fun convertWriteEEGDataOpenToFile(mContext: Context, mData: String) {
            try {
                val fos = mContext.openFileOutput(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_OPEN_TEST, Context.MODE_APPEND)
                fos.write(mData.toByteArray())
                fos.close()
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d(TAG, "EEG_DATA_SAVE open file write fail")
            }
        }

        private fun convertWriteEEGDataCloseToFile(mContext: Context, mData: String) {
            try {
                val fos = mContext.openFileOutput(iSyncMeUtil.LOCATE_SAVE_DATA_FOR_CLOSE_TEST, Context.MODE_APPEND)
                fos.write(mData.toByteArray())
                fos.close()
            } catch (e: Exception) {
                e.printStackTrace()
                Log.d(TAG, "EEG_DATA_SAVE close file write fail")
            }
        }

        val currentDate: String
            get() {
                val currentTime = Calendar.getInstance().time
                return currentTime.toString()
            }

        fun setLoadPPGDataAve(mPPGData: Array<String>, mIndex: Int): Double {
            var sum = 0.0
            for (i in mIndex - 17 until mIndex - 1) {
                val mData = mPPGData[i].toDouble()
                sum += mData
            }
            return sum / 16
        }

        fun getFileName(fileStr: String): String {
            val Idx = fileStr.lastIndexOf(".")
            return fileStr.substring(0, Idx)
        }

        fun remove60HzNoise(cut_off_freq: Double, input_data: ArrayList<Double>): Double {  //cut_off_freq : 60hz noise
            val a1: Double
            val b0: Double
            val b1: Double
            val w0: Double
            //M_PI = 3.14          w0 = 2 * M_PI * cut_off_freq;  //3.14
            //ppg_sampling_rate = 250hz     a1 = (w0 - 2 * ppg_sampling_rate)/(2 * ppg_sampling_rate + w0); //250hz
            w0 = 2 * 3.14 * cut_off_freq
            a1 = (w0 - 2 * 250) / (2 * 250 + w0) //250hz
            b0 = w0 / (2 * 250 + w0)
            b1 = b0
            val LPF_data = ArrayList<Double>(input_data.size)
            LPF_data.add(0, input_data[0])
            return b0 * input_data[1] + b1 * input_data[0] - a1 * LPF_data[0]
        }

        fun remove60HzNoiseEntry(cut_off_freq: Double, input_data: ArrayList<Entry>): ArrayList<Entry> {  //cut_off_freq : 60hz noise
            val a1: Double
            val b0: Double
            val b1: Double
            val w0: Double
            //M_PI = 3.14          w0 = 2 * M_PI * cut_off_freq;  //3.14
            //ppg_sampling_rate = 250hz     a1 = (w0 - 2 * ppg_sampling_rate)/(2 * ppg_sampling_rate + w0); //250hz
            w0 = 2 * 3.14 * cut_off_freq
            a1 = (w0 - 2 * 250) / (2 * 250 + w0) //250hz
            b0 = w0 / (2 * 250 + w0)
            b1 = b0
            val LPF_data = ArrayList<Entry>(input_data.size)
            LPF_data.add(Entry(0F, input_data[0].y))
            for (i in 1 until input_data.size) {
                LPF_data.add(Entry(i.toFloat(), (b0 * input_data[i].y + b1 * input_data[i - 1].y - a1 * LPF_data[i - 1].y).toFloat()))
            }
            return LPF_data
        }
    }
}