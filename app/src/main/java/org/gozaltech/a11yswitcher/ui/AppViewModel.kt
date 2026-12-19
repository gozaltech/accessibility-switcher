package org.gozaltech.a11yswitcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.stateIn
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import kotlin.time.Duration.Companion.seconds

open class AppViewModel(
    private val repo: SettingsRepository,
) : ViewModel() {
    val settings: StateFlow<SwitcherSettings> = repo.settings.flow

    fun update(transform: (SwitcherSettings) -> SwitcherSettings) = repo.settings.update(transform)

    protected fun <T> Flow<T>.asState(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), initial)

    private companion object {
        val STOP_TIMEOUT = 5.seconds
    }
}
