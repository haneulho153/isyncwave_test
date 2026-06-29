package com.imedisync.isyncwave.signal


abstract class SignalConstant {

    abstract val SECONDS_IN_FRAME: Int
    abstract val SAMPLES_IN_SECOND: Int
    abstract val VISIBLE_FRAME_SIZE: Int

    abstract val MAXIMUM_LOAD_SECONDS: Int

    /** Maximum number of samples that can be included in the left and right buffers */
    abstract val MAXIMUM_BUFFER_SIZE: Int

    // 버퍼 용량을 초과 하였을때 삭제 할 버퍼 크기
    /** Size of buffer to delete when buffer capacity is exceeded */
    abstract val EXCEEDED_DELETE_SIZE: Int

    // 추가로 요청하는 버퍼의 시간
    abstract val MORE_LOAD_SECONDS: Int

    // 기본 요청 시간
    abstract val INITIAL_LOAD_SECONDS: Int

    // 이 이하의 사이즈로 떨어지면 추가로 버퍼를 요청해야함
    abstract val NEEDS_LOAD_BUFFER_SIZE: Int

    //빨리감기, 뒤로가기
    abstract val LOAD_TIME: Int

    companion object {
        fun constantOfEEG() {
            _c = EEGConstant()
        }

        fun constantOfPPG() {
            _c = PPGConstant()
        }

        private var _c: SignalConstant = EEGConstant()
        var constant: SignalConstant
            get() {
                return _c
            }
            private set(value) {
                _c = value
            }
    }

    class EEGConstant() : SignalConstant() {
        override val SECONDS_IN_FRAME = 5
        override val SAMPLES_IN_SECOND = 250
        override val VISIBLE_FRAME_SIZE = SAMPLES_IN_SECOND * SECONDS_IN_FRAME // 5 secs

        override val MAXIMUM_LOAD_SECONDS = 20

        /** Maximum number of samples that can be included in the left and right buffers */
        override val MAXIMUM_BUFFER_SIZE = SAMPLES_IN_SECOND * MAXIMUM_LOAD_SECONDS // 20 secs

        // 버퍼 용량을 초과 하였을때 삭제 할 버퍼 크기
        /** Size of buffer to delete when buffer capacity is exceeded */
        override val EXCEEDED_DELETE_SIZE = SAMPLES_IN_SECOND * 15 // 15 secs

        // 추가로 요청하는 버퍼의 시간
        override val MORE_LOAD_SECONDS = 10

        // 기본 요청 시간
        override val INITIAL_LOAD_SECONDS = SECONDS_IN_FRAME + MAXIMUM_LOAD_SECONDS

        // 이 이하의 사이즈로 떨어지면 추가로 버퍼를 요청해야함
        override val NEEDS_LOAD_BUFFER_SIZE = VISIBLE_FRAME_SIZE // 5 secs
        override val LOAD_TIME = 3
    }

    class PPGConstant() : SignalConstant() {
        override val SECONDS_IN_FRAME = 8
        override val SAMPLES_IN_SECOND = 125
        override val VISIBLE_FRAME_SIZE = SAMPLES_IN_SECOND * SECONDS_IN_FRAME // 8 secs

        override val MAXIMUM_LOAD_SECONDS = 20

        /** Maximum number of samples that can be included in the left and right buffers */
        override val MAXIMUM_BUFFER_SIZE = SAMPLES_IN_SECOND * MAXIMUM_LOAD_SECONDS // 20 secs

        // 버퍼 용량을 초과 하였을때 삭제 할 버퍼 크기
        /** Size of buffer to delete when buffer capacity is exceeded */
        override val EXCEEDED_DELETE_SIZE = SAMPLES_IN_SECOND * 15 // 15 secs

        // 추가로 요청하는 버퍼의 시간
        override val MORE_LOAD_SECONDS = 10

        // 기본 요청 시간
        override val INITIAL_LOAD_SECONDS = SECONDS_IN_FRAME + MAXIMUM_LOAD_SECONDS

        // 이 이하의 사이즈로 떨어지면 추가로 버퍼를 요청해야함
        override val NEEDS_LOAD_BUFFER_SIZE = VISIBLE_FRAME_SIZE // 5 secs
        override val LOAD_TIME = 3
    }
}

class Channel {
    companion object {
        val DISPLAY_CHANNELS = listOf(
            "Fp1", "Fp2", "F7", "F3", "Fz",
            "F4", "F8", "T3", "C3", "Cz",
            "C4", "T4", "T5", "P3", "Pz",
            "P4", "T6", "O1", "O2"
        )
    }
}