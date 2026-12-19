package org.gozaltech.a11yswitcher

import android.content.ComponentName

public fun component(name: String): ComponentName = ComponentName("test.$name", "test.$name.Service")
