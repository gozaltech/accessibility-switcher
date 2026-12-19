package org.gozaltech.a11yswitcher.service

import android.view.KeyEvent
import org.gozaltech.a11yswitcher.MainTimer
import kotlin.time.Duration.Companion.milliseconds

class KeyHandler(
    private val onAction: (SwitcherAction) -> Unit,
) {
    private val pressed = mutableSetOf<Int>()
    private var primaryKey: Int? = null
    private var longFired = false
    private var chord = false

    private val longPress =
        MainTimer {
            longFired = true
            primaryKey?.let(LONG_PRESS::get)?.let(onAction)
        }

    fun onKeyEvent(event: KeyEvent): Boolean {
        val handled = event.keyCode in SHORT_PRESS
        if (handled) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> onDown(event)
                KeyEvent.ACTION_UP -> onUp(event.keyCode)
            }
        }
        return handled
    }

    fun reset() {
        longPress.cancel()
        pressed.clear()
        primaryKey = null
        longFired = false
        chord = false
    }

    private fun onDown(event: KeyEvent) {
        if (event.repeatCount > 0 || !pressed.add(event.keyCode)) return
        if (pressed.size > 1) {
            chord = true
            longPress.cancel()
        } else {
            primaryKey = event.keyCode
            longFired = false
            chord = false
            longPress.schedule(HOLD)
        }
    }

    private fun onUp(keyCode: Int) {
        pressed.remove(keyCode)
        if (keyCode == primaryKey) {
            longPress.cancel()
            if (!chord && !longFired) SHORT_PRESS[keyCode]?.let(onAction)
            primaryKey = null
        }
        if (pressed.isEmpty()) chord = false
    }

    private companion object {
        val HOLD = 500.milliseconds
        val SHORT_PRESS =
            mapOf(
                KeyEvent.KEYCODE_VOLUME_UP to SwitcherAction.NEXT,
                KeyEvent.KEYCODE_VOLUME_DOWN to SwitcherAction.ACTIVATE,
            )
        val LONG_PRESS =
            mapOf(
                KeyEvent.KEYCODE_VOLUME_UP to SwitcherAction.PREVIOUS,
                KeyEvent.KEYCODE_VOLUME_DOWN to SwitcherAction.CANCEL,
            )
    }
}
