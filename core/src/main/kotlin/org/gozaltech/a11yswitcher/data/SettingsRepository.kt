package org.gozaltech.a11yswitcher.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.builtins.serializer
import org.gozaltech.a11yswitcher.di.ApplicationScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
public class SettingsRepository
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
    ) {
        private val stores = PersistedState.Factory(context, scope, LEGACY_PREFERENCES)

        public val settings: PersistedState<SwitcherSettings> =
            stores.create(
                "settings",
                SwitcherSettings.serializer(),
                SwitcherSettings(),
            )

        public val state: PersistedState<SwitchState> = stores.create("state", SwitchState.serializer(), SwitchState())

        private val shortcut = stores.create("shortcut_key", String.serializer(), "") { it }

        public val shortcutKey: String
            get() {
                if (shortcut.value.isEmpty()) shortcut.update { it.ifEmpty { Tokens.generate() } }
                return shortcut.value
            }

        private companion object {
            const val LEGACY_PREFERENCES = "switcher"
        }
    }
