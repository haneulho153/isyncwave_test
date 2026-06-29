package com.imedisync.isyncwave.signal

import android.util.Log
import com.imedisync.isyncwave.common.util.edf4j.EDFHeader
import com.imedisync.isyncwave.common.util.edf4j.EDFParser
import com.imedisync.isyncwave.common.util.spreadIndices
import com.imedisync.isyncwave.common.util.spreadToRanges
import com.imedisync.isyncwave.common.util.toRange
import com.imedisync.isyncwave.signal.files.ASignalWriter.Companion.ANNOTATION_CHANNEL_NAME
import com.imedisync.isyncwave.signal.files.ChannelXorEncryptInfo
import com.imedisync.isyncwave.signal.files.StreamMarker
import com.imedisync.isyncwave.signal.filters.AverageFilter
import com.imedisync.isyncwave.signal.filters.FilterSet
import com.imedisync.isyncwave.signal.filters.NoiseFrequency
import com.imedisync.isyncwave.signal.status.EditError
import com.imedisync.isyncwave.signal.status.EditMode
import java.io.*

private const val TAG = "SignalLoader"

class FileSignalLoader private constructor(builder: Builder) : SignalHeaderReference {

    enum class BufferDirection {
        LEFT, RIGHT, NONE,
    }

    // 파일을 읽어 각 채널의 인덱스 순서에 맞게 뽑아내는 신호를 모아 보내주는 기능
    interface SignalListener {
        fun listen(containers: Array<SignalContainer>, direction: BufferDirection, range: IntRange)
    }

    data class SignalContainer(val index: Int, val signals: MutableList<Float>)

    private val isPPG: Boolean
    private val converter: PacketConverter
    private var frequency: NoiseFrequency
    private val readers: Array<ChannelReader>
    private val header: EDFHeader

    private var listener: SignalListener? = null
    private val reference: File

    var numberOfSeconds: Int private set
    val numberOfSamples: Int
    private val numberOfAnnotationChannel: Int
    private val annotations = ArrayList<StreamMarker>()
    fun markers(): List<StreamMarker> {
        return annotations.map { it }
    }
    private val editingRanges = ArrayList<IntRange>()
    private val editingMarkers = arrayListOf<StreamMarker>()

    private var montageFilter: FilterSet

    fun setListener(listener: SignalListener) {
        this.listener = listener
    }

    fun setFrequency(frequency: NoiseFrequency) {
        this.frequency = frequency
        // 필터 주파수가 변경되면 각 리더에 새로운 필터를 적용 시켜 주어야 한다
        for (r in readers.iterator()) {
            r.setNoiseFilter(frequency.filter())
        }
    }

    override fun headerMinMax(): Pair<Array<Double>, Array<Double>> {
        return Pair(header.minInUnits!!, header.maxInUnits!!)
    }

    override fun numberOfChannels(): Int {
        return header.numberOfChannels - numberOfAnnotationChannel
    }

    fun restoreEditing() {
        ignores.clear()
        editingMarkers.clear()
        annotations.forEach { editingMarkers.add(
            StreamMarker(it.onSet.toString(), it.duration.toString(), it.getAnnotations().toTypedArray())
        ) }
        for (r in readers) {
            r.restoreFilter()
        }
        numberOfSeconds = header.numberOfRecords
    }

    private val ignores = arrayListOf<IntRange>()

    fun fetchWithTimeRange(
        range: IntRange,
        direction: BufferDirection = BufferDirection.NONE,
        indexes: Array<Int>? = null
    ) {
        // 리딩을 원하는 채널 인덱스를 전달 해주고, 기본 패킷단위로 각 채널의 데이터를 읽어온다.
        val readIndexes: Array<Int> = indexes ?: Array(numberOfChannels()) { it }
        Log.d(TAG, "fetchWithTimeRange reading range : ${range.first}, ${range.last}")
        val result: ArrayList<SignalContainer> = ArrayList(readIndexes.size)
        for (i in readIndexes.iterator()) {
            val reader = readers[i]
            // 시간 범위를 지정해서 해당 시간에 맞는 데이터를 출력
            val prevRanges = activeRanges(IntRange(range.first - 10, range.first)).filter { 0 <= it.first }
            val values = reader.readDataInSeconds(activeRanges(range), prevRanges, range.first)
            result.add(SignalContainer(i, values.toMutableList()))
        }
        val filteredResults = if (!isPPG) montageFilter.filtering(result, readIndexes) else result

        if (listener == null) {
            Log.e(TAG, "success get the data, but can't delivery.")
        } else {
            val containers: Array<SignalContainer> =
                filteredResults.toArray(arrayOfNulls<SignalContainer>(filteredResults.size))
            listener!!.listen(containers, direction, range)
        }
    }

