package com.imedisync.isyncwave.view.bluetooth.eeg

import org.apache.commons.collections4.queue.CircularFifoQueue

/**
 * 측정 데이타 테스트
 */
class MeasureDataTesting {

    companion object{
        val MEASURE_SECOND = 1
    }
    //평균 데이타 갯수
    private val QUEUE_SIZE = 250 * MEASURE_SECOND
    private val dataQueue: CircularFifoQueue<Float> = CircularFifoQueue(QUEUE_SIZE)

    private var currentAverage = 0f

    fun addEegDataCollection(item : Float){
        dataQueue.add(item)
    }

    fun getEegDataMaxMin() : Pair<Float,Float> {
        var maxMin = Pair(0f,0f)
        try {
            dataQueue.let {
                maxMin = Pair(dataQueue.max(), dataQueue.min())
            }
            dataQueue.clear()
        }catch (e : Exception){
        }finally {
            dataQueue.clear()
        }
        return maxMin
    }

    fun getData () :CircularFifoQueue<Float>{
        return dataQueue
    }


    fun setDataAverageInit(){
        dataQueue.clear()
        currentAverage = 0f
    }


}