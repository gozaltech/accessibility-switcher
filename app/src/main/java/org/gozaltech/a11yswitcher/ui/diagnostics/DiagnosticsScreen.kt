package org.gozaltech.a11yswitcher.ui.diagnostics

import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.diagnostics.DiagnosticEntry
import org.gozaltech.a11yswitcher.ui.components.ActionButton
import org.gozaltech.a11yswitcher.ui.components.InfoRow
import org.gozaltech.a11yswitcher.ui.components.RefreshOnResume
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.copyToClipboard

@Composable
fun DiagnosticsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiagnosticsViewModel = hiltViewModel(),
) {
    val entries by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    RefreshOnResume(viewModel::refresh)
    DiagnosticsScreen(
        entries = entries,
        onBack = onBack,
        onCopy = { context.copyToClipboard(viewModel.report()) },
        modifier = modifier,
    )
}

@Composable
fun DiagnosticsScreen(
    entries: List<DiagnosticEntry>,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(title = stringResource(R.string.section_diagnostics), onBack = onBack, modifier = modifier) {
        item { ActionButton(R.string.diagnostics_copy, onCopy) }
        items(entries) { InfoRow(label = it.label, value = it.value) }
    }
}
