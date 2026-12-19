package org.gozaltech.a11yswitcher.command

import android.content.ComponentName
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwitcherCommandTest {
    private val receiver = ComponentName("org.gozaltech.a11yswitcher", "org.gozaltech.a11yswitcher.command.ApiReceiver")

    @Test
    fun `intents round trip`() {
        listOf(SwitcherCommand.Open, SwitcherCommand.Cancel, SwitcherCommand.SwitchTo("com.example")).forEach {
            assertEquals(it, SwitcherCommand.from(it.intent(receiver, "")))
        }
    }

    @Test
    fun `switch without target and unknown actions are ignored`() {
        assertNull(SwitcherCommand.from(Intent(SwitcherCommand.ACTION_SWITCH_TO)))
        assertNull(SwitcherCommand.from(Intent("other")))
    }

    @Test
    fun `token is checked only when set`() {
        val intent = SwitcherCommand.Open.intent(receiver, "abc")
        assertTrue(SwitcherCommand.isAuthorized(intent, "abc"))
        assertTrue(SwitcherCommand.isAuthorized(SwitcherCommand.Open.intent(receiver, ""), ""))
        assertFalse(SwitcherCommand.isAuthorized(SwitcherCommand.Open.intent(receiver, ""), "abc"))
    }

    @Test
    fun `shell command includes extras`() {
        assertEquals(
            "am broadcast -n org.gozaltech.a11yswitcher/.command.ApiReceiver " +
                "-a org.gozaltech.a11yswitcher.action.SWITCH_TO --es target com.example --es token abc",
            SwitcherCommand.SwitchTo("com.example").shellCommand(receiver, "abc"),
        )
        assertEquals(
            "am broadcast -n org.gozaltech.a11yswitcher/.command.ApiReceiver " +
                "-a org.gozaltech.a11yswitcher.action.CANCEL",
            SwitcherCommand.Cancel.shellCommand(receiver, ""),
        )
    }
}
