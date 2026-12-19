package org.gozaltech.a11yswitcher.ui.services

import android.content.ComponentName
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.ui.components.CheckboxRow
import org.gozaltech.a11yswitcher.ui.components.Heading
import org.gozaltech.a11yswitcher.ui.components.LongClick
import org.gozaltech.a11yswitcher.ui.components.RefreshOnResume
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.toastUnless

@Composable
fun ServicesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ServicesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    RefreshOnResume(viewModel::refresh)
    ServicesScreen(
        state = state,
        onBack = onBack,
        onSelectedChange = viewModel::setSelected,
        onAction = { row, action -> context.toastUnless(viewModel.perform(row, action), R.string.add_to_home_failed) },
        modifier = modifier,
    )
}

@Composable
fun ServicesScreen(
    state: ServicesUiState,
    onBack: () -> Unit,
    onSelectedChange: (ComponentName, Boolean) -> Unit,
    onAction: (ServiceRow, ServiceAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.section_services), onBack = onBack, modifier = modifier) {
        item { Text(stringResource(R.string.services_intro)) }
        serviceSection(R.string.services_selected_heading, R.string.services_none_selected, state.selected) { row ->
            ServiceItem(row, checked = true, onSelectedChange = onSelectedChange, onAction = onAction)
        }
        serviceSection(R.string.services_available_heading, R.string.services_empty, state.available) { row ->
            ServiceItem(row, checked = false, onSelectedChange = onSelectedChange, onAction = onAction)
        }
    }
}

private fun LazyListScope.serviceSection(
    @StringRes heading: Int,
    @StringRes empty: Int,
    rows: List<ServiceRow>,
    content: @Composable (ServiceRow) -> Unit,
) {
    item { Heading(stringResource(heading)) }
    if (rows.isEmpty()) item { Text(stringResource(empty)) }
    items(rows, key = { it.component.flattenToString() }) { content(it) }
}

@Composable
private fun ServiceItem(
    row: ServiceRow,
    checked: Boolean,
    onSelectedChange: (ComponentName, Boolean) -> Unit,
    onAction: (ServiceRow, ServiceAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val actions =
        row.actions.map { action ->
            CustomAccessibilityAction(stringResource(action.label)) {
                onAction(row, action)
                true
            }
        }
    CheckboxRow(
        title = row.label,
        subtitle = row.status.description?.let { stringResource(it) },
        checked = checked,
        onCheckedChange = { onSelectedChange(row.component, it) },
        longClick =
            LongClick(
                stringResource(R.string.more_options),
            ) { menuOpen = true }.takeIf { row.actions.isNotEmpty() },
        actions = actions,
        modifier = modifier,
    )
    if (menuOpen) {
        ServiceMenu(
            row = row,
            onAction = { action ->
                menuOpen = false
                onAction(row, action)
            },
            onDismiss = { menuOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceMenu(
    row: ServiceRow,
    onAction: (ServiceAction) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Heading(row.label, modifier = Modifier.padding(horizontal = 16.dp))
        row.actions.forEach { action ->
            ListItem(modifier = Modifier.clickable { onAction(action) }) { Text(stringResource(action.label)) }
        }
    }
}
