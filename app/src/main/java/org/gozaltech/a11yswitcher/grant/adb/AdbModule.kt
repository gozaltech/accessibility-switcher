package org.gozaltech.a11yswitcher.grant.adb

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.gozaltech.a11yswitcher.adb.AdbKeys
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AdbModule {
    @Provides
    @Singleton
    fun keys(
        @ApplicationContext context: Context,
    ): AdbKeys = AdbKeys(context.filesDir)
}
