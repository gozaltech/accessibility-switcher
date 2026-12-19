package org.gozaltech.a11yswitcher.command

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import org.gozaltech.a11yswitcher.data.SettingsRepository
import javax.inject.Inject

@AndroidEntryPoint
class ApiReceiver : BroadcastReceiver() {
    @Inject lateinit var repo: SettingsRepository

    @Inject lateinit var commands: CommandRunner

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val settings = repo.settings.value
        val authorized = settings.apiEnabled && SwitcherCommand.isAuthorized(intent, settings.apiToken)
        val handled = authorized && SwitcherCommand.from(intent)?.let(commands::run) == true
        if (isOrderedBroadcast) resultCode = if (handled) Activity.RESULT_OK else Activity.RESULT_CANCELED
    }
}
