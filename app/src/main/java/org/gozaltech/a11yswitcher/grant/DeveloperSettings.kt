package org.gozaltech.a11yswitcher.grant

import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.a11y.SettingsTable
import javax.inject.Inject

class DeveloperSettings
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) {
        fun isDeveloperOptionsEnabled(): Boolean = flag(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED)

        fun isUsbDebuggingEnabled(): Boolean = flag(Settings.Global.ADB_ENABLED)

        fun isWirelessDebuggingEnabled(): Boolean = flag(KEY_ADB_WIFI_ENABLED)

        private fun flag(key: String): Boolean = Settings.Global.getInt(context.contentResolver, key, 0) == 1

        companion object {
            private const val KEY_ADB_WIFI_ENABLED = "adb_wifi_enabled"

            val DISABLE_WIRELESS_DEBUGGING = SettingsTable.GLOBAL.value(KEY_ADB_WIFI_ENABLED, 0)
        }
    }
