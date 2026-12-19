package org.gozaltech.a11yswitcher.grant.adb

import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.adb.AdbConnection
import org.gozaltech.a11yswitcher.adb.AdbKeys
import org.gozaltech.a11yswitcher.adb.AdbPairing
import org.gozaltech.a11yswitcher.adb.AdbTls
import org.gozaltech.a11yswitcher.adb.ConnectResult
import org.gozaltech.a11yswitcher.adb.PairingCode
import org.gozaltech.a11yswitcher.adb.PairingResult
import org.gozaltech.a11yswitcher.adb.Port
import org.gozaltech.a11yswitcher.grant.ShellResult
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalAdb
    @Inject
    constructor(
        private val keys: AdbKeys,
    ) {
        private val tls by lazy { AdbTls(keys.identity) }

        fun pair(
            port: Port,
            code: PairingCode,
        ): PairingResult = AdbPairing(tls, NAME).pair(LOCALHOST, port, code)

        fun connect(port: Port): ShellResult =
            when (val result = AdbConnection.connect(tls, LOCALHOST, port)) {
                is ConnectResult.Connected -> {
                    ShellResult.Connected(AdbShell(result.connection))
                }

                is ConnectResult.Failed -> {
                    Timber.w(result.cause, "Wireless debugging connect failed")
                    ShellResult.Failed(R.string.connect_failed)
                }
            }

        private companion object {
            const val LOCALHOST = "127.0.0.1"
            const val NAME = "AccessibilitySwitcher"
        }
    }
