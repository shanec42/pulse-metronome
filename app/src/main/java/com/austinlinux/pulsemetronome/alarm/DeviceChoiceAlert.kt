package com.austinlinux.pulsemetronome.alarm

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

private const val BEEP_VOLUME = 80
private const val TONE_RELEASE_DELAY_MS = 500L

/** Double beep and double vibrate when a waiting session finds several devices and needs the user to choose. */
class DeviceChoiceAlert(private val context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())

    /** Plays the alert once; the beep is on the media stream so it follows the volume the metronome uses. */
    fun play() {
        // ToneGenerator's constructor throws when the audio system can't allocate a track.
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, BEEP_VOLUME) }.getOrNull()?.let { tone ->
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2)
            // Releasing at once cuts the tone off.
            mainHandler.postDelayed({ tone.release() }, TONE_RELEASE_DELAY_MS)
        }
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 200, 150, 200), -1))
    }
}