    fun fetchBinaryData(range: IntRange): List<List<Short>> {
        val readIndexes = Array(numberOfChannels()) { it }
        val result: ArrayList<List<Short>> = ArrayList(readIndexes.size)
        for (i in readIndexes.iterator()) {
            val reader = readers[i]
            val ranges = activeRanges(range)
            if (i == 0) {
                Log.e("artcow", "ranges : $ranges")
            }
            val values = reader.readBinaryDataInSeconds(ranges)
            result.add(values)
        }
        return result
    }

    fun presetFilter(index: Int): List<Pair<FloatArray, FloatArray>> {
        val filters = ArrayList<Pair<FloatArray, FloatArray>>()
        for (i in 0 until numberOfChannels()) {
            filters.add(readers[i].appliedPresetFilter(index))
        }
        return filters
    }

    // for header info
    fun prefilterings(): Array<String> {
        val prefilters = header.prefilterings ?: return Array(0) { "" }
        return prefilters.copyOf()
    }

    fun setFilter(montage: FilterSet) {
        montageFilter = montage
    }

    init {
        converter = builder.converter
        listener = builder.listener
        reference = builder.reference
        frequency = builder.frequency
        montageFilter = builder.filter

        val stream = BufferedInputStream(FileInputStream(reference))
        header = EDFParser.parseHeader(stream).header ?: throw FileNotFoundException()
        numberOfSeconds = header.numberOfRecords
        numberOfSamples = header.numberOfSamples!!.first()

        val annotationIndices = annotationIndices(header)
        numberOfAnnotationChannel = annotationIndices.size
        if (numberOfAnnotationChannel != 0) {
            makeAnnotations(annotationIndices)
        }

        isPPG = header.numberOfChannels - numberOfAnnotationChannel == 1
        this.readers = makeChannels(annotationIndices, builder.xorKey).toTypedArray()
        restoreEditing()
    }

    private fun appliedIgnores(range: IntRange): List<IntRange> {
        val spread = range.spreadToRanges()
        val newRanges = arrayListOf<IntRange>()
        var shift = 0
        for (ig in ignores) {
            if (ig.first <= range.first + shift) {
                shift ++
            }
        }
        for (s in spread) {
            var r = IntRange(s.first + shift, s.last + shift)
            while (ignores.contains(r)) {
                shift++
                r = IntRange(s.first + shift, s.last + shift)
            }
            newRanges.add(IntRange(r.first, r.last))
        }
        return newRanges
    }

    private fun activeRanges(range: IntRange): List<IntRange> {
        return appliedIgnores(range).filter { 0 < it.last && it.first < header.numberOfRecords }
    }

    fun setIgnore(ig: IntRange) {
        val newRanges = appliedIgnores(ig)
        ignores.addAll(newRanges)
        ignores.sortBy { it.first }

        // marker 시간은 바로 바로 반영
        val from = ig.first.toDouble()
        val to = ig.last.toDouble()
        val copied = editingMarkers.map { it }
        for (a in copied) {
            // 편집 가능 한 시나리오
            // 1. 단발성 이벤트로, 편집 구간에 onSet이 포함 되는 경우 : 삭제
            // 2. 시간성 이벤트로, 편집 구간에 onSet, duration 이 모두 포함 된 경우 : 삭제
            // 3. 시간성 이벤트로, 편집 구간에 onSet만 포함 되고, duration은 벗어난 경우 : duration 조정
            // 4. 시간성 이벤트로, 편집구간에 duration이 포함 되고, onSet은 벗어난 경우
            // 5. 위 모든 사항에 해당 되지 않으면서 편집 된 구간보다 onSet이 뒤에 있어서 시간을 보정 해주어야 할때
            val s = a.onSet
            val d = s + a.duration
            if (to <= s) {
                a.update(s - (to - from), a.duration)
            } else if (from <= s && d < to) { // 1 and 2
                editingMarkers.remove(a)
            } else if (a.duration != 0.0) {
                if (from <= s && s < to && to <= d) { // 3
                    val diff = to - s
                    val newDuration = a.duration - diff
                    a.update(from, newDuration)
                } else if (s < from && from <= d) { // 4
                    // 벗어난 경우와 포함된 경우가 있음
                    if (d < to) {
                        a.update(s, from - s)
                    } else {
                        a.update(s, a.duration - (to - from))
                    }
                }
            }
        }
        for (r in readers) {
            r.restoreFilter()
        }
        numberOfSeconds = header.numberOfRecords - ignores.size
    }

    private fun annotationIndices(header: EDFHeader): Array<Int> {
        val channelLabels = header.channelLabels ?: return arrayOf()
        val annotationLabel = ANNOTATION_CHANNEL_NAME.trim()
        val annotationChannels = ArrayList<Int>()
        for (index in channelLabels.indices) {
            val label = channelLabels[index]
            if (annotationLabel == label.trim()) {
                annotationChannels.add(index)
            }
        }
        return annotationChannels.toTypedArray()
    }

