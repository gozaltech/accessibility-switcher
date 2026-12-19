package org.gozaltech.a11yswitcher.feedback

import android.content.Context
import org.gozaltech.a11yswitcher.data.SwitcherSettings

class Feedback(
    context: Context,
    private val settings: () -> SwitcherSettings,
) {
    private val haptics = Haptics(context)
    private val earcons = Earcons()

    fun play(cue: Cue) {
        val current = settings()
        if (current.vibration) haptics.play(cue)
        if (current.earcons) earcons.play(cue, current.audioStream)
    }

    fun release() = earcons.release()
}
