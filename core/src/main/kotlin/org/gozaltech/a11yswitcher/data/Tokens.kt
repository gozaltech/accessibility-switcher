package org.gozaltech.a11yswitcher.data

import java.security.MessageDigest
import kotlin.uuid.Uuid

public object Tokens {
    public fun generate(): String = Uuid.random().toHexString()

    public fun accepts(
        expected: String,
        provided: String?,
    ): Boolean = expected.isEmpty() || MessageDigest.isEqual(expected.toByteArray(), provided.orEmpty().toByteArray())
}
