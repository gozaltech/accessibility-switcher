package org.gozaltech.a11yswitcher.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun RefreshOnResume(onRefresh: () -> Unit) {
    val refresh by rememberUpdatedState(onRefresh)
    LifecycleResumeEffect(Unit) {
        refresh()
        onPauseOrDispose { }
    }
}
