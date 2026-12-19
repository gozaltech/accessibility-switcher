package org.gozaltech.a11yswitcher.adb

import org.bouncycastle.tls.TlsClientProtocol
import java.io.Closeable
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket

internal class AdbTlsChannel(
    private val socket: Socket,
    private val protocol: TlsClientProtocol,
    val keyingMaterial: ByteArray?,
) : Closeable {
    val input: InputStream get() = protocol.inputStream
    val output: OutputStream get() = protocol.outputStream

    override fun close() {
        protocol.close()
        socket.close()
    }
}
