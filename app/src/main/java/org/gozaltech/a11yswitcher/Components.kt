package org.gozaltech.a11yswitcher

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import org.gozaltech.a11yswitcher.ui.MainActivity

inline fun <reified T : Any> Context.intentFor(): Intent = Intent(this, T::class.java)

inline fun <reified T : Any> Context.componentOf(): ComponentName = ComponentName(this, T::class.java)

fun Context.appIntent(): Intent =
    Intent
        .makeMainActivity(componentOf<MainActivity>())
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

fun Context.openAppIntent(): PendingIntent =
    PendingIntent.getActivity(this, 0, appIntent(), PendingIntent.FLAG_IMMUTABLE)
