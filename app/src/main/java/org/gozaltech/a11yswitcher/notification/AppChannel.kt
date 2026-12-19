package org.gozaltech.a11yswitcher.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

enum class AppChannel(
    val id: String,
    @field:StringRes val title: Int,
    val importance: Int,
) {
    WATCHDOG("watchdog", R.string.channel_watchdog, NotificationManager.IMPORTANCE_MIN),
    PAIRING("pairing", R.string.channel_pairing, NotificationManager.IMPORTANCE_HIGH),
    ;

    fun builder(context: Context): Notification.Builder =
        Notification.Builder(context, id).setSmallIcon(R.drawable.ic_switch).setOngoing(true)

    companion object {
        fun createAll(context: Context) {
            val channels = entries.map { NotificationChannel(it.id, context.getString(it.title), it.importance) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannels(channels)
        }
    }
}
