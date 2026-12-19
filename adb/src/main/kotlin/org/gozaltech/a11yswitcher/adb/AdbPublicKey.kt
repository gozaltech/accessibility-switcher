package org.gozaltech.a11yswitcher.adb

import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.interfaces.RSAPublicKey
import java.util.Base64

internal object AdbPublicKey {
    const val MODULUS_BYTES = 256
    const val ENCODED_SIZE = 524
    private const val MODULUS_WORDS = MODULUS_BYTES / Int.SIZE_BYTES
    private val word = BigInteger.ONE.shiftLeft(Int.SIZE_BITS)

    fun withName(
        key: RSAPublicKey,
        name: String,
    ): ByteArray = "${Base64.getEncoder().encodeToString(encode(key))} $name\u0000".encodeToByteArray()

    fun encode(key: RSAPublicKey): ByteArray {
        val modulus = key.modulus
        require(modulus.bitLength() <= MODULUS_BYTES * Byte.SIZE_BITS) { "Unsupported key size" }
        val r = BigInteger.ONE.shiftLeft(MODULUS_BYTES * Byte.SIZE_BITS)
        return ByteBuffer
            .allocate(ENCODED_SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(MODULUS_WORDS)
            .putInt(
                modulus
                    .mod(word)
                    .modInverse(word)
                    .negate()
                    .mod(word)
                    .toInt(),
            ).put(littleEndian(modulus))
            .put(littleEndian(r.multiply(r).mod(modulus)))
            .putInt(key.publicExponent.toInt())
            .array()
    }

    private fun littleEndian(value: BigInteger): ByteArray =
        ByteArray(MODULUS_BYTES) { index ->
            value.shiftRight(index * Byte.SIZE_BITS).toByte()
        }
}
