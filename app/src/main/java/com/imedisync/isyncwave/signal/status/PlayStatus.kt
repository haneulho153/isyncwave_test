package com.imedisync.isyncwave.signal.status

enum class PlayStatus {
    PLAYING, PAUSE, STOP
}

enum class RecodingStatus {
    RECODE, PAUSE, STOP
}

enum class EyeStatus {
    OPEN, CLOSE, ALL, HRV
}

// 측정 전 선택 타입 (Title)
enum class SettingTypeStatus {
    EC, EO, EEG, PPG
}
enum class NotchHz {
    NOTCH50, NOTCH60,
}