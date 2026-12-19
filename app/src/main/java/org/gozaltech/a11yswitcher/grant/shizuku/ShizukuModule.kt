package org.gozaltech.a11yswitcher.grant.shizuku

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap
import org.gozaltech.a11yswitcher.grant.GrantMethod
import org.gozaltech.a11yswitcher.grant.GrantMethodKey
import org.gozaltech.a11yswitcher.grant.ShellConnector

@Module
@InstallIn(SingletonComponent::class)
interface ShizukuModule {
    @Binds
    @IntoMap
    @GrantMethodKey(GrantMethod.SHIZUKU)
    fun shizuku(connector: ShizukuConnector): ShellConnector
}
