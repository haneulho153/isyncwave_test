package com.imedisync.isyncwave.signal

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Html
import android.view.*
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.SeekBar
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.FragmentReplayEegPreviewBinding
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.view.SecondsSplitView
import com.imedisync.isyncwave.signal.viewmodels.SignalLoaderViewModel
import com.imedisync.isyncwave.signal.viewmodels.TimestampedViewModel
import com.imedisync.isyncwave.view.resultMenu.replayChart.ReplayEdfStorageChartViewModel
import kotlin.math.max
import kotlin.math.min


interface PreviewSaveCallback {
    fun onSaveFromPreview()
}

@SuppressLint("ClickableViewAccessibility")
class PreviewFragment: DialogFragment(), FrameReference {
    private val viewModel: SignalLoaderViewModel by lazy { ViewModelProvider(this)[SignalLoaderViewModel::class.java] }
    private val timestampViewModel: TimestampedViewModel by lazy { ViewModelProvider(this)[TimestampedViewModel::class.java] }
    private val exitModel: ReplayEdfStorageChartViewModel by lazy { ViewModelProvider(this)[ReplayEdfStorageChartViewModel::class.java] }

    private lateinit var binding : FragmentReplayEegPreviewBinding
    private var mGestureDetector: GestureDetector? = null
    private var numberOfSeconds = 0
    private lateinit var loader: FrameLoader
    lateinit var annotations: List<StreamMarker>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        binding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_replay_eeg_preview, container, false)
        binding.fragment = this

        val data = (0 until 19).map { FileSignalLoader.SignalContainer(it, mutableListOf()) }
        for (i in data.indices) {
              val arr = data[i]
            arr.signals.addAll(arguments?.getFloatArray("CH_$i")?.toMutableList() ?: mutableListOf())
        }
        loader = FrameLoader(data)
        numberOfSeconds = data.first().signals.size / 250

        init()

        loader.fetchWithTimeRange(IntRange(0, SignalConstant.constant.INITIAL_LOAD_SECONDS), FileSignalLoader.BufferDirection.NONE)
        return binding.root
    }

    private fun setWindowParams(){
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        )
    }

    override fun onStart() {
        super.onStart()
        setWindowParams()
    }

    fun stopRunning() {
        binding.realtimeChartView.setRunning(false)
    }

    private var callback: PreviewSaveCallback? = null
    fun setCallback(c: PreviewSaveCallback) {
        callback = c
    }
    private var prevClicked = System.currentTimeMillis() - 2000L
    private fun init() {
        setSeekBarConfig()

        binding.previewHeaderText.text = Html.fromHtml(getString(R.string.select_preview_title), Html.FROM_HTML_MODE_LEGACY)
        binding.previewSubText.text = getString(R.string.select_preview_hint)

        binding.eegDragLayout.addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            val w = binding.realtimeChartView.width
            viewModel.setFrameReference(this)
            binding.realtimeChartView.setVisibleWidth(w)
            binding.realtimeChartView.setChartMaxWidth(250 * 5)
        }

        binding.editPreviewClose.setOnClickListener { v ->
            binding.realtimeChartView.setRunning(false)
            parentFragmentManager.popBackStackImmediate()
        }
        binding.editPreviewSave.setOnClickListener { v ->
            val now = System.currentTimeMillis()
            if (2000L < now - prevClicked ) {
                prevClicked = now
                callback?.onSaveFromPreview()
            }
        }

        exitModel.previewExitModel.observe(viewLifecycleOwner){
            if(it) {
                binding.realtimeChartView.setRunning(false)
                parentFragmentManager.popBackStackImmediate()
            }
        }
        viewModel.visibleData.observe(viewLifecycleOwner) {
            binding.realtimeChartView.setSignals(it.toList())
        }
        val c = SignalConstant.constant
        viewModel.needsRightIndex.observe(viewLifecycleOwner) {
            if (it == -1 || numberOfSeconds <= it) {
                return@observe
            }
            loader.fetchWithTimeRange(IntRange(it, it + c.MORE_LOAD_SECONDS), FileSignalLoader.BufferDirection.RIGHT)
        }
        viewModel.needsLeftIndex.observe(viewLifecycleOwner) {
            if (it <= 0) {
                return@observe
            }
            loader.fetchWithTimeRange(IntRange(it - c.MORE_LOAD_SECONDS, it), FileSignalLoader.BufferDirection.LEFT)
        }
        viewModel.xPosition.observe(viewLifecycleOwner) {
            timestampViewModel.needsLayout()
        }
        viewModel.referenceSeconds.observe(viewLifecycleOwner) {
            val binding = binding ?: return@observe
            binding.seekBar.progress = it
            binding.startTimeTextView.text = setTime(it)
        }

        timestampViewModel.setFrameReference(this)
        timestampViewModel.initialMarkers(annotations)
        timestampViewModel.visibleMarkers.observe(viewLifecycleOwner) {
            val binding = binding
            binding.timestampAppearanceView.setTimeStamps(it)
        }
        timestampViewModel.secondsSplits.observe(viewLifecycleOwner) {
            for (i in it.indices) {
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

        mGestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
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

        binding.timestampAppearanceView.setOnTouchListener(View.OnTouchListener { _, event ->
            val gestureDetector = mGestureDetector ?: return@OnTouchListener false
            gestureDetector.onTouchEvent(event)
        })

        binding.endTimeTextView.text = setTime(numberOfSeconds - 5)
    }

    private fun setSeekBarConfig() {
        val c = SignalConstant.constant
        val seekBar = binding.seekBar
        val secondsInFrame = visibleSeconds()
        seekBar.max = numberOfSeconds - secondsInFrame
        seekBar.progress = 0

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    loader.fetchWithTimeRange(IntRange(progress, progress + secondsInFrame), FileSignalLoader.BufferDirection.NONE)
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
                loader.fetchWithTimeRange(rightRange, FileSignalLoader.BufferDirection.RIGHT)
                loader.fetchWithTimeRange(leftRange, FileSignalLoader.BufferDirection.LEFT) // bar.progress * 1초
                viewModel.setSeeking(false)
            }
        })
    }

   private fun setTime(time: Int): String {
        val reference = time + 5
        val hours = reference / 60 / 60
        val remain = reference - hours * 60 * 60
        val minutes = remain / 60
        val seconds = remain % 60
        val builder = StringBuilder()
        if (hours != 0) {
            builder.append("%02d:".format(hours))
        }
        builder.append("%02d:%02d".format(minutes, seconds)) //            binding.countText.text = builder.toString()
        //         println("시간 : $builder")

        return builder.toString()
    }

    // for split second
    private val splitViews = ArrayList<SecondsSplitView>(5)
    private fun viewForSplit(): SecondsSplitView {
        val view = SecondsSplitView(requireContext())
        view.layoutParams = RelativeLayout.LayoutParams(1, 0)
        return view
    }

    override fun visibleSeconds(): Int {
        return 5
    }

    override fun boundsWidth(): Int {
        return binding.realtimeChartView.width
    }

    override fun numberOfSecondsInFrame(): Int {
        return boundsWidth() / visibleSeconds()
    }

    override fun samplesInSecond(): Float {
        return numberOfSecondsInFrame() / 250f
    }

    override fun currentSeconds(): Int {
        return viewModel.referenceSeconds.value ?: return -1
    }

    override fun offsetsX(): Float {
        return viewModel.xPosition.value ?: return 0f
    }

    override fun maximumSeconds(): Int {
        return numberOfSeconds
    }

    private inner class FrameLoader(private val data: List<FileSignalLoader.SignalContainer>) {

        fun fetchWithTimeRange(range: IntRange, direction: FileSignalLoader.BufferDirection) {
            val fetches = (0 until 19).map { FileSignalLoader.SignalContainer(it, mutableListOf()) }
            val left = max(range.first * 250, 0)
            val right = min(range.last * 250, numberOfSeconds * 250)
            for (i in left until right) {
                for (j in fetches.indices ) {
                    val f = fetches[j]
                    f.signals.add(data[j].signals[i])
                }
            }
            viewModel.listen(fetches.toTypedArray(), direction, range)
        }
    }
}