package org.gozaltech.a11yswitcher.grant.adb

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.gozaltech.a11yswitcher.adb.Port
import java.net.InetAddress
import java.net.NetworkInterface

class AdbDiscovery(
    context: Context,
    private val serviceType: String,
) {
    private val nsd = context.getSystemService(NsdManager::class.java)
    private val executor = context.mainExecutor
    private var discovering = false

    @Volatile
    private var serviceName: String? = null

    val port: StateFlow<Port?>
        field = MutableStateFlow<Port?>(null)

    private val listener =
        object : NsdManager.DiscoveryListener {
            override fun onServiceFound(service: NsdServiceInfo) = resolve(service)

            override fun onServiceLost(service: NsdServiceInfo) {
                if (service.serviceName == serviceName) port.value = null
            }

            override fun onDiscoveryStarted(serviceType: String) = Unit

            override fun onDiscoveryStopped(serviceType: String) = Unit

            override fun onStartDiscoveryFailed(
                serviceType: String,
                errorCode: Int,
            ) = Unit

            override fun onStopDiscoveryFailed(
                serviceType: String,
                errorCode: Int,
            ) = Unit
        }

    fun start() {
        if (discovering) return
        discovering = true
        nsd.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
    }

    fun stop() {
        if (!discovering) return
        discovering = false
        nsd.stopServiceDiscovery(listener)
    }

    private fun resolve(service: NsdServiceInfo) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            nsd.registerServiceInfoCallback(service, executor, InfoCallback())
        } else {
            resolveLegacy(service)
        }
    }

    @Suppress("DEPRECATION")
    private fun resolveLegacy(service: NsdServiceInfo) =
        nsd.resolveService(
            service,
            object : NsdManager.ResolveListener {
                override fun onServiceResolved(info: NsdServiceInfo) = accept(info, listOfNotNull(info.host))

                override fun onResolveFailed(
                    info: NsdServiceInfo,
                    errorCode: Int,
                ) = Unit
            },
        )

    private fun accept(
        info: NsdServiceInfo,
        hosts: List<InetAddress>,
    ) {
        if (info.port > 0 && hosts.any { it in localAddresses() }) {
            serviceName = info.serviceName
            port.value = Port(info.port)
        }
    }

    private fun localAddresses(): Set<InetAddress> =
        NetworkInterface
            .getNetworkInterfaces()
            .asSequence()
            .flatMap { it.inetAddresses.asSequence() }
            .toSet()

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private inner class InfoCallback : NsdManager.ServiceInfoCallback {
        override fun onServiceUpdated(info: NsdServiceInfo) {
            accept(info, info.hostAddresses)
            nsd.unregisterServiceInfoCallback(this)
        }

        override fun onServiceInfoCallbackRegistrationFailed(errorCode: Int) = Unit

        override fun onServiceLost() = Unit

        override fun onServiceInfoCallbackUnregistered() = Unit
    }

    companion object {
        const val PAIRING = "_adb-tls-pairing._tcp"
        const val CONNECT = "_adb-tls-connect._tcp"
    }
}
