package org.gozaltech.a11yswitcher.adb

import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.DataInputStream
import java.io.IOException
import java.io.OutputStream

public sealed interface ConnectResult {
    public class Connected(
        public val connection: AdbConnection,
    ) : ConnectResult

    public class Failed(
        public val cause: IOException,
    ) : ConnectResult
}

public class AdbConnection private constructor(
    private val channel: AdbTlsChannel,
) : Closeable {
    private val input = DataInputStream(channel.input.buffered())
    private val output: OutputStream = channel.output
    private var nextLocalId = 1

    public fun shell(command: String): String {
        val localId = nextLocalId++
        AdbMessage(AdbMessage.OPEN, localId, 0, "shell:$command\u0000".encodeToByteArray()).writeTo(output)
        val result = ByteArrayOutputStream()
        while (true) {
            val message = AdbMessage.readFrom(input)
            if (message.arg1 != localId) continue
            val remoteId = message.arg0
            when (message.command) {
                AdbMessage.WRTE -> {
                    result.write(message.payload)
                    AdbMessage(AdbMessage.OKAY, localId, remoteId).writeTo(output)
                }

                AdbMessage.CLSE -> {
                    AdbMessage(AdbMessage.CLSE, localId, remoteId).writeTo(output)
                    return result.toString(Charsets.UTF_8.name())
                }
            }
        }
    }

    override fun close(): Unit = channel.close()

    public companion object {
        private val HOST_BANNER = "host::\u0000".encodeToByteArray()

        public fun connect(
            tls: AdbTls,
            host: String,
            port: Port,
        ): ConnectResult =
            try {
                ConnectResult.Connected(open(tls, host, port))
            } catch (e: IOException) {
                ConnectResult.Failed(e)
            }

        private fun open(
            tls: AdbTls,
            host: String,
            port: Port,
        ): AdbConnection {
            val plain = AdbTls.plainSocket(host, port)
            try {
                AdbMessage(AdbMessage.CNXN, AdbMessage.VERSION, AdbMessage.MAX_PAYLOAD, HOST_BANNER)
                    .writeTo(plain.outputStream)
                expect(DataInputStream(plain.inputStream), AdbMessage.STLS)
                AdbMessage(AdbMessage.STLS, AdbMessage.STLS_VERSION, 0).writeTo(plain.outputStream)
                return AdbConnection(tls.handshake(plain)).also { expect(it.input, AdbMessage.CNXN) }
            } catch (e: IOException) {
                plain.close()
                throw e
            }
        }

        private fun expect(
            input: DataInputStream,
            command: Int,
        ) {
            val message = AdbMessage.readFrom(input)
            if (message.command != command) throw IOException("Unexpected ADB command ${message.command}")
        }
    }
}
