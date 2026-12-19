package org.gozaltech.a11yswitcher.command

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import androidx.core.graphics.drawable.toBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.componentOf
import org.gozaltech.a11yswitcher.data.SettingsRepository
import javax.inject.Inject

class PinnedShortcuts
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val repo: SettingsRepository,
    ) {
        private val manager: ShortcutManager get() = context.getSystemService(ShortcutManager::class.java)

        fun isSupported(): Boolean = manager.isRequestPinShortcutSupported

        fun pin(
            service: ComponentName,
            label: String,
        ): Boolean {
            val target = service.flattenToString()
            val intent =
                SwitcherCommand
                    .SwitchTo(
                        target,
                    ).intent(context.componentOf<ShortcutActivity>(), repo.shortcutKey)
            val info =
                ShortcutInfo
                    .Builder(context, ID_PREFIX + target)
                    .setShortLabel(label)
                    .setLongLabel(context.getString(R.string.shortcut_switch_to, label))
                    .setIcon(iconOf(service.packageName))
                    .setIntent(intent)
                    .build()
            return manager.requestPinShortcut(info, null)
        }

        private fun iconOf(pkg: String): Icon =
            try {
                Icon.createWithBitmap(context.packageManager.getApplicationIcon(pkg).toBitmap())
            } catch (_: PackageManager.NameNotFoundException) {
                Icon.createWithResource(context, R.mipmap.ic_launcher)
            }

        private companion object {
            const val ID_PREFIX = "switch:"
        }
    }
