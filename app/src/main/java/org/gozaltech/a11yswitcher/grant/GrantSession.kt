package org.gozaltech.a11yswitcher.grant

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.di.IoDispatcher
import org.gozaltech.a11yswitcher.grant.adb.PairingService
import org.gozaltech.a11yswitcher.notification.startForegroundSafely
import org.gozaltech.a11yswitcher.notification.stopService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GrantSession
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val commands: GrantCommands,
        private val secure: SecureSettings,
        private val developer: DeveloperSettings,
        private val connectors: Map<GrantMethod, @JvmSuppressWildcards ShellConnector>,
        @param:IoDispatcher private val io: CoroutineDispatcher,
    ) {
        private class Connection(
            val method: GrantMethod,
            val shell: Shell,
        )

        private val scope = MainScope()
        private var connection: Connection? = null

        val state: StateFlow<GrantState>
            field = MutableStateFlow<GrantState>(GrantState.Idle)

        fun connect(method: GrantMethod) {
            close()
            if (method == GrantMethod.WIRELESS) {
                context.startForegroundSafely<PairingService>()
            } else {
                connectors[method]?.let { connectWith(method, it) }
            }
        }

        fun report(next: GrantState) {
            state.value = next
        }

        fun onConnected(
            method: GrantMethod,
            shell: Shell,
        ) = scope.launch {
            connection?.let { closeShell(it.shell) }
            connection = Connection(method, shell)
            report(GrantState.Connected(method))
        }

        fun apply(
            tasks: Set<GrantTask>,
            turnOffWirelessDebugging: Boolean,
        ) {
            val current = connection ?: return
            connection = null
            scope.launch {
                report(GrantState.Applying)
                val finished =
                    withContext(io) { current.applyAll(tasks, turnOffWirelessDebugging).also { current.shell.close() } }
                context.stopService<PairingService>()
                report(finished)
            }
        }

        fun reset() {
            close()
            report(GrantState.Idle)
        }

        private fun connectWith(
            method: GrantMethod,
            connector: ShellConnector,
        ) = scope.launch {
            report(GrantState.Connecting(method, ConnectStep.CONNECTING))
            when (val result = connector.connect(interactive = true)) {
                is ShellResult.Connected -> onConnected(method, result.shell)
                is ShellResult.Failed -> report(GrantState.Failed(method, result.reason))
            }
        }

        private fun Connection.applyAll(
            tasks: Set<GrantTask>,
            turnOffWirelessDebugging: Boolean,
        ): GrantState.Finished {
            val results = tasks.sorted().map { task -> TaskResult(task, commands.of(task).all(shell::succeeds)) }
            val wirelessOff =
                if (method == GrantMethod.WIRELESS && turnOffWirelessDebugging) turnOffWireless(shell) else null
            return GrantState.Finished(results, wirelessOff)
        }

        private fun turnOffWireless(shell: Shell): Boolean {
            val value = DeveloperSettings.DISABLE_WIRELESS_DEBUGGING
            if (!secure.write(listOf(value))) shell.run(value.shellCommand)
            return !developer.isWirelessDebuggingEnabled()
        }

        private fun close() {
            connection?.let { closeShell(it.shell) }
            connection = null
            context.stopService<PairingService>()
        }

        private fun closeShell(shell: Shell) = scope.launch(io) { shell.close() }
    }
