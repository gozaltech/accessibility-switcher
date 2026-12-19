package org.gozaltech.a11yswitcher.ui.components

import kotlin.math.roundToInt

data class SliderSpec(
    val range: ClosedFloatingPointRange<Float>,
    val step: Float,
) {
    val steps: Int get() = ((range.endInclusive - range.start) / step).roundToInt() - 1
}
