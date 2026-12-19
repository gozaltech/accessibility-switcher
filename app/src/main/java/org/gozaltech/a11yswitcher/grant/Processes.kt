package org.gozaltech.a11yswitcher.grant

import timber.log.Timber
import java.io.File
import java.io.IOException

fun runProcess(vararg command: String): Int =
    try {
        ProcessBuilder(*command)
            .redirectErrorStream(true)
            .redirectOutput(ProcessBuilder.Redirect.to(File("/dev/null")))
            .start()
            .waitFor()
    } catch (e: IOException) {
        Timber.w(e, "Command failed: %s", command.first())
        Shell.FAILED
    }
