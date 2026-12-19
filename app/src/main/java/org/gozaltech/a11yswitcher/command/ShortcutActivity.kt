package org.gozaltech.a11yswitcher.command

import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.appIntent
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.ui.toastUnless
import javax.inject.Inject

@AndroidEntryPoint
class ShortcutActivity : ComponentActivity() {
    @Inject lateinit var repo: SettingsRepository

    @Inject lateinit var secure: SecureSettings

    @Inject lateinit var commands: CommandRunner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val command =
            SwitcherCommand.from(intent)?.takeIf {
                it == SwitcherCommand.Open || SwitcherCommand.isAuthorized(intent, repo.shortcutKey)
            }
        when {
            command == null -> Unit
            secure.hasPermission() -> applicationContext.toastUnless(commands.run(command), R.string.switch_failed)
            else -> startActivity(appIntent())
        }
        finish()
    }
}
