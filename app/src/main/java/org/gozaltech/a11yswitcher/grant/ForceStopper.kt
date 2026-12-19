package org.gozaltech.a11yswitcher.grant

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.gozaltech.a11yswitcher.di.IoDispatcher
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class ForceStopper
    @Inject
    constructor(
        private val connectors: Map<GrantMethod, @JvmSuppressWildcards ShellConnector>,
        @param:IoDispatcher private val io: CoroutineDispatcher,
    ) {
        suspend fun forceStop(packageName: String): Boolean =
            ORDER.any { method -> connectors[method]?.let { stopWith(it, packageName) } == true }

        private suspend fun stopWith(
            connector: ShellConnector,
            packageName: String,
        ): Boolean =
            when (val result = withTimeoutOrNull(TIMEOUT) { connector.connect(interactive = false) }) {
                is ShellResult.Connected -> {
                    withContext(
                        io,
                    ) { result.shell.use { it.succeeds("am force-stop $packageName") } }
                }

                else -> {
                    false
                }
            }

        private companion object {
            val ORDER = listOf(GrantMethod.SHIZUKU, GrantMethod.ROOT, GrantMethod.WIRELESS)
            val TIMEOUT = 10.seconds
        }
    }
