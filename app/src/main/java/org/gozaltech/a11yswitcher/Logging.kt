package org.gozaltech.a11yswitcher

import timber.log.Timber

fun plantDebugLogging() {
    if (BuildConfig.DEBUG && Timber.treeCount == 0) Timber.plant(Timber.DebugTree())
}
