package org.gozaltech.a11yswitcher.ui.setup

import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.grant.GrantMethod
import org.gozaltech.a11yswitcher.grant.GrantState
import org.gozaltech.a11yswitcher.grant.GrantTask
import org.gozaltech.a11yswitcher.ui.components.ActionButton
import org.gozaltech.a11yswitcher.ui.components.CheckboxRow
import org.gozaltech.a11yswitcher.ui.components.Heading
import org.gozaltech.a11yswitcher.ui.components.StatusRow
import org.gozaltech.a11yswitcher.ui.components.StatusText

private const val KEY_STATUS = "status"
private const val KEY_PRIMARY = "primary"
private const val KEY_CANCEL = "cancel"

private enum class SettingsLink(
    @field:StringRes val label: Int,
    val action: String,
) {
    ABOUT_PHONE(R.string.open_about_phone, Settings.ACTION_DEVICE_INFO_SETTINGS),
    DEVELOPER_OPTIONS(R.string.open_developer_options, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
}

private class PrimaryAction(
    @field:StringRes val label: Int,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

@StringRes
private fun GrantState.status(): Int? =
    when (this) {
        GrantState.Idle -> null
        is GrantState.Connecting -> step.message
        is GrantState.Failed -> message
        is GrantState.Connected -> R.string.setup_connected
        GrantState.Applying -> R.string.setup_applying
        is GrantState.Finished -> R.string.setup_finished
    }

private fun primaryAction(
    state: SetupUiState,
    actions: SetupActions,
): PrimaryAction? =
    when (val session = state.session) {
        is GrantState.Connected -> PrimaryAction(R.string.setup_apply, actions.onApply)
        GrantState.Applying -> PrimaryAction(R.string.setup_apply, actions.onApply, enabled = false)
        is GrantState.Finished -> PrimaryAction(R.string.setup_done, actions.onReset)
        else -> state.method.action?.let { PrimaryAction(it, actions.onConnect, session !is GrantState.Connecting) }
    }

private fun GrantState.cancellable(): Boolean =
    this is GrantState.Connecting || this is GrantState.Failed || this is GrantState.Connected

fun LazyListScope.sessionSection(
    state: SetupUiState,
    actions: SetupActions,
) {
    val session = state.session
    session.status()?.let { status -> item(key = KEY_STATUS) { StatusText(stringResource(status)) } }
    when (session) {
        is GrantState.Connecting, is GrantState.Failed -> setupHelp(state, actions.onOpenSettings)
        is GrantState.Connected -> connectedChoices(state, session.method == GrantMethod.WIRELESS, actions)
        is GrantState.Finished -> results(session)
        else -> Unit
    }
    primaryAction(state, actions)?.let { action ->
        item(key = KEY_PRIMARY) { ActionButton(action.label, action.onClick, enabled = action.enabled) }
    }
    if (session.cancellable()) item(key = KEY_CANCEL) { ActionButton(R.string.cancel, actions.onReset) }
}

fun LazyListScope.setupHelp(
    state: SetupUiState,
    onOpenSettings: (String) -> Unit,
) {
    if (state.method == GrantMethod.WIRELESS) {
        if (!state.developerOptions) item { Text(stringResource(R.string.setup_developer_options_hint)) }
        val links = if (state.developerOptions) listOf(SettingsLink.DEVELOPER_OPTIONS) else SettingsLink.entries
        items(links) { link -> ActionButton(link.label, { onOpenSettings(link.action) }) }
    }
    if (state.showAutoBlockerHint) item { Text(stringResource(R.string.diag_samsung_auto_blocker)) }
}

private fun LazyListScope.connectedChoices(
    state: SetupUiState,
    wireless: Boolean,
    actions: SetupActions,
) {
    taskChoices(state.tasks, actions.onTaskChange)
    if (wireless) {
        item {
            CheckboxRow(
                title = stringResource(R.string.setup_turn_off_wireless),
                subtitle = stringResource(R.string.setup_turn_off_wireless_summary),
                checked = state.turnOffWirelessDebugging,
                onCheckedChange = actions.onTurnOffWirelessChange,
            )
        }
    }
}

private fun LazyListScope.taskChoices(
    selected: Set<GrantTask>,
    onTaskChange: (GrantTask, Boolean) -> Unit,
) {
    item { Heading(stringResource(R.string.setup_tasks_heading)) }
    items(GrantTask.applicable) { task ->
        val summary = stringResource(task.summary)
        CheckboxRow(
            title = stringResource(task.title),
            subtitle = if (task.required) stringResource(R.string.setup_required, summary) else summary,
            checked = task in selected,
            onCheckedChange = { onTaskChange(task, it) },
        )
    }
}

private fun LazyListScope.results(finished: GrantState.Finished) {
    items(finished.results) { result ->
        StatusRow(
            result.task.title,
            result.succeeded,
            onText = R.string.setup_task_done,
            offText = R.string.setup_task_failed,
        )
    }
    finished.wirelessDebuggingOff?.let { off ->
        item {
            StatusRow(
                R.string.diag_wireless_debugging,
                off,
                onText = R.string.status_off,
                offText = R.string.setup_wireless_still_on,
            )
        }
    }
}