    private fun makeAnnotations(indices: Array<Int>) {
        val channelLabels = header.channelLabels ?: return
        val numberOfSamples = header.numberOfSamples ?: return
        val randomAccessFile = RandomAccessFile(reference, "r")

        var padding = 0
        val totalSamples = numberOfSamples.reduce { acc, i -> acc + i }
        var totalBytes = byteArrayOf()
        for (index in channelLabels.indices) {
            if (indices.contains(index)) {
                val sampleCount = numberOfSamples[index]
                var readPadding = padding.toLong()
                for (i in 0 until numberOfSeconds) {
                    randomAccessFile.seek(header.bytesInHeader + readPadding * Short.SIZE_BYTES)
                    val byteArray = ByteArray(sampleCount * Short.SIZE_BYTES)
                    randomAccessFile.readFully(byteArray)

                    totalBytes += byteArray
                    readPadding += totalSamples
                }
            }
            padding += numberOfSamples[index]
        }

        annotations.addAll(parseAnnotation(totalBytes).sortedBy { it.onSet })
    }

    private fun parseAnnotation(arr: ByteArray): ArrayList<StreamMarker> {
        val annotations = ArrayList<StreamMarker>()
        var onSetIndex = 0
        var durationIndex = -1
        var annotationIndex = -2
        var endIndex = -3
        for (i in 0 until arr.size - 1) {
            if (arr[i] == 21.toByte()) {
                durationIndex = i
                continue
            }
            if (arr[i] == 20.toByte() && onSetIndex > annotationIndex) {
                annotationIndex = i
                continue
            }
            if (arr[i] == 20.toByte() && arr[i + 1] == 0.toByte()) {
                endIndex = i
                continue
            }
            if (arr[i] != 0.toByte() && onSetIndex < endIndex) {
                val onSet: String
                val duration: String
                if (durationIndex > onSetIndex) {
                    onSet = String(arr, onSetIndex + 1, durationIndex - onSetIndex - 1)
                    duration = String(arr, durationIndex + 1, annotationIndex - durationIndex - 1)
                } else {
                    onSet = String(arr, onSetIndex + 1, annotationIndex - onSetIndex - 1)
                    duration = ""
                }
                val annotation = String(arr, annotationIndex + 1, endIndex - annotationIndex - 1)
                if (annotation.isNotEmpty()) {
                    val rx = "[\u0014]"
                    annotations.add(StreamMarker(onSet, duration, annotation.split(rx).toTypedArray()))
                }
                onSetIndex = i
            }
        }
        return annotations
    }

    private fun makeChannels(annotations: Array<Int>, xorKey: String?): ArrayList<ChannelReader> {
        // 헤더정보의 채널 수 만큼 채널 리드 객체를 생성
        val noc = header.numberOfChannels
        val unitsInDigit =
            DoubleArray(noc) { i -> (header.maxInUnits!![i] - header.minInUnits!![i]) / (header.digitalMax!![i] - header.digitalMin!![i]) }
        val samplesPerRecord = header.numberOfSamples!!.reduce { sum, cur -> sum + cur }
        val readers = ArrayList<ChannelReader>()
        var sumPadding = 0
        for (i in 0 until noc) {
            val padding = sumPadding
            val sample = header.numberOfSamples!![i]

            // val other = samplesPerRecord - sample
//            Log.d("artcow", "padding : $padding, sample : $sample")
            if (!annotations.contains(i)) {
                val filter = if (isPPG) AverageFilter() else frequency.filter()
                readers.add(
                    ChannelReader(
                        reference,
                        padding.toUInt(),
                        samplesPerRecord.toUInt(),
                        sample.toUInt(),
                        header.numberOfRecords.toUInt(),
                        header.bytesInHeader.toUInt(),
                        unitsInDigit[i],
                        filter,
                        if (xorKey != null) ChannelXorEncryptInfo(xorKey, sample, i) else null
                    )
                )
            }

            sumPadding += sample
        }
        return readers
    }

    class Builder {
        var listener: SignalListener? = null
            private set

        // default frequency rates are 60hz
        var frequency: NoiseFrequency = NoiseFrequency.FREQUENCY_60
            private set

        var filter: FilterSet = FilterSet.filterOfType(FilterSet.FilterMode.NONE)
            private set

        // required packet converter
        lateinit var converter: PacketConverter private set

        // required reference file
        lateinit var reference: File private set

        var xorKey: String? = null

        fun converter(converter: PacketConverter) = apply { this.converter = converter }
        fun listener(listener: SignalListener) = apply { this.listener = listener }
        fun reference(reference: File) = apply { this.reference = reference }
        fun frequency(frequency: NoiseFrequency) = apply { this.frequency = frequency }
        fun xorKey(xorKey: String) = apply { this.xorKey = xorKey }

