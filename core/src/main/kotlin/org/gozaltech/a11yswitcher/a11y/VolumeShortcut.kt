package org.gozaltech.a11yswitcher.a11y

import android.content.ComponentName
import javax.inject.Inject

public class VolumeShortcut
    @Inject
    constructor(
        private val secure: SecureSettings,
        @param:SwitcherComponent private val target: ComponentName,
    ) {
        public val values: List<SettingValue> =
            listOf(
                SettingsTable.SECURE.value(KEY_TARGET, target.flattenToString()),
                SettingsTable.SECURE.value(KEY_DIALOG_SHOWN, 1),
                SettingsTable.SECURE.value(KEY_ON_LOCK_SCREEN, 1),
            )

        public fun targets(): List<ComponentName> = secure.components(KEY_TARGET)

        public fun isAssigned(): Boolean = target in targets()

        public fun assign(): Boolean = secure.write(values)

        private companion object {
            const val KEY_TARGET = "accessibility_shortcut_target_service"
            const val KEY_DIALOG_SHOWN = "accessibility_shortcut_dialog_shown"
            const val KEY_ON_LOCK_SCREEN = "accessibility_shortcut_on_lock_screen"
        }
    }
