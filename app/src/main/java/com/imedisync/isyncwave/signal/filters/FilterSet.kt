package com.imedisync.isyncwave.signal.filters

import com.imedisync.isyncwave.signal.FileSignalLoader


private val BANANA_CHANNEL_NUMBER = intArrayOf(
    0, 3, 8, 13, 1, 5, 10, 15, 0, 2, 7, 12, 1, 6, 11, 16, 4, 9
) to intArrayOf(
    3, 8, 13, 17, 5, 10, 15, 18, 2, 7, 12, 17, 6, 11, 16, 18, 9, 14
)
private val TRANSVERSE_CHANNEL_NUMBER = intArrayOf(
    2, 0, 1, 2, 3, 4, 5, 7, 8, 9, 10, 12, 13, 14, 15, 12, 17, 18
) to intArrayOf(
    0, 1, 6, 3, 4, 5, 6, 8, 9, 10, 11, 13, 14, 15, 16, 18, 18, 16
)


// NOTE: to a-young
//  채널 수 19를 상수로 쓰지 말고, 전달 받는 인덱스를 기준으로 생성 해보세요,
//  transverse 와 같이 채널이 필터링에 의존성이 높은 필터링에 대해 어떻게 풀어나갈지를 고민해보는것도 좋을듯.
//  ppg 차트는 이런 필터링 도구가 없나요? 있다면 한번에 처리 할 수 있는 방법을 생각해보는것도 좋을듯 합니다.

abstract class FilterSet private constructor() {

    enum class FilterMode {
        NONE, CAR, BANANA, TRANSVERSE
    }

    abstract fun filtering(
        source: ArrayList<FileSignalLoader.SignalContainer>,
        readIndexes: Array<Int>
    ): ArrayList<FileSignalLoader.SignalContainer>

    companion object {
        fun filterOfType(mode: FilterMode): FilterSet {
            if (mode == FilterMode.CAR) return CarFilter()
            if (mode == FilterMode.BANANA) return BananaFilter()
            if (mode == FilterMode.TRANSVERSE) return TransverseFilter()

            return NoneFilter()
        }

        fun carFilteringTest(result: ArrayList<FloatArray>): ArrayList<FloatArray> {
            for (signalCount in 0 until result[0].size) {
                var average =
                    (result[0].get(signalCount) + result[1].get(signalCount) + result[2].get(
                        signalCount
                    ) +
                            result[3].get(signalCount) + result[4].get(signalCount) + result[5].get(
                        signalCount
                    ) + result[6].get(signalCount) + result[7].get(signalCount)
                            + result[8].get(signalCount) + result[9].get(signalCount) + result[10].get(
                        signalCount
                    ) + result[11].get(signalCount) + result[12].get(signalCount)
                            + result[13].get(signalCount) + result[14].get(signalCount) + result[15].get(
                        signalCount
                    ) + result[16].get(signalCount)
                            + result[17].get(signalCount) + result[18].get(signalCount)) / 19

                for (chartSize in 0 until 18) {
                    var y = result[chartSize].get(signalCount) - average
                    result[chartSize].set(signalCount, y)
                }
            }
            return result
        }

        fun bananaFilteringTest(result: ArrayList<FloatArray>): ArrayList<FloatArray> {
            var bananaArrayList = ArrayList<FloatArray>()

            for (i in 0 until 18) {
                var arrayList = FloatArray(result[0].size)
                for (position in 0 until result[0].size) {
                    arrayList[position] =
                        result[BANANA_CHANNEL_NUMBER.first[i]].get(position) - result[BANANA_CHANNEL_NUMBER.second[i]].get(
                            position
                        )
                }
                bananaArrayList.add(arrayList)
            }
            return bananaArrayList
        }


        fun transverseFilteringTest(result: ArrayList<FloatArray>): ArrayList<FloatArray> {
            var transverseArrayList = ArrayList<FloatArray>()

            for (i in 0 until 18) {
                var arrayList = FloatArray(result[0].size)
                for (position in 0 until result[0].size) {
                    arrayList[position] =
                        result[TRANSVERSE_CHANNEL_NUMBER.first[i]].get(position) - result[TRANSVERSE_CHANNEL_NUMBER.second[i]].get(
                            position
                        )
                }
                transverseArrayList.add(arrayList)
            }
            return transverseArrayList
        }
    }

    class NoneFilter internal constructor() : FilterSet() {
        override fun filtering(
            source: ArrayList<FileSignalLoader.SignalContainer>,
            readIndexes: Array<Int>
        ): ArrayList<FileSignalLoader.SignalContainer> {
            return source
        }
    }


    class CarFilter internal constructor() : FilterSet() {
        override fun filtering(
            source: ArrayList<FileSignalLoader.SignalContainer>, readIndexes: Array<Int>
        ): ArrayList<FileSignalLoader.SignalContainer> {
            for (signalCount in 0 until source[0].signals.size) {
                val average =
                    (source[0].signals[signalCount] + source[1].signals[signalCount] + source[2].signals[signalCount] +
                            source[3].signals[signalCount] + source[4].signals[signalCount] + source[5].signals[signalCount] + source[6].signals[signalCount] + source[7].signals[signalCount]
                            + source[8].signals[signalCount] + source[9].signals[signalCount] + source[10].signals[signalCount] + source[11].signals[signalCount] + source[12].signals[signalCount]
                            + source[13].signals[signalCount] + source[14].signals[signalCount] + source[15].signals[signalCount] + source[16].signals[signalCount]
                            + source[17].signals[signalCount] + source[18].signals[signalCount]) / 19

                for (chartSize in readIndexes.iterator()) {
                    val y = source[chartSize].signals[signalCount] - average
                    source[chartSize].signals.set(signalCount, y)
                }
            }
            return source
        }
    }

    class BananaFilter internal constructor() : FilterSet() {
        override fun filtering(
            source: ArrayList<FileSignalLoader.SignalContainer>,
            readIndexes: Array<Int>
        ): ArrayList<FileSignalLoader.SignalContainer> {
            val filter = ArrayList<FileSignalLoader.SignalContainer>(18)
            for (i in 0 until 18) {
                val arrayList = ArrayList<Float>()
                for (position in 0 until source[0].signals.size) {
                    arrayList.add(source[BANANA_CHANNEL_NUMBER.first[i]].signals[position] - source[BANANA_CHANNEL_NUMBER.second[i]].signals[position])
                }
                filter.add(i, FileSignalLoader.SignalContainer(i, arrayList))
            }
            return filter
        }
    }

    class TransverseFilter internal constructor() : FilterSet() {
        override fun filtering(
            source: ArrayList<FileSignalLoader.SignalContainer>,
            readIndexes: Array<Int>
        ): ArrayList<FileSignalLoader.SignalContainer> {
            var filter = ArrayList<FileSignalLoader.SignalContainer>(18)

            for (i in 0 until 18) {
                var arrayList = ArrayList<Float>()
                for (position in 0 until source[0].signals.size) {
                    arrayList.add(source[TRANSVERSE_CHANNEL_NUMBER.first[i]].signals[position] - source[TRANSVERSE_CHANNEL_NUMBER.second[i]].signals[position])
                }
                filter.add(i, FileSignalLoader.SignalContainer(i, arrayList))
            }
            return filter
        }
    }
}
