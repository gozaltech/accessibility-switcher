package org.gozaltech.a11yswitcher.adb

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

class AdbMessageTest {
    @Test
    fun `header follows the ADB wire format`() {
        val payload = "host::\u0000".encodeToByteArray()
        val header =
            ByteBuffer
                .wrap(AdbMessage(AdbMessage.CNXN, AdbMessage.VERSION, AdbMessage.MAX_PAYLOAD, payload).encode())
                .order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(AdbMessage.CNXN, header.int)
        assertEquals(AdbMessage.VERSION, header.int)
        assertEquals(AdbMessage.MAX_PAYLOAD, header.int)
        assertEquals(payload.size, header.int)
        assertEquals(payload.sumOf { it.toInt() and 0xff }, header.int)
        assertEquals(AdbMessage.CNXN.inv(), header.int)
    }

    @Test
    fun `messages survive a round trip`() {
        val sent = AdbMessage(AdbMessage.WRTE, 7, 3, byteArrayOf(1, 2, 3))
        val received = AdbMessage.readFrom(DataInputStream(ByteArrayInputStream(sent.encode())))
        assertEquals(sent.command, received.command)
        assertEquals(sent.arg0, received.arg0)
        assertEquals(sent.arg1, received.arg1)
        assertArrayEquals(sent.payload, received.payload)
    }

    @Test(expected = IOException::class)
    fun `corrupted magic is rejected`() {
        val bytes = AdbMessage(AdbMessage.OKAY, 1, 2).encode()
        bytes[bytes.size - 1] = 0
        AdbMessage.readFrom(DataInputStream(ByteArrayInputStream(bytes)))
    }
}
