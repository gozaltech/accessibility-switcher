package org.gozaltech.a11yswitcher.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo

private const val TOUCH_FLAGS =
    AccessibilityServiceInfo.FLAG_REQUEST_TOUCH_EXPLORATION_MODE or
        AccessibilityServiceInfo.FLAG_SERVICE_HANDLES_DOUBLE_TAP or
        AccessibilityServiceInfo.FLAG_REQUEST_MULTI_FINGER_GESTURES

fun AccessibilityService.setTouchExploration(enabled: Boolean) {
    val info = serviceInfo ?: return
    info.flags = if (enabled) info.flags or TOUCH_FLAGS else info.flags and TOUCH_FLAGS.inv()
    serviceInfo = info
}
