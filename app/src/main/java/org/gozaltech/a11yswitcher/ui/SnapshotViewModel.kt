package org.gozaltech.a11yswitcher.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

abstract class SnapshotViewModel<T>(
    initial: T,
) : ViewModel() {
    val uiState: StateFlow<T>
        field = MutableStateFlow(initial)

    fun refresh() {
        uiState.value = read()
    }

    protected abstract fun read(): T
}
