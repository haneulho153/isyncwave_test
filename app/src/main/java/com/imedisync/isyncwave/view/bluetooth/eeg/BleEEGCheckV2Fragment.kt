package com.imedisync.isyncwave.view.bluetooth.eeg

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.OnClickListener
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.widget.GridLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.children
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.data.Entry
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.FFT.FrequencySimpleScanner
import com.imedisync.isyncwave.common.application.Global
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.CommonProgress
import com.imedisync.isyncwave.common.layout.widget.MeasureSettingDialog
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.layout.widget.list.NumberPikerDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Geometries
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.StringUtil
import com.imedisync.isyncwave.common.util.iSyncMeUtil
import com.imedisync.isyncwave.databinding.FragmentBleEegCheckV2Binding
import com.imedisync.isyncwave.measure.ActiveMeasure
import com.imedisync.isyncwave.model.brain.ChannelModel
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.signal.BLEAdapter
import com.imedisync.isyncwave.signal.BLESignalLoader
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.signal.device.WaveBatteryCallback
import com.imedisync.isyncwave.signal.device.WaveConnectionStatusListener
import com.imedisync.isyncwave.signal.files.ASignalWriter
import com.imedisync.isyncwave.signal.files.EdfSignalWriter
import com.imedisync.isyncwave.signal.files.RawSignalWriter
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.models.BatteryModel
import com.imedisync.isyncwave.signal.models.EegSampleFrame
import com.imedisync.isyncwave.signal.models.InfiniteModeMeasureController
import com.imedisync.isyncwave.signal.models.MeasureModeChangeCallback
import com.imedisync.isyncwave.signal.models.ModeMeasureController
import com.imedisync.isyncwave.signal.models.PpgSampleFrame
import com.imedisync.isyncwave.signal.models.TimeStampModel
import com.imedisync.isyncwave.signal.models.TimerModeMeasureController
import com.imedisync.isyncwave.signal.sqi.BadEpochListener
import com.imedisync.isyncwave.signal.sqi.PpgSqi
import com.imedisync.isyncwave.signal.status.EyeStatus
import com.imedisync.isyncwave.signal.status.Mode
import com.imedisync.isyncwave.signal.status.PlayStatus.PAUSE
import com.imedisync.isyncwave.signal.status.PlayStatus.PLAYING
import com.imedisync.isyncwave.signal.status.PlayStatus.STOP
import com.imedisync.isyncwave.signal.status.RecodingStatus
import com.imedisync.isyncwave.signal.status.SettingTypeStatus
import com.imedisync.isyncwave.signal.view.IconBadQualityInfo
import com.imedisync.isyncwave.signal.view.IconBadQualityShowingManager
import com.imedisync.isyncwave.signal.view.TimestampButton
import com.imedisync.isyncwave.signal.view.TimestampClickListener
import com.imedisync.isyncwave.signal.viewmodels.TimestampedViewModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.eeg.complete.BleCompleteFragment
import com.imedisync.isyncwave.view.bluetooth.eeg.tab.ShareTabViewModel
import com.orhanobut.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.invoke
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.collections4.queue.CircularFifoQueue
import java.io.File
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.util.UUID
import kotlin.math.round


// 2gb 이상의 용량을 확보 해야 함

