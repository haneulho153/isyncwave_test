package com.imedisync.isyncwave.view.resultMenu.replayChart

import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.util.Log
import android.view.*
import android.view.GestureDetector.SimpleOnGestureListener
import android.view.View.OnTouchListener
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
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
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.ListPopupView
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.ImageDownload
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.edf4j.EDFParser
import com.imedisync.isyncwave.common.util.edf4j.EDFParserException
import com.imedisync.isyncwave.common.util.edf4j.EDFParserResult
import com.imedisync.isyncwave.common.util.iSyncConvert
import com.imedisync.isyncwave.common.util.iSyncConvert.OniSynConvertListener
import com.imedisync.isyncwave.databinding.FragmentReplayEegChart2Binding
import com.imedisync.isyncwave.model.brain.ChannelModel
import com.imedisync.isyncwave.model.result.EdfDownloadModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuUp
import com.imedisync.isyncwave.view.resultMenu.replayChart.adapter.ReplayEdfChartTimeLineAdapter
import org.json.JSONArray
import org.json.JSONException
import java.io.*
import java.util.*

class ReplayEdfChartFragment : BaseFragment(), ReplayEEGChartContract.View, ImageDownload.FileDownLoad, OniSynConvertListener {
    var binding: FragmentReplayEegChart2Binding? = null
    private var EOList: ArrayList<ArrayList<Entry>>? = null
    private var ECList: ArrayList<ArrayList<Entry>>? = null
    private var filterList: ArrayList<ArrayList<Entry>>? = null
    private val mEEGChartList = arrayOfNulls<LineChart>(20)
    private val ppgData = ArrayList<Entry>()
    private var mPPGChart: LineChart? = null
    private val mEEG_Timer = Timer()
    private val mPPG_Timer = Timer()
    private var mIsPause = true
    private var mIsPPGMode = false

    var mWaitingDialog: AlertDialog? = null
    var widthMaxValue_PPG = 738
    var widthMaxValue_EEG = 1250
    private var eegMeasureCountDownTimer: CountDownTimer? = null
    private var listPopupWindow: ListPopupView? = null
    private var filterPopupWindow: ListPopupView? = null
    var dataCount = 0
    var totalTime = 0
    private lateinit var selectState: Array<String?>
    private val GRAPH_SCALE_EEG_MAX = 700
    private val GRAPH_SCALE_EEG_MIN = 20
    private val GRAPH_SCALE_PPG_MAX = 50
    private val GRAPH_SCALE_PPG_MIN = 5
    private var graphScaleEEG = 100
    private var graphScalePPG = 15
    var presenter: ReplayEEGChartContract.Presenter? = null
    private var fileMode //파일 EC, EO,PPG OPEN할때
            : Mode? = null
    private var selectMode //현재 선택된 모드
            : Mode? = null
    private var convert: iSyncConvert? = null

    private enum class Mode {
        EC, EC_CAR, EO, EO_CAR, PPG, EO_PPG, EC_PPG, EC_EO, EEG_ALL, EC_BANANA, EO_BANANA, EC_TRANSVERSE, EO_TRANSVERSE
    }

    private var patientName: String? = null
    private var measureDate: String? = null
    private var mGestureDetector: GestureDetector? = null
    private var mDownloadEC = 0 //0:wait
    private var mDownloadEO = 0 //1:fail
    private var mDownloadPPG = 0 //2:success
    private var mFileDownloadCount = 0
    private var edfDownloadModel: EdfDownloadModel? = null
    private var noiseFilter = 0
    private var eoTimestampData: JSONArray? = null
    private var ecTimestampData: JSONArray? = null
    private var adapter: ReplayEdfChartTimeLineAdapter? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST ReplayEegChartFragment onCreateView:")
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_replay_eeg_chart_2, container, false)
        binding!!.setFragment(this)

