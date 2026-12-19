package org.gozaltech.a11yswitcher.data

import android.content.ComponentName
import android.media.AudioAttributes
import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Serializable
public enum class AudioStream(
    public val usage: Int,
) {
    ACCESSIBILITY(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY),
    MEDIA(AudioAttributes.USAGE_MEDIA),
    ALARM(AudioAttributes.USAGE_ALARM),
    ;

    public val attributes: AudioAttributes
        get() =
            AudioAttributes
                .Builder()
                .setUsage(usage)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
}

@Serializable
public data class SwitcherSettings(
    val selected: List<Component> = emptyList(),
    val userRemoved: Set<Component> = emptySet(),
    val defaultsApplied: Boolean = false,
    val ttsEngine: String? = null,
    val ttsVoice: String? = null,
    val ttsRate: Float = 1f,
    val ttsPitch: Float = 1f,
    val audioStream: AudioStream = AudioStream.ACCESSIBILITY,
    val announcePosition: Boolean = true,
    val vibration: Boolean = true,
    val earcons: Boolean = true,
    val touchMode: Boolean = true,
    val offerTurnOff: Boolean = true,
    val idleTimeoutEnabled: Boolean = false,
    val idleTimeoutSeconds: Int = 30,
    val apiEnabled: Boolean = false,
    val apiToken: String = "",
) {
    val idleTimeout: Duration? get() = idleTimeoutSeconds.seconds.takeIf { idleTimeoutEnabled }

    public fun withSelection(
        component: ComponentName,
        selected: Boolean,
    ): SwitcherSettings =
        if (selected) {
            copy(selected = this.selected + component, userRemoved = userRemoved - component)
        } else {
            copy(selected = this.selected - component, userRemoved = userRemoved + component)
        }

    public fun withScreenReaders(readers: List<ComponentName>): SwitcherSettings =
        if (defaultsApplied) {
            copy(selected = selected + readers.filter { it !in selected && it !in userRemoved })
        } else {
            copy(selected = readers, defaultsApplied = true)
        }

    public fun moved(
        component: ComponentName,
        delta: Int,
    ): SwitcherSettings {
        val from = selected.indexOf(component)
        val to = from + delta
        if (from < 0 || to !in selected.indices) return this
        return copy(selected = selected.toMutableList().apply { add(to, removeAt(from)) })
    }
}

@Serializable
public data class SwitchState(
    val lastUsed: List<Component> = emptyList(),
    val previous: List<Component> = emptyList(),
    val expectingDisable: Boolean = false,
    val pendingMessage: String? = null,
    val keepPrevious: Boolean = false,
)
