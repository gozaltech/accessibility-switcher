package org.gozaltech.a11yswitcher.feedback

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class Tone(
    val frequencyHz: Double,
    val duration: Duration,
)

enum class Cue(
    val vibration: LongArray,
    val tones: List<Tone>,
) {
    START(
        longArrayOf(0, 30, 60, 30),
        listOf(Tone(523.0, 60.milliseconds), Tone(659.0, 60.milliseconds), Tone(784.0, 80.milliseconds)),
    ),
    CYCLE(longArrayOf(0, 20), listOf(Tone(880.0, 35.milliseconds))),
    WRAP(longArrayOf(0, 20, 60, 20), listOf(Tone(660.0, 50.milliseconds), Tone(990.0, 70.milliseconds))),
    ACTIVATE(longArrayOf(0, 70), listOf(Tone(523.0, 70.milliseconds), Tone(784.0, 110.milliseconds))),
    CANCEL(longArrayOf(0, 70, 60, 20), listOf(Tone(784.0, 70.milliseconds), Tone(523.0, 110.milliseconds))),
    ERROR(
        longArrayOf(0, 40, 60, 40, 60, 40),
        listOf(Tone(220.0, 120.milliseconds), Tone(0.0, 60.milliseconds), Tone(220.0, 120.milliseconds)),
    ),
}
