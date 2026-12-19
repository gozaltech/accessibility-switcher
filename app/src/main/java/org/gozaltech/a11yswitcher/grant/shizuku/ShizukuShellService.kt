package org.gozaltech.a11yswitcher.grant.shizuku

import org.gozaltech.a11yswitcher.grant.runProcess
import org.gozaltech.a11yswitcher.plantDebugLogging
import kotlin.system.exitProcess

class ShizukuShellService : IShellService.Stub() {
    init {
        plantDebugLogging()
    }

    override fun run(command: String): Int = runProcess("sh", "-c", command)

    override fun destroy() {
        exitProcess(0)
    }
}
