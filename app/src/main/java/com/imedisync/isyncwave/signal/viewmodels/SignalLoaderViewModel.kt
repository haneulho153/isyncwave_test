package com.imedisync.isyncwave.signal.viewmodels

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.signal.FileSignalLoader
import com.imedisync.isyncwave.signal.SignalConstant
import com.imedisync.isyncwave.signal.geometry.FrameReference
import kotlinx.coroutines.*
import kotlin.math.max
import kotlin.math.min

private const val TAG = "SignalLoaderViewModel"

class SignalLoaderViewModel : ViewModel(), DefaultLifecycleObserver,
    FileSignalLoader.SignalListener {

    interface FileLoadReference {
        fun maximumBufferSize(): Int = 250 * 20
        fun visibleFrameSize(): Int = 1250
        fun numberOfSamples(): Int = 250
        fun moveUnit(): Int = 4
    }

    private var loadReference: FileLoadReference = object: FileLoadReference {}
    fun setFileLoadReference(r: FileLoadReference) {
        loadReference = r
    }

    // for frame

    private var frameReference: FrameReference? = null
    fun setFrameReference(r: FrameReference) {
        if (frameReference == null) {
            // layout 배치를 바꾸고 나서 layout change 이벤트가 계속해서 호출 된다.
            // 추후 가로 세로 모드나 확대 모드를 제공 할때, frameReference를 초기화 해주는 방식등으로
            // 중복 호출을 막아야 함
            frameReference = r
            canvasWidth = r.boundsWidth()
            oneSecond = r.numberOfSecondsInFrame()
            samplesInSecond = r.samplesInSecond()
            // if view resized modify already assignment _xPos to new value
            _xPos.value = referenceX * samplesInSecond
        }
    }

    // for play
    private val _playState = MutableLiveData(false)
    val isPlaying: LiveData<Boolean> by this::_playState
    private var playJob: Job? = null

    fun togglePlay() {
        val playState = _playState.value ?: return
        _playState.value = !playState
        if (!playState) {
            startPlay()
        } else {
            pause()
        }
    }

    fun pause() {
        _playState.value = false
        val playJob = playJob ?: return
        playJob.cancel()
        this.playJob = null
    }

    private fun startPlay() {
        if (playJob == null) {
            playJob = CoroutineScope(Dispatchers.Default).launch {
                val unit = loadReference.moveUnit()
                val delayed = 16L
                while (isPlaying.value == true) {
                    if (!isSeeking) {
                        val prev = System.currentTimeMillis()
                        while ((System.currentTimeMillis() - prev) < delayed) {
                        }
                        launch(Dispatchers.Main) {
                            if (isPlaying.value == true && !isSeeking) {
                                // 쓰레드 환경이어서 한번더 조건 체크를 해줌
                                changeDistance(samplesInSecond * unit)
                            }
                        }
                    }
                }
            }
        }
    }

    // for time reference

    private var oneSecond = 0
    private var samplesInSecond: Float = 0f
    private val _referenceSeconds = MutableLiveData(0)
    val referenceSeconds: LiveData<Int> by this::_referenceSeconds

    // for chart data
    private val _visibleData = MutableLiveData<Array<Array<Float>>>()
    val visibleData: LiveData<Array<Array<Float>>> by this::_visibleData
    private val rightBuffer =
        Array<ArrayDeque<Float>>(19) { ArrayDeque(SignalConstant.constant.MAXIMUM_BUFFER_SIZE) }
    private val leftBuffer =
        Array<ArrayDeque<Float>>(19) { ArrayDeque(SignalConstant.constant.MAXIMUM_BUFFER_SIZE) }
    private val _needsLeftIndex = MutableLiveData(-1)
    private val _needsRightIndex = MutableLiveData(-1)
    val needsLeftIndex: LiveData<Int> by this::_needsLeftIndex
    val needsRightIndex: LiveData<Int> by this::_needsRightIndex

    private fun addBuffers(
        containers: Array<FileSignalLoader.SignalContainer>,
        direction: FileSignalLoader.BufferDirection
    ) {
        if (direction == FileSignalLoader.BufferDirection.RIGHT) {
            for (i in containers.indices) {
                val signals = containers[i].signals
                val deque = rightBuffer[i]
                for (s in signals.iterator()) {
                    deque.addLast(s)
                }
            }
        } else if (direction == FileSignalLoader.BufferDirection.LEFT) {
            for (i in containers.indices) {
                val signals = containers[i].signals
                val deque = leftBuffer[i]
                for (j in signals.size - 1 downTo 0) {
                    deque.addFirst(signals[j])
                }
            }
        }
    }

    override fun listen(
        containers: Array<FileSignalLoader.SignalContainer>,
        direction: FileSignalLoader.BufferDirection,
        range: IntRange,
    ) {
        Log.e(
            TAG,
            "finish load. containers.size : ${containers.size}, signals.size : ${containers[0].signals.size}"
        )
        val beforeData = _visibleData.value
        if (beforeData == null || direction == FileSignalLoader.BufferDirection.NONE) {
            // initialize
            // 한 화면은 5초의 데이터만 가지고 있는다 나머지는 버퍼에 저장
            val max = loadReference.visibleFrameSize()
            val arr = Array(containers.size) { p ->
                // 만약 VISIBLE_FRAME_SIZE 이 안되는 경우도 생각 해야함
                Array(min(max, containers[p].signals.size)) { c ->
                    containers[p].signals[c]
                }
            }

            _visibleData.value = arr
            // clear buffers
            for (i in containers.indices) {
                leftBuffer[i].clear()
                rightBuffer[i].clear()
            }
            if (max < containers.first().signals.size) {
                val rightBuffers = Array(containers.size) { p ->
                    val container = FileSignalLoader.SignalContainer(p, ArrayList())
                    for (i in 0 until containers[p].signals.size - max) {
                        container.signals.add(containers[p].signals[i + max])
                    }
                    container
                }
                addBuffers(rightBuffers, FileSignalLoader.BufferDirection.RIGHT)
            }
            referenceX = range.first * loadReference.numberOfSamples()
            _xPos.value = referenceX * samplesInSecond
        } else {
            addBuffers(containers, direction)
        }
    }

    // for scrolling

    private val _xPos = MutableLiveData(0f)
    val xPosition: LiveData<Float> by this::_xPos
    private var referenceX = 0
    private var canvasWidth: Int = 0
    private var isSeeking = false

    fun setSeeking(isSeeking: Boolean) {
        this.isSeeking = isSeeking
        if (!isSeeking) {
            _referenceSeconds.value = referenceX / loadReference.numberOfSamples()
        }
    }

    fun clearBuffers() {
        for (i in rightBuffer.indices) {
            rightBuffer[i] = ArrayDeque(SignalConstant.constant.MAXIMUM_BUFFER_SIZE)
        }
        for (i in leftBuffer.indices) {
            leftBuffer[i] = ArrayDeque(SignalConstant.constant.MAXIMUM_BUFFER_SIZE)
        }
    }

    fun changeDistance(x: Float) {
        val visibleData = visibleData.value ?: return
        val ref = frameReference ?: return
        val enabledScroll =
            canvasWidth < samplesInSecond * (visibleData.first().size + leftBuffer.first().size + rightBuffer.first().size)
        if (!enabledScroll) {
            Log.d(TAG, "스크롤 안된다")
            return
        }

        val prevX = _xPos.value ?: return
        // 120 * 250 * 1.1764 - bounds
        val maximumX = ref.maximumSeconds() * ref.numberOfSamplesInSecond() * ref.samplesInSecond() - ref.boundsWidth()
        val xPos = min(max(0f, prevX + x), maximumX)
        // _xPos.value = min(xPos, )
        // min 처리 해주어야 함
        _xPos.value = xPos
        // will move count of samples
        val constant = SignalConstant.constant
        val cnt = (xPos / samplesInSecond).toInt() - referenceX
        val visibleFrameSize = loadReference.visibleFrameSize()
        val numberOfSamples = loadReference.numberOfSamples()
        val visibleSeconds = ref.visibleSeconds()

        if (0 < cnt) {
            val newVisible = ArrayList<ArrayList<Float>>()
            var offsetsCount = 0
            for (c in visibleData.indices) {
                val container = visibleData[c]
                val lb = leftBuffer[c]
                val rb = rightBuffer[c]
                // 현재 남아있는 잔여 버퍼의 수보다 더 많은 샘플을 삭제하는것을 방지
                if (offsetsCount == 0) {
                    // 모든 채널에 대해 연산을 할 필요가 없어 0번 인덱스일 때만 연산을 수행
                    offsetsCount = min(rb.size, cnt)
                }

                val list = ArrayList<Float>()
                for (i in 0 until visibleFrameSize + offsetsCount) {
                    if (i < offsetsCount) {
                        lb.addLast(container[i]) // 여기
                    } else {
                        if (i < visibleFrameSize) {
                            list.add(container[i])
                        } else {
                            list.add(rb.removeFirst())
                        }
                    }
                }
                if (rb.size < constant.NEEDS_LOAD_BUFFER_SIZE) {
                    val moved = offsetsCount + referenceX
                    val rPoint = (moved + rb.size) / numberOfSamples + visibleSeconds
                    _needsRightIndex.value = rPoint
                }

                // if overflow max buffer delete older samples
                if (constant.MAXIMUM_BUFFER_SIZE < lb.size) {
                    for (i in 0 until constant.EXCEEDED_DELETE_SIZE) {
                        lb.removeFirst()
                    }
                }
                newVisible.add(list)
            }

            _visibleData.value = Array(newVisible.size) { p ->
                Array(newVisible[p].size) { c -> newVisible[p][c] }
            }
            referenceX += offsetsCount
        } else if (cnt < 0) {
            // move to left
            val newVisible = ArrayList<ArrayList<Float>>()

            var offsetsCount = 0
            for (c in visibleData.indices) {
                val container = visibleData[c]
                val lb = leftBuffer[c]
                val rb = rightBuffer[c]
                // 현재 남아있는 잔여 버퍼의 수보다 더 많은 샘플을 삭제하는것을 방지
                if (offsetsCount == 0) {
                    // 모든 채널에 대해 연산을 할 필요가 없어 0번 인덱스일 때만 연산을 수행
                    offsetsCount = max(-lb.size, cnt)
                }

                val list = ArrayList<Float>()
                for (i in offsetsCount until visibleFrameSize) {
                    //
                    if (i < 0) {
                        // 왼쪽 버퍼에서 데이터를 꺼내와서 첫번째 인덱스에 넣어야 함
                        list.add(0, lb.removeLast())
                    } else {
                        if (i < visibleFrameSize + offsetsCount) {
                            list.add(container[i])
                        } else {
                            val addedIndex = (i - offsetsCount) - visibleFrameSize
                            rb.add(addedIndex, container[i])
                        }
                    }
                }
                if (lb.size < constant.NEEDS_LOAD_BUFFER_SIZE) {
                    val moved = offsetsCount + referenceX - lb.size
                    val lPoint = (moved + visibleSeconds) / numberOfSamples
                    _needsLeftIndex.value = lPoint

                }
                // if overflow max buffer delete older samples
                if (constant.MAXIMUM_BUFFER_SIZE < rb.size) {
                    for (i in 0 until constant.EXCEEDED_DELETE_SIZE) {
                        rb.removeLast()
                    }
                }
                newVisible.add(list)
            }

            _visibleData.value = Array(newVisible.size) { p ->
                Array(newVisible[p].size) { c -> newVisible[p][c] }
            }
            referenceX += offsetsCount
        }
        _referenceSeconds.value = referenceX / numberOfSamples
    }
}