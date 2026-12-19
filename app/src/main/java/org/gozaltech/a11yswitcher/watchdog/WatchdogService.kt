package org.gozaltech.a11yswitcher.watchdog

import android.content.Context
import android.content.Intent
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.notification.AppChannel
import org.gozaltech.a11yswitcher.notification.ForegroundService
import org.gozaltech.a11yswitcher.notification.startForegroundSafely

class WatchdogService : ForegroundService() {
    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        val label = intent?.getStringExtra(EXTRA_LABEL).orEmpty()
        val notification =
            AppChannel.WATCHDOG
                .builder(this)
                .setContentTitle(getString(R.string.watchdog_notification, label))
                .build()
        startSpecialForeground(NOTIFICATION_ID, notification)
        return START_NOT_STICKY
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val EXTRA_LABEL = "label"

        fun start(
            context: Context,
            label: String,
        ) = context.startForegroundSafely<WatchdogService> { putExtra(EXTRA_LABEL, label) }
    }
}
