package com.imedisync.isyncwave.view.resultMenu.replayChart

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.*
import android.view.GestureDetector.SimpleOnGestureListener
import android.widget.*
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.ListPopupView
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.layout.widget.list.NumberPikerDialog
import com.imedisync.isyncwave.common.util.*
import com.imedisync.isyncwave.common.util.Geometries.Companion.dpToPx
import com.imedisync.isyncwave.common.util.iSyncConvert.OniSynConvertListener
import com.imedisync.isyncwave.databinding.FragmentReplayEegChartStorageBinding
import com.imedisync.isyncwave.model.brain.ChannelModel
import com.imedisync.isyncwave.model.result.EdfDownloadModel
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.signal.*
import com.imedisync.isyncwave.signal.files.ASignalWriter
import com.imedisync.isyncwave.signal.files.EdfSignalWriter
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.filters.FilterSet
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.geometry.ViewFrame
import com.imedisync.isyncwave.signal.save.CreateFileNameDialog
import com.imedisync.isyncwave.signal.status.EditError
import com.imedisync.isyncwave.signal.status.EditMode
import com.imedisync.isyncwave.signal.view.SecondsSplitView
import com.imedisync.isyncwave.signal.viewmodels.SignalEditViewModel
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import com.imedisync.isyncwave.signal.viewmodels.TimestampedViewModel
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuUp
import com.imedisync.isyncwave.view.resultMenu.localChartList.LocalChartListViewModel
import com.imedisync.isyncwave.view.resultMenu.replayChart.adapter.OnTimestampClickListener
import com.imedisync.isyncwave.view.resultMenu.replayChart.adapter.ReplayEdfChartTimeLineAdapter
import com.imedisync.isyncwave.view.resultMenu.replayChart.dialog.EditHintDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.lang.Integer.max
import java.time.OffsetDateTime
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min
import kotlin.math.round
import kotlin.collections.indices as indices1


class ReplayEdfStorageChartFragment : BaseFragment(), ReplayEEGChartContract.View, ImageDownload.FileDownLoad, OniSynConvertListener, FrameReference, SignalLoaderViewModel.FileLoadReference, CreateFileNameDialog.OnClickItemListener, MainActivity.onKeyBackPressedListener {

    override fun visibleFrameSize(): Int { // 5 * 250
        // 8 * 125
        val loader = fileLoader ?: return 0
        val r = loader.numberOfSamples * visibleSeconds()
        return r
    }

    override fun numberOfSamples(): Int {
        val loader = fileLoader ?: return 0
        return loader.numberOfSamples
    }

    override fun moveUnit(): Int {
        val loader = fileLoader ?: return 0
        return if (loader.numberOfChannels() == 1) 2 else 4
    }


    var binding: FragmentReplayEegChartStorageBinding? = null
    private val mEEGChartList = arrayOfNulls<ChartAdapterView>(19)

    var mWaitingDialog: AlertDialog? = null
    private var filterPopupWindow: ListPopupView? = null
    private lateinit var selectState: Array<String?>
    var presenter: ReplayEEGChartContract.Presenter? = null
    private var fileMode: String? = null
    private var convert: iSyncConvert? = null
    var storageFilePath: String? = null
    var storageFileMode: String? = null
    var chartTitle = arrayOfNulls<TextView>(19)


