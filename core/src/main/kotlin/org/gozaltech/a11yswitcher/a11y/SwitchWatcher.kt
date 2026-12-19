package org.gozaltech.a11yswitcher.a11y

import android.content.ComponentName

public fun interface SwitchWatcher {
    public fun watch(targets: List<ComponentName>)
}
