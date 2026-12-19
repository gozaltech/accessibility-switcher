package org.gozaltech.a11yswitcher.grant

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import org.gozaltech.a11yswitcher.grant.adb.AdbConnector

@Module
@InstallIn(SingletonComponent::class)
interface GrantModule {
    @Binds
    @IntoMap
    @GrantMethodKey(GrantMethod.ROOT)
    fun root(connector: RootConnector): ShellConnector

    @Binds
    @IntoMap
    @GrantMethodKey(GrantMethod.WIRELESS)
    fun wireless(connector: AdbConnector): ShellConnector
}
