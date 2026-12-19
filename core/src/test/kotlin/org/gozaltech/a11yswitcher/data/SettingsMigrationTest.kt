package org.gozaltech.a11yswitcher.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.gozaltech.a11yswitcher.component
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SettingsMigrationTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val legacy = context.getSharedPreferences("switcher", Context.MODE_PRIVATE)

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun `legacy preferences move into data store`() {
        legacy.edit(commit = true) {
            putString("settings", """{"selected":["test.talkback/test.talkback.Service"],"apiEnabled":true}""")
            putString("state", """{"expectingDisable":true}""")
            putString("shortcut_key", "legacy-key")
        }

        val repo = SettingsRepository(context, scope)

        assertEquals(listOf(component("talkback")), repo.settings.value.selected)
        assertTrue(repo.settings.value.apiEnabled)
        assertTrue(repo.state.value.expectingDisable)
        assertEquals("legacy-key", repo.shortcutKey)
        assertFalse(legacy.contains("settings") || legacy.contains("state") || legacy.contains("shortcut_key"))
    }

    @Test
    fun `fresh install generates a shortcut key once`() {
        val repo = SettingsRepository(context, scope)
        val key = repo.shortcutKey
        assertTrue(key.isNotEmpty())
        assertEquals(key, repo.shortcutKey)
        assertEquals(SwitcherSettings(), repo.settings.value)
    }
}
