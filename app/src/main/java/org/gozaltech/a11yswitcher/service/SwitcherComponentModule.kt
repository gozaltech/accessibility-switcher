package org.gozaltech.a11yswitcher.service

import android.content.ComponentName
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.gozaltech.a11yswitcher.a11y.SwitcherComponent
import org.gozaltech.a11yswitcher.componentOf

@Module
@InstallIn(SingletonComponent::class)
object SwitcherComponentModule {
    @Provides
    @SwitcherComponent
    fun component(
        @ApplicationContext context: Context,
    ): ComponentName = context.componentOf<SwitcherService>()
}