    private var patientName: String? = null
    private var measureDate: String? = null
    private var mGestureDetector: GestureDetector? = null
    private var edfDownloadModel: EdfDownloadModel? = null
    private var noiseFilter = NoiseFrequency.FREQUENCY_60
    private var adapter: ReplayEdfChartTimeLineAdapter? = null
    var isPPG = false
    var fileName : String? = null
    private var xorKey: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        Log.d("BLE_CREATE_TEST", "BLE_CREATE_TEST ReplayEegChartFragment onCreateView:")
        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_replay_eeg_chart_storage, container, false)
        binding!!.fragment = this

        requireActivity().window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        storageFilePath =
            requireArguments().getString(Constants.STORAGE_FILE_PATH) //저장소 path  "/data/user/0/com.imedisync.isyncwave/files/C-12-65957984_20221011_101715_PPG.edf"
        noiseFilter = if(requireArguments().getInt(Constants.STORAGE_NOISE) == 60) NoiseFrequency.FREQUENCY_60 else NoiseFrequency.FREQUENCY_50
        xorKey = requireArguments().getString("XOR_KEY", null)

        init()
        return binding!!.root
    }

    private var previewFragment: PreviewFragment? = null
    private fun setChildFragment(child: Fragment) {
        if (previewFragment != null) {
            if (previewFragment?.isAdded == true) {
                previewFragment?.stopRunning()
                parentFragmentManager.popBackStackImmediate()
            }
            previewFragment = null
        }
        val fragment = requireActivity().supportFragmentManager
        val manager = fragment.beginTransaction()
        manager.addToBackStack(null)
        manager.add(R.id.mainContent_layout, child)
        manager.commit()
        previewFragment = child as? PreviewFragment
    }

    private val apiViewModel: ReplayEdfStorageChartViewModel by lazy { ViewModelProvider(this)[ReplayEdfStorageChartViewModel::class.java] }
    private val viewModel: SignalLoaderViewModel by lazy { ViewModelProvider(this)[SignalLoaderViewModel::class.java] }
    private val editViewModel: SignalEditViewModel by lazy { ViewModelProvider(this)[SignalEditViewModel::class.java] }
    private val timestampViewModel: TimestampedViewModel by lazy { ViewModelProvider(this)[TimestampedViewModel::class.java] }

    // file loader 는 추후 화면 내에서 주파수 변경 (기획안 x, 사전 대응)등을 고려해서 교체 할 수 있도록 하기 위해 var 처리
    // 몽타주 변경과 관련 해서도 이게 필요하긴 하겠다.
    private lateinit var fileLoader: FileSignalLoader
    var exitFlag = false

    // save split data
    // TODO: 선택 영역 삭제 할수있는 처리 필요
    private val selectedRangeMakers: ConcurrentHashMap<IntRange, LinearLayout> by lazy { ConcurrentHashMap() }
    private var unblockedView: LinearLayout? = null
    private val selectedView: ConcurrentHashMap<IntRange, LinearLayout> by lazy { ConcurrentHashMap() }
    private var unRangeButton: Button? = null

    override fun boundsWidth(): Int {
        val binding = binding ?: return 0
        return binding.chart1.width
    }

    override fun numberOfSamplesInSecond(): Int {
        return fileLoader.numberOfSamples
    }

    override fun maximumSeconds(): Int {
        return fileLoader.numberOfSeconds
    }

    override fun numberOfSecondsInFrame(): Int {
        return boundsWidth() / visibleSeconds()
    }

    override fun samplesInSecond(): Float {
        val loader = fileLoader ?: return 0f
        return numberOfSecondsInFrame() / loader.numberOfSamples.toFloat()
    }

    override fun currentSeconds(): Int {
        return viewModel.referenceSeconds.value ?: return -1
    }

    override fun offsetsX(): Float {
        return viewModel.xPosition.value ?: return 0f
    }

    override fun unFinishedFrameDefaultWidth(): Int {
        val context = context ?: return 0
        return dpToPx(context, 1)
    }

    override fun unFinishedFrameOutBoundsWidth(): Int {
        val context = context ?: return 0
        return dpToPx(context, 3)
    }

    override fun visibleSeconds(): Int {
        val loader = fileLoader ?: return 0
        return if (loader.numberOfChannels() == 1) 8 else 5
    }

    private fun initFileLoader(file: File) {
        if (file.exists()) {
            val builder = FileSignalLoader.Builder()
            .reference(file)
                .frequency(noiseFilter) // 파일의 필터 주파수가 있으면 그걸 사용하도록 해보자
                .converter(PacketConverter.defaultTimeConverter())
            if (xorKey != null) {
                builder.xorKey(xorKey!!)
            }
            fileLoader = builder.build()
            fileLoader.setListener(viewModel)

            timestampViewModel.initAnnotationChannel(File(GlobalApplication.instance!!.filesDir, "marker_e.raw"))
        }

    }

    fun init() {
        (context as MainActivity?)!!.setOnKeyBackPressedListener(this)

        val openFile: File = if (xorKey != null) {
            File(storageFilePath)
        } else {
            File(GlobalApplication.instance!!.filesDir, storageFilePath)
        }

        if (openFile.exists()) {
            initFileLoader(openFile)

            bindingObserver()
            setSeekBarConfig()

            resetEdit()
        } else {
            AlertMessageDialog.Builder(context).setLayoutView(LayoutInflater.from(context)
                .inflate(R.layout.dialog_confirm_alert, null)).setTitle(R.string.common_0008)
                .setMessage(R.string.error_file_not_found)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    backPressed()
                })
                .setCancelable(false).show()
        }

        val binding = binding ?: return
        isPPG = fileLoader.numberOfChannels() == 1

        if (xorKey != null || isPPG) {
            binding.timestamp.visibility = View.GONE
            binding.editStartButton.visibility = View.GONE
        }else{

        }

        binding.viewParent.addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            viewModel.setFrameReference(this)
        }

        binding.eegChartLayout.setOnTouchListener(View.OnTouchListener { _, event ->
            val gestureDetector = mGestureDetector ?: return@OnTouchListener false
            gestureDetector.onTouchEvent(event)
        })

        presenter = ReplayEEGChartPresenter(requireContext(), this)
        convert = iSyncConvert(requireContext(), this)
        mWaitingDialog = NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_edf_download_popup, null))
            .show(false)
        mWaitingDialog!!.setCancelable(true)

        initChannelView()

        val secondsInFrame = visibleSeconds()
        binding.endTimeTextView.text = setTime(fileLoader.numberOfSeconds - secondsInFrame)
        if (xorKey != null) {
            binding.monitoringFileName.visibility = View.GONE
        } else {
            binding.monitoringFileName.text = (getString(R.string.alert_save_file_name_title) +" "+ openFile.name).replace(" ", "\u00A0");
        }



        val seekBar = binding.seekBar
        seekBar.visibleSec = 5

        if (SharedPreferencesUtil.isEditGuide && !isPPG && xorKey==null) EditHintDialog.Builder(context, requireActivity()).show()

        mGestureDetector = GestureDetector(context, object : SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                if (isPPG || xorKey != null) {
                    return super.onSingleTapUp(e)
                }
                val event = e ?: return false
                val viewX = binding.chart1.x
                val res = editViewModel.selectPosition(event.x - viewX)
                if (res.second != null) {
                    Toast.makeText(requireContext(), res.second!!, Toast.LENGTH_SHORT).show()
                } else {
                    val prevRange = res.first
                    if (prevRange != null) {
                        if (selectedView.size == selectedRangeMakers.size) return false
                        cancelClickView(selectedView)
                        selectedView[prevRange] = selectedRangeMakers[prevRange]!!
                        moveParent(prevRange)
                    }
                }
                return super.onSingleTapUp(e)
            }

            override fun onScroll(e1: MotionEvent, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
                viewModel.changeDistance(distanceX)
                return true
            }

            override fun onDown(e: MotionEvent): Boolean {
                return super.onDown(e)
            }

            override fun onLongPress(e: MotionEvent) {
                super.onLongPress(e)
            }
        })

        filterPopupWindow = ListPopupView(requireContext(), activity)
        filterPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 176f).toInt()
        filterPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 100f).toInt()
        filterPopupWindow!!.anchorView = binding.selectMongtage
        filterPopupWindow!!.verticalOffset = CommonUtil.convertDpToPx(-5f, requireContext())
        filterPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.select_square_monitoring_state))
        filterPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_monitoring_dropdown_text, resources.getStringArray(R.array.select_filter_box)))
        filterPopupWindow!!.isModal = true
        filterPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
            binding.mongtageTextView.text =
                resources.getStringArray(R.array.select_filter_box)[i].toString()
            filterPopupWindow!!.dismiss()
            Handler().postDelayed({
                when (i) {
                    0 -> {
                        fileLoader.setFilter(FilterSet.filterOfType(FilterSet.FilterMode.NONE))
                        setChannelTitle(ChannelModel.channel)
                    }
                    1 -> {
                        fileLoader.setFilter(FilterSet.filterOfType(FilterSet.FilterMode.CAR))
                        setChannelTitle(ChannelModel.carChannel)
                    }
                    2 -> {
                        fileLoader.setFilter(FilterSet.filterOfType(FilterSet.FilterMode.BANANA))
                        setChannelTitle(ChannelModel.longitudinalChannel)
                    }
                    3 -> {
                        fileLoader.setFilter(FilterSet.filterOfType(FilterSet.FilterMode.TRANSVERSE))
                        setChannelTitle(ChannelModel.transverseChannel)
                    }
                }
                val secInFrame = visibleSeconds()
                val rightRange =
                    IntRange(binding.seekBar.progress + secInFrame, binding.seekBar.progress + secInFrame + SignalConstant.constant.MORE_LOAD_SECONDS)
                val leftRange =
                    IntRange(binding.seekBar.progress - SignalConstant.constant.MORE_LOAD_SECONDS, binding.seekBar.progress)

                fileLoader.fetchWithTimeRange(IntRange(binding.seekBar.progress, binding.seekBar.progress + secInFrame))

                fileLoader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
                fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT)
            }, 500)
        }
        adapter = ReplayEdfChartTimeLineAdapter()
        adapter!!.setMarkers(fileLoader.annotationEdited())
        adapter!!.setOnItemClickListener(object : OnTimestampClickListener {
            override fun onStampClick(marker: StreamMarker) {
                val converted = round(marker.onSet).toInt() - (secondsInFrame / 2f).toInt()
                val minimum = 0
                val maximum = fileLoader.numberOfSeconds - secondsInFrame
                val resL = min(maximum, max(minimum, converted))
                val resR = resL + secondsInFrame
                val rightRange = IntRange(resR, resR + SignalConstant.constant.MORE_LOAD_SECONDS)
                val leftRange = IntRange(resL - SignalConstant.constant.MORE_LOAD_SECONDS, resL)

                fileLoader.fetchWithTimeRange(IntRange(resL, resR))
                fileLoader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
                fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT)

                binding.seekBar.progress = resL
                viewModel.setSeeking(false)
                timestampViewModel.setHighlight(marker)
                timestampViewModel.needsLayout()
            }
        })
        binding.timestampRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.timestampRecyclerView.adapter = adapter

        measureDate = requireArguments().getString(Constants.MEASURE_DATE)
        patientName = requireArguments().getString(Constants.PATIENT_NAME)
        storageFilePath =
            requireArguments().getString(Constants.STORAGE_FILE_PATH) //저장소 path  "/data/user/0/com.imedisync.isyncwave/files/C-12-65957984_20221011_101715_PPG.edf"
        storageFileMode =
            requireArguments().getString(Constants.STORAGE_FILE_MODE) // Constants.MODE_PPG, Constants.MODE_EC, Constants.MODE_EO

        fileMode = storageFileMode

        if (xorKey != null) {
            binding?.stateTextFilterView?.text = "Cleaned EEG"
        } else {
            binding?.stateTextFilterView?.text = if (storageFileMode.equals(Constants.MODE_PPG)) "Raw PPG" else "Raw EEG"
        }


        if (storageFileMode.equals(Constants.MODE_PPG)) {
            binding.mongtageLayout.visibility = View.GONE
            binding.heightText.text = "15uV"
        }

        if (!openFile.exists()) {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.common_0008), getString(R.string.error_file_not_found))
        }


        binding.heightText.setOnClickListener {
            NumberPikerDialog.Builder(context, object : NumberPikerDialog.Builder.ICustomDialogEventListener {
                override fun customDialogEvent(mData: String?) {
                    binding.heightText.text = mData + "uV"
                    if (storageFileMode.equals(Constants.MODE_PPG)) {
                        val chart = mEEGChartList[0] ?: return
                        chart.setChartHeight(mData!!.toInt())
                    } else {
                        for (i in mEEGChartList.indices1) {
                            val chart = mEEGChartList[i] ?: continue
                            chart.setChartHeight(mData!!.toInt())
                        }
                    }

                }
            }).setScaleLayoutView(storageFileMode!!, LayoutInflater.from(context)
                .inflate(R.layout.replay_number_picker_scale, null), 2, binding.heightText.text.toString()
                .replace("uV", "")
                .toInt(), CommonUtil.displaySize.x - CommonUtil.convertDpToPx(306f, requireContext()), binding.heightScaleTitle.y.toInt())
                .setCancelable(true).show()
        }

        viewModel.setFileLoadReference(this)

