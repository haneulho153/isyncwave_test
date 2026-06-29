package com.imedisync.isyncwave.common.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.imedisync.isyncwave.R
import java.util.*

object iSyncMeSoundPlayer {
    const val EEG_END_SOUND = R.raw.eeg_end
    const val EEG_EYES_CLOSE_SOUND = R.raw.eeg_eyes_close
    const val EEG_EYES_OPEN_SOUND = R.raw.eeg_eyes_open
    private var soundPool: SoundPool? = null
    private var soundPoolMap: HashMap<Int?, Int?>? = null

    // sound media initialize
    fun initSounds(context: Context?) {
        val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        soundPool = SoundPool.Builder()
                .setAudioAttributes(attributes)
                .build()
        soundPoolMap = HashMap<Int?, Int?>(2)
        soundPoolMap!![EEG_END_SOUND] = soundPool!!.load(context, EEG_END_SOUND, 1)
        soundPoolMap!![EEG_EYES_CLOSE_SOUND] = soundPool!!.load(context, EEG_EYES_CLOSE_SOUND, 2)
        soundPoolMap!![EEG_EYES_OPEN_SOUND] = soundPool!!.load(context, EEG_EYES_OPEN_SOUND, 2)
    }

    fun play(raw_id: Int) {
        if (soundPoolMap!!.containsKey(raw_id)) {
            soundPool!!.play(soundPoolMap!![raw_id]!!, 1f, 1f, 1, 0, 1f)
        }
    }
}