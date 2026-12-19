package org.gozaltech.a11yswitcher.diagnostics

import android.os.Build

object Device {
    val isSamsung: Boolean get() = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
}