//        binding.editBox.resetEdit.setOnClickListener { resetEdit() } //초기화
//        binding.editBox.cancelRange.setOnClickListener { cancelSelectButton() }
//        binding.editBox.editBack.setOnClickListener { confirm() }
//        binding.editBox.close.setOnClickListener { binding.editBox.root.visibility = View.GONE }
//        editViewModel.toggleEditing()

        binding.editStartButton.setOnClickListener { v ->

            if (editViewModel.selectedRanges.value?.isNotEmpty() == true) {
                binding.editStartButton.isSelected = true
                binding.editStartButton.isEnabled = false

                binding.editRemainMode.visibility = View.VISIBLE
                binding.editCutMode.visibility = View.VISIBLE

                binding.editRemainMode.setOnClickListener { r ->
                    NPMobileAlertDialog.Builder(context)
                        .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_gray_green_alert, null))
                        .setMessage(R.string.eeg_cut_save_success)
                        .setPositiveButton(R.string.eeg_cut_save_preview, View.OnClickListener {
                            binding.editPreviewContainer.visibility = View.VISIBLE
                            val ranges = editViewModel.selectedRanges.value!!.keys.toList()
                            fileLoader.setEditingRanges(ranges)
                            editViewModel.setEditingMode(EditMode.REMAIN)

                            val bundle = Bundle()
                            val res = fileLoader.previewEdited(EditMode.REMAIN)
                            if (res.second != null) {
                                Toast.makeText(requireContext(), R.string.eeg_edit_data_length_error_few, Toast.LENGTH_SHORT).show()
                                return@OnClickListener
                            }
                            val arr = res.first
                            val arg = arr.map { it.signals.toFloatArray() }
                            for (i in arg.indices1) {
                                bundle.putFloatArray("CH_$i", arg[i])
                            }
                            val f = PreviewFragment()
                            f.arguments = bundle
                            f.annotations = fileLoader.annotationEdited()
                            f.setCallback(object : PreviewSaveCallback {
                                override fun onSaveFromPreview() {
                                    confirm()
                                }
                            })
                            setChildFragment(f)
                        })
                        .setNegativeButton(R.string.eeg_edit_cut_cancel, View.OnClickListener { })
                        .setCancelable(false)
                        .show()
                }
                binding.editCutMode.setOnClickListener { c ->
                    NPMobileAlertDialog.Builder(context)
                        .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_new_alert, null))
                        .setMessage(R.string.eeg_edit_cut_alert_msg)
                        .setPositiveButton(R.string.eeg_edit_cut_done, View.OnClickListener {
                            editViewModel.setEditingMode(EditMode.CUT)
                            Toast.makeText(context, R.string.eeg_cut_success, Toast.LENGTH_SHORT).show()
                        })
                        .setNegativeButton(R.string.eeg_edit_cut_cancel, View.OnClickListener { })
                        .buttonColor(R.drawable.selector_popup_view_red_button, NPMobileAlertDialog.Builder.ButtonColor.Positive)
                        .buttonColor(R.drawable.selector_popup_view_gray_button, NPMobileAlertDialog.Builder.ButtonColor.Negative)
                        .setCancelable(false)
                        .show()
                }
            } else {
                Toast.makeText(requireContext(), "There is no selected ranges", Toast.LENGTH_SHORT).show()
            }
        }

        apiViewModel.uploadResponse.observe(viewLifecycleOwner){
            if (mWaitingDialog!!.isShowing) mWaitingDialog!!.dismiss()

            if (it.isSuccess) {
                NPMobileAlertDialog.Builder(requireContext())
                    .setLayoutView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(R.string.main_upload_message_success)
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        previewFragment?.stopRunning()
                        parentFragmentManager.popBackStackImmediate()
                        if (this.isAdded) {
                            backPressed()
                        }
                    })
                    .setCancelable(false)
                    .show()

                val databaseDb = GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!
                CoroutineScope(Dispatchers.IO).launch {
                    databaseDb.edfFileDao().upDateUploadResponse(1, fileName!!)
                }
            } else {
                NPMobileAlertDialog.Builder(requireContext())
                    .setLayoutView(LayoutInflater.from(requireContext()).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(it.message.toString())
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                    .setCancelable(false)
                    .show()
            }
        }

        apiViewModel.uploadState.observe(viewLifecycleOwner){
            when(it){
                LocalChartListViewModel.UploadState.TOKEN ->{ refreshFail() }
                else ->{}
            }
        }
    }

    private fun bindingObserver() {
        val c = SignalConstant.constant

        editViewModel.isEditing.observe(viewLifecycleOwner) {
//            binding?.editBox?.selectRange?.isSelected = it
        }

        editViewModel.editingMode.observe(viewLifecycleOwner) {
            if (it != null) {
                // todo 모드에 맞게 버튼의 배경색 하이라이트 해야함
                if (it == EditMode.CUT) {
                    val selectedRanges = selectedRangeMakers.keys().toList()
                    onDeleteRange(selectedRanges)
                    val binding = binding ?: return@observe
                    binding.editRemainMode.visibility = View.GONE
                    binding.editSaveButton.visibility = View.VISIBLE
                    binding.editRestoreButton.visibility = View.VISIBLE

                    binding.editSaveButton.setOnClickListener { v ->
                        confirm()
                    }
                    binding.editRestoreButton.setOnClickListener { v ->
                        NPMobileAlertDialog.Builder(context)
                            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_new_alert, null))
                            .setMessage(R.string.eeg_edit_restore_alert_msg)
                            .setPositiveButton(R.string.eeg_edit_restore_done, View.OnClickListener {
                                resetEdit()
                            })
                            .buttonColor(R.drawable.selector_popup_view_red_button, NPMobileAlertDialog.Builder.ButtonColor.Positive)
                            .buttonColor(R.drawable.selector_popup_view_gray_button, NPMobileAlertDialog.Builder.ButtonColor.Negative)
                            .setNegativeButton(R.string.eeg_edit_restore_cancel, View.OnClickListener { })
                            .setCancelable(false)
                            .show()
                    }
                }
            }
        }

        viewModel.xPosition.observe(viewLifecycleOwner) {
            editViewModel.needsLayout()
            timestampViewModel.needsLayout()
        }

        viewModel.visibleData.observe(viewLifecycleOwner) {
            for (i in it.indices1) { // binding!!.chart01.setSignals(first)
                mEEGChartList[i]!!.setSignals(it[i])
                mEEGChartList[i]!!.invalidate()
            }

            // 다이얼로그 왜 띄우는거??
            if (mWaitingDialog!!.isShowing) {
                mWaitingDialog!!.dismiss()
            }
            binding?.eegDragLayout?.invalidate()
        }

        viewModel.needsRightIndex.observe(viewLifecycleOwner) {
            if (it == -1 || fileLoader.numberOfSeconds <= it) {
                return@observe
            }
            fileLoader.fetchWithTimeRange(IntRange(it, it + c.MORE_LOAD_SECONDS), FileSignalLoader.BufferDirection.RIGHT)
        }

        viewModel.needsLeftIndex.observe(viewLifecycleOwner) {
            if (it <= 0) {
                return@observe
            }
            fileLoader.fetchWithTimeRange(IntRange(it - c.MORE_LOAD_SECONDS, it), FileSignalLoader.BufferDirection.LEFT)
        }

        viewModel.referenceSeconds.observe(viewLifecycleOwner) {
            val binding = binding ?: return@observe
            binding.seekBar.progress = it
            val reference = it + visibleSeconds()
            binding.startTimeTextView.text = setTime(it)
            binding.titleTimeView.text = setTime(it)
            if (reference == fileLoader.numberOfSeconds) {
                viewModel.pause()
            }
        }

        viewModel.isPlaying.observe(viewLifecycleOwner) {
            Log.d("isplaying", it.toString())
            val binding = binding ?: return@observe
            val secondsInFrame = visibleSeconds()
            if (it) {
                val isMovedLastSample =
                    viewModel.referenceSeconds.value == fileLoader.numberOfSeconds - secondsInFrame
                if (isMovedLastSample) {
                    fileLoader.fetchWithTimeRange(IntRange(0, c.INITIAL_LOAD_SECONDS))
                }
                binding.playTimeButton.setBackgroundResource(R.drawable.replay_pause_button)
            } else {
                val ref = viewModel.referenceSeconds.value
                if (ref == 0 || ref == fileLoader.numberOfSeconds - secondsInFrame) { // referenceSeconds are at the first index or last index
                    // that means stop playing
                }
                binding.playTimeButton.setBackgroundResource(R.drawable.replay_play_button)
            }
        }

        editViewModel.setFrameReference(this)
        editViewModel.splitRange.observe(viewLifecycleOwner) {
            if (it == null) {
                val viewParent = binding?.viewParent ?: return@observe
                val unblockedView = unblockedView ?: return@observe
                viewParent.removeView(unblockedView)
                this.unblockedView = null
            } else {
                if (it.last == Int.MAX_VALUE) {
                    addOverlay()
                } else {
                    fixOverlay(it)
                }
            }
        }

        val secondsInFrame = visibleSeconds()
        editViewModel.selectedRanges.observe(viewLifecycleOwner) {
            offsetPositionForBlocks(it)

            val binding = binding ?: return@observe
            binding.endTimeTextView.text = setTime(fileLoader.numberOfSeconds - secondsInFrame)

            binding.editCutMode.isEnabled = it.isNotEmpty()
        }

        editViewModel.unfinishedFrame.observe(viewLifecycleOwner) {
            offsetUnfinishedBlock(it)
        }

        timestampViewModel.setFrameReference(this)

        timestampViewModel.secondsSplits.observe(viewLifecycleOwner) {
            val binding = binding ?: return@observe
            for (i in it.indices1) {
                if (splitViews.size <= i) {
                    val view = viewForSplit()
                    binding.timestampAppearanceView.addView(view, 0)
                    splitViews.add(view)
                }
                val v = splitViews[i]
                val position = it[i]
                val layoutParams = v.layoutParams as RelativeLayout.LayoutParams

                layoutParams.height = binding.timestampAppearanceView.height
                layoutParams.width = 1

                if (position < 0) {
                    layoutParams.leftMargin = position * -1
                    v.isPlain = false
                } else {
                    layoutParams.leftMargin = position
                    v.isPlain = true
                }
                v.layoutParams = layoutParams
            }
        }

        timestampViewModel.visibleMarkers.observe(viewLifecycleOwner) {
            val binding = binding ?: return@observe
            binding.timestampAppearanceView.setTimeStamps(it)
        }
    }

    fun setTime(time: Int): String {
        val reference = time + visibleSeconds()
        val hours = reference / 60 / 60
        val remain = reference - hours * 60 * 60
        val minutes = remain / 60
        val seconds = remain % 60
        val builder = StringBuilder()
        if (hours != 0) {
            builder.append("%02d:".format(hours))
        }
        builder.append("%02d:%02d".format(minutes, seconds))
        return builder.toString()
    }


    fun selectFilterState(view: View?) {
        Log.d("artcow", "selectFilterState..") // todo 몽타주 조정 하는것 구현 해야 함
        if (filterPopupWindow != null) filterPopupWindow!!.show()
    }

    private fun setPopupList() {
        if (fileMode.equals(Constants.MODE_EC)) {
            selectState = arrayOfNulls(1)
            selectState[0] =
                getString(R.string.select_ec_eeg_chart) //            binding!!.stateTextView.text = getString(R.string.select_ec_eeg_chart)
        } else if (fileMode.equals(Constants.MODE_EO)) {
            selectState = arrayOfNulls(1)
            selectState[0] =
                getString(R.string.select_eo_eeg_chart) //            binding!!.stateTextView.text = getString(R.string.select_eo_eeg_chart)
        } else if (fileMode.equals(Constants.MODE_PPG)) {
            selectState = arrayOfNulls(1)
            selectState[0] =
                getString(R.string.select_ppg_eeg_chart) //            binding!!.stateTextView.text = getString(R.string.select_ppg_eeg_chart)
            binding!!.eegDragLayout.visibility = View.GONE
            binding!!.ppgLayout.visibility = View.VISIBLE
            mWaitingDialog!!.dismiss()
        }
    }

    private fun setSeekBarConfig() {
        val c = SignalConstant.constant
        val seekBar = binding?.seekBar ?: return
        val secondsInFrame = visibleSeconds()
        seekBar.max = fileLoader.numberOfSeconds - secondsInFrame
        seekBar.progress = 0

        seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    fileLoader.fetchWithTimeRange(IntRange(progress, progress + secondsInFrame))

                    val b = binding ?: return
                    b.startTimeTextView.text = setTime(progress)
                    b.titleTimeView.text = setTime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) { // if user tracking starts, stop playing and play again when tracking is finished
                viewModel.setSeeking(true)
                viewModel.clearBuffers()
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val bar = seekBar ?: return
                val rightRange =
                    IntRange(bar.progress + secondsInFrame, bar.progress + secondsInFrame + c.MORE_LOAD_SECONDS)
                val leftRange = IntRange(bar.progress - c.MORE_LOAD_SECONDS, bar.progress)
                fileLoader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
                fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT) // bar.progress * 1초
                viewModel.setSeeking(false)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        if (viewModel.isPlaying.value == true) {
            viewModel.pause()
        }
        if (mWaitingDialog != null) {
            Log.d("TEST_POPUP_DELETE", "TEST_POPUP_DELETE 01")
            mWaitingDialog!!.dismiss()
            mWaitingDialog = null
        }
        menuUp()
        System.gc()
    }


    fun exitMeasureEEG(view: View?) {
        context ?: return
        if (editViewModel.isChange.value == true && isAdded) {
            NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.dialog_alert, null))
                .setTitle(R.string.common_0006).setMessage(R.string.change_range_alert)
                .setPositiveButton(R.string.common_0011, View.OnClickListener {
                    confirm()
                })
                .setNegativeButton(R.string.common_0012, View.OnClickListener {
                    backPressed() })
                .show()
        } else {
            backPressed()
        }
    }

    fun play(view: View?) {
        viewModel.togglePlay()
    }

    fun startMainFragment() {
        this.requireActivity().finish()
    }


    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseEdfDownload(edfDownloadModel: EdfDownloadModel?) {
        this.edfDownloadModel = edfDownloadModel
//        noiseFilter = edfDownloadModel!!.data!!.noiseFilter
        if (edfDownloadModel!!.isSuccess) { //            for(int i=0; i <edfDownloadModel.getData().getFileList().size(); i++){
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
            AlertMessageDialog.Builder(context).setLayoutView(LayoutInflater.from(context)
                .inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.patient_medical_history_date_eeg_monitoring)
                .setMessage(edfDownloadModel.message.toString())
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    backPressed()
                })
                .setCancelable(false).show()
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
    }


    fun timestampDialog(view: View?) {
        if (adapter!!.itemCount == 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.no_stamp_data))
        } else {
            val recyclerContainer = binding!!.timestampRecyclerViewContainer
            if (recyclerContainer.visibility == View.VISIBLE) recyclerContainer.visibility =
                View.GONE else recyclerContainer.visibility = View.VISIBLE
        }
    }


    //새로저장
    private fun newSave() {
        val c = context ?: return
        CreateFileNameDialog(c, this, activity).show()
    }

    fun rangeButton() {
        if (viewModel.isPlaying.value == true) {
            viewModel.pause()
        }

        editViewModel.toggleEditing()
    }

    fun prevSeek(view: View?) {
        val bar = binding?.seekBar ?: return
        val c = SignalConstant.constant
        val secondsInFrame = visibleSeconds()
        var second = viewModel.referenceSeconds.value!!
        var moveLeft = c.LOAD_TIME

        if (second in 1..moveLeft) {
            moveLeft = second
        } else if (second <= 0) {
            return
        }

        fileLoader.fetchWithTimeRange(IntRange(bar.progress - moveLeft, bar.progress + secondsInFrame - moveLeft))

        val rightRange =
            IntRange(bar.progress + secondsInFrame - moveLeft, bar.progress + secondsInFrame + c.MORE_LOAD_SECONDS - moveLeft)

        val leftRange =
            IntRange(bar.progress - c.MORE_LOAD_SECONDS - moveLeft + secondsInFrame, bar.progress + secondsInFrame - moveLeft)
        fileLoader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
        fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT)

        bar.progress = bar.progress - moveLeft
        viewModel.setSeeking(false)
    }

    fun nextSeek(view: View?) {
        val bar = binding?.seekBar ?: return
        val c = SignalConstant.constant
        val secondsInFrame = visibleSeconds()
        var second = viewModel.referenceSeconds.value!! + secondsInFrame
        var moveRight = c.LOAD_TIME


        if (fileLoader.numberOfSeconds - second in 1..moveRight) {
            moveRight = fileLoader.numberOfSeconds - second
        } else if (fileLoader.numberOfSeconds - second <= 0) {
            return
        }

        fileLoader.fetchWithTimeRange(IntRange(bar.progress + moveRight, bar.progress + secondsInFrame + moveRight))

        val rightRange =
            IntRange(bar.progress + secondsInFrame + moveRight, bar.progress + secondsInFrame + c.MORE_LOAD_SECONDS + moveRight)

        val leftRange =
            IntRange(bar.progress - c.MORE_LOAD_SECONDS - moveRight, bar.progress - moveRight)
        fileLoader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
        fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT)

        bar.progress = bar.progress + moveRight
        viewModel.setSeeking(false)
    }

    private fun addOverlay() {
        val binding = binding ?: return
        val view = newRangeView()
        view.layoutParams =
            ViewGroup.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        view.gravity = Gravity.TOP
        binding.viewParent.addView(view)
        unblockedView = view
    }

    private fun fixOverlay(range: IntRange) {
        val unblockedView = unblockedView ?: return
        selectedRangeMakers[range] = unblockedView

        val iterator = selectedView.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            item.value.removeAllViews()
            selectedView.clear()
        }

        unblockedView.setBackgroundColor(ContextCompat.getColor(requireContext() ,R.color.color_4D307FC5))
        selectedView[range] = unblockedView

        this.unblockedView = null
        editViewModel.restoreSplitRange()

        if (unRangeButton == null) {
            unRangeButton = popupButtonView()
        }
        moveParent(range)

        val seekBar = binding?.seekBar
        seekBar?.addHighlight(range)
        seekBar?.invalidate()
    }

    private fun offsetUnfinishedBlock(frame: ViewFrame?) {
        val f = frame ?: return
        val v = unblockedView ?: return
        val binding = binding ?: return
        val leftMargins = binding.chart1.left
        val bounds = binding.eegDragLayout

        val layoutParams = v.layoutParams as RelativeLayout.LayoutParams
        layoutParams.leftMargin = leftMargins + f.left
        layoutParams.height = bounds.height
        layoutParams.width = f.width
        v.layoutParams = layoutParams
    }

    private fun offsetPositionForBlocks(ranges: Map<IntRange, ViewFrame>) {
        val binding = binding ?: return
        val leftMargins = binding.chart1.left
        val bounds = binding.eegDragLayout

        if (selectedRangeMakers.size != 0) {
            for (marker in selectedRangeMakers.iterator()) {
                val frame = ranges[marker.key]!!
                val view = marker.value
                val layoutParams = view.layoutParams as RelativeLayout.LayoutParams
                layoutParams.leftMargin = leftMargins + frame.left
                layoutParams.width = frame.width
                layoutParams.height = bounds.height
                view.layoutParams = layoutParams
            }
        }
    }

    // for split second
    private val splitViews = ArrayList<SecondsSplitView>(5)
    private fun viewForSplit(): SecondsSplitView {
        val view = SecondsSplitView(requireContext())
        view.layoutParams = RelativeLayout.LayoutParams(1, 0)
        return view
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.isPlaying.value == true) {
            viewModel.pause()
        }
    }

    private fun newRangeView(): LinearLayout {
        val view = LinearLayout(context)
        view.orientation = LinearLayout.VERTICAL
        view.layoutParams =
            RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        view.setBackgroundColor(Color.RED) //영역선택 라인 색

        return view
    }

    private fun popupButtonView(): Button {
        val btn = Button(context)
        btn.setBackgroundResource(R.drawable.ic_btn_range_cancel)
        val size = dpToPx(requireContext(), 40)
        val layoutParams = LinearLayout.LayoutParams(size, size)
        layoutParams.gravity = Gravity.CENTER
        layoutParams.topMargin = dpToPx(requireContext(), 50)
        btn.layoutParams = layoutParams

        return btn
    }

    private fun moveParent(range: IntRange) {
        val btn = unRangeButton ?: return
        selectedView[range]?.addView(btn)

        btn.tag = range
        btn.setOnClickListener {
            onCancelRange(btn.tag as IntRange)
        }
    }

    private fun cancelClickView(hash: ConcurrentHashMap<IntRange, LinearLayout>) {
        val iterator = hash.iterator()

        while (iterator.hasNext()) {
            val item = iterator.next()
            item.value.removeAllViews()
        }
        hash.clear()
    }

    private fun resetEdit() {
        fileLoader.restoreEditing()
        fileLoader.fetchWithTimeRange(IntRange(0, SignalConstant.constant.INITIAL_LOAD_SECONDS))
        val b = binding ?: return
        val vs = visibleSeconds()
        val t = fileLoader.numberOfSeconds - vs
        b.seekBar.max = t
        b.seekBar.progress = 0

        b.startTimeTextView.text = setTime(vs)
        b.titleTimeView.text = setTime(vs)
        b.endTimeTextView.text = setTime(t)

        timestampViewModel.initialMarkers(fileLoader.annotationEdited())
        adapter?.setMarkers(fileLoader.annotationEdited())

        b.editRestoreButton.visibility = View.GONE
        b.editSaveButton.visibility = View.GONE
        b.editRemainMode.visibility = View.GONE
        b.editCutMode.visibility = View.GONE
        b.editStartButton.isEnabled = true
        b.editStartButton.isSelected = false
    }

    private fun onDeleteRange(ranges: List<IntRange>) {
        val binding = binding ?: return
        val secondsInFrame = visibleSeconds()

        editViewModel.isChange.value = true
        val sortedRanges = ranges.sortedByDescending { it.first }
        for (r in sortedRanges) {
            fileLoader.setIgnore(r)
            onCancelRange(r)
        }

        timestampViewModel.initialMarkers(fileLoader.annotationEdited())
        adapter!!.setMarkers(fileLoader.annotationEdited())

        val progress = binding.seekBar.progress
        val limit = fileLoader.numberOfSeconds - secondsInFrame
        binding.seekBar.max = limit
        val vStart = min(progress, limit)
        val initRange = IntRange(vStart, vStart + SignalConstant.constant.INITIAL_LOAD_SECONDS)
        val leftRange = IntRange(vStart - SignalConstant.constant.MORE_LOAD_SECONDS, vStart)

        fileLoader.fetchWithTimeRange(initRange)
        fileLoader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT)
    }

    private fun onCancelRange(v: IntRange) {
        val viewParent = binding?.viewParent ?: return
        val view = selectedRangeMakers.remove(v) as LinearLayout
        viewParent.removeView(view)
        editViewModel.deleteRange(v)
        binding?.seekBar?.removeHighlight(v)
        binding?.seekBar?.invalidate()
    }

    fun confirm() {
        val message = if (selectedView.size > 0) R.string.edit_save_select_range_message else R.string.edit_save_range_message
        validationNPMobileAlertDialog(R.layout.dialog_gray_green_alert, R.string.common_0008, getString(message), R.string.alert_save_type_new, R.string.alert_save_type_override, ::newSave, {(::storeToFile)(storageFilePath,false)})
    }

    private fun validationNPMobileAlertDialog(layoutId: Int, titleId: Int, message: String, positiveButtonId: Int, negativeButtonId: Int, positiveOperation: () -> Unit, negativeOperation: () -> Unit) {
        NPMobileAlertDialog.Builder(context).setLayoutView(View.inflate(context, layoutId, null))
            .setMessage(message)
            .setPositiveButton(positiveButtonId, View.OnClickListener { positiveOperation() })
            .setNegativeButton(negativeButtonId, View.OnClickListener { negativeOperation() }).show()
    }

    private fun validationNPMobileAlertDialog(layoutId: Int, titleId: Int, message: String, positiveButtonId: Int, negativeButtonId: Int, positiveOperation: () -> Unit) {
        NPMobileAlertDialog.Builder(context).setLayoutView(View.inflate(context, layoutId, null))
            .setMessage(message)
            .setPositiveButton(positiveButtonId, View.OnClickListener { positiveOperation() })
            .setNegativeButton(negativeButtonId, View.OnClickListener { }).show()
    }

    companion object {
        private const val TAG = "ReplayEdfChartFragment"
    }

    override fun listener(item: String) {
        storeToFile(item, true)
    }

    private fun storeToFile(fileName: String?, boolean: Boolean){
        fileName ?: return println("..... file name is null")
        // TODO: a-young
        //  이곳에 액티비티 인디케이터 넣어주시고 initFileLoader(toSave) 이후에 없애 주세요
        val temporary = File(GlobalApplication.instance!!.filesDir, "${fileName}_temp.edf")
        val toSave = if (boolean) File(GlobalApplication.instance!!.filesDir, "${fileName}.edf") else File(GlobalApplication.instance!!.filesDir, "$fileName")
        this.fileName = if (boolean) "${fileName}.edf" else "${fileName}"

        CoroutineScope(Dispatchers.IO).launch {
            val job = launch {
                val header = if (fileMode.equals(Constants.MODE_PPG)) {
                    ASignalWriter.ppgHeader()
                } else {
                    ASignalWriter.eegHeader()
                }

                val writer =
                    EdfSignalWriter.Builder().header(header).reference(temporary).build() as EdfSignalWriter
                val annotationChannel = timestampViewModel.getAnnotationChannel()
                for (a in fileLoader.annotationEdited()) {
                    annotationChannel.addMarker(a)
                }
                if (annotationChannel.hasAnnotation) {
                    writer.activateAnnotationChannel(annotationChannel)
                    annotationChannel.prepareToEdf()
                }
                if (editViewModel.editingMode.value == EditMode.REMAIN) {
                    writer.appendRaw(fileLoader.binaryEdited(EditMode.REMAIN))
                } else {
                    var r = IntRange(0, 5)
                    var data: List<List<Short>>
                    while (fileLoader.fetchBinaryData(r).also { data = it }.first().isNotEmpty()) {
                        writer.appendRaw(data)
                        r = IntRange(r.first + 5, r.last + 5)
                    }
                }
                writer.syncHeaderInfo(fileLoader)
                writer.close()
                temporary.renameTo(toSave)

                if(boolean){ //파일 새로저장
                    val dbData = EdfFileModel()
                    dbData.date = OffsetDateTime.now().toString()
                    dbData.fileName = "$fileName.edf"
                    dbData.chartType = fileMode
                    dbData.mDoctorID = SharedPreferencesUtil.measureDoctorUID.toString()
                    dbData.mPatientID = requireArguments().getString(Constants.EXTRAS_PATIENT_UUID)
                    dbData.mUploadType = fileMode

                    dbData.measurePair = requireArguments().getString(Constants.EXTRAS_PATIENT_MEASURE_PAIR)
                    dbData.mPatientLastName = requireArguments().getString(Constants.EXTRAS_PATIENT_LAST_NAME)
                    dbData.mPatientFirstName = requireArguments().getString(Constants.EXTRAS_PATIENT_FIRST_NAME)
                    dbData.mChartNumber = requireArguments().getString(Constants.EXTRAS_PATIENT_CHART_NUMBER)
                    dbData.noiseFilter = if(noiseFilter == NoiseFrequency.FREQUENCY_60) "60" else "50"

                    val keyString = StringUtil.digest(toSave, "SHA-256")
                    dbData.secretKey = keyString

                    val databaseDb =
                        GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!
                    databaseDb.edfFileDao().insert(dbData)
                } else { //덮어쓰기
                    val keyString = StringUtil.digest(toSave, "SHA-256")
                    val databaseDb =
                        GlobalApplication.globalContext?.let { RoomBaseDB.getInstance(it) }!!

                    CoroutineScope(Dispatchers.IO).launch {
                        databaseDb.edfFileDao().upDateSecretKey(keyString, fileName)
                        databaseDb.edfFileDao().upDateUploadResponse(0, fileName)
                    }
                }

            }
            job.join()

            CoroutineScope(Dispatchers.Main).launch {
                validationNPMobileAlertDialog(R.layout.dialog_gray_green_alert, R.string.common_0008, getString(R.string.edit_save_message), R.string.edit_post_request,
                    R.string.therapy_back_button, ::request, ::back)
            }
        }
    }

    private fun back() {
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)

        apiViewModel.previewExitModel.postValue(true)
        previewFragment?.stopRunning()
        parentFragmentManager.popBackStackImmediate()
        if (this.isAdded) {
            backPressed()
        }
    }

    fun request() {
        fileName ?: return Toast.makeText(context, R.string.file_save_error, Toast.LENGTH_SHORT).show()

        val doctorId = requireArguments().getString(Constants.EXTRAS_DOCTOR_UID)
        val patientID = requireArguments().getString(Constants.EXTRAS_PATIENT_UUID)

        doctorId ?: return
        patientID ?: return

        val chartType = if (isPPG) "PPG" else "EC,EO"
        apiViewModel.requestUploadMeasureData("", fileName, fileName,
            doctorId!!, patientID!!, "[]", "[]", chartType,
            if(noiseFilter == NoiseFrequency.FREQUENCY_60) "60" else "50")
    }

    private fun reloadFile() {
        val binding = binding ?: return
        val seek = binding.seekBar.progress

        fileLoader.fetchWithTimeRange(IntRange(seek, SignalConstant.constant.INITIAL_LOAD_SECONDS))
        fileLoader.fetchWithTimeRange(IntRange(seek - SignalConstant.constant.MORE_LOAD_SECONDS, seek))

        adapter?.setMarkers(fileLoader.annotationEdited())
    }

    private fun initChannelView() {
        val binding = binding ?: return
        val channelSize = fileLoader.numberOfChannels()
        isPPG = channelSize == 1
        for (i in mEEGChartList.indices1) {
            val dragChartName =
                resources.getIdentifier("chart${i.plus(1)}", "id", requireContext().packageName)
            val dragChartText =
                resources.getIdentifier("headerText${i.plus(1)}", "id", requireContext().packageName)
            val dragChartNameView = binding.root.findViewById(dragChartName) as ChartAdapterView
            val dragChartTextView = binding.root.findViewById(dragChartText) as TextView

            if (i < channelSize) {
                mEEGChartList[i] = dragChartNameView
                binding.eegDragLayout?.setViewDraggable(dragChartNameView, dragChartTextView)
                chartTitle[i] = dragChartTextView
                dragChartNameView.setChartMaxWidth(visibleFrameSize())
                if (isPPG) {
                    val p = dragChartNameView.layoutParams // as ConstraintLayout.LayoutParams
                    p.height = CommonUtil.dpToPx(requireContext(), 250f).toInt()
                    dragChartNameView.layoutParams = p
                    val p2 = dragChartTextView.layoutParams
                    p2.height = LinearLayout.LayoutParams.MATCH_PARENT
                    dragChartTextView.layoutParams = p2
                    dragChartTextView.text = "PPG"

                    dragChartNameView.setChartHeight(15)
                }
            } else {
                dragChartNameView.visibility = View.GONE
                dragChartTextView.visibility = View.GONE
            }
        }
    }

    private fun setChannelTitle(list: ArrayList<String>) {
        for (i in list.indices1) {
            chartTitle[i]?.text = list[i]
        }
        if (list.size == 18) {
            binding!!.chart19.visibility = View.GONE
            binding!!.headerText19.visibility = View.GONE
        } else {
            binding!!.chart19.visibility = View.VISIBLE
            binding!!.headerText19.visibility = View.VISIBLE
        }
    }

    fun backPressed(){
        context ?: return
        (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
        requireActivity().onBackPressed()
    }

    override fun onBackPressed() {
        context ?: return
        exitMeasureEEG(view)
    }

}