//        CommonUtil.statusbarVisibility(getContext(), false);
//        CommonUtil.changeSystemTitleTranslucent(getContext(), getActivity());
        requireActivity().window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        presenter = ReplayEEGChartPresenter(requireContext(), this)
        convert = iSyncConvert(requireContext(), this)
        mWaitingDialog = NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_edf_download_popup, null)).show(false)
        mWaitingDialog!!.setCancelable(true)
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
        mEEGChartList[19] = binding!!.timestampChart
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
        //        binding.eegDragLayout.setViewDraggable(binding.chart18, binding.chart18Text);
        binding!!.eegDragLayout.setViewDraggable(binding!!.chart19, binding!!.chart19Text)
        for (i in mEEGChartList.indices) {
            setLineChartValue(mEEGChartList[i])
        }
        mPPGChart = binding!!.ppgChart
        binding!!.selectGraphFilterState.setOnClickListener(filterOnclickListener)
        binding!!.selectGraphState.setOnClickListener(stateOnclickListener)
        setLineChartValue(mPPGChart)
        measureDate = requireArguments().getString(Constants.MEASURE_DATE)
        patientName = requireArguments().getString(Constants.PATIENT_NAME)
        eoTimestampData = JSONArray()
        ecTimestampData = JSONArray()
        binding!!.monitoringDate.text = CommonUtil.changeLocalDate(measureDate, "yyyy-MM-dd")
        binding!!.monitoringName.text = patientName
        presenter!!.requestEdfDownload(Constants.DC_ALL, requireArguments().getInt(Constants.EXTRAS_PATIENT_CARE_ID))
        mGestureDetector = GestureDetector(context, object : SimpleOnGestureListener() {
            override fun onScroll(e1: MotionEvent, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
                for (i in mEEGChartList.indices) {
                    mEEGChartList[i]!!.moveViewToX(mEEGChartList[i]!!.lowestVisibleX + distanceX)
                }
                mPPGChart!!.moveViewToX(mPPGChart!!.lowestVisibleX + distanceX)
                return true
            }
        })
        binding!!.eegChartLayout.setOnTouchListener(OnTouchListener { view, event ->
            if (event.action == MotionEvent.ACTION_UP) {
//                    if (mEEGChartList[0].getHighestVisibleX() == mEEGChartList[0].getLineData().getXMax()){
//                        binding.seekBar.setProgress(totalTime);
//                    }else{
                if (mIsPPGMode) {
                    val minutes = mPPGChart!!.lowestVisibleX.toInt() / 15000
                    val seconds = (mPPGChart!!.lowestVisibleX - minutes * 15000).toInt() / 125
                    binding!!.seekBar.progress = minutes * 60 + seconds
                } else {
                    val minutes = mEEGChartList[0]!!.lowestVisibleX.toInt() / 15000
                    val seconds = (mEEGChartList[0]!!.lowestVisibleX - minutes * 15000).toInt() / 250
                    binding!!.seekBar.progress = minutes * 60 + seconds
                }

//                    }
                return@OnTouchListener true
            } else if (mGestureDetector!!.onTouchEvent(event)) {
                return@OnTouchListener true
            }
            true
        })
        filterPopupWindow = ListPopupView(requireContext(), activity)
        filterPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 176f).toInt()
        filterPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 100f).toInt()
        filterPopupWindow!!.anchorView = binding!!.selectGraphFilterState
        filterPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-5f, requireContext())
        filterPopupWindow!!.horizontalOffset = CommonUtil.convertDpToPx(2f, requireContext())
        filterPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.select_square_monitoring_state))
        filterPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_monitoring_dropdown_text, resources.getStringArray(R.array.select_filter_box)))
        filterPopupWindow!!.isModal = true
        filterPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
            binding!!.stateTextFilterView.text = resources.getStringArray(R.array.select_filter_box)[i].toString()
            filterPopupWindow!!.dismiss()
            mWaitingDialog!!.show()
            Handler().postDelayed({
                when (i) {
                    0 -> {
                        setTitle()
                        if (binding!!.stateTextView.text.toString().contains("EC")) { //EC
                            selectMode = Mode.EC
                            setChartData(Mode.EC)
                        } else if (binding!!.stateTextView.text.toString().contains("EO")) {
                            selectMode = Mode.EO
                            setChartData(Mode.EO)
                        }
                    }
                    1 -> {
                        //                                setTitle();
                        if (binding!!.stateTextView.text.toString().contains("EC")) { //EC
                            selectMode = Mode.EC_CAR
                        } else if (binding!!.stateTextView.text.toString().contains("EO")) {
                            selectMode = Mode.EO_CAR
                        }
                        var chartSize = 0
                        while (chartSize < filterList!!.size) {
                            filterList!![chartSize].clear()
                            chartSize++
                        }
                        setCarFilter()
                    }
                    2 -> {
                        var chartSize = 0
                        while (chartSize < filterList!!.size) {
                            filterList!![chartSize].clear()
                            chartSize++
                        }
                        bananaFilter()
                    }
                    3 -> {
                        var chartSize = 0
                        while (chartSize < filterList!!.size) {
                            filterList!![chartSize].clear()
                            chartSize++
                        }
                        transverseFilter()
                    }
                }
                if (eegMeasureCountDownTimer != null || mIsPause == false) eegMeasureCountDownTimer!!.cancel()
                binding!!.startButton.visibility = View.VISIBLE
                binding!!.playButton.visibility = View.GONE
                binding!!.pauseButton.visibility = View.GONE
                mIsPause = true
            }, 500)
        }
        adapter = ReplayEdfChartTimeLineAdapter()
        binding!!.timestampRecyclerView.layoutManager = LinearLayoutManager(context)
        binding!!.timestampRecyclerView.adapter = adapter
    }

    fun selectFilterState() {
        if (filterPopupWindow != null) filterPopupWindow!!.show()
    }

    private fun setPopupList() {
        if (fileMode == Mode.EEG_ALL) {
            selectState = arrayOfNulls(3)
            selectState[0] = getString(R.string.select_ec_eeg_chart)
            selectState[1] = getString(R.string.select_eo_eeg_chart)
            selectState[2] = getString(R.string.select_ppg_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
        } else if (fileMode == Mode.EO_PPG) {
            selectState = arrayOfNulls(2)
            selectState[0] = getString(R.string.select_eo_eeg_chart)
            selectState[1] = getString(R.string.select_ppg_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_eo_eeg_chart)
        } else if (fileMode == Mode.EC_PPG) {
            selectState = arrayOfNulls(2)
            selectState[0] = getString(R.string.select_ec_eeg_chart)
            selectState[1] = getString(R.string.select_ppg_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
        } else if (fileMode == Mode.EC_EO) {
            selectState = arrayOfNulls(2)
            selectState[0] = getString(R.string.select_ec_eeg_chart)
            selectState[1] = getString(R.string.select_eo_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
        } else if (fileMode == Mode.EC) {
            selectState = arrayOfNulls(1)
            selectState[0] = getString(R.string.select_ec_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
        } else if (fileMode == Mode.EO) {
            selectState = arrayOfNulls(1)
            selectState[0] = getString(R.string.select_eo_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_eo_eeg_chart)
        } else if (fileMode == Mode.PPG) {
            selectState = arrayOfNulls(1)
            selectState[0] = getString(R.string.select_ppg_eeg_chart)
            binding!!.stateTextView.text = getString(R.string.select_ppg_eeg_chart)
            binding!!.eegDragLayout.visibility = View.GONE
            binding!!.ppgLayout.visibility = View.VISIBLE
            mWaitingDialog!!.dismiss()
        } else {
            //finish app
        }
        listPopupWindow = ListPopupView(requireContext(), activity)
        listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 176f).toInt()
        listPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 100f).toInt()
        listPopupWindow!!.anchorView = binding!!.selectGraphState
        listPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-5f, requireContext())
        listPopupWindow!!.horizontalOffset = CommonUtil.convertDpToPx(2f, requireContext())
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
            if (binding!!.stateTextView.text.toString() == getString(R.string.select_eo_eeg_chart)) {
                mIsPPGMode = false
                setChartData(Mode.EO)
                selectMode = Mode.EO
                binding!!.eegDragLayout.visibility = View.VISIBLE
                binding!!.ppgLayout.visibility = View.GONE
                binding!!.scaleText.text = graphScaleEEG.toString() + "uV"
                binding!!.selectGraphFilterState.setOnClickListener(filterOnclickListener)
                binding!!.selectGraphState.setOnClickListener(stateOnclickListener)
            } else if (binding!!.stateTextView.text.toString() == getString(R.string.select_ec_eeg_chart)) {
                mIsPPGMode = false
                setChartData(Mode.EC)
                selectMode = Mode.EC
                binding!!.eegDragLayout.visibility = View.VISIBLE
                binding!!.ppgLayout.visibility = View.GONE
                binding!!.scaleText.text = graphScaleEEG.toString() + "uV"
                binding!!.selectGraphFilterState.setOnClickListener(filterOnclickListener)
                binding!!.selectGraphState.setOnClickListener(stateOnclickListener)
            } else {
                mIsPPGMode = true
                setPPGChart()
                selectMode = Mode.PPG
                binding!!.timestampRecyclerView.visibility = View.GONE
                binding!!.scaleText.text = graphScalePPG.toString() + "uV"
                binding!!.eegDragLayout.visibility = View.GONE
                binding!!.ppgLayout.visibility = View.VISIBLE
                binding!!.stateTextFilterView.text = getString(R.string.replay_filter_remove)
                binding!!.selectGraphFilterState.setOnClickListener(null)
            }
        }
    }

    fun selectState() {
        if (binding!!.timestampRecyclerView.visibility == View.VISIBLE){
            binding!!.timestampRecyclerView.visibility = View.GONE
        }
        if (listPopupWindow != null) listPopupWindow!!.show()
    }

    fun setPPGSeekBar(chart: ArrayList<Entry>) {
        try {
            val minutes = chart.size / 7500
            val seconds = (chart.size - minutes * 7500) / 125
            totalTime = minutes * 60 + seconds
            binding!!.seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                    binding!!.ppgChart.moveViewToX(chart.size * progress / totalTime.toFloat())
                    binding!!.timestampChart.moveViewToX(chart.size * progress / totalTime.toFloat())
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
        } catch (e: Exception) {
        }
    }

    fun setSeekBar(chart: ArrayList<Entry>) {
        val minutes = chart.size / 15000
        val seconds = (chart.size - minutes * 15000) / 250
        totalTime = minutes * 60 + seconds
        binding!!.seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (selectMode == Mode.EC || selectMode == Mode.EO || selectMode == Mode.EC_CAR || selectMode == Mode.EO_CAR) {
                    for (i in 0..18){
                        mEEGChartList[i]!!.moveViewToX(chart.size * progress / totalTime.toFloat())
                    }

                } else {
                    for (i in 0..17){
                        mEEGChartList[i]!!.moveViewToX(chart.size * progress / totalTime.toFloat())
                    }
                }
                binding!!.timestampChart.moveViewToX(chart.size * progress / totalTime.toFloat())
                if(totalTime>0){
                    dataCount = chart.size * progress / totalTime
                    val minutes = progress / 60
                    val seconds = progress % 60
                    val newtime = "$minutes:$seconds"
                    getCountTime(newtime, minutes, seconds)
                }

            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                if (!mIsPause) {
                    mIsPause = true
                    eegMeasureCountDownTimer!!.cancel()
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
        Log.d("TEST_POPUP_DELETE", "TEST_POPUP_DELETE 03")
        if(mWaitingDialog?.isShowing == true) {
            mWaitingDialog!!.dismiss()
        }
//        deleteEDFFile(Mode.PPG)
    }

    private fun DrawEEGMeasureTime(mTimeSet: Long) {
        eegMeasureCountDownTimer = object : CountDownTimer((totalTime * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding!!.seekBar.progress = binding!!.seekBar.progress + 1
                if (binding!!.seekBar.progress == totalTime) {
//                    stopTimer();
                    eegMeasureCountDownTimer!!.cancel()
                    eegMeasureCountDownTimer!!.onFinish()
                }
            }

            override fun onFinish() {
                mIsPause = true
                //                stopTimer();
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

    private fun loadEDF(file: File, mode: String) {
        var `in`: BufferedInputStream? = null
        var result: EDFParserResult? = null

        //edf file open error
        try {
            `in` = BufferedInputStream(FileInputStream(file))
            result = EDFParser.parseEDF(`in`)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            Log.d("TEST_POPUP_DELETE", "TEST_POPUP_DELETE 02")
            mWaitingDialog!!.dismiss()
            if (isAdded) {
                AlertMessageDialog.Builder(context)
                        .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                        .setTitle(R.string.patient_medical_history_date_eeg_monitoring)
                        .setMessage(R.string.error_file_not_found)
                        .setPositiveButton(R.string.common_0001, View.OnClickListener { requireActivity().onBackPressed() })
                        .setCancelable(false)
                        .show()
            }

            return
        } catch (e: EDFParserException) {
            e.printStackTrace()
        }
        val data = result!!.signal!!.valuesInUnits
        if (mode == Constants.MODE_EC) {
            selectMode = Mode.EC
            for (chartSize in ECList!!.indices) {
                for (j in 0 until result.signal!!.valuesInUnits!![chartSize].size) {
                    ECList!![chartSize].add(Entry(ECList!![chartSize].size.toFloat(), data!![chartSize][j].toFloat()))
                }
            }
            for (chartSize in ECList!!.indices) {
                ECList!![chartSize] = notch(ECList!![chartSize])
            }
            Log.d("mode", "MODE_EC" + ECList!![0].size + " ")
            setChartData(Mode.EC)
            deleteEDFFile(Mode.EC)
        } else if (mode == Constants.MODE_EO) {
            selectMode = Mode.EO
            for (chartSize in EOList!!.indices) {
                for (j in 0 until result.signal!!.valuesInUnits!![chartSize].size) {
                    EOList!![chartSize].add(Entry(EOList!![chartSize].size.toFloat(), data!![chartSize][j].toFloat()))
                }
            }
            for (chartSize in EOList!!.indices) {
                EOList!![chartSize] = notch(EOList!![chartSize])
            }
            Log.d("mode", "MODE_EO" + EOList!![0].size + " ")
            setChartData(Mode.EO)
            deleteEDFFile(Mode.EO)
        }
        try {
            `in`!!.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun deleteEDFFile(mode: Mode) {
        Handler().post { if (mode == Mode.EC) convert!!.deleteECEDFFile() else if (mode == Mode.EO) convert!!.deleteEOEDFFile() else if (mode == Mode.PPG) convert!!.deletePPGEDFFile() }
    }

    private fun notch(sampleData: ArrayList<Entry>): ArrayList<Entry> {
        val ACoef: FloatArray
        val BCoef: FloatArray
        if (noiseFilter == 50) {
            ACoef = floatArrayOf(0.82294.toFloat(), (-1.02530).toFloat(), 1.96524.toFloat(), (-1.02530).toFloat(), 0.82294.toFloat())
            BCoef = floatArrayOf(1.0000.toFloat(), (-1.13608).toFloat(), 1.97230.toFloat(), (-0.94976).toFloat(), 0.70089.toFloat())
        } else {
            ACoef = floatArrayOf(0.84131.toFloat(), (-0.21298).toFloat(), 1.69610.toFloat(), (-0.21298).toFloat(), 0.84131.toFloat())
            BCoef = floatArrayOf(1.0000.toFloat(), (-0.23084).toFloat(), 1.66087.toFloat(), (-0.19298).toFloat(), 0.70089.toFloat())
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

    private fun setPPGFile(file: File) {
        var result: EDFParserResult? = null
        try {
            val `is`: InputStream = BufferedInputStream(FileInputStream(file))
            result = EDFParser.parseEDF(`is`)
            val data = result.signal!!.valuesInUnits
            for (j in 0 until result.signal!!.valuesInUnits!![0].size) {
                var ave = 0.0
                if (j > 16) {
                    for (i in 16 downTo 1) {
                        ave = ave + data!![0][j - i]
                    }
                    ave = ave / 16
                }
                ppgData.add(Entry(ppgData.size.toFloat(), (data!![0][j] - ave).toFloat() * 100))
            }
            addEntry(mPPGChart, ppgData, Mode.PPG)
            deleteEDFFile(Mode.PPG)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        } catch (e: EDFParserException) {
            e.printStackTrace()
        }

//        setPPGSeekBar(ppgData);
    }

    private fun setChartData(mode: Mode) {
        Handler().post {
            if (mode == Mode.EC) {
                for (chartSize in ECList!!.indices) {
                    addEntry(mEEGChartList[chartSize], ECList!![chartSize], Mode.EC)
                }
                setSeekBar(ECList!![0])
            } else if (mode == Mode.EO) {
                for (chartSize in EOList!!.indices) {
                    addEntry(mEEGChartList[chartSize], EOList!![chartSize], Mode.EO)
                }
                setSeekBar(EOList!![0])
            } else if (mode == Mode.EO_CAR || mode == Mode.EO_BANANA || mode == Mode.EO_TRANSVERSE) {
                for (chartSize in filterList!!.indices) {
                    addEntry(mEEGChartList[chartSize], filterList!![chartSize], Mode.EO)
                }
                setSeekBar(EOList!![0])
            } else if (mode == Mode.EC_CAR || mode == Mode.EC_BANANA || mode == Mode.EC_TRANSVERSE) {
                for (chartSize in filterList!!.indices) {
                    addEntry(mEEGChartList[chartSize], filterList!![chartSize], Mode.EC)
                }
                setSeekBar(ECList!![0])
            }
        }
    }

    private fun setPPGChart() {
        val timeLineDataSets = ArrayList<ILineDataSet>()
        val timeLineDataSet = createTimeLineChart(ppgData)
        timeLineDataSets.add(timeLineDataSet)
        val data = LineData(timeLineDataSets)
        binding!!.timestampChart.data = data
        binding!!.timestampChart.setVisibleXRangeMaximum(widthMaxValue_PPG.toFloat())
        binding!!.timestampChart.setMaxVisibleValueCount(widthMaxValue_PPG)
        binding!!.timestampChart.setPinchZoom(false)
        binding!!.timestampChart.setVisibleXRange(0f, widthMaxValue_PPG.toFloat())
        binding!!.timestampChart.xAxis.isGranularityEnabled = true
        binding!!.timestampChart.xAxis.granularity = 125f
        binding!!.timestampChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return Integer.toString(value.toInt() / 125)
            }
        }
        binding!!.timestampChart.notifyDataSetChanged()
        binding!!.timestampChart.invalidate()
        setPPGSeekBar(ppgData)
        selectMode = Mode.PPG
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!mIsPause) eegMeasureCountDownTimer!!.cancel()
        //        stopTimer();
        if (mWaitingDialog != null) {
            Log.d("TEST_POPUP_DELETE", "TEST_POPUP_DELETE 01")
            mWaitingDialog!!.dismiss()
            mWaitingDialog = null
        }
        menuUp()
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
            mChart.axisLeft.axisMaximum = graphScalePPG.toFloat()
            mChart.axisLeft.axisMinimum = -graphScalePPG.toFloat()
            mChart.axisLeft.isInverted = true
            mChart.xAxis.isGranularityEnabled = true
            mChart.xAxis.granularity = 125f
        } else if (mChart.id == R.id.timestampChart) {
            mChart.xAxis.textSize = 12f
            mChart.xAxis.isEnabled = true
            mChart.xAxis.setDrawAxisLine(true)
            mChart.xAxis.isGranularityEnabled = true
            mChart.xAxis.granularity = 250f
            mChart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return Integer.toString(value.toInt() / 250)
                }
            }

//            mChart.getXAxis().setCenterAxisLabels(true);
            mChart.xAxis.setDrawLabels(true)
            //            mChart.getXAxis().mLabelHeight = (int)CommonUtil.dpToPx(getContext(), 100);
            mChart.xAxis.position = XAxis.XAxisPosition.BOTTOM_INSIDE
        } else {
            mChart.axisLeft.axisMaximum = graphScaleEEG.toFloat()
            mChart.axisLeft.axisMinimum = -graphScaleEEG.toFloat()
        }
    }

    private fun addEntry(mChart: LineChart?, num: ArrayList<Entry>, mode: Mode) {
        val l = mChart!!.legend
        l.isEnabled = false
        val list = ArrayList<Int>()
        if (mode == Mode.EC) {
            if(ecTimestampData?.length() == 0)  adapter?.clear()
            for (pos in 0 until ecTimestampData!!.length()) {
                try {
                    val stampTime = Integer.valueOf(ecTimestampData!!.getString(pos))
                    if (stampTime < ECList!![0].size) {
                        list.add(stampTime)
                    } else {
                        ecTimestampData!!.remove(pos)
                    }
                    adapter!!.setTimestampData(ecTimestampData!!)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        } else if (mode == Mode.EO) {
            if(eoTimestampData?.length() == 0)  adapter?.clear()
            for (pos in 0 until eoTimestampData!!.length()) {
                try {
                    val stampTime = Integer.valueOf(eoTimestampData!!.getString(pos))
                    if (stampTime < EOList!![0].size) {
                        list.add(stampTime)
                    } else {
                        eoTimestampData!!.remove(pos)
                    }
                    adapter!!.setTimestampData(eoTimestampData!!)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        }
        val dataList = ArrayList<ArrayList<Entry>>()
        for (pos in list.indices) {
            val dot = ArrayList<Entry>()
            dot.add(Entry(list[pos].toFloat(), (-700).toFloat(), pos + 1))
            dot.add(Entry(list[pos].toFloat(), 700F, pos + 1))
            dataList.add(dot)
        }
        if (mChart.id == R.id.chart19) {
            var timeLineDataSet: LineDataSet? = null
            if (mode == Mode.EC) {
                timeLineDataSet = createTimeLineChart(ECList!![0])
            } else if (mode == Mode.EO) {
                timeLineDataSet = createTimeLineChart(EOList!![0])
            }
            val timeLineDataSets = ArrayList<ILineDataSet?>()
            timeLineDataSets.add(timeLineDataSet)
            val data = LineData(timeLineDataSets)
            binding!!.timestampChart.data = data
            binding!!.timestampChart.setVisibleXRangeMaximum(widthMaxValue_EEG.toFloat())
            binding!!.timestampChart.setMaxVisibleValueCount(widthMaxValue_EEG)
            binding!!.timestampChart.setPinchZoom(false)
            binding!!.timestampChart.setVisibleXRange(0f, widthMaxValue_EEG.toFloat())
            binding!!.timestampChart.xAxis.granularity = 250f
            binding!!.timestampChart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return Integer.toString(value.toInt() / 250)
                }
            }
            binding!!.timestampChart.notifyDataSetChanged()
            binding!!.timestampChart.invalidate()
        }
        var set1: LineDataSet
        val dataSets = ArrayList<ILineDataSet>()
        set1 = createLineChart(num)
        dataSets.add(set1)
        if (dataList.size > 0) {
            for (pos in dataList.indices) {
                set1 = createDotLineChart(dataList[pos])
                dataSets.add(set1)
            }
        }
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
        data.notifyDataChanged()
        mChart.notifyDataSetChanged()
        mChart.invalidate()
    }

    fun setCarFilter() {
        binding!!.chart1Text.text = ChannelModel.channel[0].toString() + "-Av"
        binding!!.chart2Text.text = ChannelModel.channel[1].toString() + "-Av"
        binding!!.chart3Text.text = ChannelModel.channel[2].toString() + "-Av"
        binding!!.chart4Text.text = ChannelModel.channel[3].toString() + "-Av"
        binding!!.chart5Text.text = ChannelModel.channel[4].toString() + "-Av"
        binding!!.chart6Text.text = ChannelModel.channel[5].toString() + "-Av"
        binding!!.chart7Text.text = ChannelModel.channel[6].toString() + "-Av"
        binding!!.chart8Text.text = ChannelModel.channel[7].toString() + "-Av"
        binding!!.chart9Text.text = ChannelModel.channel[8].toString() + "-Av"
        binding!!.chart10Text.text = ChannelModel.channel[9].toString() + "-Av"
        binding!!.chart11Text.text = ChannelModel.channel[10].toString() + "-Av"
        binding!!.chart12Text.text = ChannelModel.channel[11].toString() + "-Av"
        binding!!.chart13Text.text = ChannelModel.channel[12].toString() + "-Av"
        binding!!.chart14Text.text = ChannelModel.channel[13].toString() + "-Av"
        binding!!.chart15Text.text = ChannelModel.channel[14].toString() + "-Av"
        binding!!.chart16Text.text = ChannelModel.channel[15].toString() + "-Av"
        binding!!.chart17Text.text = ChannelModel.channel[16].toString() + "-Av"
        binding!!.chart18Text.text = ChannelModel.channel[17].toString() + "-Av"
        binding!!.chart19Text.text = ChannelModel.channel[18].toString() + "-Av"
        binding!!.chart19Text.visibility = View.VISIBLE
        binding!!.chart19.visibility = View.VISIBLE
        if (selectMode == Mode.EO_CAR) {
            mWaitingDialog!!.show()
            for (i in EOList!![0].indices) {
                val average = (EOList!![0][i].y + EOList!![1][i].y + EOList!![2][i].y + EOList!![3][i].y + EOList!![4][i].y + EOList!![5][i].y + EOList!![6][i].y + EOList!![7][i].y
                        + EOList!![8][i].y + EOList!![9][i].y + EOList!![10][i].y + EOList!![11][i].y + EOList!![12][i].y
                        + EOList!![13][i].y + EOList!![14][i].y + EOList!![15][i].y + EOList!![16][i].y + EOList!![17][i].y + EOList!![18][i].y) / 19
                for (chartSize in EOList!!.indices) {
                    filterList!![chartSize].add(Entry(filterList!![chartSize].size.toFloat(), EOList!![chartSize][i].y - average))
                }
            }
            charClear()
            setChartData(Mode.EO_CAR)
        } else if (selectMode == Mode.EC_CAR) {
            mWaitingDialog!!.show()
            for (chartSize in ECList!!.indices) {
                for (i in ECList!![0].indices) {
                    val average = (ECList!![0][i].y + ECList!![1][i].y + ECList!![2][i].y + ECList!![3][i].y + ECList!![4][i].y
                            + ECList!![5][i].y + ECList!![6][i].y + ECList!![7][i].y + ECList!![8][i].y + ECList!![9][i].y
                            + ECList!![10][i].y + ECList!![11][i].y + ECList!![12][i].y + ECList!![13][i].y + ECList!![14][i].y
                            + ECList!![15][i].y + ECList!![16][i].y + ECList!![17][i].y + ECList!![18][i].y) / 19
                    filterList!![chartSize].add(Entry(filterList!![chartSize].size.toFloat(), ECList!![chartSize][i].y - average))
                }
            }
            //            Log.d("EC_CAR_END", ECList.get(0).size() + " " + ECList.size());
            charClear()
            setChartData(Mode.EC_CAR)
        }
    }

    private fun createDotLineChart(num: ArrayList<Entry>): LineDataSet {
        val set = LineDataSet(num, "B1")
        set.axisDependency = YAxis.AxisDependency.LEFT
        set.valueTextColor = ContextCompat.getColor(requireContext(), R.color.common_red)
        set.valueTextSize = 30f
        set.lineWidth = 1f
        set.setDrawCircleHole(false)
        set.setDrawCircles(false)
        set.color = ContextCompat.getColor(requireContext(), R.color.common_red)
        set.highLightColor = ContextCompat.getColor(requireContext(), R.color.common_red)
        set.setDrawValues(false)
        return set
    }

    private fun createTimeLineChart(num: ArrayList<Entry>): LineDataSet {
        val set = LineDataSet(num, "B1")
        if (isAdded) {
            set.axisDependency = YAxis.AxisDependency.LEFT
            set.valueTextColor = ContextCompat.getColor(requireContext(), R.color.transparent)
            set.valueTextSize = 30f
            set.lineWidth = 1.75f
            set.setDrawCircleHole(false)
            set.setDrawCircles(false)
            set.color = ContextCompat.getColor(requireContext(), R.color.transparent)
            set.highLightColor = ContextCompat.getColor(requireContext(), R.color.transparent)
            set.setDrawValues(false)
        }
        return set
    }

    private fun createLineChart(num: ArrayList<Entry>): LineDataSet {
        val set = LineDataSet(num, "B1")

        if(isAdded){
            set.axisDependency = YAxis.AxisDependency.LEFT
            set.valueTextColor = ContextCompat.getColor(requireContext(), R.color.common_red)
            set.valueTextSize = 30f
            set.lineWidth = 1.75f
            set.setDrawCircleHole(false)
            set.setDrawCircles(false)
            set.color = ContextCompat.getColor(requireContext(), R.color.eeg_graph_line_color)
            set.highLightColor = ContextCompat.getColor(requireContext(), R.color.eeg_graph_line_color)
            set.setDrawValues(false)
        }

        return set
    }

    fun exitMeasureEEG(view: View?) {
        requireActivity().onBackPressed()
    }

    fun scaleUp(view: View?) {
        if (mIsPPGMode){
            graphScalePPG = if (graphScalePPG < 50) {
                graphScalePPG + 5
            } else {
                GRAPH_SCALE_PPG_MAX
            }
            if (graphScalePPG > GRAPH_SCALE_PPG_MAX) {
                graphScalePPG = GRAPH_SCALE_PPG_MAX
            }
            binding!!.scaleText.text = graphScalePPG.toString() + "uV"
            setHeight(mPPGChart, graphScalePPG)
        }else {
            graphScaleEEG = if (graphScaleEEG < 30) {
                graphScaleEEG + 10
            } else if (graphScaleEEG < 70) {
                graphScaleEEG + 20
            } else if (graphScaleEEG < 100) {
                graphScaleEEG + 30
            } else if (graphScaleEEG < 200) {
                graphScaleEEG + 50
            } else if (graphScaleEEG < 300) {
                graphScaleEEG + 100
            } else if (graphScaleEEG < 700) {
                graphScaleEEG + 200
            } else {
                GRAPH_SCALE_EEG_MAX
            }
            binding!!.scaleText.text = graphScaleEEG.toString() + "uV"
            for (i in mEEGChartList.indices) {
                setHeight(mEEGChartList[i], graphScaleEEG)
            }
        }
    }

    fun scaleDown(view: View?) {
        if (mIsPPGMode){
            graphScalePPG = if (graphScalePPG > 5) {
                graphScalePPG - 5
            } else {
                GRAPH_SCALE_PPG_MIN
            }
            if (graphScalePPG < GRAPH_SCALE_PPG_MIN) {
                graphScalePPG = GRAPH_SCALE_PPG_MIN
            }
            binding!!.scaleText.text = graphScalePPG.toString() + "uV"
            setHeight(mPPGChart, graphScalePPG)
        }else {
            graphScaleEEG = if (graphScaleEEG > 300) {
                graphScaleEEG - 200
            } else if (graphScaleEEG > 200) {
                graphScaleEEG - 100
            } else if (graphScaleEEG > 100) {
                graphScaleEEG - 50
            } else if (graphScaleEEG > 70) {
                graphScaleEEG - 30
            } else if (graphScaleEEG > 30) {
                graphScaleEEG - 20
            } else if (graphScaleEEG > 30) {
                graphScaleEEG - 10
            } else {
                GRAPH_SCALE_EEG_MIN
            }
            binding!!.scaleText.text = graphScaleEEG.toString() + "uV"
            for (i in mEEGChartList.indices) {
                setHeight(mEEGChartList[i], graphScaleEEG)
            }
        }
    }

    fun play(view: View?) {
        if (mIsPPGMode) {
            if (mIsPause) {
                mIsPause = false
                if (binding!!.seekBar.progress == totalTime) binding!!.seekBar.progress = 0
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
//                stopTimer();
                mIsPause = true
                eegMeasureCountDownTimer!!.cancel()
                binding!!.pauseButton.visibility = View.GONE
                binding!!.startButton.visibility = View.GONE
                binding!!.playButton.visibility = View.VISIBLE
            }
        }
    }

    //    private void stopTimer() {
    //        if (isTimer) timer.cancel();
    //        isTimer = false;
    //        mIsPause = true;
    //    }
    fun setHeight(lineChart: LineChart?, num: Int) {
        if (lineChart!!.id == R.id.chart19) {
            lineChart.axisLeft.axisMaximum = num.toFloat()
            lineChart.axisLeft.axisMinimum = -num.toFloat()
        } else {
            lineChart.axisLeft.axisMaximum = num.toFloat()
            lineChart.axisLeft.axisMinimum = -num.toFloat()
        }
        lineChart.invalidate()
        lineChart.notifyDataSetChanged()
    }

    private fun charClear() {
//        binding.chart1.getLineData().clearValues();
//        binding.chart2.getLineData().clearValues();
//        binding.chart3.getLineData().clearValues();
//        binding.chart4.getLineData().clearValues();
//        binding.chart5.getLineData().clearValues();
//        binding.chart6.getLineData().clearValues();
//        binding.chart7.getLineData().clearValues();
//        binding.chart8.getLineData().clearValues();
//        binding.chart9.getLineData().clearValues();
//        binding.chart10.getLineData().clearValues();
//        binding.chart11.getLineData().clearValues();
//        binding.chart12.getLineData().clearValues();
//        binding.chart13.getLineData().clearValues();
//        binding.chart14.getLineData().clearValues();
//        binding.chart15.getLineData().clearValues();
//        binding.chart16.getLineData().clearValues();
//        binding.chart17.getLineData().clearValues();
//        binding.chart18.getLineData().clearValues();
//        binding.chart19.getLineData().clearValues();
        val count = binding!!.chart1.data.dataSetCount

//        for (int pos = 1; pos <= count; pos++) {
//            binding.chart1.getData().removeDataSet(1);
//            binding.chart2.getData().removeDataSet(1);
//            binding.chart3.getData().removeDataSet(1);
//            binding.chart4.getData().removeDataSet(1);
//            binding.chart5.getData().removeDataSet(1);
//            binding.chart6.getData().removeDataSet(1);
//            binding.chart7.getData().removeDataSet(1);
//            binding.chart8.getData().removeDataSet(1);
//            binding.chart9.getData().removeDataSet(1);
//            binding.chart10.getData().removeDataSet(1);
//            binding.chart11.getData().removeDataSet(1);
//            binding.chart12.getData().removeDataSet(1);
//            binding.chart13.getData().removeDataSet(1);
//            binding.chart14.getData().removeDataSet(1);
//            binding.chart15.getData().removeDataSet(1);
//            binding.chart16.getData().removeDataSet(1);
//            binding.chart17.getData().removeDataSet(1);
//            binding.chart18.getData().removeDataSet(1);
//            binding.chart19.getData().removeDataSet(1);
//        }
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
        this.edfDownloadModel = edfDownloadModel
        noiseFilter = edfDownloadModel!!.data!!.noiseFilter
        for (pos in edfDownloadModel.data!!.fileList!!.indices) {
            if (edfDownloadModel.data!!.fileList!![pos].type == "EC") {
                if (edfDownloadModel.data!!.fileList!![pos].timestamp != null) ecTimestampData = edfDownloadModel.data!!.fileList!![pos].timestamp
            } else if (edfDownloadModel.data!!.fileList!![pos].type == "EO") {
                if (edfDownloadModel.data!!.fileList!![pos].timestamp != null) eoTimestampData = edfDownloadModel.data!!.fileList!![pos].timestamp
            }
        }
        setEOList()
        setECList()
        setFilterList()
        if (edfDownloadModel.isSuccess) {
//            for(int i=0; i <edfDownloadModel.getData().getFileList().size(); i++){
//
//                new ImageDownload(this).execute(edfDownloadModel.getData().getFileList().get(i).getPath(), edfDownloadModel.getData().getFileList().get(i).getType());
//                mFileDownloadCount++;
//
//            }
            if (edfDownloadModel.data!!.fileList!!.size == 3) {
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![0].path, edfDownloadModel.data!!.fileList!![0].type)
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![2].path, edfDownloadModel.data!!.fileList!![2].type)
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![1].path, edfDownloadModel.data!!.fileList!![1].type)
            }
            if (edfDownloadModel.data!!.fileList!!.size == 2) {
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![0].path, edfDownloadModel.data!!.fileList!![0].type)
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![1].path, edfDownloadModel.data!!.fileList!![1].type)
            }
            if (edfDownloadModel.data!!.fileList!!.size == 1) {
                ImageDownload(this).execute(edfDownloadModel.data!!.fileList!![0].path, edfDownloadModel.data!!.fileList!![0].type)
            }
        } else {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.patient_medical_history_date_eeg_monitoring)
                    .setMessage(edfDownloadModel.message.toString())
                    .setPositiveButton(R.string.common_0001, View.OnClickListener { requireActivity().onBackPressed() })
                    .setCancelable(false)
                    .show()
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: ReplayEEGChartContract.Presenter?) {}

    override fun onItemConvertEdfDoneEvent(mode: Int, name: String) {
        TODO("Not yet implemented")
    }

    override fun onItemConvertDoneEvent(mode: Int) {}
    override fun onItemConvertFail(mode: Int) {}
    override fun onItemAllDelete() {}
    override fun onDownLoadDoneEvent(fileName: File?, mode: String?, mPreDownloadSuccess: Boolean?) {
        Log.d("onDownLoadDoneEvent : ", "$mPreDownloadSuccess File : $fileName")
        if (isAdded) {
            mFileDownloadCount++
            if (mode == Constants.MODE_PPG) {
                if (mPreDownloadSuccess!!) {
                    mDownloadPPG = 2
                    setPPGFile(fileName!!)
                } else {
                    mDownloadPPG = 1
                }
            } else if (mode == Constants.MODE_EC) {
                if (mPreDownloadSuccess!!) {
                    mDownloadEC = 2
                    loadEDF(fileName!!, Constants.MODE_EC) //                loadEDF(File("/data/user/0/com.imedisync.isyncwave/files/edf_ec.edf"), Constants.MODE_EC)
                } else {
                    mDownloadEC = 1
                }
            } else if (mode == Constants.MODE_EO) {
                if (mPreDownloadSuccess!!) {
                    mDownloadEO = 2
                    loadEDF(fileName!!, Constants.MODE_EO)
                } else {
                    mDownloadEO = 1
                }
            }
            if (edfDownloadModel!!.data!!.fileList!!.size == 3) {
                if (mFileDownloadCount == 3) {
                    if (mDownloadPPG == 1 && mDownloadEC == 1 && mDownloadEO == 1) { //전부실패
                        CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.common_0008), getString(R.string.error_file_not_found))
                    } else {
                        setDownloadResultList()
                    }
                }
            } else if (edfDownloadModel!!.data!!.fileList!!.size == 2) {
                if (mFileDownloadCount == 2) {
                    if (mDownloadPPG <= 1 && mDownloadEC <= 1 && mDownloadEO <= 1) { //전부실패
                        CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.common_0008), getString(R.string.error_file_not_found))
                    } else {
                        setDownloadResultList()
                    }
                }
            } else if (edfDownloadModel!!.data!!.fileList!!.size == 1) {
                if (mFileDownloadCount == 1) {
                    setDownloadResultList()
                }
            } else {
                Toast.makeText(GlobalApplication.instance, R.string.chart_replay_download_file_text, Toast.LENGTH_LONG)
                requireActivity().onBackPressed()
            }
        }
    }

    private fun setDownloadResultList() {
        var isFile = true
        if (mDownloadPPG == 2) {
            if (mDownloadEC == 2) {
                fileMode = if (mDownloadEO == 2) {
                    Mode.EEG_ALL
                } else {
                    Mode.EC_PPG
                }
            } else {
                if (mDownloadEO == 2) {
                    fileMode = Mode.EO_PPG
                } else {
                    fileMode = Mode.PPG
                    mIsPPGMode = true
                    setPPGChart()
                    binding!!.scaleText.text = graphScalePPG.toString() + "uV"
                    binding!!.eegDragLayout.visibility = View.GONE
                    binding!!.ppgLayout.visibility = View.VISIBLE
                    binding!!.stateTextFilterView.text = getString(R.string.replay_filter_remove)
                    binding!!.selectGraphFilterState.setOnClickListener(null)
                }
            }
        } else {
            if (mDownloadEC == 2) {
                fileMode = if (mDownloadEO == 2) {
                    Mode.EC_EO
                } else {
                    Mode.EC
                }
            } else {
                if (mDownloadEO == 2) {
                    fileMode = Mode.EO
                } else {
                    //ALL FAIL finish App
                    isFile = false
                }
            }
        }
        if (isFile) {
            setPopupList()
        } else {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.common_0008), getString(R.string.error_file_not_found))
        }
    }

    private fun setTitle() {
        binding!!.chart1Text.text = ChannelModel.channel[0]
        binding!!.chart2Text.text = ChannelModel.channel[1]
        binding!!.chart3Text.text = ChannelModel.channel[2]
        binding!!.chart4Text.text = ChannelModel.channel[3]
        binding!!.chart5Text.text = ChannelModel.channel[4]
        binding!!.chart6Text.text = ChannelModel.channel[5]
        binding!!.chart7Text.text = ChannelModel.channel[6]
        binding!!.chart8Text.text = ChannelModel.channel[7]
        binding!!.chart9Text.text = ChannelModel.channel[8]
        binding!!.chart10Text.text = ChannelModel.channel[9]
        binding!!.chart11Text.text = ChannelModel.channel[10]
        binding!!.chart12Text.text = ChannelModel.channel[11]
        binding!!.chart13Text.text = ChannelModel.channel[12]
        binding!!.chart14Text.text = ChannelModel.channel[13]
        binding!!.chart15Text.text = ChannelModel.channel[14]
        binding!!.chart16Text.text = ChannelModel.channel[15]
        binding!!.chart17Text.text = ChannelModel.channel[16]
        binding!!.chart18Text.text = ChannelModel.channel[17]
        binding!!.chart19Text.text = ChannelModel.channel[18]
        binding!!.chart19Text.visibility = View.VISIBLE
        binding!!.chart19.visibility = View.VISIBLE
    }

    private fun bananaFilter() {
        binding!!.chart1Text.text = ChannelModel.channel[0].toString() + "-" + ChannelModel.channel[3]
        binding!!.chart2Text.text = ChannelModel.channel[3].toString() + "-" + ChannelModel.channel[8]
        binding!!.chart3Text.text = ChannelModel.channel[8].toString() + "-" + ChannelModel.channel[13]
        binding!!.chart4Text.text = ChannelModel.channel[13].toString() + "-" + ChannelModel.channel[17]
        binding!!.chart5Text.text = ChannelModel.channel[1].toString() + "-" + ChannelModel.channel[5]
        binding!!.chart6Text.text = ChannelModel.channel[5].toString() + "-" + ChannelModel.channel[10]
        binding!!.chart7Text.text = ChannelModel.channel[10].toString() + "-" + ChannelModel.channel[15]
        binding!!.chart8Text.text = ChannelModel.channel[15].toString() + "-" + ChannelModel.channel[18]
        binding!!.chart9Text.text = ChannelModel.channel[0].toString() + "-" + ChannelModel.channel[2]
        binding!!.chart10Text.text = ChannelModel.channel[2].toString() + "-" + ChannelModel.channel[7]
        binding!!.chart11Text.text = ChannelModel.channel[7].toString() + "-" + ChannelModel.channel[12]
        binding!!.chart12Text.text = ChannelModel.channel[12].toString() + "-" + ChannelModel.channel[17]
        binding!!.chart13Text.text = ChannelModel.channel[1].toString() + "-" + ChannelModel.channel[6]
        binding!!.chart14Text.text = ChannelModel.channel[6].toString() + "-" + ChannelModel.channel[11]
        binding!!.chart15Text.text = ChannelModel.channel[11].toString() + "-" + ChannelModel.channel[16]
        binding!!.chart16Text.text = ChannelModel.channel[16].toString() + "-" + ChannelModel.channel[18]
        binding!!.chart17Text.text = ChannelModel.channel[4].toString() + "-" + ChannelModel.channel[9]
        binding!!.chart18Text.text = ChannelModel.channel[9].toString() + "-" + ChannelModel.channel[14]
        setECBananaData(0, 0, 3)
        setECBananaData(1, 3, 8)
        setECBananaData(2, 8, 13)
        setECBananaData(3, 13, 17)
        setECBananaData(4, 1, 5)
        setECBananaData(5, 5, 10)
        setECBananaData(6, 10, 15)
        setECBananaData(7, 15, 18)
        setECBananaData(8, 0, 2)
        setECBananaData(9, 2, 7)
        setECBananaData(10, 7, 12)
        setECBananaData(11, 12, 17)
        setECBananaData(12, 1, 6)
        setECBananaData(13, 6, 11)
        setECBananaData(14, 11, 16)
        setECBananaData(15, 16, 18)
        setECBananaData(16, 4, 9)
        setECBananaData(17, 9, 14)
    }

    private fun transverseFilter() {
        binding!!.chart1Text.text = ChannelModel.channel[2].toString() + "-" + ChannelModel.channel[0]
        binding!!.chart2Text.text = ChannelModel.channel[0].toString() + "-" + ChannelModel.channel[1]
        binding!!.chart3Text.text = ChannelModel.channel[1].toString() + "-" + ChannelModel.channel[6]
        binding!!.chart4Text.text = ChannelModel.channel[2].toString() + "-" + ChannelModel.channel[3]
        binding!!.chart5Text.text = ChannelModel.channel[3].toString() + "-" + ChannelModel.channel[4]
        binding!!.chart6Text.text = ChannelModel.channel[4].toString() + "-" + ChannelModel.channel[5]
        binding!!.chart7Text.text = ChannelModel.channel[5].toString() + "-" + ChannelModel.channel[6]
        binding!!.chart8Text.text = ChannelModel.channel[7].toString() + "-" + ChannelModel.channel[8]
        binding!!.chart9Text.text = ChannelModel.channel[8].toString() + "-" + ChannelModel.channel[9]
        binding!!.chart10Text.text = ChannelModel.channel[9].toString() + "-" + ChannelModel.channel[10]
        binding!!.chart11Text.text = ChannelModel.channel[10].toString() + "-" + ChannelModel.channel[11]
        binding!!.chart12Text.text = ChannelModel.channel[12].toString() + "-" + ChannelModel.channel[13]
        binding!!.chart13Text.text = ChannelModel.channel[13].toString() + "-" + ChannelModel.channel[14]
        binding!!.chart14Text.text = ChannelModel.channel[14].toString() + "-" + ChannelModel.channel[15]
        binding!!.chart15Text.text = ChannelModel.channel[15].toString() + "-" + ChannelModel.channel[16]
        binding!!.chart16Text.text = ChannelModel.channel[12].toString() + "-" + ChannelModel.channel[17]
        binding!!.chart17Text.text = ChannelModel.channel[17].toString() + "-" + ChannelModel.channel[18]
        binding!!.chart18Text.text = ChannelModel.channel[18].toString() + "-" + ChannelModel.channel[16]
        setTransverseData(0, 2, 0)
        setTransverseData(1, 0, 1)
        setTransverseData(2, 1, 6)
        setTransverseData(3, 2, 3)
        setTransverseData(4, 3, 4)
        setTransverseData(5, 4, 5)
        setTransverseData(6, 5, 6)
        setTransverseData(7, 7, 8)
        setTransverseData(8, 8, 9)
        setTransverseData(9, 9, 10)
        setTransverseData(10, 10, 11)
        setTransverseData(11, 12, 13)
        setTransverseData(12, 13, 14)
        setTransverseData(13, 14, 15)
        setTransverseData(14, 15, 16)
        setTransverseData(15, 12, 18)
        setTransverseData(16, 17, 18)
        setTransverseData(17, 18, 16)
    }

    private fun setTransverseData(listNum: Int, str1: Int, str2: Int) {
        if (binding!!.stateTextView.text.toString().contains("EC")) {
            selectMode = Mode.EC_TRANSVERSE
            for (position in ECList!![0].indices) {
                filterList!![listNum].add(Entry(filterList!![listNum].size.toFloat(), (ECList!![str1][position].y - ECList!![str2][position].y)))
            }
            if (listNum == 17) {
                setChartData(Mode.EC_TRANSVERSE)
            }
//            setChartData(Mode.EC_TRANSVERSE)
        } else if (binding!!.stateTextView.text.toString().contains("EO")) {
            selectMode = Mode.EO_TRANSVERSE
            for (position in ECList!![0].indices) {
                filterList!![listNum].add(Entry(filterList!![listNum].size.toFloat(), (EOList!![str1][position].y - EOList!![str2][position].y)))
            }
            if (listNum == 17) {
                setChartData(Mode.EO_TRANSVERSE)
            }
        }
        binding!!.chart19Text.visibility = View.GONE
        binding!!.chart19.visibility = View.GONE
    }

    private fun setECBananaData(listNum: Int, str1: Int, str2: Int) {
        if (binding!!.stateTextView.text.toString().contains("EC")) {
            selectMode = Mode.EC_BANANA
            for (position in ECList!![0].indices) {
                filterList!![listNum].add(Entry(filterList!![listNum].size.toFloat(), (ECList!![str1][position].y - ECList!![str2][position].y)))
            }
            if (listNum == 17) {
                setChartData(Mode.EC_BANANA)
            }
        } else if (binding!!.stateTextView.text.toString().contains("EO")) {
            selectMode = Mode.EO_BANANA
            for (position in EOList!![0].indices) {
                filterList!![listNum].add(Entry(filterList!![listNum].size.toFloat(), (EOList!![str1][position].y - EOList!![str2][position].y)))
            }
            if (listNum == 17) {
                setChartData(Mode.EO_BANANA)
            }
        }
        binding!!.chart19Text.visibility = View.GONE
        binding!!.chart19.visibility = View.GONE
    }

    var filterOnclickListener = View.OnClickListener { selectFilterState() }
    var stateOnclickListener = View.OnClickListener { selectState() }

    fun timestampDialog(view: View?) {
        if (adapter!!.itemCount == 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.no_stamp_data))
        } else {
            if (binding!!.timestampRecyclerView.visibility == View.VISIBLE) binding!!.timestampRecyclerView.visibility = View.GONE else binding!!.timestampRecyclerView.visibility = View.VISIBLE
        }
    }

    override fun onPause() {
        super.onPause()

        if (mIsPause) {
            if (binding!!.seekBar.progress == totalTime) binding!!.seekBar.progress = 0
//            mIsPause = false
//            DrawEEGMeasureTime(binding!!.seekBar.progress.toLong())
//            binding!!.pauseButton.visibility = View.VISIBLE
//            binding!!.startButton.visibility = View.GONE
//            binding!!.playButton.visibility = View.GONE
        } else {
//                stopTimer();
            mIsPause = true
            eegMeasureCountDownTimer!!.cancel()
            binding!!.pauseButton.visibility = View.GONE
            binding!!.startButton.visibility = View.GONE
            binding!!.playButton.visibility = View.VISIBLE
        }
    }

    companion object {
        private const val TAG = "ReplayEdfChartFragment"
    }
}