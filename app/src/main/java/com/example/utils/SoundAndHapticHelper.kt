package com.example.utils

import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.domain.SoundPreference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundAndHapticHelper {

    fun playSuccessFeedback(
        context: Context,
        soundPref: SoundPreference,
        hapticsEnabled: Boolean
    ) {
        if (hapticsEnabled) triggerHaptic(context, isError = false)
        playTone(context, soundPref, isError = false)
    }

    fun playPenaltyFeedback(
        context: Context,
        soundPref: SoundPreference,
        hapticsEnabled: Boolean
    ) {
        if (hapticsEnabled) triggerHaptic(context, isError = true)
        playTone(context, soundPref, isError = true)
    }

    fun triggerClickHaptic(context: Context, hapticsEnabled: Boolean) {
        if (!hapticsEnabled) return
        val vibrator = getVibrator(context) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(18L)
        }
    }

    private fun triggerHaptic(context: Context, isError: Boolean) {
        val vibrator = getVibrator(context) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (isError) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 70, 50, 110), -1))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(if (isError) 180L else 45L)
        }
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun playTone(context: Context, soundPref: SoundPreference, isError: Boolean) {
        if (soundPref == SoundPreference.SILENT) return
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                when (soundPref) {
                    SoundPreference.SYSTEM -> {
                        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        RingtoneManager.getRingtone(context, uri)?.play()
                    }
                    SoundPreference.BELL, SoundPreference.CHIME -> {
                        val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
                        if (isError) {
                            tg.startTone(ToneGenerator.TONE_SUP_ERROR, 260)
                            delay(320)
                        } else {
                            val tone = if (soundPref == SoundPreference.BELL) {
                                ToneGenerator.TONE_PROP_BEEP2
                            } else {
                                ToneGenerator.TONE_PROP_ACK
                            }
                            tg.startTone(tone, 220)
                            delay(280)
                        }
                        tg.release()
                    }
                    SoundPreference.SILENT -> Unit
                }
            }
        }
    }
}
