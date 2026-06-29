package com.imedisync.isyncwave.signal.filters

import android.util.Log

private const val FILTER_CAPACITY = 4

enum class NoiseFrequency {
    FREQUENCY_50 {
        override fun coefSet(): Pair<FloatArray, FloatArray> {
            return floatArrayOf(
                0.82294f, -1.02530f, 1.96524f, -1.02530f, 0.82294f
            ) to floatArrayOf(
                1.0000f, -1.13608f, 1.97230f, -0.94976f, 0.70089f
            )
        }

        override fun filter(): NotchFilter {
            return NotchFilter(this)
        }
    },
    FREQUENCY_60 {
        override fun coefSet(): Pair<FloatArray, FloatArray> {
            return floatArrayOf(
                0.84131f, -0.21298f, 1.69610f, -0.21298f, 0.84131f
            ) to floatArrayOf(
                1.0000f, -0.23084f, 1.66087f, -0.19298f, 0.70089F
            )
        }

        override fun filter(): NotchFilter {
            return NotchFilter(this)
        }
    };

    abstract fun coefSet(): Pair<FloatArray, FloatArray>
    abstract fun filter(): NotchFilter
}

interface NoiseFilter {
    fun resetIndex()
    // TODO : preset filter need change the <T>
    fun getPresetFilter(index: Int): Pair<Boolean, Pair<FloatArray, FloatArray>>?
    fun filterContextWithRange(filter: Pair<Boolean, Pair<FloatArray, FloatArray>>)
    fun filteredData(raw: Float): Float
    fun applyPrevFilter(index: Int)

    fun restorePreset() {}
}

class NotchFilter internal constructor(frequency: NoiseFrequency) : NoiseFilter {

    private val x = FloatArray(FILTER_CAPACITY)
    private val y = FloatArray(FILTER_CAPACITY)
    private val coefSet: Pair<FloatArray, FloatArray> = frequency.coefSet()

    /**
     *
     * Parse the InputStream which should be at the start of an EDF-File. The
     * method returns an object containing the complete content of the EDF-File.
     *
     * Key : Int
     *     seconds index of range last, ex: IntRange(0, 10) -> 10
     * Value : Pair
     *     First : Boolean
     *         is estimate value of filtering in index,
     *         if there are many movement intervals at a time,
     *         there may not be accurate data for the missing intervals.
     *     Last : Pair
     *         filtered value snapshot of index
     * */
    private val presetFilter = HashMap<Int, Pair<Boolean, Pair<FloatArray, FloatArray>>>()

    init {
        restorePreset()
    }

    private fun filtering(raw: Float): Float {
        val (ACoef, BCoef) = coefSet
        val notchNum =
            ACoef[0] * raw + ACoef[1] * x[0] + ACoef[2] * x[1] + ACoef[3] * x[2] + ACoef[4] * x[3] - BCoef[1] * y[0] - BCoef[2] * y[1] - BCoef[3] * y[2] - BCoef[4] * y[3]
        x[3] = x[2]
        x[2] = x[1]
        x[1] = x[0]
        x[0] = raw
        y[3] = y[2]
        y[2] = y[1]
        y[1] = y[0]
        y[0] = notchNum
        return notchNum
    }

    fun applyBulkPreIndex(preFilterData: List<Float>) {
        // NOTE to a-young 이코드와 관련된 테스트 코드 삭제 해주시고 이 메소드 지워주세요
        // 이전 값이 다음값에 지대한 영향을 미치는 알고리즘이다 보니
        // 중간에 잘라내는 경우라 하더라도 가급적 많은 필터링 누적이 필요하다
        // 프리 필터를 적용하는 최대 크기는 4의 100배수 정도로 적용 해두고 추후 메모리나 퍼포먼스등 여러가지 여건을 생각해서
        // 값을 조정 해 보도록 해야한다
        val maximumSize = FILTER_CAPACITY * 100
        val preSize = preFilterData.size
        if (preSize > maximumSize) {
            for (i in preSize - maximumSize until preSize) {
                filtering(preFilterData[i])
            }
        } else {
            for (i in preFilterData.iterator()) {
                filtering(i)
            }
        }
    }

