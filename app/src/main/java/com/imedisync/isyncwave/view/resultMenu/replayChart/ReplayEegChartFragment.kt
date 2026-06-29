package com.imedisync.isyncwave.view.resultMenu.replayChart

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.telephony.TelephonyManager
import android.util.Log
import android.view.*
import android.view.GestureDetector.SimpleOnGestureListener
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.ListPopupView
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.*
import com.imedisync.isyncwave.common.util.edf4j.EDFParser
import com.imedisync.isyncwave.common.util.edf4j.EDFParserException
import com.imedisync.isyncwave.common.util.edf4j.EDFParserResult
import com.imedisync.isyncwave.databinding.FragmentReplayEegChartBinding
import com.imedisync.isyncwave.model.result.EdfDownloadModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import java.io.*
import java.net.URL
import java.nio.file.Files
import java.nio.file.Paths
import java.text.SimpleDateFormat
import java.util.*

class ReplayEegChartFragment : BaseFragment(), ReplayEEGChartContract.View, ConnectActivity.onKeyBackPressedListener, ImageDownload.FileDownLoad {
    var binding: FragmentReplayEegChartBinding? = null
    private var EOList: ArrayList<ArrayList<Entry>>? = null
    private var ECList: ArrayList<ArrayList<Entry>>? = null
    private var filterList: ArrayList<ArrayList<Entry>>? = null
    private val mEEGChartList = arrayOfNulls<LineChart>(19)
    private val ppgData = ArrayList<Entry>()
    private var mPPGChart: LineChart? = null
    private val mEEG_Timer = Timer()
    private val mPPG_Timer = Timer()
    private var mIsPause = true
    private var mIsPPGMode = false
    private var country = "kr"
    var fis: FileInputStream? = null
    var inputReader: InputStreamReader? = null
    var mEEGReader: BufferedReader? = null
    var ECfis: FileInputStream? = null
    var ECinputReader: InputStreamReader? = null
    var ECmEEGReader: BufferedReader? = null
    var PPGfis: FileInputStream? = null
    var PPGinputReader: InputStreamReader? = null
    var mPPGReader: BufferedReader? = null
    var mWaitingDialog: AlertDialog? = null
    var widthMaxValue_PPG = 738
    var widthMaxValue_EEG = 1250
    private var eegMeasureCountDownTimer: CountDownTimer? = null
    private var listPopupWindow: ListPopupView? = null
    var dataCount = 0
    var totalTime = 0
    private lateinit var selectState: Array<String?>
    private var state = 0 //0:"ALL" 1:"EO" 2:"EC"
    private val graphScale = 100
    private var txtMode = false
    private val edfMode = true
    var timer: Timer? = null
    private var isTimer = false
    var presenter: ReplayEEGChartContract.Presenter? = null
    private var mode: Mode? = null
    private var convert: iSyncConvert? = null

    private enum class Mode {
        EC, EC_CAR, EO, EO_CAR, PPG
    }

