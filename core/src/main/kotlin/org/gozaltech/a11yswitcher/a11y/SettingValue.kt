package org.gozaltech.a11yswitcher.a11y

import android.content.ContentResolver
import android.provider.Settings

public enum class SettingsTable(
    public val shellName: String,
    public val put: (ContentResolver, String, String) -> Boolean,
) {
    SECURE("secure", Settings.Secure::putString),
    GLOBAL("global", Settings.Global::putString),
    ;

    public fun value(
        key: String,
        value: Any,
    ): SettingValue = SettingValue(this, key, value.toString())
}

public data class SettingValue(
    val table: SettingsTable,
    val key: String,
    val value: String,
) {
    val shellCommand: String get() = "settings put ${table.shellName} $key '$value'"

    public fun put(resolver: ContentResolver): Boolean = table.put(resolver, key, value)
}