    fun filteredBulkData(sampleData: List<Float>): ArrayList<Float> {
        // NOTE to a-young 이코드와 관련된 테스트 코드 삭제 해주시고 이 메소드 지워주세요
        val sampleIir = ArrayList<Float>()
        for (i in sampleData.indices) {
            sampleIir.add(filtering(sampleData[i]))
        }
        return sampleIir
    }

    override fun filteredData(raw: Float): Float {
        return filtering(raw)
    }

    override fun resetIndex() {
        // todo 이건 필터링 공통 모듈에서 테스트 하면 될듯
        for (i in 0 until FILTER_CAPACITY) {
            x[i] = 0f
            y[i] = 0f
        }
    }

    override fun filterContextWithRange(filter: Pair<Boolean, Pair<FloatArray, FloatArray>>) {
        // 필터가 정확한지 여부는 크게 의미가 없다
        val (px, py) = filter.second
        for (i in 0 until FILTER_CAPACITY) {
            x[i] = px[i]
            y[i] = py[i]
        }
    }

    override fun applyPrevFilter(index: Int) {
        if (index == 0 || index % 10 != 0) {
            // 10의 배수만 필터를 적용 함
            return
        }

        val preset = presetFilter[index]
        if (preset == null || !preset.first) {
            val prevIndex = index - 10
            val perv = presetFilter[prevIndex]
            val isExactly = perv?.first == true || prevIndex == 0
            presetFilter[index] = Pair(isExactly, Pair(x.copyOf(), y.copyOf()))
        }
        // 이미 정확한 정보의 필터링이 들어간 경우 업데이트 처리를 하지 않는다
    }

    override fun getPresetFilter(index: Int): Pair<Boolean, Pair<FloatArray, FloatArray>>? {
        return presetFilter[index]
    }

    override fun restorePreset() {
        presetFilter.clear()
        presetFilter[0] = Pair(true, Pair(FloatArray(FILTER_CAPACITY), FloatArray(FILTER_CAPACITY)))
    }
}

class AverageFilter : NoiseFilter {

    private var last = FloatArray(16) { Float.MAX_VALUE }
    private val presetFilter = HashMap<Int, Pair<Boolean, Pair<FloatArray, FloatArray>>>()

    init {
        presetFilter[0] = Pair(true, Pair(FloatArray(16) { Float.MAX_VALUE }, floatArrayOf()))
    }

    override fun resetIndex() {
        last = FloatArray(16) { Float.MAX_VALUE }
    }

    override fun getPresetFilter(index: Int): Pair<Boolean, Pair<FloatArray, FloatArray>>? {
        return presetFilter[index]
    }

    override fun filterContextWithRange(filter: Pair<Boolean, Pair<FloatArray, FloatArray>>) {
        // 필터가 정확한지 여부는 크게 의미가 없다
        val (arr, _) = filter.second
        last = arr.takeLast(16).toFloatArray()
    }

    override fun filteredData(raw: Float): Float {
        var avg = 0.0f
        var hasMax = false
        for (i in 0 until 15) {
            val c = last[i]
            val n = last[i + 1]
            last[i] = n
            avg += c
            if (i == 14) {
                avg += n
            }
            if (c == Float.MAX_VALUE || n == Float.MAX_VALUE) {
                hasMax = true
            }
        }
        last[15] = raw
        avg = if (hasMax) 0.0f else avg / 16
        return (raw - avg) * 100 * -1f
    }

    override fun applyPrevFilter(index: Int) {
        if (index == 0 || index % 10 != 0) {
            // 10의 배수만 필터를 적용 함
            return
        }

        val preset = presetFilter[index]
        if (preset == null || !preset.first) {
            val prevIndex = index - 10
            val perv = presetFilter[prevIndex]
            val isExactly = perv?.first == true || prevIndex == 0
            presetFilter[index] = Pair(isExactly, Pair(last.copyOf(), floatArrayOf()))
        }
    }
}