package org.gozaltech.a11yswitcher.service

import android.os.Looper
import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
class KeyHandlerTest {
    private val actions = mutableListOf<SwitcherAction>()
    private val keys = KeyHandler { actions += it }

    private fun down(
        code: Int,
        repeat: Int = 0,
    ) = keys.onKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_DOWN, code, repeat))

    private fun up(code: Int) = keys.onKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))

    private fun hold() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(600))

    private fun press(code: Int) {
        down(code)
        up(code)
    }

    private fun longPress(code: Int) {
        down(code)
        hold()
        down(code, repeat = 1)
        up(code)
    }

    @Test
    fun `short presses move and activate`() {
        press(KeyEvent.KEYCODE_VOLUME_UP)
        press(KeyEvent.KEYCODE_VOLUME_DOWN)
        assertEquals(listOf(SwitcherAction.NEXT, SwitcherAction.ACTIVATE), actions)
    }

    @Test
    fun `long presses go back and cancel`() {
        longPress(KeyEvent.KEYCODE_VOLUME_UP)
        longPress(KeyEvent.KEYCODE_VOLUME_DOWN)
        assertEquals(listOf(SwitcherAction.PREVIOUS, SwitcherAction.CANCEL), actions)
    }

    @Test
    fun `holding both keys does nothing`() {
        down(KeyEvent.KEYCODE_VOLUME_UP)
        down(KeyEvent.KEYCODE_VOLUME_DOWN)
        hold()
        up(KeyEvent.KEYCODE_VOLUME_UP)
        up(KeyEvent.KEYCODE_VOLUME_DOWN)
        assertEquals(emptyList<SwitcherAction>(), actions)
    }

    @Test
    fun `other keys are not consumed`() {
        assertFalse(down(KeyEvent.KEYCODE_HEADSETHOOK))
        assertEquals(emptyList<SwitcherAction>(), actions)
    }

    @Test
    fun `reset drops a pending long press`() {
        down(KeyEvent.KEYCODE_VOLUME_UP)
        keys.reset()
        hold()
        assertEquals(emptyList<SwitcherAction>(), actions)
    }
}
