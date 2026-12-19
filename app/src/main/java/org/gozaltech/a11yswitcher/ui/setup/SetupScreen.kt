package org.gozaltech.a11yswitcher.ui.setup

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.grant.GrantMethod
import org.gozaltech.a11yswitcher.grant.GrantState
import org.gozaltech.a11yswitcher.grant.GrantTask
import org.gozaltech.a11yswitcher.ui.components.Heading
import org.gozaltech.a11yswitcher.ui.components.PermissionRow
import org.gozaltech.a11yswitcher.ui.components.RadioRow
import org.gozaltech.a11yswitcher.ui.components.RefreshOnResume
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.components.commandRows

private fun pairingPermissions(): List<String> =
    buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) add(Manifest.permission.ACCESS_LOCAL_NETWORK)
    }

private fun Context.missing(permissions: List<String>): List<String> =
    permissions.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }

data class SetupActions(
    val onSelectMethod: (GrantMethod) -> Unit,
    val onTaskChange: (GrantTask, Boolean) -> Unit,
    val onTurnOffWirelessChange: (Boolean) -> Unit,
    val onConnect: () -> Unit,
    val onApply: () -> Unit,
    val onReset: () -> Unit,
    val onOpenSettings: (String) -> Unit,
)

@Composable
fun SetupRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val permissions =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { viewModel.connect() }
    RefreshOnResume(viewModel::refresh)
    val actions =
        SetupActions(
            onSelectMethod = viewModel::selectMethod,
            onTaskChange = viewModel::setTask,
            onTurnOffWirelessChange = viewModel::setTurnOffWirelessDebugging,
            onConnect = {
                val needed = if (state.method == GrantMethod.WIRELESS) pairingPermissions() else emptyList()
                val missing = context.missing(needed)
                if (missing.isEmpty()) viewModel.connect() else permissions.launch(missing.toTypedArray())
            },
            onApply = viewModel::apply,
            onReset = viewModel::reset,
            onOpenSettings = { action -> context.startActivity(Intent(action)) },
        )
    SetupScreen(state = state, onBack = onBack, actions = actions, modifier = modifier)
}

@Composable
fun SetupScreen(
    state: SetupUiState,
    onBack: () -> Unit,
    actions: SetupActions,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.section_setup), onBack = onBack, modifier = modifier) {
        if (state.session == GrantState.Idle) methodChoice(state, actions)
        if (state.method == GrantMethod.COMPUTER) {
            commandRows(state.computerCommands)
        } else {
            sessionSection(state, actions)
        }
    }
}

private fun LazyListScope.methodChoice(
    state: SetupUiState,
    actions: SetupActions,
) {
    item { PermissionRow(state.hasPermission) }
    item { Heading(stringResource(R.string.setup_method_heading)) }
    item {
        Column(Modifier.selectableGroup()) {
            GrantMethod.entries.forEach { method ->
                RadioRow(stringResource(method.title), method == state.method, { actions.onSelectMethod(method) })
            }
        }
    }
    item { Text(stringResource(state.method.instructions)) }
    setupHelp(state, actions.onOpenSettings)
}
