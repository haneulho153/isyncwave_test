package com.imedisync.isyncwave.signal

import com.imedisync.isyncwave.common.util.toShortArray
import com.imedisync.isyncwave.signal.files.ChannelXorEncryptInfo
import com.imedisync.isyncwave.signal.filters.NoiseFilter
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.experimental.xor
import kotlin.math.max
import kotlin.math.min

private const val TAG = "ChannelReader"

// NOTE: to a-young
//  1. 채널 리더의 상위 클래스를 만들어 프리셋 필터용 파일리더를 만들고 그 객체를 싱글톤으로 관리 하는 방법을 생각해보세요
//  2. 현재 일반 노치 필터만 클래스화 되어있습니다. 다른 몽타주에 대한 알고리즘도 클래스화 시켜서 선택 적용 할수 있는 방법을 생각해보세요
//  3. 프리셋 필터링 처리에 대한 유닛 테스트가 빠져있습니다. 테스트를 한번 채워 넣어보세요.

class ChannelReader(
    reference: File,
    padding: UInt,
    private var samplesPerRecord: UInt,
    private var sample: UInt,
    private val records: UInt,
    headerSize: UInt,
    private var unitsInDigit: Double,
    private var noiseFilter: NoiseFilter,
    private val xorInfo: ChannelXorEncryptInfo? = null,
) {
    private val byteBuffer = ByteBuffer.allocate(Short.SIZE_BYTES * sample.toInt())
    private val byteArray = ByteArray(Short.SIZE_BYTES * sample.toInt())

    private val randomAccessFile: RandomAccessFile = RandomAccessFile(reference, "r")
    private val beginPoint: UInt

    private val readBuffer = ArrayList<Float>()

    private val ignores = ArrayList<IntRange>()
    private var modifiedRecords: UInt = records

    init {
        byteBuffer.order(ByteOrder.LITTLE_ENDIAN)
        beginPoint = headerSize + padding * Short.SIZE_BYTES.toUInt()
    }

    fun setNoiseFilter(newFilter: NoiseFilter) {
        noiseFilter = newFilter
        noiseFilter.resetIndex()
    }

    fun appliedPresetFilter(index: Int): Pair<FloatArray, FloatArray> {
        // 이전 인덱스쪽도 파악해보고, 없으면 생성을 하는 처리도 다시한번 해줘야 함
        return noiseFilter.getPresetFilter(index)!!.second
    }

    fun getTotalSeconds(): UInt {
        return this.modifiedRecords
    }

    private fun applyRecords() {
        var sum = 0
        for (ig in ignores) {
            sum += ig.last - ig.first
        }
        modifiedRecords = records - sum.toUInt()
    }

    fun addIgnore(ignore: IntRange) {
        // check conflict range
        val ci = convertRealRange(ignore)
        val conflictRanges = ArrayList<IntRange>()
        for (ig in ignores) {
            if (ig.first == ci.last || ci.first == ig.last || (ci.first <= ig.first && ig.last <= ci.last)) {
                conflictRanges.add(ig)
            }
        }
        if (conflictRanges.isNotEmpty()) {
            this.ignores.removeAll(conflictRanges.toSet())
            var f = ci.first
            var e = ci.last
            for (ig in conflictRanges) {
                if (ig.first < f) {
                    f = ig.first
                }
                if (e < ig.last) {
                    e = ig.last
                }
            }
            this.ignores.add(IntRange(f, e))
        } else {
            this.ignores.add(ci)
        }
        this.ignores.sortBy { it.first }
        applyRecords()
        noiseFilter.restorePreset()
    }

    fun restoreFilter() {
        noiseFilter.restorePreset()
    }

    private fun convertRealRange(ref: IntRange): IntRange {
        var offsetS = 0
        var offsetE = 0
        for (ig in ignores.iterator()) {
            if (ig.first <= ref.first) {
                offsetS += ig.last - ig.first
            }
            if (ig.last <= ref.last + offsetS) {
                offsetE += ig.last - ig.first
            }
        }
        return IntRange(ref.first + offsetS, ref.last + offsetE)
    }

    private fun appliedIgnoreRange(r: IntRange): List<Int> {
        val start = r.first
        val destination = r.last
        var offsetS = 0

        val copiedIgnores = ignores.toMutableList()
        val applied = ArrayList<IntRange>()
        for (ig in copiedIgnores.iterator()) {
            if (ig.first <= start) {
                // 지난 시간들에 대한 옵셋 설정
                offsetS += ig.last - ig.first
                applied.add(ig)
            }
        }
        copiedIgnores.removeAll(applied)

        val response = ArrayList<Int>()
        response.add(offsetS + start)
        val size = destination - start - 1
        var offsetD = 0
        for (i in 0 until size) {
            val current = offsetS + start + i + 1
            var r: IntRange? = null
            for (ig in copiedIgnores.iterator()) {
                if (ig.first <= current + offsetD) {
                    offsetD += ig.last - ig.first
                    r = ig
                }
            }
            if (r != null) {
                copiedIgnores.remove(r)
            }
            response.add(current + offsetD)
        }
        return response
    }

    private var lastReadRange: IntRange? = null

    fun readDataInSeconds(range: IntRange = IntRange(0, 1)): ChannelReader {
        val start = max(range.first, 0)
        val destination = min(range.last, getTotalSeconds().toInt())
        if (start < destination) {
            lastReadRange = IntRange(start, destination)
            val readIdx = appliedIgnoreRange(lastReadRange!!)
            for (idx in readIdx.iterator()) {
                val readIndex = idx.toUInt() * samplesPerRecord
                val targetIndex = beginPoint + readIndex * Short.SIZE_BYTES.toUInt()
                randomAccessFile.seek(targetIndex.toLong())
                randomAccessFile.readFully(byteArray)
                byteBuffer.rewind()
                byteBuffer.put(byteArray)
                byteBuffer.rewind()

                for (j in 0 until sample.toInt()) {
                    val digital: Short = byteBuffer.short
                    val r = (digital * unitsInDigit).toFloat()
                    readBuffer.add(r)
                }
            }
        }
        return this
    }

    fun readDataInSeconds(ranges: List<IntRange>, prevRanges: List<IntRange>, originIndex: Int): FloatArray {
        val buffer = readRawData(ranges)
        return if (xorInfo == null) {
            applyFilterDirect(prevRanges, originIndex, buffer)
        } else {
            buffer.toFloatArray()
        }
    }

    private fun readRawData(ranges: List<IntRange>): List<Float> {
        val buffer = ArrayList<Float>()
        for (idx in ranges) {
            val start = max(idx.first, 0)
            val destination = min(idx.last, getTotalSeconds().toInt())
            val range = IntRange(start, destination)

            val readIndex = range.first.toUInt() * samplesPerRecord
            val targetIndex = beginPoint + readIndex * Short.SIZE_BYTES.toUInt()

            randomAccessFile.seek(targetIndex.toLong())
            randomAccessFile.readFully(byteArray)
            byteBuffer.rewind()
            byteBuffer.put(byteArray)
            byteBuffer.rewind()

            val keys = xorInfo?.byteKeyWithIndex(start)?.toShortArray()
            for (j in 0 until sample.toInt()) {
                val digital: Short = if (keys != null) {
                    byteBuffer.short.xor(keys[j])
                } else {
                    byteBuffer.short
                }
                val r = (digital * unitsInDigit).toFloat()
                buffer.add(r)
            }
        }
        return buffer
    }

    fun readBinaryDataInSeconds(ranges: List<IntRange>): List<Short> {
        val shorts = ArrayList<Short>()
        for (idx in ranges) {
            val start = max(idx.first, 0)
            val destination = min(idx.last, getTotalSeconds().toInt())
            val range = IntRange(start, destination)
            val readIndex = range.first.toUInt() * samplesPerRecord
            val targetIndex = beginPoint + readIndex * Short.SIZE_BYTES.toUInt()
            randomAccessFile.seek(targetIndex.toLong())
            randomAccessFile.readFully(byteArray)
            byteBuffer.rewind()
            byteBuffer.put(byteArray)
            byteBuffer.rewind()

            for (j in 0 until sample.toInt()) {
                val digital: Short = byteBuffer.short
                shorts.add(digital)
            }
        }
        return shorts
    }

    private fun applyFilterDirect(prevRanges: List<IntRange>, index: Int, data: List<Float>): FloatArray {
        val presetFilter = noiseFilter.getPresetFilter(index)
        if (presetFilter != null) {
            // 해당 인덱스에 필터가 있다면 적용을 시켜준다
            noiseFilter.filterContextWithRange(presetFilter)
        } else {
            // 별도의 객체를 사용해서 추가로 버퍼를 읽어오는 형태가 아니기 때문에
            // 프리셋 필터용으로만 읽어온 데이터를 별도로 처리 해주어야 한다.
            // NOTE: 필터링용 버퍼 클래스를 별도로 만들지에 대해서는 고민을 해보아야 함
            val targetIndex = index - (index / 10 * 10)
            if (targetIndex < 0) {
                noiseFilter.filterContextWithRange(noiseFilter.getPresetFilter(0)!!)
            } else {
                val searches = prevRanges.takeLast(targetIndex)
                val read = readRawData(searches)
                noiseFilter.resetIndex()
                for (i in read.indices) {
                    noiseFilter.filteredData(read[i])
                }
            }
        }
        val s = sample.toInt()
        val r = FloatArray(data.size)
        for (i in r.indices) {
            r[i] = noiseFilter.filteredData(data[i])
            val remain = i % s
            if (remain == 0) {
                val sec = i / s
                val filterIndex = index + sec
                if (index != filterIndex && filterIndex % 10 == 0) {
                    noiseFilter.applyPrevFilter(filterIndex)
                }
            }
        }
        return r
    }

    fun rawValues(): FloatArray {
        val ret = readBuffer.toFloatArray()
        readBuffer.clear()
        return ret
    }
}