        fun build() = FileSignalLoader(this)
    }

    fun setEditingRanges(r: List<IntRange>) {
        editingRanges.clear()
        editingRanges.addAll(r)
        editingMarkers.clear()
        annotations.forEach { editingMarkers.add(
            StreamMarker(it.onSet.toString(), it.duration.toString(), it.getAnnotations().toTypedArray())
        ) }
    }

    // todo 에디팅을 마치고 나면 별도의 클래스를 통해서 내보내 주는게 좋을듯

    fun previewEdited(mode: EditMode): Pair<List<SignalContainer>, EditError?> {
        val channelRanges = (0 until numberOfChannels())
        val signals = channelRanges.map { SignalContainer(it, ArrayList()) }
        val sumRanges = editingRanges.map { it.last - it.first }.reduce { acc, i -> acc + i }
        val activeSeconds = if (mode == EditMode.CUT) numberOfSeconds - sumRanges else sumRanges
        if (activeSeconds < 30) {
            return Pair(signals, EditError.TOO_FEW_DATA)
        }

        val editingIndices = editingRanges.spreadIndices()
        var acc = 0
        for (i in 0 until numberOfSeconds) {
            val range = i.toRange()
            if (mode == EditMode.REMAIN) {
                if (editingIndices.contains(i)) {
                    val v = editingRow(range)
                    for (si in signals.indices) {
                        signals[si].signals.addAll(v[si].signals)
                    }
                } else {
                    applyEditMarkers(IntRange(range.first - acc, range.last - acc))
                    acc ++
                }
            } else {
                if (!editingIndices.contains(i)) {
                    val v = editingRow(range)
                    for (si in signals.indices) {
                        signals[si].signals.addAll(v[si].signals)
                    }
                }
            }
        }

        val filters = channelRanges.map { frequency.filter() }
        for (i in filters.indices) {
            for (j in 0 until signals[i].signals.size) {
                signals[i].signals[j] = filters[i].filteredData(signals[i].signals[j])
            }
        }
        // annotation은 아래 별도의 함수에서 얻어옴
        return Pair(signals, null)
    }

    fun annotationEdited(): List<StreamMarker> {
        return editingMarkers
    }

    fun binaryEdited(mode: EditMode): List<List<Short>> {
        val signals = (0 until numberOfChannels()).map { mutableListOf<Short>() }
        val editingIndices = editingRanges.spreadIndices()
        var acc = 0
        for (i in 0 until numberOfSeconds) {
            val range = IntRange(i, i + 1)
            if (mode == EditMode.REMAIN) {
                if (editingIndices.contains(i)) {
                    for (si in signals.indices) {
                        val v = readers[si].readBinaryDataInSeconds(listOf(range))
                        signals[si].addAll(v)
                    }
                } else {
                    applyEditMarkers(IntRange(range.first - acc, range.last - acc))
                    acc ++
                }
            } else {
                if (!editingIndices.contains(i)) {
                    for (si in signals.indices) {
                        val v = readers[si].readBinaryDataInSeconds(listOf(range))
                        signals[si].addAll(v)
                    }
                }
            }
        }
        return signals
    }

    private fun applyEditMarkers(range: IntRange) {
        val copied = editingMarkers.map { it }
        val begin = range.first.toDouble()
        val end = range.last.toDouble()
        for (a in copied) {
            val onSet = a.onSet
            val duration = a.duration
            if (onSet + duration < begin) {
                // fixed
            } else if (end < onSet) {
                a.update(onSet - 1, duration)
            } else {
                if (begin <= onSet && onSet < end) {
                    val nd = duration - (end - onSet)
                    if (duration == 0.0 || nd <= 0.0) {
                        editingMarkers.remove(a)
                    } else {
                        a.update(begin, nd)
                    }
                } else {
                    if (onSet + duration < end) {
                        val d = duration - ((onSet + duration) - 1)
                        if (d < 0.0) {
                            editingMarkers.remove(a)
                        } else {
                            a.update(onSet, d)
                        }

                    } else {
                        val d = duration - 1
                        if (d < 0.0) {
                            editingMarkers.remove(a)
                        } else {
                            a.update(onSet, d)
                        }

                    }
                }
            }
        }
    }

    private fun editingRow(range: IntRange): List<SignalContainer> {
        val readIndexes = Array(numberOfChannels()) { it }
        val result: ArrayList<SignalContainer> = ArrayList(readIndexes.size)
        for (i in readIndexes.iterator()) {
            val reader = readers[i]

            val values = reader.readDataInSeconds(range).rawValues()
            val arrayList: ArrayList<Float> = values.toMutableList() as ArrayList<Float>
            result.add(SignalContainer(i, arrayList))
        }
        return result
    }
}
