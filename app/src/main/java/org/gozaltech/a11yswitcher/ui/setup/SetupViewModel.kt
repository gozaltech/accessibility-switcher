package org.gozaltech.a11yswitcher.ui.setup

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.diagnostics.Device
import org.gozaltech.a11yswitcher.grant.DeveloperSettings
import org.gozaltech.a11yswitcher.grant.GrantCommands
import org.gozaltech.a11yswitcher.grant.GrantMethod
import org.gozaltech.a11yswitcher.grant.GrantSession
import org.gozaltech.a11yswitcher.grant.GrantState
import org.gozaltech.a11yswitcher.grant.GrantTask
import org.gozaltech.a11yswitcher.ui.AppViewModel
import org.gozaltech.a11yswitcher.ui.components.LabeledCommand
import javax.inject.Inject

data class SetupUiState(
    val method: GrantMethod = GrantMethod.WIRELESS,
    val session: GrantState = GrantState.Idle,
    val tasks: Set<GrantTask> = GrantTask.applicable.toSet(),
    val turnOffWirelessDebugging: Boolean = true,
    val hasPermission: Boolean = false,
    val developerOptions: Boolean = false,
    val showAutoBlockerHint: Boolean = Device.isSamsung,
    val computerCommands: List<LabeledCommand> = emptyList(),
)

@HiltViewModel
class SetupViewModel
    @Inject
    constructor(
        repo: SettingsRepository,
        grantCommands: GrantCommands,
        private val session: GrantSession,
        private val secure: SecureSettings,
        private val developerSettings: DeveloperSettings,
    ) : AppViewModel(repo) {
        private val local =
            MutableStateFlow(
                SetupUiState(
                    computerCommands =
                        GrantTask.applicable.map {
                            LabeledCommand(
                                it.title,
                                GrantCommands.viaAdb(grantCommands.of(it)),
                            )
                        },
                ),
            )

        val uiState: StateFlow<SetupUiState> =
            combine(local, session.state) { state, grant -> state.copy(session = grant) }.asState(local.value)

        fun refresh() =
            local.update {
                it.copy(
                    hasPermission = secure.hasPermission(),
                    developerOptions = developerSettings.isDeveloperOptionsEnabled(),
                )
            }

        fun selectMethod(method: GrantMethod) = local.update { it.copy(method = method) }

        fun setTask(
            task: GrantTask,
            checked: Boolean,
        ) = local.update { it.copy(tasks = if (checked || task.required) it.tasks + task else it.tasks - task) }

        fun connect() = session.connect(local.value.method)

        fun setTurnOffWirelessDebugging(turnOff: Boolean) = local.update { it.copy(turnOffWirelessDebugging = turnOff) }

        fun apply() = local.value.let { session.apply(it.tasks, it.turnOffWirelessDebugging) }

        fun reset() = session.reset()
    }
