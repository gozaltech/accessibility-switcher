package org.gozaltech.a11yswitcher.grant.adb

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import android.graphics.drawable.Icon
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.adb.PairingCode
import org.gozaltech.a11yswitcher.di.IoDispatcher
import org.gozaltech.a11yswitcher.grant.ConnectStep
import org.gozaltech.a11yswitcher.grant.GrantSession
import org.gozaltech.a11yswitcher.grant.GrantState
import org.gozaltech.a11yswitcher.intentFor
import org.gozaltech.a11yswitcher.notification.AppChannel
import org.gozaltech.a11yswitcher.notification.ForegroundService
import org.gozaltech.a11yswitcher.openAppIntent
import javax.inject.Inject

@AndroidEntryPoint
class PairingService : ForegroundService() {
    @Inject lateinit var adb: LocalAdb

    @Inject lateinit var session: GrantSession

    @Inject @IoDispatcher
    lateinit var io: CoroutineDispatcher

    private val scope = MainScope()
    private var pairing: WirelessPairing? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        startSpecialForeground(NOTIFICATION_ID, render(session.state.value))
        if (intent?.action == ACTION_CODE) {
            submit(intent)
        } else if (pairing == null) {
            startPairing()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        pairing?.stop()
        scope.cancel()
        super.onDestroy()
    }

    private fun startPairing() {
        pairing = WirelessPairing(this, adb, session, io).also(WirelessPairing::start)
        scope.launch {
            session.state.collect {
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, render(it))
            }
        }
    }

    private fun submit(intent: Intent) {
        val code =
            RemoteInput
                .getResultsFromIntent(intent)
                ?.getCharSequence(KEY_CODE)
                ?.toString()
                ?.trim()
        if (!code.isNullOrEmpty()) pairing?.submit(PairingCode(code))
    }

    private fun render(state: GrantState): Notification {
        val text =
            getString(
                when (state) {
                    is GrantState.Connecting -> state.step.message
                    is GrantState.Connected -> R.string.pairing_connected
                    is GrantState.Failed -> state.message
                    GrantState.Applying -> R.string.setup_applying
                    else -> ConnectStep.SEARCHING.message
                },
            )
        return AppChannel.PAIRING
            .builder(this)
            .setContentTitle(getString(R.string.pairing_title))
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent())
            .apply { if (state.acceptsCode()) addAction(codeAction()) }
            .build()
    }

    private fun GrantState.acceptsCode(): Boolean =
        when (this) {
            is GrantState.Failed -> true
            is GrantState.Connecting if step == ConnectStep.CODE_NEEDED -> true
            else -> false
        }

    private fun codeAction(): Notification.Action {
        val input = RemoteInput.Builder(KEY_CODE).setLabel(getString(R.string.pairing_code_label)).build()
        val reply =
            PendingIntent.getService(
                this,
                0,
                intentFor<PairingService>().setAction(ACTION_CODE),
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        return Notification.Action
            .Builder(Icon.createWithResource(this, R.drawable.ic_switch), getString(R.string.pairing_enter_code), reply)
            .addRemoteInput(input)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 2
        private const val ACTION_CODE = "org.gozaltech.a11yswitcher.action.PAIRING_CODE"
        private const val KEY_CODE = "code"
    }
}
