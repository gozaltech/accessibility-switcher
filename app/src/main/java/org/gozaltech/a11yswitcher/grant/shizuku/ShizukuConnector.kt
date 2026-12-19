package org.gozaltech.a11yswitcher.grant.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.IBinder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.gozaltech.a11yswitcher.BuildConfig
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.grant.Shell
import org.gozaltech.a11yswitcher.grant.ShellConnector
import org.gozaltech.a11yswitcher.grant.ShellResult
import rikka.shizuku.Shizuku
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

class ShizukuConnector
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : ShellConnector {
        override suspend fun connect(interactive: Boolean): ShellResult =
            when {
                !Shizuku.pingBinder() -> ShellResult.Failed(R.string.shizuku_not_running)
                !hasPermission(interactive) -> ShellResult.Failed(R.string.shizuku_permission_denied)
                else -> bindWithin() ?: ShellResult.Failed(R.string.shizuku_failed)
            }

        private suspend fun bindWithin(): ShellResult? =
            withTimeoutOrNull(BIND_TIMEOUT) { bind() }?.let(ShellResult::Connected)

        private suspend fun hasPermission(interactive: Boolean): Boolean =
            Shizuku.checkSelfPermission() == PERMISSION_GRANTED || (interactive && requestPermission())

        private suspend fun requestPermission(): Boolean =
            suspendCancellableCoroutine { continuation ->
                val listener =
                    object : Shizuku.OnRequestPermissionResultListener {
                        override fun onRequestPermissionResult(
                            requestCode: Int,
                            grantResult: Int,
                        ) {
                            Shizuku.removeRequestPermissionResultListener(this)
                            if (continuation.isActive) continuation.resume(grantResult == PERMISSION_GRANTED)
                        }
                    }
                Shizuku.addRequestPermissionResultListener(listener)
                continuation.invokeOnCancellation { Shizuku.removeRequestPermissionResultListener(listener) }
                Shizuku.requestPermission(REQUEST_CODE)
            }

        private suspend fun bind(): Shell =
            suspendCancellableCoroutine { continuation ->
                val args =
                    Shizuku
                        .UserServiceArgs(ComponentName(context.packageName, ShizukuShellService::class.java.name))
                        .daemon(false)
                        .processNameSuffix(PROCESS_SUFFIX)
                        .debuggable(BuildConfig.DEBUG)
                        .version(BuildConfig.VERSION_CODE)
                val connection =
                    object : ServiceConnection {
                        override fun onServiceConnected(
                            name: ComponentName?,
                            binder: IBinder?,
                        ) {
                            val shell =
                                ShizukuShell(IShellService.Stub.asInterface(binder)) {
                                    Shizuku.unbindUserService(args, this, true)
                                }
                            if (continuation.isActive) continuation.resume(shell)
                        }

                        override fun onServiceDisconnected(name: ComponentName?) = Unit
                    }
                Shizuku.bindUserService(args, connection)
            }

        private companion object {
            const val REQUEST_CODE = 1
            const val PROCESS_SUFFIX = "shell"
            val BIND_TIMEOUT = 10.seconds
        }
    }
