package org.gozaltech.a11yswitcher.grant

import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.inject.Inject

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class GrantCommandsTest {
    @get:Rule
    val hilt = HiltAndroidRule(this)

    @Inject lateinit var commands: GrantCommands

    @Before
    fun setUp() = hilt.inject()

    @Test
    fun `permission command grants write secure settings`() {
        assertEquals(
            listOf("pm grant org.gozaltech.a11yswitcher android.permission.WRITE_SECURE_SETTINGS"),
            commands.of(GrantTask.SECURE_SETTINGS),
        )
    }

    @Test
    fun `shortcut command quotes values`() {
        assertEquals(
            "settings put secure accessibility_shortcut_target_service " +
                "'org.gozaltech.a11yswitcher/org.gozaltech.a11yswitcher.service.SwitcherService'",
            commands.of(GrantTask.VOLUME_SHORTCUT).first(),
        )
    }

    @Test
    fun `adb form joins commands in one shell call`() {
        assertEquals("adb shell \"a; b\"", GrantCommands.viaAdb(listOf("a", "b")))
    }
}
