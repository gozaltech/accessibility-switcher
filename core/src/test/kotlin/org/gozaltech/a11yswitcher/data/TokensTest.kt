package org.gozaltech.a11yswitcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TokensTest {
    @Test
    fun `generated tokens are random hex`() {
        val token = Tokens.generate()
        assertEquals(32, token.length)
        assertTrue(token.all { it in "0123456789abcdef" })
        assertNotEquals(token, Tokens.generate())
    }

    @Test
    fun `empty expected token accepts anything`() {
        assertTrue(Tokens.accepts("", null))
        assertTrue(Tokens.accepts("", "whatever"))
    }

    @Test
    fun `set token must match exactly`() {
        assertTrue(Tokens.accepts("secret", "secret"))
        assertFalse(Tokens.accepts("secret", "Secret"))
        assertFalse(Tokens.accepts("secret", null))
    }
}
