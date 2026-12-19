package org.gozaltech.a11yswitcher.adb

import org.bouncycastle.crypto.util.PrivateKeyFactory
import org.bouncycastle.tls.Certificate
import org.bouncycastle.tls.CertificateEntry
import org.bouncycastle.tls.CertificateRequest
import org.bouncycastle.tls.DefaultTlsClient
import org.bouncycastle.tls.ProtocolVersion
import org.bouncycastle.tls.SignatureAndHashAlgorithm
import org.bouncycastle.tls.TlsAuthentication
import org.bouncycastle.tls.TlsClientProtocol
import org.bouncycastle.tls.TlsCredentials
import org.bouncycastle.tls.TlsServerCertificate
import org.bouncycastle.tls.crypto.TlsCryptoParameters
import org.bouncycastle.tls.crypto.impl.bc.BcDefaultTlsCredentialedSigner
import org.bouncycastle.tls.crypto.impl.bc.BcTlsCrypto
import java.net.InetSocketAddress
import java.net.Socket
import java.security.SecureRandom
import kotlin.time.Duration.Companion.seconds

public class AdbTls(
    internal val identity: AdbIdentity,
) {
    private val bcCrypto = BcTlsCrypto(SecureRandom())
    private val privateKey = PrivateKeyFactory.createKey(identity.privateKey.encoded)
    private val certificate = bcCrypto.createCertificate(identity.certificate.encoded)

    internal fun open(
        host: String,
        port: Port,
        keying: KeyingRequest,
    ): AdbTlsChannel = handshake(plainSocket(host, port), keying)

    internal fun handshake(
        socket: Socket,
        keying: KeyingRequest? = null,
    ): AdbTlsChannel {
        val protocol = TlsClientProtocol(socket.inputStream, socket.outputStream)
        val client = Client(keying)
        protocol.connect(client)
        return AdbTlsChannel(socket, protocol, client.keyingMaterial)
    }

    internal class KeyingRequest(
        val label: String,
        val size: Int,
    )

    private inner class Client(
        private val keying: KeyingRequest?,
    ) : DefaultTlsClient(bcCrypto) {
        var keyingMaterial: ByteArray? = null
            private set

        override fun getSupportedVersions(): Array<ProtocolVersion> = ProtocolVersion.TLSv13.only()

        override fun notifyHandshakeComplete() {
            super.notifyHandshakeComplete()
            keyingMaterial = keying?.let { context.exportKeyingMaterial(it.label, null, it.size) }
        }

        override fun getAuthentication(): TlsAuthentication =
            object : TlsAuthentication {
                override fun notifyServerCertificate(serverCertificate: TlsServerCertificate) = Unit

                override fun getClientCredentials(request: CertificateRequest): TlsCredentials =
                    BcDefaultTlsCredentialedSigner(
                        TlsCryptoParameters(context),
                        bcCrypto,
                        privateKey,
                        Certificate(request.certificateRequestContext, arrayOf(CertificateEntry(certificate, null))),
                        SignatureAndHashAlgorithm.rsa_pss_rsae_sha256,
                    )
            }
    }

    internal companion object {
        val TIMEOUT_MS = 10.seconds.inWholeMilliseconds.toInt()

        fun plainSocket(
            host: String,
            port: Port,
        ): Socket =
            Socket().apply {
                tcpNoDelay = true
                soTimeout = TIMEOUT_MS
                connect(InetSocketAddress(host, port.value), TIMEOUT_MS)
            }
    }
}
