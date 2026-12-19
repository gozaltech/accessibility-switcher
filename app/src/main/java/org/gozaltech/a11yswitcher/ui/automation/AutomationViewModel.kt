package org.gozaltech.a11yswitcher.ui.automation

import android.content.Context
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.KnownScreenReaders
import org.gozaltech.a11yswitcher.command.ApiReceiver
import org.gozaltech.a11yswitcher.command.SwitcherCommand
import org.gozaltech.a11yswitcher.componentOf
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.data.Tokens
import org.gozaltech.a11yswitcher.ui.AppViewModel
import org.gozaltech.a11yswitcher.ui.components.LabeledCommand
import javax.inject.Inject

data class AutomationUiState(
    val enabled: Boolean,
    val token: String,
    val receiver: String,
    val examples: List<LabeledCommand>,
)

@HiltViewModel
class AutomationViewModel
    @Inject
    constructor(
        @ApplicationContext context: Context,
        repo: SettingsRepository,
    ) : AppViewModel(repo) {
        private val receiver = context.componentOf<ApiReceiver>()

        val uiState: StateFlow<AutomationUiState> = settings.map(::toUiState).asState(toUiState(settings.value))

        fun setEnabled(enabled: Boolean) = update { it.copy(apiEnabled = enabled) }

        fun generateToken() = update { it.copy(apiToken = Tokens.generate()) }

        fun removeToken() = update { it.copy(apiToken = "") }

        private fun toUiState(settings: SwitcherSettings): AutomationUiState {
            val target = settings.selected.firstOrNull()?.packageName ?: KnownScreenReaders.example
            val commands = listOf(SwitcherCommand.Open, SwitcherCommand.SwitchTo(target), SwitcherCommand.Cancel)
            return AutomationUiState(
                enabled = settings.apiEnabled,
                token = settings.apiToken,
                receiver = receiver.flattenToShortString(),
                examples = commands.map { LabeledCommand(it.title, it.shellCommand(receiver, settings.apiToken)) },
            )
        }

        private val SwitcherCommand.title: Int
            get() =
                when (this) {
                    SwitcherCommand.Open -> R.string.automation_open
                    SwitcherCommand.Cancel -> R.string.automation_cancel
                    is SwitcherCommand.SwitchTo -> R.string.automation_switch_to
                }
    }
