package org.gozaltech.a11yswitcher.ui.home

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.ui.components.ActionButton
import org.gozaltech.a11yswitcher.ui.components.Heading
import org.gozaltech.a11yswitcher.ui.components.NavRow
import org.gozaltech.a11yswitcher.ui.components.PermissionRow
import org.gozaltech.a11yswitcher.ui.components.RefreshOnResume
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.components.StatusRow
import org.gozaltech.a11yswitcher.ui.navigation.Section
import org.gozaltech.a11yswitcher.ui.toastUnless

@Composable
fun HomeRoute(
    onOpenSection: (Section) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    RefreshOnResume(viewModel::refresh)
    HomeScreen(
        state = state,
        onOpenSection = onOpenSection,
        onOpenSwitcher = { context.toastUnless(viewModel.openSwitcher(), R.string.open_switcher_failed) },
        onAssignShortcut = { context.toastUnless(viewModel.assignShortcut(), R.string.assign_shortcut_failed) },
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSection: (Section) -> Unit,
    onOpenSwitcher: () -> Unit,
    onAssignShortcut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.app_name), modifier = modifier) {
        statusSection(state, onOpenSwitcher, onAssignShortcut, onOpenSection)
        item { Heading(stringResource(R.string.settings_heading)) }
        items(Section.entries) { section ->
            NavRow(
                title = stringResource(section.title),
                subtitle = stringResource(section.summary),
                onClick = { onOpenSection(section) },
            )
        }
    }
}

private fun LazyListScope.statusSection(
    state: HomeUiState,
    onOpenSwitcher: () -> Unit,
    onAssignShortcut: () -> Unit,
    onOpenSection: (Section) -> Unit,
) {
    item { Heading(stringResource(R.string.status_heading)) }
    item { PermissionRow(state.hasPermission) }
    if (!state.hasPermission) item { ActionButton(R.string.setup_permission, { onOpenSection(Section.SETUP) }) }
    item { StatusRow(R.string.switcher_title, state.switcherEnabled) }
    item {
        StatusRow(
            R.string.shortcut_title,
            state.shortcutAssigned,
            onText = R.string.shortcut_assigned,
            offText = R.string.shortcut_not_assigned,
        )
    }
    if (state.hasPermission) {
        item { ActionButton(R.string.open_switcher_now, onOpenSwitcher) }
        if (!state.shortcutAssigned) item { ActionButton(R.string.assign_shortcut, onAssignShortcut) }
    }
    item { Text(stringResource(R.string.home_usage)) }
}
