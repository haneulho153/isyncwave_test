package com.imedisync.isyncwave.signal.viewmodels

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.spreadIndices
import com.imedisync.isyncwave.signal.geometry.FrameReference
import com.imedisync.isyncwave.signal.geometry.ViewFrame
import com.imedisync.isyncwave.signal.status.EditMode
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

private const val TAG = "SignalEditViewModel"

class SignalEditViewModel : ViewModel(), DefaultLifecycleObserver {

    private var ref: FrameReference? = null

    fun setFrameReference(ref: FrameReference) {
        this.ref = ref
    }

    val isChange = MutableLiveData(false)

    private val _isEditing = MutableLiveData(true)
    val isEditing: LiveData<Boolean> by this::_isEditing

    private val _splitRange = MutableLiveData<IntRange?>()
    val splitRange: LiveData<IntRange?> by this::_splitRange

    private val _unfinishedFrame = MutableLiveData<ViewFrame?>()
    val unfinishedFrame: LiveData<ViewFrame?> by this::_unfinishedFrame
    private val _selectedRanges = MutableLiveData<HashMap<IntRange, ViewFrame>>(HashMap())
    val selectedRanges: LiveData<HashMap<IntRange, ViewFrame>> by this::_selectedRanges

    fun toggleEditing() {
        val editState = _isEditing.value ?: return
        _isEditing.value = !editState
        // restore prev range, when if edit status change
        restoreSplitRange()
    }

    private val _editingMode = MutableLiveData<EditMode?>()
    val editingMode: LiveData<EditMode?> by this::_editingMode
    fun setEditingMode(mode: EditMode?) {
        _editingMode.value = mode
    }

    fun restoreSplitRange() {
        _splitRange.value = null
        _unfinishedFrame.value = null
    }

    fun deleteRange(range: IntRange) {
        val ranges = _selectedRanges.value ?: return
        ranges.remove(range)
        _selectedRanges.value = ranges
    }

    fun selectPosition(x: Float): Pair<IntRange?, Int?> {
        val isEditing = _isEditing.value ?: return Pair(null, null)
        val ref = ref ?: return Pair(null, null)

        val touched = min(max(x, 0f), ref.boundsWidth().toFloat())
        val offsetX = touched + ref.offsetsX() // 옵셋을 반영한
        val org = offsetX / ref.numberOfSecondsInFrame()
        val value = round(org).toInt()

        val checkRange = IntRange(org.toInt(), ceil(org).toInt())
        val selectedRanges = _selectedRanges.value?.keys
        if (selectedRanges != null && selectedRanges.size != 0) {
            for (r in selectedRanges) {
                if (r.first <= checkRange.first && checkRange.last <= r.last) {
                    // 선택 영역 겹침
                    Log.d(TAG, "선택 영역 겹침")
                    return Pair(r, null)
                }
            }
        }

        if (isEditing) {
            val beforeRange = _splitRange.value
            if (beforeRange == null) {
                _splitRange.value = IntRange(value, Int.MAX_VALUE)
                setNeedsLayoutForUnfinishedBlock()
            } else {
                val first = beforeRange.first
                if (first == value) {
                    // 같은 포인트는 선택 할 수 없음
                    Log.d(TAG, "같은 포인트는 선택 할 수 없음")
                } else {
                    val finalRange = if (first < value) {
                        IntRange(first, value)
                    } else {
                        IntRange(value, first)
                    }
                    if (selectedRanges != null && selectedRanges.isNotEmpty()) {
                        val selectedIndices = selectedRanges.spreadIndices()
                        val nowIndices = finalRange.spreadIndices()
                        for (n in nowIndices) {
                            if (selectedIndices.contains(n)) {
                                Log.d(TAG, "선택 영역을 덮음")
                                return Pair(null, R.string.eeg_edit_duplicate_range)
                            }
                        }
                    }
                    _splitRange.value = finalRange
                    store(finalRange)
                }
            }
        }
        return Pair(null, null)
    }

    private fun store(r: IntRange) {
        val selectedRanges = _selectedRanges.value ?: return
        if (r.last != Int.MAX_VALUE) {
            selectedRanges[r] = ViewFrame(0, 0)
            _selectedRanges.value = selectedRanges
            needsLayout()
        }
    }

    // x 가 변할 때 이곳으로 계속 이벤트를 날려주는걸로 처리 해보자
    fun needsLayout() {
        // reset layout unfinished block
        setNeedsLayoutForUnfinishedBlock()
        // reset layout selected ranges
        setNeedsLayoutSelectedRanges()
    }

    private fun setNeedsLayoutForUnfinishedBlock() {
        val splitRange = _splitRange.value ?: return
        val ref = ref ?: return
        val x = ref.offsetsX()
        val width = ref.boundsWidth()
        val numberOfPixelsInSecond = ref.numberOfSecondsInFrame()

        val rx = splitRange.first * numberOfPixelsInSecond - x
        val rw = if (rx < 0 || width <= rx) {
            ref.unFinishedFrameOutBoundsWidth()
        } else {
            ref.unFinishedFrameDefaultWidth()
        }
        val l = min(rx, (width.toFloat() - rw)).toInt()
        _unfinishedFrame.value = ViewFrame(
            max(l, 0), rw
        )
        // 화면에 보여지는 중이라면 한줄만 표시
        // 화면에서 벗어났다면 좌 / 우 프레임 - 2~3 dp 정도 그라데이션 효과 주면 좋을듯
    }

    private fun setNeedsLayoutSelectedRanges() {
        val ranges = _selectedRanges.value ?: return
        if (ranges.size != 0) {
            val ref = ref ?: return
            val x = ref.offsetsX()
            val width = ref.boundsWidth()
            val numberOfPixelsInSecond = ref.numberOfSecondsInFrame()

            for (map in ranges.iterator()) {
                val first = map.key.first
                val diff = map.key.last - first

                val l = min(first * numberOfPixelsInSecond - x, width.toFloat()).toInt()
                val w = min(numberOfPixelsInSecond * diff + l, width)
                map.value.left = max(l, 0)
                map.value.width = max(w - map.value.left, 0)
            }
        }
        _selectedRanges.value = ranges
    }
}