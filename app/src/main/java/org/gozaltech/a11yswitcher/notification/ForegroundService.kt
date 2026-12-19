package org.gozaltech.a11yswitcher.notification

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import org.gozaltech.a11yswitcher.intentFor
import timber.log.Timber

open class ForegroundService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    protected fun startSpecialForeground(
        id: Int,
        notification: Notification,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(id, notification)
        }
    }
}

inline fun <reified S : ForegroundService> Context.startForegroundSafely(configure: Intent.() -> Unit = {}) {
    try {
        startForegroundService(intentFor<S>().apply(configure))
    } catch (e: IllegalStateException) {
        Timber.w(e, "Foreground service not allowed here")
    }
}

inline fun <reified S : ForegroundService> Context.stopService(): Boolean = stopService(intentFor<S>())
