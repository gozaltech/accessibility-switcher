package org.gozaltech.a11yswitcher.ui.diagnostics

import dagger.hilt.android.lifecycle.HiltViewModel
import org.gozaltech.a11yswitcher.diagnostics.DiagnosticEntry
import org.gozaltech.a11yswitcher.diagnostics.DiagnosticsCollector
import org.gozaltech.a11yswitcher.ui.SnapshotViewModel
import javax.inject.Inject

@HiltViewModel
class DiagnosticsViewModel
    @Inject
    constructor(
        private val diagnostics: DiagnosticsCollector,
    ) : SnapshotViewModel<List<DiagnosticEntry>>(emptyList()) {
        override fun read() = diagnostics.collect()

        fun report(): String = diagnostics.asText(uiState.value)
    }
