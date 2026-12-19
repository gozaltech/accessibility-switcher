package org.gozaltech.a11yswitcher.grant

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.runInterruptible
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.di.IoDispatcher
import javax.inject.Inject

class RootConnector
    @Inject
    constructor(
        @param:IoDispatcher private val io: CoroutineDispatcher,
    ) : ShellConnector {
        override suspend fun connect(interactive: Boolean): ShellResult = runInterruptible(io) { rootShell() }

        private fun rootShell(): ShellResult =
            RootShell().takeIf { it.succeeds("id") }?.let(ShellResult::Connected)
                ?: ShellResult.Failed(R.string.root_failed)
    }

private class RootShell : Shell {
    override fun run(command: String): Int = runProcess("su", "-c", command)

    override fun close() = Unit
}
