package org.gozaltech.a11yswitcher.ui.home

import dagger.hilt.android.lifecycle.HiltViewModel
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.a11y.SwitchController
import org.gozaltech.a11yswitcher.a11y.VolumeShortcut
import org.gozaltech.a11yswitcher.ui.SnapshotViewModel
import javax.inject.Inject

data class HomeUiState(
    val hasPermission: Boolean = false,
    val switcherEnabled: Boolean = false,
    val shortcutAssigned: Boolean = false,
)

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val secure: SecureSettings,
        private val controller: SwitchController,
        private val shortcut: VolumeShortcut,
    ) : SnapshotViewModel<HomeUiState>(HomeUiState()) {
        override fun read() =
            HomeUiState(
                hasPermission = secure.hasPermission(),
                switcherEnabled = controller.isSwitcherEnabled(),
                shortcutAssigned = shortcut.isAssigned(),
            )

        fun openSwitcher(): Boolean = controller.openSwitcher().also { refresh() }

        fun assignShortcut(): Boolean = shortcut.assign().also { refresh() }
    }