class BleEEGCheckV2Fragment : BaseFragment(), OnClickListener, ConnectActivity.onKeyBackPressedListener, FrameReference, WaveBatteryCallback, WaveConnectionStatusListener,
BadEpochListener {

    companion object {
        private val TAG = BleEEGCheckV2Fragment::class.java.simpleName
    }

    private lateinit var mBinding: FragmentBleEegCheckV2Binding

    private lateinit var viewModel: BleEEGCheckViewModel
    private lateinit var timestampViewModel: TimestampedViewModel
    private val shareTabViewModel: ShareTabViewModel by activityViewModels()

    var mCommonProgress: CommonProgress? = null

    private var graphScalePPG = 15
    private var graphScaleEEG = 700
    private var mBackPressPopup: AlertDialog? = null
    private var mWaitingDialog: NPMobileAlertDialog.Builder? = null
    var errorCount = 0
    private var mUploadType = "AL"
    private var fileNameEC = ""
    private var fileNameEO = ""
    private var fileNamePPG = ""

    private var eegX = 0f
    private var ppgX = 0f

    private val ble = BLEAdapter.sharedInstance()
    private lateinit var loader: BLESignalLoader

    // NOTE: writer를 생성 하는 시점에 begin time 관련 설정들이 헤더에 동시에 설정 되기 때문에
    //  가급적 실제로 raw 데이터를 저장 하는 시점에 인스턴스를 생성하는게 좋음
    private var isRecorded = false
    private var notchData = SharedPreferencesUtil.filterValue

    var titleState = HashMap<SettingTypeStatus, Boolean>()
    private val measurePair = UUID.randomUUID().toString()

    private val ppgRawWriter by lazy {
        RawSignalWriter.Builder().reference(File(GlobalApplication.instance!!.filesDir, "ppg.raw"))
            .header(ASignalWriter.ppgHeader()).restore(true).build() as RawSignalWriter
    }

    private val eegRawWriter by lazy {
        isRecorded = true
        RawSignalWriter.Builder().reference(File(GlobalApplication.instance!!.filesDir, "eeg.raw"))
            .header(ASignalWriter.eegHeader()).restore(true).build() as RawSignalWriter
    }

    private val eegSampleFrame = EegSampleFrame()
    private val ppgSampleFrame = PpgSampleFrame()

    private lateinit var activeMeasure: ActiveMeasure
    private val batteryModel = BatteryModel()
    private lateinit var measureController: ModeMeasureController

    private var ignoreDuplicateTouches = false
    private val ignoreDuplicateTouchesHandler = Handler(Looper.getMainLooper())
    private lateinit var badQualityShowingManager: IconBadQualityShowingManager

    private var list_measureDataTesting:ArrayList<MeasureDataTesting> = ArrayList()


    @SuppressLint("SetTextI18n")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val info = ActiveMeasure.prevMeasure(requireContext())
        if (info != null) {
            SharedPreferencesUtil.measurePatientId = info.patientId
            SharedPreferencesUtil.measurePatientChartNumber = info.chartNo
            SharedPreferencesUtil.measurePatientFirstName = info.patientFirstName
            SharedPreferencesUtil.measurePatientLastName = info.patientLastName
            SharedPreferencesUtil.measureDoctorUID = info.doctorId
            activeMeasure = info
        } else {
            activeMeasure =
                ActiveMeasure.createNewMeasure(requireContext()
                    , "PatientId"
                    , "iMediSync"
                    , "iMediSync"
                    , "0000001"
                    , "iMediSync"
                )
        }

        val metrics = resources.displayMetrics
        eegSampleFrame.initSampleInterval(metrics.widthPixels)
        ppgSampleFrame.initSampleInterval(metrics.widthPixels)

        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_ble_eeg_check_v2, container, false)
        mBinding.realtimeChartView.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            if (eegX == 0f) {
                eegX = -v.width.toFloat()
                ppgX = -v.width.toFloat()
            }
        }
        mBinding.measureBadEpochEeg.iconInfo = IconBadQualityInfo.eegInfo()
        mBinding.measureBadEpochPpg.iconInfo = IconBadQualityInfo.ppgInfo()
        badQualityShowingManager = IconBadQualityShowingManager(
            mBinding.measureBadEpochEeg.badQualityLayout,
            mBinding.measureBadEpochPpg.badQualityLayout,
        )

        mBinding.textBox.menuLayout.addOnLayoutChangeListener { _, left, _, _, _, _, _, _, _ ->
            val w = left - mBinding.eegChartLayout.width
            eegSampleFrame.changeWindow(w)
            ppgSampleFrame.changeWindow(w)
            mBinding.realtimeChartView.setVisibleWidth(w)
            mBinding.realtimeChartView.setChartMaxWidth(eegSampleFrame.visibleSamples)
            mBinding.ppgChart.setVisibleWidth(w)
            mBinding.ppgChart.setChartMaxWidth(ppgSampleFrame.visibleSamples)
        }

        mBinding.mainMenuDropdown.setOnClickListener {
            viewModel.toggleWidePanel()
        }

        viewModelStore.clear()
        activity?.viewModelStore?.clear()

        viewModel = ViewModelProvider(this)[BleEEGCheckViewModel::class.java]
        timestampViewModel = ViewModelProvider(this)[TimestampedViewModel::class.java]
        timestampViewModel.setNeedsSecondsSplit(false)
        timestampViewModel.initAnnotationChannel(File(GlobalApplication.instance!!.filesDir, "marker.raw"))
        mBinding.lifecycleOwner = this
        lifecycle.addObserver(viewModel)
        mBinding.viewModel = viewModel
        mBinding.textBox.viewModel = viewModel

        CommonUtil.statusbarVisibility(requireContext(), false)
        Global.currentSubTab =
            Global.SubTab.MEASURE //        iSyncMeSoundPlayer.initSounds(context)
        viewModel.setChannelList(requireArguments().getSerializable(Constants.EXTRAS_PATIENT_IMPEDANCE_VALUE) as Map<String?, Any?>)

        viewModel.initValue()
        for (i in 0 until 20){
            list_measureDataTesting.add(MeasureDataTesting())

        }


        initUI()
        initObserver()

        ble.addStatusListener(this) // 배터리 표시
        ble.batteryStatus(this)
        ble.setBioListener(loader)
        loader.sqi = sqi
        loader.setBadEpochListener(this)
        loader.setListener(object : BLESignalLoader.SignalListener {
            override fun listen(containers: Array<FileSignalLoader.SignalContainer>, signalType: BLESignalLoader.SignalType, referenceTime: Long) {
                eegX += round(samplesInSecond() * 4)
                ppgX += round(samplesInSecond() * 2)

                synchronized(this) {
                    timestampViewModel.timeGoesBy(16)

                    if (viewModel.recordingStatus.value == RecodingStatus.RECODE) {
                        if (!byPass) {
                            measureController.timeGoesBy(16)
                        }
                    }
                    try {
                        if (signalType == BLESignalLoader.SignalType.EEG) { // 품질검수 필수 사항 : 함수명 변경 금지 22.07.27  by 윤아영

                            mBinding.realtimeChartView.addSignal(containers.map { it.signals.toTypedArray() }, referenceTime)
//                            //test 출력 대이타
                            lifecycleScope.launch(Dispatchers.Default)  {
                                mBinding.run {
                                    try {
                                        containers.forEachIndexed { index, con ->
                                            con.signals.toTypedArray().forEach {
                                                list_measureDataTesting[index].addEegDataCollection(it)
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Logger.e(e.printStackTrace().toString())
                                    }
                                }
                            }
                        }

                        lifecycleScope.launch(Dispatchers.Default)  {
                            if (signalType == BLESignalLoader.SignalType.PPG) {

                                if (containers.isNotEmpty()) {
                                    val con = containers.first()
                                    mBinding.ppgChart.addSignal(con.signals.toTypedArray())
                                    mBinding.ppgChart.invalidate()


                                }
                            }
                            withContext(Dispatchers.Main){
                                mBinding.textBox.buttonTimesPicker.text = measureController.appearanceTime

                            }
                        }
                        lifecycleScope.launch(Dispatchers.Default)  {
                            if (signalType == BLESignalLoader.SignalType.PPG_RAW) {

                                if (containers.isNotEmpty()) {

                                    //PPG test 출력 데이타
                                    mBinding.run{
                                        try {
                                            containers.forEachIndexed { index, con ->
                                                con.signals.toTypedArray().forEach {
                                                    list_measureDataTesting[19].addEegDataCollection(it)
                                                }
                                            }
                                        } catch (e: Exception) {
                                            Logger.e(e.printStackTrace().toString())
                                        }
                                    }
                                }
                            }
                            withContext(Dispatchers.Main){
                                mBinding.textBox.buttonTimesPicker.text = measureController.appearanceTime

                            }
                        }
                    } catch (e: Exception) {
                        Logger.e(e.printStackTrace().toString())
                    }
                    timestampViewModel.needsLayout()
                }
            }
        })


        lifecycleScope.launch(Dispatchers.Default) {
            while (true) {
                if (viewModel.playStatus.value == PLAYING) {
                    delay(MeasureDataTesting.MEASURE_SECOND.toLong() * 1000)//10초로 변경
                    mBinding?.run {
                        if (!mBinding.textBox.switchHRVView.isChecked) {
                            for (i in 0 until 19) {
                                val list250 = arrayListOf<Float>()
                                list250.addAll(list_measureDataTesting[i].getData().toList())

                                var hz = setECEEGFile(list250)

                                list_measureDataTesting[i].setDataAverageInit()

                                withContext(Dispatchers.Main) {
                                    scrollViewTestDataValueHz.getChildAt(i).let {
                                        if (it is TextView) {
                                            it.text = "${ hz }Hz "
                                        }
                                    }
                                }
                            }
                        } else {
                            val list250 = arrayListOf<Float>()
                            list250.addAll(list_measureDataTesting[19].getData().toList())

                            var hz = setECEEGFile(list250)

                            list_measureDataTesting[19].setDataAverageInit()

                            withContext(Dispatchers.Main) {
                                scrollViewTestDataValueHz.getChildAt(19).let {
                                    if (it is TextView) {
                                        it.text = "${ hz }Hz "
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch(Dispatchers.Default) {
            while (true) {
                if(viewModel.playStatus.value == PLAYING){
                    delay(MeasureDataTesting.MEASURE_SECOND.toLong() * 1000 )//10초로 변경
                    mBinding?.run {
                        if (!mBinding.textBox.switchHRVView.isChecked) {
                            for (i in 0 until 19) {
                                withContext(Dispatchers.Main){
                                    scrollViewTestDataValue.getChildAt(i).let {
                                        if (it is TextView) {//String.format("(%.2f, %.2f)", (Float) first, (Float) second)

                                            var maxMin = list_measureDataTesting[i].getEegDataMaxMin()

                                            it.text = "${ChannelModel.channel[i]}  " +
                                                    "    " +
                                                    "  MAX : ${ String.format("%.2f",maxMin.first) }µV " +
                                                    "    " +
                                                    "  MIN : ${ String.format("%.2f",maxMin.second) }µV"
                                        }
                                    }
                                }
                            }
                        } else {
                            withContext(Dispatchers.Main){
                                scrollViewTestDataValue.getChildAt(19).let {
                                    if (it is TextView) {
                                        var maxMin = list_measureDataTesting[19].getEegDataMaxMin()
                                        it.text = "PPG " +
                                                "    " +
                                                " MAX : ${String.format("%.2f",maxMin.first)}µV " +
                                                "    " +
                                                "  MIN : ${String.format("%.2f",maxMin.second)}µV"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return mBinding.root
    }

    private var ECList: java.util.ArrayList<Entry>? = java.util.ArrayList<Entry>()

    private fun setECEEGFile(rowData :List<Float>) :Float{
        try {
            rowData.forEachIndexed { index, it ->
                if (it != null) {
                    val entry = Entry(index.toFloat(), it)
                    ECList!!.add(entry)
                }
            }
            return CalFreqSignalData()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
            return 0f
        }
    }

    private fun CalFreqSignalData() : Float{
        val mFreQ = FrequencySimpleScanner()
        if(ECList == null) return 0f
        val mFP1Data: List<Entry> = ECList!!
        val mOutPutData = mFreQ.extractFrequency(mFP1Data, 250)

        return mOutPutData[0]
    }


    private val sqi: PpgSqi by lazy { PpgSqi(requireContext()) }
    private fun buttonEnable(boolean: Boolean) {
        mBinding.textBox.buttonMeasureControlButton.isEnabled = boolean
        mBinding.textBox.buttonMeasureRecordButton.isEnabled = boolean
        mBinding.textBox.buttonMeasureStop.isEnabled = boolean
    }

    private var byPass = false

    private fun finishTimerMode() { // 측정을 더이상 진행 할 수 없을때 (타이머 모드, 모든 모드 순회)
        // 강제로 플레이 상태를 멈춰준다.
        CoroutineScope(Dispatchers.Main).launch {
            viewModel.allStopPlayAndRecord() // todo 완료를 알리는 다이얼로그 띄워야 함
        }
    }

    private fun initUI() {
        mCommonProgress =
            CommonProgress.Builder(context, CommonProgress.ProgressType.View).setActivity(activity)
                .build()
        mCommonProgress!!.show()

        mWaitingDialog = NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_edf_upload_popup, null))

        Log.d("frequency ? ", notchData.toString())

        val frequency =
            if (notchData == 50) NoiseFrequency.FREQUENCY_50 else NoiseFrequency.FREQUENCY_60

        loader = BLESignalLoader.Builder().frequency(frequency)
            .waveDevice(ble.waveDevice!!).build()

        mBinding.textBox.hz50Notch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                loader.setFrequency(NoiseFrequency.FREQUENCY_50)
            }
        }
        mBinding.textBox.hz60Notch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                loader.setFrequency(NoiseFrequency.FREQUENCY_60)
            }
        }

        mBinding.textBox.exitButton.setOnClickListener {
            onBackPressed()
        }

        mBinding.textBox.eegSetting.setOnClickListener {
            if (!ignoreDuplicateTouches) {
                ignoreDuplicateTouches = true
                ignoreDuplicateTouchesHandler.postDelayed({
                    ignoreDuplicateTouches = false
                }, 1000)
                val dialog = MeasureSettingDialog.Builder(context, requireActivity(), true).show()
                dialog.window?.setLayout(CommonUtil.convertDpToPx(700f, requireContext()), ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        titleState()

        val mTimerRotation =
            RotateAnimation(0F, (-90).toFloat(), Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
        mTimerRotation.fillAfter = true

        mBinding.ppgChart.setChartHeight(graphScalePPG)
        mBinding.ppgChart.setVisibleHeight(Geometries.dpToPx(requireContext(), 250))
        mBinding.textBox.moreEvent.setOnClickListener {
            validationNPMobileAlertDialog(R.layout.dialog_measure_event, getString(R.string.event_dialog_contents), R.string.common_0001, R.string.common_0001).show()
        }

        mBinding.textBox.timeScroll.setOnScrollChangeListener { _, _, _, _, _ ->
            shadowHint(false)
        }

        /**
         * 센서 수치 표시
         * textView 설정.
         */
        mBinding.apply{

            for(i in 0 until 20){
                val textView = TextView(context)
                textView.layoutParams = textViewTestDataValue.layoutParams
                textView.textSize = CommonUtil.pxToDp(textViewTestDataValue.textSize, requireContext())
                textView.setTextColor(Color.RED)
                scrollViewTestDataValue.addView(textView)
            }
            (scrollViewTestDataValue.getChildAt(19) as TextView).visibility = GONE

            for(i in 0 until 20){
                val textView = TextView(context)
                textView.layoutParams = textViewTestDataValueHz.layoutParams
                textView.textSize = CommonUtil.pxToDp(textViewTestDataValueHz.textSize, requireContext())
                textView.setTextColor(Color.RED)
                scrollViewTestDataValueHz.addView(textView)
            }
            (scrollViewTestDataValueHz.getChildAt(19) as TextView).visibility = GONE
        }
    }

    private fun shadowHint(nextTurn: Boolean) {
        if (nextTurn) {
            Handler(Looper.getMainLooper()).post {
                applyShadow()
            }
        } else {
            applyShadow()
        }

    }
    private fun applyShadow() {
        val isWide = viewModel.flexibleLayoutGuide.value?.isWide == true
        if (isWide) {
            mBinding.textBox.downHint.visibility = GONE
            mBinding.textBox.topHint.visibility = GONE
        } else {
            val b = mBinding.textBox.timeScroll.canScrollVertically(1)
            val t = mBinding.textBox.timeScroll.canScrollVertically(-1)

            mBinding.textBox.downHint.visibility = if (b) VISIBLE else GONE
            mBinding.textBox.topHint.visibility = if (t) VISIBLE else GONE
        }
    }

    private fun filterValue() {
        if (SharedPreferencesUtil.filterValue == 50) {
            mBinding.textBox.hz50Notch.isChecked = true
        } else if (SharedPreferencesUtil.filterValue == 60) {
            mBinding.textBox.hz60Notch.isChecked = true
        }
    }

    private fun setTimeInit() {
        timestampViewModel.clear()

        val toggleEcEo = mBinding.textBox.timestampContainer.children.toList()
            .first { (it as? TimestampButton)?.isDefaultStamp == true } as TimestampButton

        val isFirstEc = shareTabViewModel.ecFirst.value == true
        if (isFirstEc) {
            if (toggleEcEo.tag.equals("EO")) toggleEcEo.forceToggle()
            toggleEcEo.tag= "EC"
            timestampViewModel.setDefaultStampEcFirst()
        } else {
            if (toggleEcEo.tag.equals("EC")) toggleEcEo.forceToggle()
            toggleEcEo.tag = "EO"
            timestampViewModel.setDefaultStampEoFirst()
        }
        val flag = shareTabViewModel.ecCheck.value!! && shareTabViewModel.eoCheck.value!!
        val isTimer = shareTabViewModel.settingTimeType.value!!.not()
        timestampViewModel.setDefaultStampSingleMode(!flag && isTimer)
        toggleEcEo.invalidate()
    }

    private fun initObserver() {

        shareTabViewModel.setChangeScale(graphScalePPG)
        shareTabViewModel.setChangeScale(graphScaleEEG)
        viewModel.enablePlayButtonStatus.observe(viewLifecycleOwner) {
            buttonEnable(it)
        }

        mBinding.textBox.heightText.setOnClickListener {
            val nowStatus =
                if (mBinding.textBox.switchHRVView.isChecked) Constants.MODE_PPG else Constants.MODE_EC

            NumberPikerDialog.Builder(context, object : NumberPikerDialog.Builder.ICustomDialogEventListener {
                override fun customDialogEvent(mData: String?) {
                    mData ?: return
                    try {
                        if (mBinding.textBox.switchHRVView.isChecked) {
                            graphScalePPG = mData.toInt()
                            shareTabViewModel.setChangeScale(graphScalePPG)
                            mBinding.ppgChart.setChartHeight(graphScalePPG)
                        } else {
                            graphScaleEEG = mData.toInt()
                            shareTabViewModel.setChangeScale(graphScaleEEG)
                            mBinding.realtimeChartView.setChartHeight(graphScaleEEG)
                        }
                    }catch (e :Exception){
                        e.printStackTrace()
                    }

                }
            }).setScaleLayoutView(nowStatus, LayoutInflater.from(context)
                .inflate(R.layout.number_picker_scale, null), 0, shareTabViewModel.changeScale.value!!, CommonUtil.displaySize.x - CommonUtil.convertDpToPx(228f, requireContext()) - CommonUtil.convertDpToPx(228f, requireContext()), mBinding.textBox.menuLayout.bottom)
                .setCancelable(true).show()
        }

        shareTabViewModel.changeScale.observe(viewLifecycleOwner) {
            mBinding.textBox.heightText.text = it.toString() + "uV"
        }

        viewModel.bluetoothStatus.observe(viewLifecycleOwner) {
            if (it) mBinding.textBox.icBluetooth.setBackgroundResource(R.drawable.icon_bluetooth)
            else mBinding.textBox.icBluetooth.setBackgroundResource(R.drawable.bluetooth_cancel)
        }

        //PPG보기
        shareTabViewModel.changePPGMode.observe(viewLifecycleOwner) {
            val children = mBinding.eegChartLayout.children.toList()
            for (i in 1 until children.size) {
                children[i].visibility = if (it) View.GONE else View.VISIBLE
            }

            if (it) {
                (children.first() as TextView).text = "PPG"
                mBinding.realtimeChartView.setRunning(false)
                mBinding.ppgChart.visibility = View.VISIBLE
                shareTabViewModel.setChangeScale(graphScalePPG)
            } else {
                (children.first() as TextView).text = "Fp1"
                mBinding.ppgChart.visibility = View.GONE
                mBinding.realtimeChartView.setRunning(true)
                shareTabViewModel.setChangeScale(graphScaleEEG)
            }


            loader.changeSignalType(if (it) BLESignalLoader.SignalType.PPG else BLESignalLoader.SignalType.EEG)
        }

        //infinity 측정타입
        shareTabViewModel.settingTimeType.observe(viewLifecycleOwner) {
            it ?: return@observe
            viewModel.countUpFlag = it

            if (it) {
                measureController = InfiniteModeMeasureController()
                mBinding.textBox.testSignalInfoText.text =
                    getString(R.string.eeg_measure_setting_countup_title)
            } else {
                val c = TimerModeMeasureController()
                c.initialUnits(shareTabViewModel.timeModel)
                c.setModeChangeCallback(object : MeasureModeChangeCallback {
                    override fun onMeasureModeChanged(mode: Mode?, playSound: Boolean) {
                        byPass = true
                        if (playSound) {
                            buttonEnable(false) // 1. 녹화상태 중단
                            CoroutineScope(Dispatchers.Main).launch {
                                mBinding.textBox.buttonMeasureRecordButton.performClick()
                            }
                        }
                        val marker = timestampViewModel.stamps.value?.first {
                            it.isDefaultModel
                        } ?: return
                        timestampViewModel.setInitialOngoingByNext(marker)
                        timestampViewModel.stopDuration(marker)
                        if (mode != null) { // ec / eo 모드로 전환
                            if (playSound) {
                                viewModel.startSound(mode)
                            }
                            val toggleEcEo = mBinding.textBox.timestampContainer.children.toList()
                                .first { b -> (b as? TimestampButton)?.isDefaultStamp == true } as TimestampButton
                            CoroutineScope(Dispatchers.Main).launch {
                                if (toggleEcEo.tag.equals("EC")) toggleEcEo.tag = "EO"
                                else toggleEcEo.tag = "EC"
                                toggleEcEo.forceToggle(true)
                            }
                        } else { // 타이머 방식 최종 측정 모드 종료 (모든 측정 완료)
                            viewModel.startSound(Mode.END)
                            finishTimerMode()
                        }

                        // 모드 전환은 우선 스킵 하려고 했던 얼럿 창이 있는지 확인하고 있다면 취소 처리
                        val skipDialog = skipDialog ?: return
                        if (skipDialog.isShowing) {
                            skipDialog.dismiss()
                            this@BleEEGCheckV2Fragment.skipDialog = null
                        }
                    }
                })
                measureController = c
                mBinding.textBox.testSignalInfoText.text =
                    getString(R.string.eeg_measure_setting_select2)
            }
            mBinding.textBox.buttonTimesPicker.text = measureController.appearanceTime
        }

        viewModel.showErrorMessage.observe(viewLifecycleOwner) {
            when (it) {
                getString(R.string.upload_file_error_dialog_msg) -> showNoFileForUploadMessage()
                else -> showUploadErrorMessage(0, it)
            }
        }

        viewModel.eegDrawMode.observe(viewLifecycleOwner) {
            when (it) {
                BleEEGCheckViewModel.EEG_DRAW_MODE.EEG_MEASURE_MODE -> {
                    mBinding.eegChartLayout.visibility = View.VISIBLE
                }
                BleEEGCheckViewModel.EEG_DRAW_MODE.EEG_CHART_GRAPH_MODE -> {
                    if (mBackPressPopup != null) mBackPressPopup!!.dismiss()
                }
                BleEEGCheckViewModel.EEG_DRAW_MODE.EEG_MEASURE_END_MODE -> {
                    CoroutineScope(Dispatchers.IO).launch {
                        val databaseDb =
                            GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!

                        databaseDb.edfFileDao().upDateUploadResponse(1, fileNameEC!!)
                        databaseDb.edfFileDao().upDateUploadResponse(1, fileNamePPG!!)
                    }
                    startFragmentEEGMeasureComplete()
                }
                BleEEGCheckViewModel.EEG_DRAW_MODE.EEG_CHART_GRAPH_END_MODE -> {
                    if (mBackPressPopup != null) mBackPressPopup!!.dismiss() //                    (context as ConnectActivity?)!!.setOnBleDisconnectListener(null)
                    ble.removeListener(this)
//                    (activity as ConnectActivity?)!!.measureEndBleServiceDisconnection()
                    uploadMeasureDataStart()
                }
                else -> {}
            }
        }

        //측정 Play 버튼
        mBinding.textBox.buttonMeasureControlButton.setOnClickListener {
            viewModel.togglePlayStatus()
        } //측정녹화 Record 버튼
        mBinding.textBox.buttonMeasureRecordButton.setOnClickListener {

            if (viewModel.recordingStatus.value == RecodingStatus.STOP) {
                if (!shareTabViewModel.settingTimeType.value!!) {
                    val currentMode = measureController.firstResponderMode
                    if (currentMode != null) {
                        viewModel.startSound(currentMode)
                    }
                } else {
                    viewModel.toggleRecordingStatus()
                }
            } else {
                viewModel.toggleRecordingStatus()
            }

            if (mBinding.textBox.eegSetting.isEnabled) {
                mBinding.textBox.eegSetting.isEnabled = false
                mBinding.textBox.hz50Notch.isEnabled = false
                mBinding.textBox.hz60Notch.isEnabled = false
            }
        }

        //중지
        mBinding.textBox.buttonMeasureStop.setOnClickListener {
            if (shareTabViewModel.settingTimeType.value == false) { //타이머
                val currentMode = measureController.firstResponderMode
                if (currentMode == Mode.EC && timestampViewModel.ecRecordedSeconds < 30) {
                    skipDialog =
                        validationNPMobileAlertDialog(R.layout.dialog_confirm_alert, getString(R.string.measure_min_time_fail_text_EC), R.string.common_0001, R.string.common_0001).show()
                } else if (currentMode == Mode.EO && timestampViewModel.eoRecordedSeconds < 30) {
                    skipDialog =
                        validationNPMobileAlertDialog(R.layout.dialog_confirm_alert, getString(R.string.measure_min_time_fail_text_EO), R.string.common_0001, R.string.common_0001).show()
                } else {
                    viewModel.endMeasure()
                }
            } else {
                if (eegRawWriter.recordingTimes() in 0..29) { //최소 30초이상 녹화해야 저장이 가능하다
                    validationNPMobileAlertDialog(R.layout.dialog_confirm_alert, getString(R.string.measure_min_time_fail_text), R.string.common_0001, R.string.common_0001).show()
                } else {
                    viewModel.endMeasure()
                }
            }
        }

        //중지 상태
        viewModel.forceQuit.observe(viewLifecycleOwner) {
            if (viewModel.forceQuit.value == true) {
                  onBackPressed()//테스트 버전은
//                if (measureController.countUnits == 0 && measureController.remainUnitTime == 0L) {
//                    // 타이머 방식이고 모든 루틴이 끝났다면 바로 저장
//                    createEdf()
//                } else {
//                    validationNPMobileAlertDialog(R.layout.dialog_common_popup, getString(R.string.measure_end_title_text), R.string.common_0012, R.string.common_0011, ::createEdf)
//                }
            }
        }

        //플레이 상태
        viewModel.playStatus.observe(viewLifecycleOwner) {
            when (it) {
                STOP -> {
                    println(" playStatus ${STOP} ")
                    setPlayBackground(false)
                }
                PAUSE -> {
                    println(" playStatus ${PAUSE} ")
                    setPlayBackground(false)
                    ble.stopBioSignal()
                    Toast.makeText(context, getString(R.string.stop_measure_toast_message), Toast.LENGTH_SHORT)
                        .show()
                }
                PLAYING -> {
                    println(" playStatus ${PLAYING} ")
                    setPlayBackground(true)
                    mBinding!!.textBox.buttonMeasureRecordButton.isEnabled = true
                    mBinding!!.textBox.buttonMeasureStop.isEnabled = true

                    ble.requestBiologicalSignal()
                    Toast.makeText(context, getString(R.string.start_measure_toast_message), Toast.LENGTH_SHORT)
                        .show()
                }
                else -> {}
            }
        }

        //녹화 상태
        viewModel.recordingStatus.observe(viewLifecycleOwner) { it ->
            context ?: return@observe
            if (it == RecodingStatus.PAUSE) { //파일 쓰기 멈춤
                mBinding.notRecordingText.visibility = View.VISIBLE
                mBinding.recFloating.visibility = View.GONE
                setRecordBackground(false)
                loader.setStoreListeners(null, null)
                Toast.makeText(context, getString(R.string.stop_measure_start_info_toast_text), Toast.LENGTH_SHORT)
                    .show()
            } else if (it == RecodingStatus.RECODE) { //파일쓰기
                mBinding.notRecordingText.visibility = View.GONE
                mBinding.recFloating.visibility = View.VISIBLE
                setRecordBackground(true)

                loader.setStoreListeners(eegRawWriter, ppgRawWriter)

                if (timestampViewModel.holdingMarker) {
                    val m = timestampViewModel.stamps.value?.find { m -> m.isDefaultModel }
                        ?: return@observe
                    val currentStamp = loader.timestampNow()
                    val store = eegRawWriter.timestamp
                    addMarker(m, currentStamp, store, true)
                    timestampViewModel.holdingMarker = false
                }
                byPass = false
                Toast.makeText(context, getString(R.string.measure_start_info_toast_text), Toast.LENGTH_SHORT)
                    .show()
            }
        }

        viewModel.eegEyeMode.observe(viewLifecycleOwner) {
            if (viewModel.recordingStatus.value == RecodingStatus.RECODE) {
                loader.setStoreListeners(eegRawWriter, ppgRawWriter)
            }
        }

        timestampViewModel.setFrameReference(this)
        timestampViewModel.markers.observe(viewLifecycleOwner) {
            mBinding.realtimeChartView.setTimeStamps(it)
        }

        timestampViewModel.onGoingStamps.observe(viewLifecycleOwner) {
            if (it.isNotEmpty()) { // EC and EO is high priority
                val modes = it.sortedWith { o1, o2 ->
                    when {
                        o1 == "EC" || o1 == "EO" -> -1
                        o2 == "EC" || o2 == "EO" -> 1
                        else -> 0
                    }
                }.reduce { acc, s -> acc + "\n" + s }.replace("EC", "Eyes closed")
                    .replace("EO", "Eyes opened")
                mBinding.textBox.textViewStatus.text = modes
            } else {
                mBinding.textBox.textViewStatus.text = ""
            }
        }

        timestampViewModel.stamps.observe(viewLifecycleOwner) {
            timeStampAddView()
        }

        mBinding.textBox.switchHRVView.setOnCheckedChangeListener { _, isChecked ->
//            mBinding.textViewTestDataValue.text =" - "
            shareTabViewModel.setChangePPGMode(isChecked)
            if(isChecked){
                mBinding?.run {
                    for (i in 0 until 19) {

                        scrollViewTestDataValue.getChildAt(i).visibility = GONE
                        scrollViewTestDataValueHz.getChildAt(i).visibility = GONE
                    }
                    scrollViewTestDataValue.getChildAt(19).visibility = VISIBLE
                    scrollViewTestDataValueHz.getChildAt(19).visibility = VISIBLE
                }
            }else{
                mBinding?.run {
                    for (i in 0 until 19) {

                        scrollViewTestDataValue.getChildAt(i).visibility = VISIBLE
                        scrollViewTestDataValueHz.getChildAt(i).visibility = VISIBLE
                    }
                    scrollViewTestDataValue.getChildAt(19).visibility = GONE
                    scrollViewTestDataValueHz.getChildAt(19).visibility = GONE
                }
            }

        }

        viewModel.flexibleLayoutGuide.observe(viewLifecycleOwner) {
            val context = context ?: return@observe
            val resources = context.resources
            val guide = it
            val params = mBinding.textBox.menuLayout.layoutParams
            val buttonSize = resources.getDimension(guide.size).toInt()
            val panelWidth = resources.getDimension(guide.panelWidth).toInt()
            mBinding.textBox.buttonMeasureControlButton.layoutParams.apply {
                width = buttonSize
                height = buttonSize
            }

            timeStampAddView()
            params.width = panelWidth

            mBinding.textBox.menuLayout.layoutParams = params
        }


        shareTabViewModel.confirm.observe(viewLifecycleOwner) {
            filterValue()
            setTimeInit()
        }
    }

    private fun timeStampAddView() {
//        mBinding.textBox.timestampContainer.removeAllViews()
        Log.d("artcow", "timeStampAddView")
        val context = context ?: return
        val guide = viewModel.flexibleLayoutGuide.value ?: return
        val timestampContainer = mBinding.textBox.timestampContainer
        val vs = context.resources.getDimension(guide.stampSize).toInt()
        val highlightMargin = Geometries.dpToPx(context, 7)

        val childrenSize = timestampContainer.childCount
        if (childrenSize == 0) {
            for (i in timestampViewModel.stamps.value!!.indices) {
                val m = timestampViewModel.stamps.value!![i]
                val btn = createButtonWithStamp(m)
                val param = GridLayout.LayoutParams()
                param.height = vs
                param.width = vs

                param.topMargin = highlightMargin
                param.bottomMargin = highlightMargin
                param.leftMargin = highlightMargin
                param.rightMargin = highlightMargin

                btn.layoutParams = param
                btn.tag = "EC"

                mBinding.textBox.timestampContainer.addView(btn)
            }
        } else {
            for (btn in timestampContainer.children.iterator()) {
                val param = GridLayout.LayoutParams()
                param.height = vs
                param.width = vs

                param.topMargin = highlightMargin
                param.bottomMargin = highlightMargin
                param.leftMargin = highlightMargin
                param.rightMargin = highlightMargin

                btn.layoutParams = param
            }
        }
        mBinding.textBox.timeScroll.invalidate()
        shadowHint(true)
    }

    private fun rawToEdf(file: File, writer: RawSignalWriter, type: String) {
        var edfBuilder = EdfSignalWriter.Builder()
            .reference(File(GlobalApplication.instance!!.filesDir, file.name))
        val isEEG = type != "PPG"
        edfBuilder = if (!isEEG) {
            edfBuilder.header(ASignalWriter.ppgHeader())
        } else {
            edfBuilder.header(ASignalWriter.eegHeader())
        }

        val edfWriter = edfBuilder.build() as EdfSignalWriter
        Log.e("artcow", "isEEG : $isEEG")
        if (isEEG) {
            val channel = timestampViewModel.getAnnotationChannel()
            Log.d("artcow", "channel : $channel")
            edfWriter.activateAnnotationChannel(channel)
            channel.prepareToEdf()
        }
        var digitalValues: List<List<Short>>
        writer.prepareToEdf()
        while (writer.toEDFData().also { digitalValues = it }.isNotEmpty()) {
            edfWriter.appendRaw(digitalValues)
        }
        edfWriter.syncHeaderInfo(writer)
        edfWriter.close()

        val dbData = EdfFileModel()
        dbData.date = OffsetDateTime.now().toString()
        dbData.fileName = file.name
        dbData.chartType = type
        dbData.mDoctorID = activeMeasure.doctorId
        dbData.mPatientID = activeMeasure.patientId
        dbData.mUploadType = type
        dbData.noiseFilter = if (mBinding.textBox.hz50Notch.isChecked) "50" else "60"
        dbData.measurePair = measurePair

        dbData.mPatientFirstName = activeMeasure.patientFirstName
        dbData.mPatientLastName = activeMeasure.patientLastName
        dbData.mChartNumber = activeMeasure.chartNo

        // val mFiles = File(GlobalApplication.instance!!.filesDir, "saved.edf")
        val keyString = StringUtil.digest(file, "SHA-256")
        dbData.secretKey = keyString

        val databaseDb = GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!
        databaseDb.edfFileDao().insert(dbData)
    }

    private fun createEdf() {
        mWaitingDialog!!.setMessage(R.string.data_save_dialog_message).show()
        CoroutineScope(Dispatchers.Default).launch {
            timestampViewModel.closeMarkers()
            val ec = CoroutineScope(Dispatchers.IO).async {
                if (isRecorded) {
                    val file =
                        File(GlobalApplication.instance!!.filesDir, SharedPreferencesUtil.measurePatientChartNumber + "_" + SimpleDateFormat("yyyyMMdd_HHmmss_").format(System.currentTimeMillis()) + "EEG.edf")
                    fileNameEC = file.name
                    rawToEdf(file, eegRawWriter, "EEG")
                }
            }
            val ppg = CoroutineScope(Dispatchers.IO).async {
                if (isRecorded) {
                    val file =
                        File(GlobalApplication.instance!!.filesDir, SharedPreferencesUtil.measurePatientChartNumber + "_" + SimpleDateFormat("yyyyMMdd_HHmmss_").format(System.currentTimeMillis()) + "PPG.edf")
                    fileNamePPG = file.name
                    rawToEdf(file, ppgRawWriter, "PPG")
                    ppgRawWriter.restore()
                }
            }

            ec.await()
            ppg.await()

            if (isRecorded) {
                eegRawWriter.restore()
                ppgRawWriter.restore()
            }
            ActiveMeasure.clear(requireContext())
            CoroutineScope(Dispatchers.Main).launch {
                mWaitingDialog!!.dismiss()
//                upLoadData()
            }
        }
    }

    private fun setRecordBackground(boolean: Boolean) {
        mBinding.textBox.buttonMeasureRecordButton.isSelected = boolean
    }

    private fun setPlayBackground(boolean: Boolean) {
        mBinding.textBox.buttonMeasureControlButton.isSelected = boolean
        mBinding.textBox.buttonMeasureStop.isSelected = boolean
    }

    fun responseUploadMeasureImpedanceData(isSuccess: Boolean) {
        if (isSuccess) {
            mWaitingDialog!!.dismiss()
        }
    }

    fun errorView() {
        mWaitingDialog!!.dismiss()
        if (viewModel.convertMode.value == BleEEGCheckViewModel.ConvertModes.NORMAL) {
            if (errorCount < 3) {
                CommonUtil.showToastShort("업로드 재시도")
                errorCount += 1
                if (iSyncMeUtil.checkEEGEDFFileExisted(requireContext(), mUploadType, fileNameEC, fileNameEO, fileNamePPG!!)) { //todo hana retry
                    mWaitingDialog!!.show()

                    val mDoctorID =
                        SharedPreferencesUtil.measureDoctorUID.toString() //get Patient id
                    val mPatientID = SharedPreferencesUtil.measurePatientId
//                    viewModel.requestUploadMeasureData(fileNamePPG!!, fileNameEC!!, fileNameEO, mDoctorID, mPatientID!!, mUploadType)
                } else {
                    showUploadErrorMessage(viewModel.mResponseModel.value?.resultCode!!, viewModel.mResponseModel.value?.resultMessage!!)
                }
            } else {
                showUploadErrorMessage(viewModel.mResponseModel.value?.resultCode!!, viewModel.mResponseModel.value?.resultMessage!!)
            }
        } else {
            showUploadErrorMessage(viewModel.mResponseModel.value?.resultCode!!, viewModel.mResponseModel.value?.resultMessage!!)
        }
    }

    fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun onClick(v: View) { //        viewModel.togglePlayStatus()
    }

    override fun onBackPressed() {
        if (isVisible) {
            if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 || mBackPressPopup == null) {
                CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
                Log.d(TAG, "onBackPressed")

                if (mBackPressPopup != null) {
                    Log.d(TAG, "onBackPressed : not null")
                }

                mBackPressPopup = NPMobileAlertDialog.Builder(context)
                    .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                    .setTitle(R.string.common_0008).setMessage(R.string.measure_exit)
                    .setPositiveButton(R.string.common_0012, View.OnClickListener {
                        mBackPressPopup!!.dismiss()
                    }).setNegativeButton(R.string.common_0011, View.OnClickListener {
                        mBackPressPopup!!.dismiss()
                        eegCheckFragmentBack()
                        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
                        (context as ConnectActivity?)!!.onBackPressed()
                    }).show()
            }
        }
    }

    override fun forcePause() {

    }

    private fun showNoFileForUploadMessage() {
        val positiveOperation = {
            viewModel.initValue()
        }
        validationNPMobileAlertDialog(R.layout.dialog_common_popup, R.string.i_no_data, getString(R.string.upload_file_error_dialog_msg), R.string.common_0011, R.string.common_0012, positiveOperation, ::startMainFragment)
    }

    //  업로드 실패 메시지 다이얼로그 호출
    private fun showUploadErrorMessage(mResultCode: Int, mErrorMsg: String = getString(R.string.upload_fail_message_description)) {
        val negativeOperation = {
            errorCount = 0
            if (iSyncMeUtil.checkEEGEDFFileExisted(requireContext(), mUploadType, fileNameEC, fileNameEO, fileNamePPG!!)) {
                mWaitingDialog!!.show()
                val mDoctorID = SharedPreferencesUtil.measureDoctorUID.toString()
                val mPatientID = SharedPreferencesUtil.measurePatientId
//                viewModel.requestUploadMeasureData(fileNamePPG!!, fileNameEC, fileNameEO, mDoctorID, mPatientID!!, mUploadType)
            }
        }
        validationNPMobileAlertDialog(R.layout.dialog_common_popup, R.string.upload_fail_message_title, mErrorMsg, R.string.common_0015, R.string.input_new_password_retry, ::startMainFragment, negativeOperation)
    }

    private fun startMainFragment() {
        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        (context as ConnectActivity?)!!.onBackPressed()
        this.requireActivity().finish()
    }

    private fun eegCheckFragmentBack() {
        Log.d(TAG, "eegCheckFragmentBack")
        ble.stopBioSignal()
        ble.removeListener(this)
        ActiveMeasure.clear(requireContext())

        (context as ConnectActivity?)!!.setOnKeyBackPressedListener(null)
        if (mWaitingDialog!!.isShowing) mWaitingDialog!!.dismiss()
        viewModel.eegCheckFragmentBack()
        val fragmentManager = requireActivity().supportFragmentManager
        fragmentManager.beginTransaction().remove(this@BleEEGCheckV2Fragment)
            .commitAllowingStateLoss()
    }

    private fun startFragmentEEGMeasureComplete() {
        mWaitingDialog?.dismiss()
        val mBleEEGCompleteFragment = BleCompleteFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.ConnectContent_layout, mBleEEGCompleteFragment)
        fragmentTransaction.commitAllowingStateLoss()
    }

    private fun networkDialog() {
        if (!(activity as ConnectActivity?)!!.checkWifiConnect()) {
            mWaitingDialog!!.dismiss()
            AlertMessageDialog.Builder(context).setLayoutView(LayoutInflater.from(context)
                .inflate(R.layout.dialog_confirm_alert, null)).setTitle(R.string.common_0008)
                .setMessage(R.string.network_not_connect)
                .setPositiveButton(R.string.common_0001, OnClickListener {
                    if (!(activity as ConnectActivity?)!!.checkWifiConnect()) {
                        networkDialog()
                    } else {
                        responseUploadMeasureImpedanceData(true)
                    }
                }).setCancelable(false).show()
        } else {
            showUploadErrorMessage(502, getString(R.string.upload_fail_message_description))
        }
    }

    private fun upLoadData() {
        if ((activity as ConnectActivity?)!!.checkWifiConnect()) {
            if (timestampViewModel.ecRecordedSeconds > 0 && timestampViewModel.eoRecordedSeconds > 0) {
                mUploadType = "AL"
            } else if (timestampViewModel.ecRecordedSeconds > 0) {
                mUploadType = "EC"
            } else if (timestampViewModel.eoRecordedSeconds > 0 ) {
                mUploadType = "EO"
            } else if (ppgRawWriter.recordingTimes() > 0) {
                mUploadType = "PPG"
            }

            AlertMessageDialog.Builder(context).setLayoutView(LayoutInflater.from(context)
                .inflate(R.layout.dialog_common_popup, null)).setTitle(R.string.common_0008)
                .setMessage(R.string.measure_file_make_complete_upload_popup)
                .setNegativeButton(R.string.common_0001, OnClickListener {
                    val mDoctorID = SharedPreferencesUtil.measureDoctorUID.toString()
                    val mPatientID = SharedPreferencesUtil.measurePatientId
                    mWaitingDialog!!.setMessage(R.string.edf_loading_dialog_4).show()
//                    viewModel.requestUploadMeasureData(fileNamePPG, fileNameEC, fileNameEO, mDoctorID, mPatientID!!, mUploadType)
                }).setPositiveButton(R.string.common_0002, View.OnClickListener {
                    startMainFragment()
                }).show()
        } else {
            CoroutineScope(Dispatchers.Main).launch {
                AlertMessageDialog.Builder(context).setLayoutView(LayoutInflater.from(context)
                    .inflate(R.layout.dialog_confirm_alert, null)).setTitle(R.string.common_0008)
                    .setMessage(R.string.network_not_connect)
                    .setPositiveButton(R.string.common_0001, OnClickListener { upLoadData() })
                    .setCancelable(false).show()
            }
        }
    }

    //  다이얼로그 호출 모듈 ( 레이아웃 , 제목, 메시지, 수락버튼 레이아웃, 취소버튼 레이아웃, 수락 함수, 취소 함수 )
    private fun validationNPMobileAlertDialog(layoutId: Int, titleId: Int, message: String, positiveButtonId: Int, negativeButtonId: Int, positiveOperation: () -> Unit, negativeOperation: () -> Unit) {
        NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
            .setTitle(R.string.common_0008).setMessage(message)
            .setPositiveButton(positiveButtonId, View.OnClickListener { positiveOperation() })
            .setNegativeButton(negativeButtonId, View.OnClickListener { negativeOperation() })
            .show()
    }

    private fun validationNPMobileAlertDialog(
        layoutId: Int,
        message: String,
        positiveButtonId: Int,
        negativeButtonId: Int,
        positiveOperation: () -> Unit,
    ): AlertDialog {
        return NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, layoutId, null)).setTitle(R.string.common_0008)
            .setMessage(message).setPositiveButton(positiveButtonId, View.OnClickListener { })
            .setNegativeButton(negativeButtonId, View.OnClickListener { positiveOperation() })
            .show()
    }

    private fun validationNPMobileAlertDialog(layoutId: Int, message: String, positiveButtonId: Int, negativeButtonId: Int): AlertDialog.Builder {
        return NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, layoutId, null)).setTitle(R.string.common_0008)
            .setMessage(message).setPositiveButton(positiveButtonId, View.OnClickListener { })
            .setNegativeButton(negativeButtonId, View.OnClickListener { })
    }

    private fun uploadMeasureDataStart() {
        mUploadType = "AL"
        viewModel.mUploadType = "AL"
        if (viewModel.closeTime.value == 0) {
            mUploadType = "EO"
            viewModel.mUploadType = "EO"
        } else if (viewModel.openTime.value == 0) {
            mUploadType = "EC"
            viewModel.mUploadType = "EC"
        }

        if (viewModel.eegEOSaveData.size == 0) {
            mUploadType = "EC"
            viewModel.mUploadType = "EC"
        } else if (viewModel.eegECSaveData.size == 0) {
            mUploadType = "EO"
            viewModel.mUploadType = "EO"
        }

        (context as ConnectActivity?)!!.dismissDeviceDisconnectMessage()
        viewModel.writeDataForUploadS3()
    }

    override fun onPause() {
        super.onPause()
        mBinding.realtimeChartView.setRunning(false)
        forcePause()
    }

    override fun onResume() {
        super.onResume()
        if (loader.signalType == BLESignalLoader.SignalType.EEG) {
            mBinding.realtimeChartView.setRunning(true)
        }
        mCommonProgress!!.hide()
    }

    override fun onDetach() {
        super.onDetach()
        Log.d(TAG, "onDetach")
        eegCheckFragmentBack()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
        RoomBaseDB.destroyInstance()
        eegCheckFragmentBack()
        mCommonProgress?.hide()
        ble.removeListener(this)
    }

    // for split second
    private val splitViews = ArrayList<View>(5)
    private fun viewForSplit(): View {
        val view = View(context)
        val c = context ?: return view
        view.setBackgroundColor(Color.LTGRAY)
        view.layoutParams = RelativeLayout.LayoutParams(Geometries.dpToPx(c, 1), 0)
        return view
    }

    fun titleState() {
        viewModel.setEegEyeMode(EyeStatus.CLOSE)
        titleState[SettingTypeStatus.EEG] = true
        titleState[SettingTypeStatus.EC] = false
        titleState[SettingTypeStatus.EO] = false
        titleState[SettingTypeStatus.PPG] = true
    }

    override fun boundsWidth(): Int {
        val binding = mBinding ?: return 0
        return binding.realtimeChartView.width
    }

    override fun numberOfSecondsInFrame(): Int {
        return boundsWidth() / 5 // 5 is number of seconds in frame
    }

    override fun samplesInSecond(): Float {
        return numberOfSecondsInFrame() / SignalConstant.constant.SAMPLES_IN_SECOND.toFloat()
    }

    override fun currentSeconds(): Int {
        return 0
    }

    override fun offsetsX(): Float {
        return if (loader.signalType == BLESignalLoader.SignalType.EEG) {
            eegX
        } else {
            ppgX
        }
    }

    // todo 뷰모델로 옮기자, onGoing 도 같이
    override fun onBatteryLevel(level: Int?): Boolean {
        level ?: return batteryModel.onGoing
        if (!isAdded) return false
        batteryModel.setBatteryLevel(level)

        mBinding.textBox.batteryIcon.background =
            requireContext().getDrawable(batteryModel.backgroundResourceId)
        mCommonProgress!!.hide()
        SharedPreferencesUtil.waveBatteryInfo = batteryModel.level
        mBinding.textBox.batteryText.text = String.format("%d%%", batteryModel.level)

        batteryModel.onGoing = false
        return batteryModel.onGoing
    }

    // WaveConnectionStatusListener

    override fun onConnectionCompleted() {
        viewModel.setBluetoothStatus(true)
    }

    override fun onDisconnected() {
        viewModel.setBluetoothStatus(false)
    }

    private fun skip() {
        measureController.skip()
    }

    private var skipDialog: AlertDialog? = null

    private fun createButtonWithStamp(m: TimeStampModel): TimestampButton {
        val btn = TimestampButton(requireContext(), model = m)
        btn.setOnClickListener(object : TimestampClickListener {
            override fun isEnabledStatusChange(s: TimeStampModel): Boolean {
                val recording = viewModel.recordingStatus.value
                val play = viewModel.playStatus.value
                if ((recording == RecodingStatus.RECODE && play == PLAYING).not()) {
                    Toast.makeText(
                        requireContext(), "Please check the recording status", Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
                if (s.isDefaultModel) {
                    val currentMode = measureController.firstResponderMode
                    if (currentMode != null) {
                        if (currentMode == Mode.EC && timestampViewModel.ecRecordedSeconds < 30) {
                            skipDialog = validationNPMobileAlertDialog(R.layout.dialog_confirm_alert, getString(R.string.measure_min_time_fail_text_EC), R.string.common_0001, R.string.common_0001).show()
                            return false
                        } else if (currentMode == Mode.EO && timestampViewModel.eoRecordedSeconds < 30) {
                            skipDialog = validationNPMobileAlertDialog(R.layout.dialog_confirm_alert, getString(R.string.measure_min_time_fail_text_EO), R.string.common_0001, R.string.common_0001).show()
                            return false
                        }
                    }

                    val remain = measureController.remainUnitTime
                    if (remain != ModeMeasureController.REMAIN_INFINITE) {
                        // 타이머 측정
                        if (remain < ModeMeasureController.SKIP_SOON) {
                            // toast 이제 곧 모드가 변환 됩니다
                            Toast.makeText(requireContext(), getString(R.string.eceo_convert_soon), Toast.LENGTH_SHORT).show()
                        } else {
                            skipDialog = validationNPMobileAlertDialog(
                                R.layout.dialog_new_alert,
                                getString(R.string.eeg_measure_skip_msg),
                                R.string.eeg_measure_skip_no,
                                R.string.eeg_measure_skip_yes,
                                ::skip
                            )
                        }
                        return false
                    }
                }
                return true
            }

            override fun onClick(s: TimeStampModel, onGoing: Boolean) {
                val currentStamp = loader.timestampNow()
                val storeStamp = eegRawWriter.timestamp
                addMarker(s, currentStamp, storeStamp, onGoing)
            }

            override fun onFinished(s: TimeStampModel) {
                timestampViewModel.stopDuration(s)
            }
        })
        return btn
    }

    private fun addMarker(s: TimeStampModel, statusChanges: (Boolean) -> Unit) {
        val currentStamp = loader.timestampNow()
        val storeStamp = eegRawWriter.timestamp

        if (s.isToggleable) {
            statusChanges(true)
            addMarker(s, currentStamp, storeStamp, true)
        } else {
            addMarker(s, currentStamp, storeStamp, false)
            statusChanges(true)
        }
    }

    private fun addMarker(s: TimeStampModel, now: Long, store: Long, isOn: Boolean) {
        timestampViewModel.addMarker(now, store, s)
        if (isOn) {
            timestampViewModel.setOngoing(s, true)
        } else {
            timestampViewModel.stopDuration(s)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

    }

    // BadEpochListener
    override fun onPpgBadEpoch(res: BooleanArray) {
        Handler(Looper.getMainLooper()).post {
            badQualityShowingManager.showPpg()
        }
    }

}
