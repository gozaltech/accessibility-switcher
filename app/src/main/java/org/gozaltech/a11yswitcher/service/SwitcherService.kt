package org.gozaltech.a11yswitcher.service

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.gozaltech.a11yswitcher.MainTimer
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.a11y.DefaultSelection
import org.gozaltech.a11yswitcher.a11y.SecureSettings
import org.gozaltech.a11yswitcher.a11y.ServiceCatalog
import org.gozaltech.a11yswitcher.a11y.SwitchController
import org.gozaltech.a11yswitcher.a11y.SwitchHistory
import org.gozaltech.a11yswitcher.command.SwitcherTileService
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.feedback.Cue
import org.gozaltech.a11yswitcher.grant.ForceStopper
import javax.inject.Inject

@AndroidEntryPoint
class SwitcherService : AccessibilityService() {
    @Inject lateinit var repo: SettingsRepository

    @Inject lateinit var secure: SecureSettings

    @Inject lateinit var catalog: ServiceCatalog

    @Inject lateinit var defaultSelection: DefaultSelection

    @Inject lateinit var controller: SwitchController

    @Inject lateinit var history: SwitchHistory

    @Inject lateinit var forceStopper: ForceStopper

    private val settings: SwitcherSettings get() = repo.settings.value
    private val keys = KeyHandler(::perform)
    private val idle = MainTimer { perform(SwitcherAction.CANCEL) }
    private val scope = MainScope()
    private lateinit var announcer: Announcer
    private var session = SwitcherSession.EMPTY
    private var accepting = false
    private var touchHintSpoken = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        announcer = Announcer(this) { settings }.also(Announcer::start)
        setTouchExploration(settings.touchMode)
        SwitcherTileService.requestUpdate(this)
        if (secure.hasPermission()) startSession() else announcer.error(R.string.speak_no_permission)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean = accepting && keys.onKeyEvent(event)

    override fun onGesture(gestureEvent: AccessibilityGestureEvent): Boolean =
        accepting && GestureActions.of(gestureEvent.gestureId)?.also(::perform) != null

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (accepting && !touchHintSpoken && event.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_START) {
            touchHintSpoken = true
            announcer.announce(null, getString(R.string.speak_touch_hint), flush = false)
        }
    }

    override fun onInterrupt() = announcer.silence()

    override fun onUnbind(intent: Intent?): Boolean {
        scope.cancel()
        stopAccepting()
        controller.onSwitcherUnbound()
        SwitcherTileService.requestUpdate(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        if (::announcer.isInitialized) announcer.release()
        super.onDestroy()
    }

    private fun startSession() {
        if (Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.S
        ) {
            performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
        }
        defaultSelection.reconcile()
        controller.onSwitcherStarted()
        session = SwitcherSession(switcherItems(), history.lastUsed)
        accepting = true
        val greeting =
            listOfNotNull(
                history.takePendingMessage(),
                getString(R.string.speak_switcher_prefix),
                announcer.describe(session),
            )
        announcer.announce(Cue.START, greeting.joinToString(" "))
        restartIdle()
    }

    private fun perform(action: SwitcherAction) {
        restartIdle()
        val current = session.current
        when {
            action == SwitcherAction.CANCEL -> {
                cancel()
            }

            current == null -> {
                announcer.error(R.string.speak_no_items)
            }

            action == SwitcherAction.ACTIVATE -> {
                start(current)
            }

            action.itemDelta != 0 -> {
                move(action.itemDelta)
            }

            else -> {
                changeAction(action.actionDelta)
            }
        }
    }

    private fun changeAction(delta: Int) {
        val action = session.moveAction(delta)
        if (action == null) {
            announcer.error(R.string.speak_no_actions)
        } else {
            announcer.announce(Cue.CYCLE, getString(action.label))
        }
    }

    private fun start(item: SwitcherItem) =
        when (item) {
            is SwitcherItem.Reader if session.action == ReaderAction.FORCE_RESTART -> forceRestart(item)
            else -> handOver(Cue.ACTIVATE) { controller.activate(item) }
        }

    private fun forceRestart(reader: SwitcherItem.Reader) {
        stopAccepting()
        announcer.announce(null, getString(R.string.speak_force_stopping, reader.label))
        scope.launch {
            if (forceStopper.forceStop(reader.service.component.packageName)) {
                handOver(Cue.ACTIVATE) { controller.activate(reader) }
            } else {
                accepting = true
                restartIdle()
                announcer.announce(Cue.ERROR, getString(R.string.speak_force_stop_failed, reader.label))
            }
        }
    }

    private fun move(delta: Int) {
        val wrapped = session.move(delta)
        announcer.announce(if (wrapped) Cue.WRAP else Cue.CYCLE, announcer.describe(session))
    }

    private fun cancel() {
        if (history.hasPrevious()) {
            handOver(Cue.CANCEL, controller::restorePrevious)
        } else {
            announcer.error(R.string.speak_nothing_to_restore)
        }
    }

    private fun handOver(
        cue: Cue,
        switch: () -> Boolean,
    ) {
        stopAccepting()
        announcer.signal(cue)
        if (!switch()) {
            accepting = true
            announcer.error(R.string.switch_failed)
        }
    }

    private fun switcherItems(): List<SwitcherItem> {
        val readers = catalog.installedIn(settings.selected).map(SwitcherItem::Reader)
        val turnOff = SwitcherItem.TurnOff(getString(R.string.switcher_turn_off))
        return if (settings.offerTurnOff && readers.isNotEmpty()) readers + turnOff else readers
    }

    private fun restartIdle() {
        idle.cancel()
        settings.idleTimeout?.let(idle::schedule)
    }

    private fun stopAccepting() {
        accepting = false
        keys.reset()
        idle.cancel()
    }
}
