package org.gozaltech.a11yswitcher.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class Haptics(
    context: Context,
) {
    private val vibrator: Vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }

    fun play(cue: Cue) {
        if (vibrator.hasVibrator()) vibrator.vibrate(VibrationEffect.createWaveform(cue.vibration, NO_REPEAT))
    }

    private companion object {
        const val NO_REPEAT = -1
    }
}
