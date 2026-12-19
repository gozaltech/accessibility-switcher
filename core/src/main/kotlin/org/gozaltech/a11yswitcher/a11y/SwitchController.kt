package org.gozaltech.a11yswitcher.a11y

import android.content.ComponentName
import org.gozaltech.a11yswitcher.data.SettingsRepository
import javax.inject.Inject

public class SwitchController
    @Inject
    constructor(
        private val secure: SecureSettings,
        private val repo: SettingsRepository,
        private val history: SwitchHistory,
        private val watcher: SwitchWatcher,
        @param:SwitcherComponent private val self: ComponentName,
    ) {
        public val selected: List<ComponentName> get() = repo.settings.value.selected

        public fun isSwitcherEnabled(): Boolean = self in secure.enabledServices()

        public fun openSwitcher(): Boolean {
            val current = secure.enabledServices()
            return self in current || secure.setEnabledServices(current + self)
        }

        public fun onSwitcherStarted() {
            val current = secure.enabledServices()
            history.rememberPrevious(current.filter { it in selected })
            val remaining = current.filterNot { it in selected }
            if (remaining != current) secure.setEnabledServices(remaining)
        }

        public fun switchTo(target: ComponentName): Boolean {
            if (!isSwitcherEnabled()) history.rememberPrevious(secure.enabledServices().filter { it in selected })
            return activate(listOf(target))
        }

        public fun activate(targets: List<ComponentName>): Boolean {
            val switched = targets.isNotEmpty() && handOver(targets)
            if (switched) {
                history.recordLastUsed(targets)
                watcher.watch(targets)
            }
            return switched
        }

        public fun turnOff(): Boolean = handOver(emptyList())

        public fun restorePrevious(): Boolean = activate(history.previous)

        public fun cancel(): Boolean = isSwitcherEnabled() && restorePrevious()

        public fun onSwitcherUnbound() {
            val expected = history.consumeExpectingDisable()
            val current = secure.enabledServices()
            val missing = history.previous.filterNot { it in current }
            if (!expected && self !in current && missing.isNotEmpty()) {
                secure.setEnabledServices(current + missing)
            }
        }

        public fun recoverFromFailedStart(message: String) {
            history.scheduleRecovery(message)
            openSwitcher()
        }

        private fun handOver(targets: List<ComponentName>): Boolean {
            val next = secure.enabledServices().filterNot { it == self || it in selected || it in targets } + targets
            history.setExpectingDisable(true)
            return secure.setEnabledServices(next).also { written ->
                if (!written) history.setExpectingDisable(false)
            }
        }
    }
