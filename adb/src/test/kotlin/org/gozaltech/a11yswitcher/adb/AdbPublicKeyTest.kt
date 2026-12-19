package org.gozaltech.a11yswitcher.adb

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPublicKey
import java.util.Base64

class AdbPublicKeyTest {
    private val key =
        KeyPairGenerator
            .getInstance("RSA")
            .apply {
                initialize(2048)
            }.generateKeyPair()
            .public as RSAPublicKey
    private val encoded = ByteBuffer.wrap(AdbPublicKey.encode(key)).order(ByteOrder.LITTLE_ENDIAN)

    @Test
    fun `encodes the AOSP android_pubkey layout`() {
        assertEquals(AdbPublicKey.ENCODED_SIZE, encoded.capacity())
        assertEquals(AdbPublicKey.MODULUS_BYTES / Int.SIZE_BYTES, encoded.getInt(0))
        assertEquals(key.modulus, littleEndian(MODULUS_OFFSET))
        assertEquals(key.publicExponent.toInt(), encoded.getInt(EXPONENT_OFFSET))
    }

    @Test
    fun `n0inv is the negated inverse of the lowest modulus word`() {
        val word = BigInteger.ONE.shiftLeft(Int.SIZE_BITS)
        val n0inv = BigInteger.valueOf(encoded.getInt(Int.SIZE_BYTES).toLong() and 0xffffffffL)
        assertEquals(word - BigInteger.ONE, key.modulus.multiply(n0inv).mod(word))
    }

    @Test
    fun `rr is R squared modulo n`() {
        val r = BigInteger.ONE.shiftLeft(AdbPublicKey.MODULUS_BYTES * Byte.SIZE_BITS)
        assertEquals(r.multiply(r).mod(key.modulus), littleEndian(MODULUS_OFFSET + AdbPublicKey.MODULUS_BYTES))
    }

    @Test
    fun `named key is base64, a space, the name and a terminator`() {
        val text = AdbPublicKey.withName(key, "Name").decodeToString()
        assertTrue(text.endsWith(" Name\u0000"))
        assertArrayEquals(AdbPublicKey.encode(key), Base64.getDecoder().decode(text.substringBefore(' ')))
    }

    private fun littleEndian(offset: Int): BigInteger =
        BigInteger(
            1,
            ByteArray(AdbPublicKey.MODULUS_BYTES) {
                encoded.get(offset + it)
            }.reversedArray(),
        )

    private companion object {
        const val MODULUS_OFFSET = 8
        const val EXPONENT_OFFSET = MODULUS_OFFSET + 2 * AdbPublicKey.MODULUS_BYTES
    }
}
