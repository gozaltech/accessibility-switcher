package org.gozaltech.a11yswitcher.a11y

public object KnownScreenReaders {
    private val packages =
        listOf(
            "com.google.android.marvin.talkback",
            "com.samsung.android.accessibility.talkback",
            "com.samsung.android.app.talkback",
            "com.nirenr.talkman",
            "com.nirenr.talkman.geek",
            "com.dianming.phoneapp",
            "com.bjbyhd.voiceback",
            "info.spielproject.spiel",
        )

    public val example: String get() = packages.first()

    public fun contains(pkg: String): Boolean = pkg in packages

    public fun rank(pkg: String): Int = packages.indexOf(pkg).takeIf { it >= 0 } ?: Int.MAX_VALUE
}
