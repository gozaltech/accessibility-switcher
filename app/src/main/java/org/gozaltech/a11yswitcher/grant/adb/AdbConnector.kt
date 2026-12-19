package org.gozaltech.a11yswitcher.grant.adb

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.di.IoDispatcher
import org.gozaltech.a11yswitcher.grant.DeveloperSettings
import org.gozaltech.a11yswitcher.grant.ShellConnector
import org.gozaltech.a11yswitcher.grant.ShellResult
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class AdbConnector
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val adb: LocalAdb,
        private val developer: DeveloperSettings,
        @param:IoDispatcher private val io: CoroutineDispatcher,
    ) : ShellConnector {
        override suspend fun connect(interactive: Boolean): ShellResult {
            if (!developer.isWirelessDebuggingEnabled()) return UNAVAILABLE
            val discovery = AdbDiscovery(context, AdbDiscovery.CONNECT)
            discovery.start()
            return try {
                withTimeoutOrNull(DISCOVERY_TIMEOUT) { discovery.port.filterNotNull().first() }
                    ?.let { port -> withContext(io) { adb.connect(port) } }
                    ?: UNAVAILABLE
            } finally {
                discovery.stop()
            }
        }

        private companion object {
            val DISCOVERY_TIMEOUT = 5.seconds
            val UNAVAILABLE = ShellResult.Failed(R.string.wireless_unavailable)
        }
    }
