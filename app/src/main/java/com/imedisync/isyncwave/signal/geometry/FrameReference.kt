package com.imedisync.isyncwave.signal.geometry

interface FrameReference {

    fun boundsWidth(): Int // width
    fun numberOfSamplesInSecond(): Int = 250
    fun visibleSeconds() : Int = 5 // default 5 seconds
    fun numberOfSecondsInFrame(): Int // width / 5 // 441
    fun samplesInSecond(): Float // 1.764
    fun currentSeconds(): Int
    fun offsetsX(): Float
    fun maximumSeconds(): Int = 0
    // 선택 완료 되지 않은 range의 영역이 화면 안에 있을때 보여질 단위
    fun unFinishedFrameDefaultWidth(): Int = 1
    // 선택 완료 되지 않은 range의 영역이 화면을 벗어났을때 보여질 단위
    fun unFinishedFrameOutBoundsWidth(): Int = 10
}