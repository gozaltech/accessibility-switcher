package org.gozaltech.a11yswitcher.diagnostics

import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.BuildConfig
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.a11y.ServiceCatalog
import org.gozaltech.a11yswitcher.a11y.SwitchController
import org.gozaltech.a11yswitcher.a11y.VolumeShortcut
import org.gozaltech.a11yswitcher.grant.DeveloperSettings
import javax.inject.Inject

data class DiagnosticEntry(
    val label: String,
    val value: String,
)

class DiagnosticsCollector
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val secure: SecureSettings,
        private val shortcut: VolumeShortcut,
        private val developer: DeveloperSettings,
        private val catalog: ServiceCatalog,
        private val controller: SwitchController,
    ) {
        fun collect(): List<DiagnosticEntry> =
            listOfNotNull(
                entry(R.string.diag_app_version, BuildConfig.VERSION_NAME),
                entry(R.string.diag_android, "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"),
                entry(R.string.diag_device, "${Build.MANUFACTURER} ${Build.MODEL}"),
                entry(
                    R.string.diag_permission,
                    state(secure.hasPermission(), R.string.permission_granted, R.string.permission_missing),
                ),
                entry(R.string.diag_switcher, onOff(controller.isSwitcherEnabled())),
                entry(R.string.diag_shortcut, describe(shortcut.targets())),
                entry(R.string.diag_enabled, describe(secure.enabledServices())),
                entry(R.string.diag_running, describe(catalog.running().toList())),
                entry(R.string.diag_selected, describe(controller.selected)),
                entry(R.string.diag_developer, onOff(developer.isDeveloperOptionsEnabled())),
                entry(R.string.diag_usb_debugging, onOff(developer.isUsbDebuggingEnabled())),
                entry(R.string.diag_wireless_debugging, onOff(developer.isWirelessDebuggingEnabled())),
                entry(R.string.diag_samsung_note, context.getString(R.string.diag_samsung_auto_blocker))
                    .takeIf { Device.isSamsung },
            )

        fun asText(entries: List<DiagnosticEntry>): String = entries.joinToString("\n") { "${it.label}: ${it.value}" }

        private fun entry(
            @StringRes label: Int,
            value: String,
        ) = DiagnosticEntry(context.getString(label), value)

        private fun onOff(enabled: Boolean): String = state(enabled, R.string.status_on, R.string.status_off)

        private fun state(
            condition: Boolean,
            @StringRes whenTrue: Int,
            @StringRes whenFalse: Int,
        ): String = context.getString(if (condition) whenTrue else whenFalse)

        private fun describe(components: List<ComponentName>): String =
            components
                .joinToString("\n", transform = ComponentName::flattenToShortString)
                .ifEmpty { context.getString(R.string.none) }
    }
