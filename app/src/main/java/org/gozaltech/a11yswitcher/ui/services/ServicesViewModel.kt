package org.gozaltech.a11yswitcher.ui.services

import android.content.ComponentName
import androidx.annotation.StringRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.A11yService
import org.gozaltech.a11yswitcher.a11y.DefaultSelection
import org.gozaltech.a11yswitcher.a11y.ScreenReaderKind
import org.gozaltech.a11yswitcher.a11y.ServiceCatalog
import org.gozaltech.a11yswitcher.command.PinnedShortcuts
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.ui.AppViewModel
import javax.inject.Inject

enum class ServiceStatus(
    @field:StringRes val description: Int?,
) {
    KNOWN(R.string.service_known),
    DETECTED(R.string.service_detected),
    OTHER(null),
    NOT_INSTALLED(R.string.service_not_installed),
    ;

    companion object {
        fun of(kind: ScreenReaderKind): ServiceStatus =
            when (kind) {
                ScreenReaderKind.KNOWN -> KNOWN
                ScreenReaderKind.DETECTED -> DETECTED
                ScreenReaderKind.NONE -> OTHER
            }
    }
}

enum class ServiceAction(
    @field:StringRes val label: Int,
) {
    MOVE_UP(R.string.move_up),
    MOVE_DOWN(R.string.move_down),
    ADD_TO_HOME(R.string.add_to_home),
}

data class ServiceRow(
    val component: ComponentName,
    val label: String,
    val status: ServiceStatus,
    val actions: List<ServiceAction> = emptyList(),
)

data class ServicesUiState(
    val selected: List<ServiceRow> = emptyList(),
    val available: List<ServiceRow> = emptyList(),
)

@HiltViewModel
class ServicesViewModel
    @Inject
    constructor(
        repo: SettingsRepository,
        private val defaultSelection: DefaultSelection,
        private val catalog: ServiceCatalog,
        private val pinnedShortcuts: PinnedShortcuts,
    ) : AppViewModel(repo) {
        private val installed = MutableStateFlow<List<A11yService>>(emptyList())

        val uiState: StateFlow<ServicesUiState> = combine(settings, installed, ::toUiState).asState(ServicesUiState())

        fun refresh() {
            defaultSelection.reconcile()
            installed.value = catalog.installed()
        }

        fun setSelected(
            component: ComponentName,
            selected: Boolean,
        ) = update { it.withSelection(component, selected) }

        fun perform(
            row: ServiceRow,
            action: ServiceAction,
        ): Boolean =
            when (action) {
                ServiceAction.MOVE_UP -> move(row.component, -1)
                ServiceAction.MOVE_DOWN -> move(row.component, 1)
                ServiceAction.ADD_TO_HOME -> pinnedShortcuts.pin(row.component, row.label)
            }

        private fun move(
            component: ComponentName,
            delta: Int,
        ): Boolean {
            update { it.moved(component, delta) }
            return true
        }

        private fun toUiState(
            settings: SwitcherSettings,
            services: List<A11yService>,
        ): ServicesUiState {
            val byComponent = services.associateBy(A11yService::component)
            val canPin = pinnedShortcuts.isSupported()
            val count = settings.selected.size
            return ServicesUiState(
                selected =
                    settings.selected.mapIndexed { index, component ->
                        val row =
                            byComponent[component]?.toRow()
                                ?: ServiceRow(component, component.packageName, ServiceStatus.NOT_INSTALLED)
                        val pinnable = canPin && row.status != ServiceStatus.NOT_INSTALLED
                        row.copy(actions = actionsFor(index, count, pinnable))
                    },
                available =
                    services
                        .filter { it.component !in settings.selected }
                        .sortedBy { it.label.lowercase() }
                        .map { it.toRow() },
            )
        }

        private fun actionsFor(
            index: Int,
            count: Int,
            canPin: Boolean,
        ): List<ServiceAction> =
            ServiceAction.entries.filter { action ->
                when (action) {
                    ServiceAction.MOVE_UP -> index > 0
                    ServiceAction.MOVE_DOWN -> index < count - 1
                    ServiceAction.ADD_TO_HOME -> canPin
                }
            }

        private fun A11yService.toRow() = ServiceRow(component, label, ServiceStatus.of(kind))
    }
