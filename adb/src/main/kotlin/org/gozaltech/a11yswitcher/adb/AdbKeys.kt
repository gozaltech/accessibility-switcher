package org.gozaltech.a11yswitcher.adb

import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

public data class AdbIdentity(
    public val privateKey: PrivateKey,
    public val certificate: Certificate,
)

public class AdbKeys(
    directory: File,
) {
    private val keyFile = File(directory, "adb.key")
    private val certificateFile = File(directory, "adb.crt")

    public val identity: AdbIdentity by lazy { load() ?: create() }

    private fun load(): AdbIdentity? =
        if (keyFile.exists() && certificateFile.exists()) {
            AdbIdentity(
                privateKey =
                    KeyFactory
                        .getInstance(
                            ALGORITHM,
                        ).generatePrivate(PKCS8EncodedKeySpec(keyFile.readBytes())),
                certificate =
                    certificateFile.inputStream().use {
                        CertificateFactory.getInstance(CERTIFICATE_TYPE).generateCertificate(it)
                    },
            )
        } else {
            null
        }

    private fun create(): AdbIdentity {
        val pair = KeyPairGenerator.getInstance(ALGORITHM).apply { initialize(KEY_BITS) }.generateKeyPair()
        val name = X500Name("CN=$COMMON_NAME")
        val now = Clock.System.now()
        val holder =
            JcaX509v3CertificateBuilder(
                name,
                BigInteger.valueOf(now.toEpochMilliseconds()),
                Date(now.toEpochMilliseconds()),
                Date((now + VALIDITY).toEpochMilliseconds()),
                name,
                pair.public,
            ).build(JcaContentSignerBuilder(SIGNATURE).build(pair.private))
        val certificate = JcaX509CertificateConverter().getCertificate(holder)
        keyFile.writeBytes(pair.private.encoded)
        certificateFile.writeBytes(certificate.encoded)
        return AdbIdentity(pair.private, certificate)
    }

    private companion object {
        const val ALGORITHM = "RSA"
        const val CERTIFICATE_TYPE = "X.509"
        const val SIGNATURE = "SHA256withRSA"
        const val COMMON_NAME = "AccessibilitySwitcher"
        const val KEY_BITS = 2048
        val VALIDITY = (30 * 365).days
    }
}
