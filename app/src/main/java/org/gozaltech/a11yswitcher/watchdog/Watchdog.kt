package org.gozaltech.a11yswitcher.watchdog

import android.content.ComponentName
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.MainTimer
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.ServiceCatalog
import org.gozaltech.a11yswitcher.a11y.SwitchController
import org.gozaltech.a11yswitcher.a11y.SwitchWatcher
import org.gozaltech.a11yswitcher.notification.stopService
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Singleton
class Watchdog
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val catalog: ServiceCatalog,
        private val controller: Provider<SwitchController>,
    ) : SwitchWatcher {
        private val timer = MainTimer(::check)
        private var targets: List<ComponentName> = emptyList()
        private var attempt = 0

        override fun watch(targets: List<ComponentName>) {
            this.targets = targets
            attempt = 0
            WatchdogService.start(context, catalog.labelsOf(targets))
            timer.schedule(FIRST_CHECK)
        }

        private fun check() {
            attempt++
            when {
                controller.get().isSwitcherEnabled() || catalog.running().containsAll(targets) -> stop()
                attempt >= MAX_ATTEMPTS -> fail()
                else -> timer.schedule(INTERVAL)
            }
        }

        private fun fail() {
            stop()
            val message = context.getString(R.string.speak_service_failed, catalog.labelsOf(targets))
            controller.get().recoverFromFailedStart(message)
        }

        private fun stop() {
            timer.cancel()
            context.stopService<WatchdogService>()
        }

        private companion object {
            val FIRST_CHECK = 2.seconds
            val INTERVAL = 1.seconds
            const val MAX_ATTEMPTS = 9
        }
    }
