package org.gozaltech.a11yswitcher.adb

import java.io.DataInputStream
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class AdbMessage(
    val command: Int,
    val arg0: Int,
    val arg1: Int,
    val payload: ByteArray = ByteArray(0),
) {
    fun encode(): ByteArray =
        ByteBuffer
            .allocate(HEADER_SIZE + payload.size)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(command)
            .putInt(arg0)
            .putInt(arg1)
            .putInt(payload.size)
            .putInt(payload.sumOf { it.toInt() and BYTE_MASK })
            .putInt(command.inv())
            .put(payload)
            .array()

    fun writeTo(output: OutputStream) {
        output.write(encode())
        output.flush()
    }

    companion object {
        const val CNXN = 0x4e584e43
        const val STLS = 0x534c5453
        const val OPEN = 0x4e45504f
        const val OKAY = 0x59414b4f
        const val WRTE = 0x45545257
        const val CLSE = 0x45534c43
        const val VERSION = 0x01000001
        const val STLS_VERSION = 0x01000000
        const val MAX_PAYLOAD = 1024 * 1024
        private const val HEADER_SIZE = 24
        private const val BYTE_MASK = 0xff

        fun readFrom(input: DataInputStream): AdbMessage {
            val header =
                ByteBuffer.wrap(ByteArray(HEADER_SIZE).also(input::readFully)).order(ByteOrder.LITTLE_ENDIAN)
            val command = header.int
            val arg0 = header.int
            val arg1 = header.int
            val length = header.int
            header.int
            if (header.int != command.inv() || length !in 0..MAX_PAYLOAD) throw IOException("Malformed ADB message")
            return AdbMessage(command, arg0, arg1, ByteArray(length).also(input::readFully))
        }
    }
}
