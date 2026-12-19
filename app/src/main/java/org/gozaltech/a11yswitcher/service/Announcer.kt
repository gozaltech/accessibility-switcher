package org.gozaltech.a11yswitcher.service

import android.content.Context
import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.MainTimer
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.feedback.Cue
import org.gozaltech.a11yswitcher.feedback.Feedback
import org.gozaltech.a11yswitcher.feedback.Speaker
import kotlin.time.Duration.Companion.milliseconds

class Announcer(
    private val context: Context,
    private val settings: () -> SwitcherSettings,
) {
    private val speaker = Speaker(context, settings)
    private val feedback = Feedback(context, settings)
    private val releaseLater = MainTimer(feedback::release)

    fun start() = speaker.init()

    fun announce(
        cue: Cue?,
        text: String,
        flush: Boolean = true,
    ) {
        cue?.let(feedback::play)
        speaker.speak(text, flush)
    }

    fun error(
        @StringRes message: Int,
    ) = announce(Cue.ERROR, context.getString(message))

    fun signal(cue: Cue) {
        speaker.stop()
        feedback.play(cue)
    }

    fun silence() = speaker.stop()

    fun describe(session: SwitcherSession): String =
        session.current?.let { item ->
            if (settings().announcePosition) {
                context.getString(R.string.speak_item_position, item.label, session.index + 1, session.size)
            } else {
                item.label
            }
        } ?: context.getString(R.string.speak_no_items)

    fun release() {
        speaker.release()
        releaseLater.schedule(RELEASE_DELAY)
    }

    private companion object {
        val RELEASE_DELAY = 600.milliseconds
    }
}
