package org.gozaltech.a11yswitcher.grant

import androidx.annotation.StringRes
import org.gozaltech.a11yswitcher.R

enum class GrantMethod(
    @field:StringRes val title: Int,
    @field:StringRes val instructions: Int,
    @field:StringRes val action: Int?,
) {
    WIRELESS(
        R.string.method_wireless,
        R.string.method_wireless_instructions,
        R.string.method_wireless_action,
    ),
    SHIZUKU(
        R.string.method_shizuku,
        R.string.method_shizuku_instructions,
        R.string.method_shizuku_action,
    ),
    ROOT(R.string.method_root, R.string.method_root_instructions, R.string.method_root_action),
    COMPUTER(R.string.method_computer, R.string.method_computer_instructions, null),
}