    private var patientName: String? = null
    private var measureDate: String? = null
    private var mGestureDetector: GestureDetector? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST ReplayEegChartFragment onCreateView:")
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_replay_eeg_chart, container, false)
        binding!!.setFragment(this)
        //        CommonUtil.statusbarVisibility(getContext(), false);
        CommonUtil.changeSystemTitleTranslucent(context, requireActivity())
        init()
        return binding!!.getRoot()
    }

    fun init() {
        val tm = requireContext().getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        country = tm.networkCountryIso
        presenter = ReplayEEGChartPresenter(requireContext(), this)
        convert = iSyncConvert(requireContext())
        mWaitingDialog = NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_upload_popup, null)).show(false)
        txtMode = requireArguments().getBoolean("EEG_TEXT_MODE", false)
        mEEGChartList[0] = binding!!.chart1
        mEEGChartList[1] = binding!!.chart2
        mEEGChartList[2] = binding!!.chart3
        mEEGChartList[3] = binding!!.chart4
        mEEGChartList[4] = binding!!.chart5
        mEEGChartList[5] = binding!!.chart6
        mEEGChartList[6] = binding!!.chart7
        mEEGChartList[7] = binding!!.chart8
        mEEGChartList[8] = binding!!.chart9
        mEEGChartList[9] = binding!!.chart10
        mEEGChartList[10] = binding!!.chart11
        mEEGChartList[11] = binding!!.chart12
        mEEGChartList[12] = binding!!.chart13
        mEEGChartList[13] = binding!!.chart14
        mEEGChartList[14] = binding!!.chart15
        mEEGChartList[15] = binding!!.chart16
        mEEGChartList[16] = binding!!.chart17
        mEEGChartList[17] = binding!!.chart18
        mEEGChartList[18] = binding!!.chart19
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart1, binding!!.chart1Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart2, binding!!.chart2Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart3, binding!!.chart3Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart4, binding!!.chart4Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart5, binding!!.chart5Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart6, binding!!.chart6Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart7, binding!!.chart7Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart8, binding!!.chart8Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart9, binding!!.chart9Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart10, binding!!.chart10Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart11, binding!!.chart11Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart12, binding!!.chart12Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart13, binding!!.chart13Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart14, binding!!.chart14Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart15, binding!!.chart15Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart16, binding!!.chart16Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart17, binding!!.chart17Text)
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart18, binding!!.chart18Text)
        for (i in mEEGChartList.indices) {
            setLineChartValue(mEEGChartList[i])
        }
        mPPGChart = binding!!.ppgChart
        setLineChartValue(mPPGChart)
        Handler().post {
            if (txtMode) {
                val currentTime = Calendar.getInstance().time
                val date_text = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentTime)
                binding!!.monitoringDate.text = date_text
                binding!!.monitoringName.text = SharedPreferencesUtil.measurePatientName
                val EOfiles = File(requireContext().filesDir, "EEG_REAL_OPEN_RESULT.txt")
                val ECfiles = File(requireContext().filesDir, "EEG_REAL_CLOSE_RESULT.txt")

//                    if (EOfiles.exists() && ECfiles.exists()) {
//                        state = 0;
//                        binding.stateTextView.setText(getString(R.string.select_eo_eeg_chart));
//                    } else if (EOfiles.exists()) {
//                        state = 1;
//                        binding.stateTextView.setText(getString(R.string.select_eo_eeg_chart));
//                    } else
                if (ECfiles.exists()) {
                    binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
                    state = 2
                }
                setPopupList()
                //                    loadPPGFile();
                if (state == 0) {
                    mode = Mode.EO
                    loadECFile()
                    loadEOFile()
                } else if (state == 1) {
                    mode = Mode.EO
                    loadEOFile()
                } else if (state == 2) {
                    mode = Mode.EC
                    loadECFile()
                }
            } else {
                measureDate = requireArguments().getString(Constants.MEASURE_DATE)
                patientName = requireArguments().getString(Constants.PATIENT_NAME)
                binding!!.monitoringDate.text = CommonUtil.changeLocalDate(measureDate, "yyyy-MM-dd")
                binding!!.monitoringName.text = patientName
                presenter!!.requestEdfDownload("EEG", requireArguments().getInt(Constants.EXTRAS_PATIENT_CARE_ID))
                mode = Mode.EC
                state = 2
                binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
                setPopupList()
                //                    setPPGFile();
            }
        }
        binding!!.checkCar.setOnCheckedChangeListener { compoundButton, b ->
            if (b) {
                for (chartSize in filterList!!.indices) {
                    filterList!![chartSize].clear()
                }
                setCarFilter()
            } else {
                if (binding!!.stateTextView.text == getString(R.string.select_ec_eeg_chart)) {
                    mode = Mode.EC
                    mIsPPGMode = false
                    setECChart()
                    binding!!.eegDragLayout.visibility = View.VISIBLE
                    binding!!.ppgLayout.visibility = View.GONE
                }
            }
        }
        mGestureDetector = GestureDetector(context, object : SimpleOnGestureListener() {
            override fun onScroll(e1: MotionEvent, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
                if (distanceX > 0 && distanceX > 15) binding!!.seekBar.progress = binding!!.seekBar.progress + 1 else if (distanceX < 0 && distanceX < -15) binding!!.seekBar.progress = binding!!.seekBar.progress - 1
                return true
            }
        })
        binding!!.eegChartLayout.setOnTouchListener { view, event ->
            if (mGestureDetector!!.onTouchEvent(event)) {
                true
            } else true
        }
    }

    private fun setPopupList() {
        if (state == 0) {
            selectState = arrayOfNulls(2)
            selectState[0] = getString(R.string.select_eo_eeg_chart)
            selectState[1] = getString(R.string.select_ec_eeg_chart)
            //            selectState[2] = getString(R.string.select_ppg_eeg_chart);
        } else if (state == 1) {
            selectState = arrayOfNulls(1)
            selectState[0] = getString(R.string.select_eo_eeg_chart)
            //            selectState[1] = getString(R.string.select_ppg_eeg_chart);
        } else {
            selectState = arrayOfNulls(1)
            selectState[0] = getString(R.string.select_ec_eeg_chart)
            //            selectState[1] = getString(R.string.select_ppg_eeg_chart);
        }
        listPopupWindow = ListPopupView(requireContext(), activity)
        listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 140f).toInt()
        listPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 100f).toInt()
        listPopupWindow!!.anchorView = binding!!.selectGraphState
        listPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-5f, requireContext())
        listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.select_square_monitoring_state))
        listPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_monitoring_dropdown_text, selectState))
        listPopupWindow!!.isModal = true
        listPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
            binding!!.stateTextView.text = selectState[i].toString()
            listPopupWindow!!.dismiss()
            if (eegMeasureCountDownTimer != null || mIsPause == false) eegMeasureCountDownTimer!!.cancel()
            binding!!.startButton.visibility = View.VISIBLE
            binding!!.playButton.visibility = View.GONE
            binding!!.pauseButton.visibility = View.GONE
            mIsPause = true
            if (binding!!.stateTextView.text == getString(R.string.select_eo_eeg_chart)) {
                mode = Mode.EO
                mIsPPGMode = false
                setEOChart()
                binding!!.eegDragLayout.visibility = View.VISIBLE
                binding!!.ppgLayout.visibility = View.GONE
            } else if (binding!!.stateTextView.text == getString(R.string.select_ec_eeg_chart)) {
                mode = Mode.EC
                mIsPPGMode = false
                setECChart()
                binding!!.eegDragLayout.visibility = View.VISIBLE
                binding!!.ppgLayout.visibility = View.GONE
            } else {
                mode = Mode.PPG
                mIsPPGMode = true
                setPPGChart()
                binding!!.eegDragLayout.visibility = View.GONE
                binding!!.ppgLayout.visibility = View.VISIBLE
            }
        }
    }

    fun selectState(view: View?) {
        if (listPopupWindow != null) listPopupWindow!!.show()
    }

    fun setPPGSeekBar(chart: ArrayList<Entry>) {
        val minutes = chart.size / 7500
        val seconds = (chart.size - minutes * 7500) / 125
        totalTime = minutes * 60 + seconds
        binding!!.seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                binding!!.ppgChart.moveViewToX(chart.size * progress / totalTime.toFloat())
                dataCount = chart.size * progress / totalTime
                val minutes = progress / 60
                val seconds = progress % 60
                val newtime = "$minutes:$seconds"
                getCountTime(newtime, minutes, seconds)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}
            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
        binding!!.seekBar.max = totalTime
        binding!!.seekBar.progress = 0
    }

    fun setSeekBar(chart: ArrayList<Entry>) {
        val minutes = chart.size / 15000
        val seconds = (chart.size - minutes * 15000) / 250
        totalTime = minutes * 60 + seconds
        binding!!.seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (mIsPause) {
                    for (i in mEEGChartList.indices) mEEGChartList[i]!!.moveViewToX(chart.size * progress / totalTime.toFloat())
                    dataCount = chart.size * progress / totalTime
                } else {
                    if (!isTimer) {
                        isTimer = true
                        val timerTask: TimerTask = object : TimerTask() {
                            override fun run() {
                                for (i in mEEGChartList.indices) {
                                    mEEGChartList[i]!!.moveViewToX(dataCount + 50.toFloat())
                                }
                                dataCount = dataCount + 50
                            }
                        }
                        timer = Timer()
                        timer!!.schedule(timerTask, 0, 200)
                    }
                }
                val minutes = progress / 60
                val seconds = progress % 60
                val newtime = "$minutes:$seconds"
                getCountTime(newtime, minutes, seconds)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                if (!mIsPause) {
                    mIsPause = true
                    eegMeasureCountDownTimer!!.cancel()
                }
                if (isTimer) {
                    isTimer = false
                    timer!!.cancel()
                }
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                if (binding!!.pauseButton.visibility == View.VISIBLE) { //재생 상태일 때
                    mIsPause = false
                    DrawEEGMeasureTime(binding!!.seekBar.progress.toLong())
                }
            }
        })
        binding!!.seekBar.max = totalTime
        binding!!.seekBar.progress = 0
    }

    private fun DrawEEGMeasureTime(mTimeSet: Long) {
        eegMeasureCountDownTimer = object : CountDownTimer((totalTime * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding!!.seekBar.progress = binding!!.seekBar.progress + 1
                if (binding!!.seekBar.progress == totalTime) {
                    stopTimer()
                    eegMeasureCountDownTimer!!.cancel()
                    eegMeasureCountDownTimer!!.onFinish()
                }
            }

            override fun onFinish() {
                mIsPause = true
                stopTimer()
                binding!!.pauseButton.visibility = View.GONE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.VISIBLE
            }
        }
        eegMeasureCountDownTimer!!.start()
    }

    private fun getCountTime(newTime: String, minutes: Int, seconds: Int) {
        if (newTime == "0:0") {
            binding!!.countText.text = "00:00"
        } else if (minutes.toString().length == 1 && seconds.toString().length == 1) {
            binding!!.countText.text = "$minutes:0$seconds"
        } else if (minutes.toString().length == 1) {
            binding!!.countText.text = "$minutes:$seconds"
        } else if (seconds.toString().length == 1) {
            binding!!.countText.text = "$minutes:0$seconds"
        } else {
            binding!!.countText.text = "$minutes:$seconds"
        }
    }

    private fun loadEDF(file: File) {
        var `in`: BufferedInputStream? = null
        var result: EDFParserResult? = null
        setECList()
        setFilterList()
        try {
            `in` = BufferedInputStream(FileInputStream(file))
            result = EDFParser.parseEDF(`in`)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            mWaitingDialog!!.dismiss()
            CommonUtil.setErrorMessageDialog(context, getString(R.string.move_eeg_chart_button), getString(R.string.error_file_not_found))
            return
        } catch (e: EDFParserException) {
            e.printStackTrace()
        }
        val data = result!!.signal!!.valuesInUnits
        for (chartSize in ECList!!.indices) {
            for (j in 0 until result.signal!!.valuesInUnits!![chartSize].size) {
                ECList!![chartSize].add(Entry(ECList!![chartSize].size.toFloat(), data!![chartSize][j].toFloat()))
            }
        }
        for (chartSize in ECList!!.indices) {
            ECList!![chartSize] = notch(ECList!![chartSize])
            addEntry(mEEGChartList[chartSize], ECList!![chartSize])
        }
        Log.d("ECList.size", ECList!!.size.toString() + "   ")
        setSeekBar(ECList!![0])
        try {
            `in`!!.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        Handler().post({ convert!!.deleteEDFFile() })
    }

    private fun loadEDF_EO_File(fileName: String) {
        var result: EDFParserResult? = null
        var `in`: BufferedInputStream? = null
        setEOList()
        setFilterList()
        try {
            `in` = BufferedInputStream(URL(fileName).openStream())
            val path = Paths.get(requireContext().getFileStreamPath("EDF_RESULT.edf").toString())
            Files.copy(`in`, path)
            `in`.close()
            val writeFile = requireContext().getFileStreamPath("EDF_RESULT.edf")
            `in` = BufferedInputStream(FileInputStream(writeFile))
            result = EDFParser.parseEDF(`in`)
        } catch (e: EDFParserException) {
            e.printStackTrace()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        val data = result!!.signal!!.valuesInUnits
        for (chartSize in EOList!!.indices) {
            for (j in 0 until result.signal!!.valuesInUnits!![chartSize].size) {
                EOList!![chartSize].add(Entry(EOList!![chartSize].size.toFloat(), data!![chartSize][j].toFloat()))
            }
        }
        for (chartSize in EOList!!.indices) {
            EOList!![chartSize] = notch(EOList!![chartSize])
            addEntry(mEEGChartList[chartSize], EOList!![chartSize])
        }
        Log.d("EOList.size", EOList!!.size.toString() + "   ")
        setSeekBar(EOList!![0])
        try {
            `in`!!.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        Handler().post { convert!!.deleteEDFFile() }
    }

    private fun notch(sampleData: ArrayList<Entry>): ArrayList<Entry> {
        val ACoef: FloatArray
        val BCoef: FloatArray
        if (country == "jp") {
            ACoef = floatArrayOf(0.84131.toFloat(), (-0.21298).toFloat(), 1.69610.toFloat(), (-0.21298).toFloat(), 0.84131.toFloat())
            BCoef = floatArrayOf(1.0000.toFloat(), (-0.23084).toFloat(), 1.66087.toFloat(), (-0.19298).toFloat(), 0.70089.toFloat())
        } else if (country == "kr" || country == "en" || country == "ca" || country == "ph" || country == "sa") {    //60Hz
            ACoef = floatArrayOf(0.84131.toFloat(), (-0.21298).toFloat(), 1.69610.toFloat(), (-0.21298).toFloat(), 0.84131.toFloat())
            BCoef = floatArrayOf(1.0000.toFloat(), (-0.23084).toFloat(), 1.66087.toFloat(), (-0.19298).toFloat(), 0.70089.toFloat())
        } else {     //50Hz
            ACoef = floatArrayOf(0.82294.toFloat(), (-1.02530).toFloat(), 1.96524.toFloat(), (-1.02530).toFloat(), 0.82294.toFloat())
            BCoef = floatArrayOf(1.0000.toFloat(), (-1.13608).toFloat(), 1.97230.toFloat(), (-0.94976).toFloat(), 0.70089.toFloat())
        }
        val x = FloatArray(4)
        val y = FloatArray(4)
        val sampleIir = ArrayList<Entry>()
        for (i in sampleData.indices) {
            val notchNum = ACoef[0] * sampleData[i].y + ACoef[1] * x[0] + ACoef[2] * x[1] + ACoef[3] * x[2] + ACoef[4] * x[3] - BCoef[1] * y[0] - BCoef[2] * y[1] - BCoef[3] * y[2] - BCoef[4] * y[3]
            sampleIir.add(Entry(sampleIir.size.toFloat(), notchNum))
            x[3] = x[2]
            x[2] = x[1]
            x[1] = x[0]
            x[0] = sampleData[i].y
            y[3] = y[2]
            y[2] = y[1]
            y[1] = y[0]
            y[0] = notchNum
        }
        return sampleIir
    }

    fun loadEOFile() {
        try {
            fis = requireContext().openFileInput("EEG_REAL_OPEN_RESULT.txt")
            inputReader = InputStreamReader(fis)
            mEEGReader = BufferedReader(inputReader)
            setEEGFile(mEEGReader!!)
            fis!!.close()
            inputReader!!.close()
        } catch (e: IOException) {
            Log.d("eegEO 파일 읽어오기 실패:", e.message!!)
        }
    }

    fun loadECFile() {
        try {
            ECfis = requireContext().openFileInput("EEG_REAL_CLOSE_RESULT.txt")
            ECinputReader = InputStreamReader(ECfis)
            ECmEEGReader = BufferedReader(ECinputReader)
            setECEEGFile(ECmEEGReader!!)
            ECfis!!.close()
            ECinputReader!!.close()
        } catch (e: IOException) {
            Log.d("eegEC 파일 읽어오기 실패:", e.message!!)
        }
    }

    private fun setEEGFile(reader: BufferedReader) {
        try {
            var line: String
            while (reader.readLine().also { line = it } != null) {
                val RowData = line.split("\\s".toRegex()).toTypedArray()
                for (chartSize in EOList!!.indices) {
                    EOList!![chartSize].add(Entry(EOList!![chartSize].size.toFloat(), RowData[chartSize].toFloat()))
                }
            }
            setEOChart()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun setECEEGFile(reader: BufferedReader) {
        try {
            setECList()
            setFilterList()
            var line: String
            while (reader.readLine().also { line = it } != null) {
//                Log.d("code", line + "");
                val RowData = line.split("\\s".toRegex()).toTypedArray()
                for (chartSize in ECList!!.indices) {
                    ECList!![chartSize].add(Entry(ECList!![chartSize].size.toFloat(), RowData[chartSize].toFloat()))
                }
            }
            for (chartSize in ECList!!.indices) {
                ECList!![chartSize] = notch(ECList!![chartSize])
            }
            setECChart()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun setPPGFile() {
        val writeFile = requireContext().getFileStreamPath("PPG_REAL_RESULT.edf")
        var result: EDFParserResult? = null
        try {
            val `is`: InputStream = BufferedInputStream(FileInputStream(writeFile))
            result = EDFParser.parseEDF(`is`)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: EDFParserException) {
            e.printStackTrace()
        }
        val data = result!!.signal!!.valuesInUnits
        for (j in 0 until result.signal!!.valuesInUnits!![0].size) {
            ppgData.add(Entry(ppgData.size.toFloat(), data!![0][j].toFloat()))
        }
        addEntry(mPPGChart, ppgData)
        setPPGSeekBar(ppgData)
    }

    private fun setECChart() {
        Handler().post {
            if (mode == Mode.EC) {
                for (chartSize in ECList!!.indices) {
                    addEntry(mEEGChartList[chartSize], ECList!![chartSize])
                }
            } else if (mode == Mode.EC_CAR) {
                for (chartSize in filterList!!.indices) {
                    addEntry(mEEGChartList[chartSize], filterList!![chartSize])
                }
            }
        }
        setSeekBar(ECList!![0])
        Handler().postDelayed({ mWaitingDialog!!.hide() }, 500)
    }

    private fun setEOChart() {
        Handler().post{
            for (chartSize in EOList!!.indices) {
                addEntry(mEEGChartList[chartSize], EOList!!.set(chartSize, notch(EOList!![chartSize])))
            }
        }
        setSeekBar(EOList!![0])
    }

    private fun setPPGChart() {
        setPPGSeekBar(ppgData)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!mIsPause) eegMeasureCountDownTimer!!.cancel()
        stopTimer()
        if (mWaitingDialog != null) {
            mWaitingDialog!!.dismiss()
            mWaitingDialog = null
        }
    }

    private fun setLineChartValue(mChart: LineChart?) {
        // no desøcription text
        mChart!!.description.isEnabled = false
        // enable / disable grid background
        mChart.setDrawGridBackground(false)
        // enable touch gestures
        mChart.setTouchEnabled(false)
        // enable scaling and dragging
        mChart.isDragEnabled = false
        mChart.setScaleEnabled(false)

        // if disabled, scaling can be done on x- and y-axis separately
        mChart.setPinchZoom(false)
        // set custom chart offsets (automatic offset calculation is hereby disabled)
        mChart.setViewPortOffsets(0f, 0f, 10f, 0f)

        // add data
        val l = mChart.legend
        l.isEnabled = false
        mChart.axisLeft.isEnabled = false
        mChart.axisRight.isEnabled = false
        mChart.xAxis.setDrawAxisLine(false)
        mChart.xAxis.isGranularityEnabled = true
        mChart.xAxis.granularity = 250f
        mChart.xAxis.setDrawGridLines(true)
        mChart.xAxis.textColor = ContextCompat.getColor(requireContext(), R.color.black) // X축 텍스트컬러설정
        mChart.xAxis.gridColor = ContextCompat.getColor(requireContext(), R.color.scan_list_title_color) // X축 줄의 컬러 설정
        mChart.setNoDataText("")
        if (mChart.id == R.id.ppgChart) {
            mChart.axisLeft.axisMaximum = 15f
            mChart.axisLeft.axisMinimum = -15f
            mChart.axisLeft.isInverted = true
            mChart.xAxis.isGranularityEnabled = true
            mChart.xAxis.granularity = 125f
        }
        if (mChart.id == R.id.chart19) {
            mChart.axisLeft.axisMaximum = graphScale * 2.toFloat()
            mChart.axisLeft.axisMinimum = -graphScale / 2.toFloat()
            mChart.xAxis.position = XAxis.XAxisPosition.BOTTOM_INSIDE
            mChart.xAxis.textSize = 12f

//            mChart.setViewPortOffsets(0, 0, 10, CommonUtil.dpToPx(getContext(), 15));
            mChart.xAxis.isEnabled = true
            mChart.xAxis.granularity = 250f
            mChart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return Integer.toString(value.toInt() / 250)
                }
            }
        } else {
            mChart.axisLeft.axisMaximum = graphScale.toFloat()
            mChart.axisLeft.axisMinimum = -graphScale.toFloat()
        }
    }

    private fun addEntry(mChart: LineChart?, num: ArrayList<Entry>) {
        val l = mChart!!.legend
        l.isEnabled = false
        val set1: LineDataSet
        set1 = createLineChart(num)
        val dataSets = ArrayList<ILineDataSet>()
        dataSets.add(set1)
        //        set1.setColor(Color.BLACK);
//        set1.setLineWidth(0.5f);
        set1.mode = LineDataSet.Mode.HORIZONTAL_BEZIER
        val data = LineData(dataSets)
        mChart.data = data
        if (mChart.id == R.id.ppgChart) {
            mChart.setVisibleXRangeMaximum(widthMaxValue_PPG.toFloat())
            mChart.setMaxVisibleValueCount(widthMaxValue_PPG)
        } else {
            mChart.setVisibleXRangeMaximum(widthMaxValue_EEG.toFloat())
            mChart.setMaxVisibleValueCount(widthMaxValue_EEG)
            mChart.setPinchZoom(false)
            mChart.setVisibleXRange(0f, widthMaxValue_EEG.toFloat())
        }
        Log.d("addEntry eeg size : ", num.size.toString() + "  ")
        data.notifyDataChanged()
        mChart.notifyDataSetChanged()
        mChart.invalidate()
        mWaitingDialog!!.dismiss()
    }

    fun setCarFilter() {
        Handler().postDelayed({ mWaitingDialog!!.show() }, 300)
        if (mode == Mode.EO) {
            mode = Mode.EO_CAR
            for (i in EOList!![0].indices) {
                val average = (EOList!![0][i].y + EOList!![1][i].y + EOList!![2][i].y + EOList!![3][i].y + EOList!![4][i].y + EOList!![5][i].y + EOList!![6][i].y + EOList!![7][i].y
                        + EOList!![8][i].y + EOList!![9][i].y + EOList!![10][i].y + EOList!![11][i].y + EOList!![12][i].y
                        + EOList!![13][i].y + EOList!![14][i].y + EOList!![15][i].y + EOList!![16][i].y + EOList!![17][i].y + EOList!![18][i].y) / 19
                for (chartSize in EOList!!.indices) {
                    filterList!![chartSize].add(Entry(filterList!![chartSize].size.toFloat(), EOList!![chartSize][i].y - average))
                }
            }
            charClear()
        } else if (mode == Mode.EC) {
            mode = Mode.EC_CAR
            for (chartSize in ECList!!.indices) {
                for (i in ECList!![0].indices) {
                    val average = (ECList!![0][i].y + ECList!![1][i].y + ECList!![2][i].y + ECList!![3][i].y + ECList!![4][i].y
                            + ECList!![5][i].y + ECList!![6][i].y + ECList!![7][i].y + ECList!![8][i].y + ECList!![9][i].y
                            + ECList!![10][i].y + ECList!![11][i].y + ECList!![12][i].y + ECList!![13][i].y + ECList!![14][i].y
                            + ECList!![15][i].y + ECList!![16][i].y + ECList!![17][i].y + ECList!![18][i].y) / 19
                    filterList!![chartSize].add(Entry(filterList!![chartSize].size.toFloat(), ECList!![chartSize][i].y - average))
                }
            }
            Log.d("EC_CAR_END", ECList!![0].size.toString() + " " + ECList!!.size)
            charClear()
            setECChart()
        }
    }

    private fun createLineChart(num: ArrayList<Entry>): LineDataSet {
        val set = LineDataSet(num, "B1")
        set.axisDependency = YAxis.AxisDependency.LEFT
        set.valueTextColor = ContextCompat.getColor(requireContext(), R.color.common_red)
        set.valueTextSize = 30f
        set.lineWidth = 1.75f
        set.setDrawCircleHole(false)
        set.setDrawCircles(false)
        set.color = ContextCompat.getColor(requireContext(), R.color.eeg_graph_line_color)
        set.highLightColor = ContextCompat.getColor(requireContext(), R.color.eeg_graph_line_color)
        set.setDrawValues(false)
        return set
    }

    fun play(view: View?) {
        if (mIsPPGMode) {
            if (mIsPause) {
                mIsPause = false
                DrawEEGMeasureTime(binding!!.seekBar.progress.toLong())
                binding!!.pauseButton.visibility = View.VISIBLE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.GONE
            } else {
                mIsPause = true
                eegMeasureCountDownTimer!!.cancel()
                binding!!.pauseButton.visibility = View.GONE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.VISIBLE
            }
        } else { //eeg
            if (mIsPause) {
                if (binding!!.seekBar.progress == totalTime) binding!!.seekBar.progress = 0
                mIsPause = false
                DrawEEGMeasureTime(binding!!.seekBar.progress.toLong())
                binding!!.pauseButton.visibility = View.VISIBLE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.GONE
            } else {
                stopTimer()
                eegMeasureCountDownTimer!!.cancel()
                binding!!.pauseButton.visibility = View.GONE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.VISIBLE
            }
        }
    }

    private fun stopTimer() {
        if (isTimer) timer!!.cancel()
        isTimer = false
        mIsPause = true
    }

    fun setHeight(lineChart: LineChart, num: Int) {
        if (lineChart.id == R.id.chart19) {
            lineChart.axisLeft.axisMaximum = num * 2.toFloat()
            lineChart.axisLeft.axisMinimum = -num / 2.toFloat()
        } else {
            lineChart.axisLeft.axisMaximum = num.toFloat()
            lineChart.axisLeft.axisMinimum = -num.toFloat()
        }
        lineChart.invalidate()
        lineChart.notifyDataSetChanged()
    }

    private fun charClear() {
        binding!!.chart1.lineData.clearValues()
        binding!!.chart2.lineData.clearValues()
        binding!!.chart3.lineData.clearValues()
        binding!!.chart4.lineData.clearValues()
        binding!!.chart5.lineData.clearValues()
        binding!!.chart6.lineData.clearValues()
        binding!!.chart7.lineData.clearValues()
        binding!!.chart8.lineData.clearValues()
        binding!!.chart9.lineData.clearValues()
        binding!!.chart10.lineData.clearValues()
        binding!!.chart11.lineData.clearValues()
        binding!!.chart12.lineData.clearValues()
        binding!!.chart13.lineData.clearValues()
        binding!!.chart14.lineData.clearValues()
        binding!!.chart15.lineData.clearValues()
        binding!!.chart16.lineData.clearValues()
        binding!!.chart17.lineData.clearValues()
        binding!!.chart18.lineData.clearValues()
        binding!!.chart19.lineData.clearValues()
    }

    fun setECList() {
        ECList = object : ArrayList<ArrayList<Entry>>() {
            init {
                for (i in 0..18) add(ArrayList<Entry>())
            }
        }
    }

    fun setFilterList() {
        filterList = object : ArrayList<ArrayList<Entry>>() {
            init {
                for (i in 0..18) add(ArrayList<Entry>())
            }
        }
    }

    fun setEOList() {
        EOList = object : ArrayList<ArrayList<Entry>>() {
            init {
                for (i in 0..18) add(ArrayList<Entry>())
            }
        }
    }

    fun startMainFragment() {
        //ClearFragmentBackStack();
//        AgencyMainFragment mMainFragment = new AgencyMainFragment();
//
//        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//
//        fragmentManager.beginTransaction().remove(this).commit();
//        fragmentTransaction.replace(R.id.mainContent_layout, mMainFragment);
//        fragmentTransaction.commit();
//
//        MainActivity.onClickMyLayoutTab();
        this.requireActivity().finish()
    }

    private fun ClearFragmentBackStack() {
        val fm = requireActivity().supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseEdfDownload(edfDownloadModel: EdfDownloadModel?) {
        if (edfDownloadModel!!.isSuccess) {
            Thread(Runnable {
                //                    new ImageDownload(fileDownLoad).execute(edfDownloadModel.getData().getFilePath());
            }).start()
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.patient_medical_history_date_eeg_monitoring), edfDownloadModel.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: ReplayEEGChartContract.Presenter?) {}
    override fun onBackPressed() {
        mWaitingDialog!!.dismiss()
        mWaitingDialog = null
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        (context as ConnectActivity?)!!.onBackPressed()
        startMainFragment()
    }

    override fun forcePause() {
    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context as ConnectActivity).setOnKeyBackPressedListener(this)
    }

    override fun onDownLoadDoneEvent(fileName: File?, mode: String?, mPreDownloadSuccess: Boolean?) {
        loadEDF(fileName!!)
    }
}