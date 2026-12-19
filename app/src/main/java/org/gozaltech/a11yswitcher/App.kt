package org.gozaltech.a11yswitcher

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.gozaltech.a11yswitcher.notification.AppChannel

@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        plantDebugLogging()
        AppChannel.createAll(this)
    }
}
