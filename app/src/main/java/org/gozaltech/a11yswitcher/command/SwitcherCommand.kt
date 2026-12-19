package org.gozaltech.a11yswitcher.command

import android.content.ComponentName
import android.content.Intent
import org.gozaltech.a11yswitcher.data.Tokens

sealed class SwitcherCommand(
    val action: String,
) {
    protected open val arguments: Map<String, String> = emptyMap()

    data object Open : SwitcherCommand(ACTION_OPEN)

    data object Cancel : SwitcherCommand(ACTION_CANCEL)

    data class SwitchTo(
        val target: String,
    ) : SwitcherCommand(ACTION_SWITCH_TO) {
        override val arguments: Map<String, String> get() = mapOf(EXTRA_TARGET to target)
    }

    fun intent(
        component: ComponentName,
        token: String,
    ): Intent =
        Intent(action).setComponent(component).apply {
            extras(token).forEach { (key, value) -> putExtra(key, value) }
        }

    fun shellCommand(
        component: ComponentName,
        token: String,
    ): String {
        val base = "am broadcast -n ${component.flattenToShortString()} -a $action"
        return (listOf(base) + extras(token).map { (key, value) -> "--es $key $value" }).joinToString(" ")
    }

    private fun extras(token: String): Map<String, String> =
        if (token.isEmpty()) arguments else arguments + (EXTRA_TOKEN to token)

    companion object {
        private const val PREFIX = "org.gozaltech.a11yswitcher.action."
        const val ACTION_OPEN = PREFIX + "OPEN_SWITCHER"
        const val ACTION_SWITCH_TO = PREFIX + "SWITCH_TO"
        const val ACTION_CANCEL = PREFIX + "CANCEL"
        const val EXTRA_TARGET = "target"
        const val EXTRA_TOKEN = "token"

        fun from(intent: Intent): SwitcherCommand? =
            when (intent.action) {
                ACTION_OPEN -> Open
                ACTION_CANCEL -> Cancel
                ACTION_SWITCH_TO -> intent.getStringExtra(EXTRA_TARGET)?.let(::SwitchTo)
                else -> null
            }

        fun isAuthorized(
            intent: Intent,
            expectedToken: String,
        ): Boolean = Tokens.accepts(expectedToken, intent.getStringExtra(EXTRA_TOKEN))
    }
}
