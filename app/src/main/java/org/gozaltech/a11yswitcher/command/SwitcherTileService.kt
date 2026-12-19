package org.gozaltech.a11yswitcher.command

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import dagger.hilt.android.AndroidEntryPoint
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.a11y.SwitchController
import org.gozaltech.a11yswitcher.appIntent
import org.gozaltech.a11yswitcher.componentOf
import org.gozaltech.a11yswitcher.openAppIntent
import javax.inject.Inject

@AndroidEntryPoint
class SwitcherTileService : TileService() {
    @Inject lateinit var secure: SecureSettings

    @Inject lateinit var controller: SwitchController

    @Inject lateinit var commands: CommandRunner

    override fun onStartListening() {
        super.onStartListening()
        refresh()
    }

    override fun onClick() {
        super.onClick()
        if (secure.hasPermission()) toggle() else openApp()
    }

    private fun toggle() {
        val command = if (controller.isSwitcherEnabled()) SwitcherCommand.Cancel else SwitcherCommand.Open
        commands.run(command)
        refresh()
    }

    private fun refresh() {
        qsTile?.apply {
            state = if (controller.isSwitcherEnabled()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    private fun openApp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(openAppIntent())
        } else {
            startLegacy()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    @Suppress("DEPRECATION")
    private fun startLegacy() = startActivityAndCollapse(appIntent())

    companion object {
        fun requestUpdate(context: Context) = requestListeningState(context, context.componentOf<SwitcherTileService>())
    }
}
