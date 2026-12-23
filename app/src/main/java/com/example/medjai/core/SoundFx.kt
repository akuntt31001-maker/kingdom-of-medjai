package com.example.medjai.core

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

/**
 * Lightweight zero-asset native sound effects for offline taps, placement, collection, and upgrades.
 */
object SoundFx {
    private var generator: ToneGenerator? = null

    private fun getTone(): ToneGenerator? {
        if (generator == null) {
            generator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 42)
            }.getOrNull()
        }
        return generator
    }

    fun playClick(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_BEEP, 45)
    fun playPlace(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_ACK, 95)
    fun playCollect(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_BEEP2, 110)
    fun playUpgrade(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_SUP_CONFIRM, 180)
    fun playError(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_SUP_ERROR, 110)

    private fun playTone(enabled: Boolean, toneType: Int, durationMs: Int) {
        if (!enabled) return
        GlobalScope.launch(Dispatchers.Default) {
            runCatching {
                getTone()?.startTone(toneType, durationMs)
            }
        }
    }
}
