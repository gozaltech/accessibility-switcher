package org.gozaltech.a11yswitcher.adb

import io.github.muntashirakon.crypto.spake2.Spake2Context
import io.github.muntashirakon.crypto.spake2.Spake2Role
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.HKDFBytesGenerator
import org.bouncycastle.crypto.params.HKDFParameters
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.GeneralSecurityException
import java.security.interfaces.RSAPublicKey
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

public sealed interface PairingResult {
    public data object Paired : PairingResult

    public data object WrongCode : PairingResult

    public class Failed(
        public val cause: Exception,
    ) : PairingResult
}

public class AdbPairing(
    private val tls: AdbTls,
    private val name: String,
) {
    public fun pair(
        host: String,
        port: Port,
        code: PairingCode,
    ): PairingResult =
        try {
            tls.open(host, port, AdbTls.KeyingRequest(EXPORTED_KEY_LABEL, EXPORTED_KEY_SIZE)).use { exchange(it, code) }
        } catch (e: IOException) {
            PairingResult.Failed(e)
        } catch (e: GeneralSecurityException) {
            PairingResult.Failed(e)
        } catch (e: IllegalArgumentException) {
            PairingResult.Failed(e)
        }

    private fun exchange(
        channel: AdbTlsChannel,
        code: PairingCode,
    ): PairingResult {
        val input = DataInputStream(channel.input)
        val output = DataOutputStream(channel.output)
        val keyMaterial = channel.keyingMaterial ?: throw IOException("No keying material")
        val spake2 = Spake2Context(Spake2Role.Alice, CLIENT_NAME, SERVER_NAME)
        val cipher =
            try {
                writePacket(output, SPAKE2_MSG, spake2.generateMessage(code.value.encodeToByteArray() + keyMaterial))
                PairingCipher(spake2.processMessage(readPacket(input, SPAKE2_MSG)))
            } finally {
                spake2.destroy()
            }
        writePacket(output, PEER_INFO, cipher.encrypt(peerInfoPacket()))
        return try {
            cipher.decrypt(readPacket(input, PEER_INFO))
            PairingResult.Paired
        } catch (_: EOFException) {
            PairingResult.WrongCode
        } catch (_: AEADBadTagException) {
            PairingResult.WrongCode
        }
    }

    private fun peerInfoPacket(): ByteArray {
        val peerInfo = AdbPublicKey.withName(tls.identity.certificate.publicKey as RSAPublicKey, name)
        require(peerInfo.size < PEER_INFO_SIZE) { "Peer info too large" }
        return ByteBuffer
            .allocate(PEER_INFO_SIZE)
            .put(ADB_RSA_PUB_KEY)
            .put(peerInfo)
            .array()
    }

    private fun writePacket(
        output: DataOutputStream,
        type: Byte,
        payload: ByteArray,
    ) {
        output.writeByte(HEADER_VERSION.toInt())
        output.writeByte(type.toInt())
        output.writeInt(payload.size)
        output.write(payload)
        output.flush()
    }

    private fun readPacket(
        input: DataInputStream,
        type: Byte,
    ): ByteArray {
        val version = input.readByte()
        val actualType = input.readByte()
        val size = input.readInt()
        if (version != HEADER_VERSION || actualType != type || size !in 1..MAX_PAYLOAD_SIZE) {
            throw IOException("Unexpected pairing packet")
        }
        return ByteArray(size).also(input::readFully)
    }

    private class PairingCipher(
        spake2Key: ByteArray,
    ) {
        private val key =
            ByteArray(AES_KEY_SIZE).also { key ->
                HKDFBytesGenerator(SHA256Digest()).apply {
                    init(HKDFParameters(spake2Key, null, HKDF_INFO))
                    generateBytes(key, 0, key.size)
                }
            }
        private var encryptCounter = 0L
        private var decryptCounter = 0L

        fun encrypt(data: ByteArray): ByteArray = run(Cipher.ENCRYPT_MODE, encryptCounter++, data)

        fun decrypt(data: ByteArray): ByteArray = run(Cipher.DECRYPT_MODE, decryptCounter++, data)

        private fun run(
            mode: Int,
            counter: Long,
            data: ByteArray,
        ): ByteArray {
            val iv =
                ByteBuffer
                    .allocate(GCM_IV_SIZE)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .putLong(counter)
                    .array()
            return Cipher.getInstance(TRANSFORMATION).run {
                init(mode, SecretKeySpec(key, AES), GCMParameterSpec(GCM_TAG_BITS, iv))
                doFinal(data)
            }
        }
    }

    private companion object {
        const val EXPORTED_KEY_LABEL = "adb-label\u0000"
        const val EXPORTED_KEY_SIZE = 64
        const val HEADER_VERSION: Byte = 1
        const val SPAKE2_MSG: Byte = 0
        const val PEER_INFO: Byte = 1
        const val ADB_RSA_PUB_KEY: Byte = 0
        const val PEER_INFO_SIZE = 8192
        const val MAX_PAYLOAD_SIZE = 16384
        const val AES_KEY_SIZE = 16
        const val GCM_IV_SIZE = 12
        const val GCM_TAG_BITS = 128
        const val AES = "AES"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        val CLIENT_NAME = "adb pair client\u0000".encodeToByteArray()
        val SERVER_NAME = "adb pair server\u0000".encodeToByteArray()
        val HKDF_INFO = "adb pairing_auth aes-128-gcm key".encodeToByteArray()
    }
}
