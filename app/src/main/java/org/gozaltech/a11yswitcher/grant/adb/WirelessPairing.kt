package org.gozaltech.a11yswitcher.grant.adb

import android.content.Context
import androidx.annotation.StringRes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.adb.PairingCode
import org.gozaltech.a11yswitcher.adb.PairingResult
import org.gozaltech.a11yswitcher.adb.Port
import org.gozaltech.a11yswitcher.grant.ConnectStep
import org.gozaltech.a11yswitcher.grant.GrantMethod
import org.gozaltech.a11yswitcher.grant.GrantSession
import org.gozaltech.a11yswitcher.grant.GrantState
import org.gozaltech.a11yswitcher.grant.ShellResult
import timber.log.Timber
import kotlin.time.Duration.Companion.seconds

class WirelessPairing(
    context: Context,
    private val adb: LocalAdb,
    private val session: GrantSession,
    io: CoroutineDispatcher,
) {
    private val scope = CoroutineScope(SupervisorJob() + io.limitedParallelism(1))
    private val pairingService = AdbDiscovery(context, AdbDiscovery.PAIRING)
    private val connectService = AdbDiscovery(context, AdbDiscovery.CONNECT)

    fun start() {
        report(ConnectStep.SEARCHING)
        pairingService.start()
        connectService.start()
        scope.launch { connectService.port.filterNotNull().collect { if (searching()) connect(it) } }
        scope.launch {
            pairingService.port.filterNotNull().collect {
                if (searching()) {
                    report(
                        ConnectStep.CODE_NEEDED,
                    )
                }
            }
        }
    }

    fun submit(code: PairingCode) {
        scope.launch { pair(code) }
    }

    fun stop() {
        pairingService.stop()
        connectService.stop()
        scope.cancel()
    }

    private suspend fun pair(code: PairingCode) {
        report(ConnectStep.PAIRING)
        val port = pairingService.port.value ?: return fail(R.string.pairing_not_found)
        when (val result = adb.pair(port, code)) {
            PairingResult.Paired -> connectAfterPairing()
            PairingResult.WrongCode -> fail(R.string.pairing_wrong_code)
            is PairingResult.Failed -> fail(R.string.pairing_failed).also { Timber.w(result.cause, "Pairing failed") }
        }
    }

    private suspend fun connectAfterPairing() {
        report(ConnectStep.CONNECTING)
        val port = withTimeoutOrNull(TIMEOUT) { connectService.port.filterNotNull().first() }
        if (port == null || !connect(port)) fail(R.string.connect_failed)
    }

    private fun connect(port: Port): Boolean =
        when (val result = adb.connect(port)) {
            is ShellResult.Connected -> {
                session.onConnected(GrantMethod.WIRELESS, result.shell)
                true
            }

            is ShellResult.Failed -> {
                false
            }
        }

    private fun searching(): Boolean = session.state.value == SEARCHING_STATE

    private fun report(step: ConnectStep) = session.report(GrantState.Connecting(GrantMethod.WIRELESS, step))

    private fun fail(
        @StringRes message: Int,
    ) = session.report(GrantState.Failed(GrantMethod.WIRELESS, message))

    private companion object {
        val TIMEOUT = 20.seconds
        val SEARCHING_STATE = GrantState.Connecting(GrantMethod.WIRELESS, ConnectStep.SEARCHING)
    }
}
