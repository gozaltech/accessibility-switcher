package org.gozaltech.a11yswitcher.ui.components

data class Choice<out T>(
    val value: T,
    val label: String,
)
