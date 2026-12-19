package org.gozaltech.a11yswitcher.grant

import android.Manifest.permission.WRITE_SECURE_SETTINGS
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.a11y.SettingValue
import org.gozaltech.a11yswitcher.a11y.VolumeShortcut
import javax.inject.Inject

class GrantCommands
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val shortcut: VolumeShortcut,
    ) {
        private val packageName = context.packageName

        fun of(task: GrantTask): List<String> =
            when (task) {
                GrantTask.SECURE_SETTINGS -> listOf("pm grant $packageName $WRITE_SECURE_SETTINGS")
                GrantTask.RESTRICTED_SETTINGS -> listOf("appops set $packageName ACCESS_RESTRICTED_SETTINGS allow")
                GrantTask.BATTERY -> listOf("dumpsys deviceidle whitelist +$packageName")
                GrantTask.VOLUME_SHORTCUT -> shortcut.values.map(SettingValue::shellCommand)
            }

        companion object {
            fun viaAdb(commands: List<String>): String = "adb shell \"${commands.joinToString("; ")}\""
        }
    }
