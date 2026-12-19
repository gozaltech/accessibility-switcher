package org.gozaltech.a11yswitcher.a11y

import android.content.ComponentName
import org.gozaltech.a11yswitcher.data.SettingsRepository
import javax.inject.Inject

public class SwitchHistory
    @Inject
    constructor(
        repo: SettingsRepository,
    ) {
        private val state = repo.state

        public val previous: List<ComponentName> get() = state.value.previous

        public val lastUsed: ComponentName? get() = state.value.lastUsed.firstOrNull()

        public fun hasPrevious(): Boolean = previous.isNotEmpty()

        public fun rememberPrevious(running: List<ComponentName>): Unit =
            state.update {
                val previous = if (it.keepPrevious) it.previous else running.ifEmpty { it.lastUsed }
                it.copy(previous = previous, keepPrevious = false, expectingDisable = false)
            }

        public fun recordLastUsed(targets: List<ComponentName>): Unit = state.update { it.copy(lastUsed = targets) }

        public fun setExpectingDisable(expecting: Boolean): Unit =
            state.update { it.copy(expectingDisable = expecting) }

        public fun consumeExpectingDisable(): Boolean = state.value.expectingDisable.also { setExpectingDisable(false) }

        public fun scheduleRecovery(message: String): Unit =
            state.update {
                it.copy(pendingMessage = message, keepPrevious = true)
            }

        public fun takePendingMessage(): String? =
            state.value.pendingMessage?.also { state.update { current -> current.copy(pendingMessage = null) } }
    }
