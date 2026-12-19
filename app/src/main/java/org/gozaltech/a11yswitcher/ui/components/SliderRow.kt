package org.gozaltech.a11yswitcher.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SliderRow(
    title: String,
    value: Float,
    spec: SliderSpec,
    valueText: (Float) -> String,
    onValueChangeFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = remember(value, spec) { SliderState(value, spec.steps, spec.range) }
    val description = valueText(state.value)
    Column(
        modifier =
            modifier.clearAndSetSemantics {
                contentDescription = title
                stateDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(state.value, spec.range, spec.steps)
                setProgress { target ->
                    state.value = target.coerceIn(spec.range)
                    onValueChangeFinished(state.value)
                    true
                }
            },
    ) {
        LabeledText(title = title, subtitle = description)
        Slider(
            state = state,
            onValueChange = { state.value = it },
            onValueChangeFinished = { onValueChangeFinished(state.value) },
        )
    }
}
