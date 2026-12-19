package org.gozaltech.a11yswitcher.grant

import dagger.MapKey

@MapKey
annotation class GrantMethodKey(
    val value: GrantMethod,
)
