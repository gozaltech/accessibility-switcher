package org.gozaltech.a11yswitcher.grant.shizuku

import android.os.RemoteException
import org.gozaltech.a11yswitcher.grant.Shell
import timber.log.Timber

class ShizukuShell(
    private val service: IShellService,
    private val onClose: () -> Unit,
) : Shell {
    override fun run(command: String): Int =
        try {
            service.run(command)
        } catch (e: RemoteException) {
            Timber.w(e, "Shizuku command failed")
            Shell.FAILED
        }

    override fun close() = onClose()
}
