package org.gozaltech.a11yswitcher.grant

import android.os.Build
import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

enum class GrantTask(
    @field:StringRes val title: Int,
    @field:StringRes val summary: Int,
    val required: Boolean = false,
    private val minSdk: Int? = null,
) {
    SECURE_SETTINGS(R.string.task_permission, R.string.task_permission_summary, required = true),
    RESTRICTED_SETTINGS(
        R.string.task_restricted,
        R.string.task_restricted_summary,
        minSdk = Build.VERSION_CODES.TIRAMISU,
    ),
    BATTERY(R.string.task_battery, R.string.task_battery_summary),
    VOLUME_SHORTCUT(R.string.task_shortcut, R.string.task_shortcut_summary),
    ;

    companion object {
        val applicable: List<GrantTask> get() =
            entries.filter { task ->
                task.minSdk?.let { Build.VERSION.SDK_INT >= it }
                    ?: true
            }
    }
}
