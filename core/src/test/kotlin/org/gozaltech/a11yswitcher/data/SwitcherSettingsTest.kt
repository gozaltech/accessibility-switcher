package org.gozaltech.a11yswitcher.data

import org.gozaltech.a11yswitcher.component
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Duration.Companion.seconds

@RunWith(RobolectricTestRunner::class)
class SwitcherSettingsTest {
    private val talkback = component("talkback")
    private val jieshuo = component("jieshuo")
    private val spiel = component("spiel")

    @Test
    fun `first reconcile selects all readers in order`() {
        val settings = SwitcherSettings().withScreenReaders(listOf(talkback, jieshuo))
        assertEquals(listOf(talkback, jieshuo), settings.selected)
        assertTrue(settings.defaultsApplied)
    }

    @Test
    fun `later reconcile appends new readers but respects removals`() {
        val settings =
            SwitcherSettings()
                .withScreenReaders(listOf(talkback))
                .withSelection(talkback, false)
                .withScreenReaders(listOf(talkback, jieshuo))
        assertEquals(listOf(jieshuo), settings.selected)
    }

    @Test
    fun `selecting again clears the removal`() {
        val settings = SwitcherSettings().withSelection(talkback, false).withSelection(talkback, true)
        assertEquals(listOf(talkback), settings.selected)
        assertTrue(settings.userRemoved.isEmpty())
    }

    @Test
    fun `moving reorders within bounds`() {
        val settings = SwitcherSettings(selected = listOf(talkback, jieshuo, spiel))
        assertEquals(listOf(jieshuo, talkback, spiel), settings.moved(jieshuo, -1).selected)
        assertEquals(listOf(talkback, spiel, jieshuo), settings.moved(jieshuo, 1).selected)
        assertSame(settings, settings.moved(talkback, -1))
        assertSame(settings, settings.moved(component("missing"), 1))
    }

    @Test
    fun `idle timeout is only set when enabled`() {
        assertEquals(null, SwitcherSettings(idleTimeoutSeconds = 20).idleTimeout)
        assertEquals(20.seconds, SwitcherSettings(idleTimeoutEnabled = true, idleTimeoutSeconds = 20).idleTimeout)
    }
}
