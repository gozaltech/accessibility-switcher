package org.gozaltech.a11yswitcher.grant.adb

import org.gozaltech.a11yswitcher.adb.AdbConnection
import org.gozaltech.a11yswitcher.grant.Shell
import timber.log.Timber
import java.io.IOException

class AdbShell(
    private val connection: AdbConnection,
) : Shell {
    override fun run(command: String): Int =
        try {
            connection
                .shell("$command; echo $EXIT_MARKER\$?")
                .substringAfterLast(EXIT_MARKER, "")
                .trim()
                .toIntOrNull() ?: Shell.FAILED
        } catch (e: IOException) {
            Timber.w(e, "ADB command failed")
            Shell.FAILED
        }

    override fun close() = connection.close()

    private companion object {
        const val EXIT_MARKER = "A11Y_SWITCHER_EXIT:"
    }
}
