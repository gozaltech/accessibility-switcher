package org.gozaltech.a11yswitcher.a11y

import android.Manifest
import android.content.ComponentName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.gozaltech.a11yswitcher.component
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SwitchControllerTest {
    private val app = RuntimeEnvironment.getApplication()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val self = component("switcher")
    private val secure = SecureSettings(app)
    private val repo = SettingsRepository(app, scope)
    private val history = SwitchHistory(repo)
    private val controller = SwitchController(secure, repo, history, {}, self)
    private val talkback = component("talkback")
    private val jieshuo = component("jieshuo")
    private val tasker = component("tasker")

    private var enabled: List<ComponentName>
        get() = secure.enabledServices()
        set(value) {
            secure.setEnabledServices(value)
        }

    @After
    fun tearDown() = scope.cancel()

    @Before
    fun setUp() {
        shadowOf(app).grantPermissions(Manifest.permission.WRITE_SECURE_SETTINGS)
        repo.settings.update { it.copy(selected = listOf(talkback, jieshuo), defaultsApplied = true) }
    }

    @Test
    fun `starting the switcher turns off selected readers only`() {
        enabled = listOf(tasker, talkback, self)
        controller.onSwitcherStarted()
        assertEquals(listOf(tasker, self), enabled)
        assertEquals(listOf(talkback), history.previous)
    }

    @Test
    fun `activating hands over to the target`() {
        enabled = listOf(tasker, self)
        assertTrue(controller.activate(listOf(jieshuo)))
        assertEquals(listOf(tasker, jieshuo), enabled)
        assertEquals(jieshuo, history.lastUsed)
    }

    @Test
    fun `expected unbind does not restore`() {
        enabled = listOf(talkback, self)
        controller.onSwitcherStarted()
        controller.activate(listOf(jieshuo))
        controller.onSwitcherUnbound()
        assertEquals(listOf(jieshuo), enabled)
    }

    @Test
    fun `unexpected disable restores the previous reader`() {
        enabled = listOf(tasker, talkback, self)
        controller.onSwitcherStarted()
        enabled = listOf(tasker)
        controller.onSwitcherUnbound()
        assertEquals(listOf(tasker, talkback), enabled)
    }

    @Test
    fun `direct switch remembers the running reader`() {
        enabled = listOf(talkback)
        assertTrue(controller.switchTo(jieshuo))
        assertEquals(listOf(jieshuo), enabled)
        assertEquals(listOf(talkback), history.previous)
    }

    @Test
    fun `cancel needs an open switcher`() {
        enabled = listOf(talkback)
        assertFalse(controller.cancel())
    }

    @Test
    fun `cancel restores the previous reader`() {
        enabled = listOf(talkback, self)
        controller.onSwitcherStarted()
        assertTrue(controller.cancel())
        assertEquals(listOf(talkback), enabled)
    }

    @Test
    fun `turning off leaves no selected reader and is not undone`() {
        enabled = listOf(tasker, talkback, self)
        controller.onSwitcherStarted()
        assertTrue(controller.turnOff())
        controller.onSwitcherUnbound()
        assertEquals(listOf(tasker), enabled)
    }
}
