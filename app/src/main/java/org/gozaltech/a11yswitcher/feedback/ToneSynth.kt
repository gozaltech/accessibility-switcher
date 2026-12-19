package org.gozaltech.a11yswitcher.feedback

import kotlin.math.PI
import kotlin.math.sin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

object ToneSynth {
    const val SAMPLE_RATE = 22_050
    private val FADE = 5.milliseconds
    private const val AMPLITUDE = 0.5

    fun render(tones: List<Tone>): ShortArray = tones.fold(ShortArray(0)) { pcm, tone -> pcm + render(tone) }

    private fun render(tone: Tone): ShortArray {
        val count = samples(tone.duration)
        val fade = samples(FADE).coerceAtMost(count / 2).coerceAtLeast(1)
        return ShortArray(count) { i ->
            val envelope = minOf(1.0, i.toDouble() / fade, (count - i).toDouble() / fade)
            val wave = sin(2 * PI * tone.frequencyHz * i / SAMPLE_RATE)
            (wave * envelope * AMPLITUDE * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun samples(duration: Duration): Int = (SAMPLE_RATE * duration.toDouble(DurationUnit.SECONDS)).toInt()
}
