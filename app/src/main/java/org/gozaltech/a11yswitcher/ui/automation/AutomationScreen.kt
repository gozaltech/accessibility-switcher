package org.gozaltech.a11yswitcher.ui.automation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.ui.components.ActionButton
import org.gozaltech.a11yswitcher.ui.components.CopyRow
import org.gozaltech.a11yswitcher.ui.components.Heading
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.components.SwitchRow
import org.gozaltech.a11yswitcher.ui.components.commandRows

@Composable
fun AutomationRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AutomationViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AutomationScreen(
        state = state,
        onBack = onBack,
        onEnabledChange = viewModel::setEnabled,
        onGenerateToken = viewModel::generateToken,
        onRemoveToken = viewModel::removeToken,
        modifier = modifier,
    )
}

@Composable
fun AutomationScreen(
    state: AutomationUiState,
    onBack: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onGenerateToken: () -> Unit,
    onRemoveToken: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.section_automation), onBack = onBack, modifier = modifier) {
        item {
            SwitchRow(
                title = stringResource(R.string.automation_enable),
                subtitle = stringResource(R.string.automation_enable_summary),
                checked = state.enabled,
                onCheckedChange = onEnabledChange,
            )
        }
        item { Heading(stringResource(R.string.automation_token_heading)) }
        item { Text(stringResource(R.string.automation_token_intro)) }
        if (state.token.isEmpty()) {
            item { Text(stringResource(R.string.automation_no_token)) }
        } else {
            item { CopyRow(label = stringResource(R.string.automation_token), value = state.token) }
            item { ActionButton(R.string.automation_remove_token, onRemoveToken) }
        }
        item { ActionButton(R.string.automation_generate_token, onGenerateToken) }
        item { Heading(stringResource(R.string.automation_commands_heading)) }
        item { Text(stringResource(R.string.automation_commands_intro)) }
        item { CopyRow(label = stringResource(R.string.automation_receiver), value = state.receiver) }
        commandRows(state.examples)
    }
}
