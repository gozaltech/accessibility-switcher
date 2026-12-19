package org.gozaltech.a11yswitcher.service

import org.gozaltech.a11yswitcher.a11y.A11yService
import org.gozaltech.a11yswitcher.a11y.ScreenReaderKind
import org.gozaltech.a11yswitcher.component
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SwitcherSessionTest {
    private val items: List<SwitcherItem> =
        listOf("a", "b", "c").map { SwitcherItem.Reader(A11yService(component(it), it, ScreenReaderKind.KNOWN)) }

    @Test
    fun `starts after the last used item`() {
        assertEquals("c", SwitcherSession(items, component("b")).current?.label)
        assertEquals("a", SwitcherSession(items, component("c")).current?.label)
        assertEquals("a", SwitcherSession(items, null).current?.label)
    }

    @Test
    fun `reports wrapping in both directions`() {
        val session = SwitcherSession(items, null)
        assertTrue(session.move(-1))
        assertEquals("c", session.current?.label)
        assertTrue(session.move(1))
        assertEquals("a", session.current?.label)
        assertFalse(session.move(1))
        assertEquals("b", session.current?.label)
    }

    @Test
    fun `turn off item is never the starting point`() {
        val withTurnOff = items + SwitcherItem.TurnOff("off")
        assertEquals("a", SwitcherSession(withTurnOff, component("c")).current?.label)
        assertEquals("c", SwitcherSession(withTurnOff, component("b")).current?.label)
        assertEquals("a", SwitcherSession(withTurnOff, null).current?.label)
    }

    @Test
    fun `empty session has no current item`() {
        assertNull(SwitcherSession.EMPTY.current)
    }

    @Test
    fun `reader actions cycle and reset when moving to another item`() {
        val session = SwitcherSession(items, null)
        assertEquals(ReaderAction.START, session.action)
        assertEquals(ReaderAction.FORCE_RESTART, session.moveAction(1))
        assertEquals(ReaderAction.START, session.moveAction(1))
        assertEquals(ReaderAction.FORCE_RESTART, session.moveAction(-1))
        session.move(1)
        assertEquals(ReaderAction.START, session.action)
    }

    @Test
    fun `turn off item has no actions`() {
        val session = SwitcherSession(listOf(SwitcherItem.TurnOff("off")), null)
        assertNull(session.action)
        assertNull(session.moveAction(1))
    }
}
