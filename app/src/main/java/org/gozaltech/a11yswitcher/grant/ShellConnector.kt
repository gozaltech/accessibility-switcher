package org.gozaltech.a11yswitcher.grant

import androidx.annotation.StringRes

sealed interface ShellResult {
    data class Connected(
        val shell: Shell,
    ) : ShellResult

    data class Failed(
        @field:StringRes val reason: Int,
    ) : ShellResult
}

fun interface ShellConnector {
    suspend fun connect(interactive: Boolean): ShellResult
}
