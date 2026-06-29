package com.imedisync.isyncwave.signal.models

import android.util.Log

abstract class BioSampleFrame {

    val visibleSamples: Int
        get() = synchronized(this) {
            (contextWindow / sampleInterval).toInt()
        }

    // 초기에 샘플당 px 간격 알아야 함
    protected var sampleInterval: Float = 0f
    private var contextWindow: Int = 0
    abstract fun initSampleInterval(windowWidth: Int)
    fun changeWindow(windowWidth: Int) {
        synchronized(this) {
            contextWindow = windowWidth
        }
    }

}

class EegSampleFrame : BioSampleFrame() {

    override fun initSampleInterval(windowWidth: Int) {
        // 전체 스크린 사이즈를 기준으로 6초 정도의 데이터를 보여주는걸 기본값으로 설정
        // 범위가 줄어들면 (컨트롤 패널/ 채널레이블 등) 그 너비정도를 뺀 수치를 기준으로 계산
        sampleInterval = windowWidth / 6f / 250f
    }
}

class PpgSampleFrame : BioSampleFrame() {
    override fun initSampleInterval(windowWidth: Int) {
        sampleInterval = windowWidth / 8f / 125f
    }
}
