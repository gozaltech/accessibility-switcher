package org.gozaltech.a11yswitcher.service

import android.accessibilityservice.AccessibilityService

enum class SwitcherAction(
    val itemDelta: Int = 0,
    val actionDelta: Int = 0,
) {
    NEXT(itemDelta = 1),
    PREVIOUS(itemDelta = -1),
    NEXT_ACTION(actionDelta = 1),
    PREVIOUS_ACTION(actionDelta = -1),
    ACTIVATE,
    CANCEL,
}

object GestureActions {
    private val actions =
        mapOf(
            AccessibilityService.GESTURE_SWIPE_RIGHT to SwitcherAction.NEXT,
            AccessibilityService.GESTURE_SWIPE_LEFT to SwitcherAction.PREVIOUS,
            AccessibilityService.GESTURE_SWIPE_DOWN to SwitcherAction.NEXT_ACTION,
            AccessibilityService.GESTURE_SWIPE_UP to SwitcherAction.PREVIOUS_ACTION,
            AccessibilityService.GESTURE_DOUBLE_TAP to SwitcherAction.ACTIVATE,
            AccessibilityService.GESTURE_SWIPE_DOWN_AND_UP to SwitcherAction.CANCEL,
            AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP to SwitcherAction.CANCEL,
        )

    fun of(gestureId: Int): SwitcherAction? = actions[gestureId]
}
