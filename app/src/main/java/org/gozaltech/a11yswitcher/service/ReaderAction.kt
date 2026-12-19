package org.gozaltech.a11yswitcher.service

import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

enum class ReaderAction(
    @field:StringRes val label: Int,
) {
    START(R.string.action_start),
    FORCE_RESTART(R.string.action_force_restart),
}
