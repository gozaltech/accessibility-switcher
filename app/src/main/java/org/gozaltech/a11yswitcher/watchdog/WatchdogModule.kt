package org.gozaltech.a11yswitcher.watchdog

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.gozaltech.a11yswitcher.a11y.SwitchWatcher

@Module
@InstallIn(SingletonComponent::class)
interface WatchdogModule {
    @Binds
    fun watcher(watchdog: Watchdog): SwitchWatcher
}
