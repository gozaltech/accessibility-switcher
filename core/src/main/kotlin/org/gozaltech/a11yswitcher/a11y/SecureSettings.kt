package org.gozaltech.a11yswitcher.a11y

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.data.ComponentNames
import timber.log.Timber
import javax.inject.Inject

public class SecureSettings
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) {
        public fun hasPermission(): Boolean =
            context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
                PackageManager.PERMISSION_GRANTED

        public fun enabledServices(): List<ComponentName> = components(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)

        public fun components(key: String): List<ComponentName> =
            ComponentNames.decode(Settings.Secure.getString(context.contentResolver, key))

        public fun setEnabledServices(services: List<ComponentName>): Boolean =
            write(
                listOfNotNull(
                    SettingsTable.SECURE
                        .value(
                            Settings.Secure.ACCESSIBILITY_ENABLED,
                            1,
                        ).takeIf { services.isNotEmpty() },
                    SettingsTable.SECURE.value(
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                        ComponentNames.encode(services),
                    ),
                ),
            )

        public fun write(values: List<SettingValue>): Boolean =
            try {
                values.map { it.put(context.contentResolver) }.all { it }
            } catch (e: SecurityException) {
                Timber.w(e, "Settings write denied")
                false
            }
    }
