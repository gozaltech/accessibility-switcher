package org.gozaltech.a11yswitcher.grant

import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

enum class ConnectStep(
    @field:StringRes val message: Int,
) {
    SEARCHING(R.string.step_searching),
    CODE_NEEDED(R.string.step_code_needed),
    PAIRING(R.string.step_pairing),
    CONNECTING(R.string.step_connecting),
}

data class TaskResult(
    val task: GrantTask,
    val succeeded: Boolean,
)

sealed interface GrantState {
    data object Idle : GrantState

    data class Connecting(
        val method: GrantMethod,
        val step: ConnectStep,
    ) : GrantState

    data class Connected(
        val method: GrantMethod,
    ) : GrantState

    data object Applying : GrantState

    data class Finished(
        val results: List<TaskResult>,
        val wirelessDebuggingOff: Boolean?,
    ) : GrantState

    data class Failed(
        val method: GrantMethod,
        @field:StringRes val message: Int,
    ) : GrantState
}
