package org.gozaltech.a11yswitcher.ui.speech

import androidx.annotation.StringRes
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.data.AudioStream
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.ui.components.ActionButton
import org.gozaltech.a11yswitcher.ui.components.Choice
import org.gozaltech.a11yswitcher.ui.components.ChoiceRow
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.components.SliderRow
import org.gozaltech.a11yswitcher.ui.components.SliderSpec
import kotlin.math.roundToInt

private const val PERCENT = 100f

private enum class SpeechSlider(
    @field:StringRes val title: Int,
    val spec: SliderSpec,
    val value: (SpeechUiState) -> Float,
    val apply: SwitcherSettings.(Float) -> SwitcherSettings,
) {
    RATE(R.string.speech_rate, SliderSpec(50f..300f, 10f), { it.rate * PERCENT }, { copy(ttsRate = it / PERCENT) }),
    PITCH(R.string.speech_pitch, SliderSpec(50f..200f, 10f), { it.pitch * PERCENT }, { copy(ttsPitch = it / PERCENT) }),
}

@StringRes
private fun AudioStream.label(): Int =
    when (this) {
        AudioStream.ACCESSIBILITY -> R.string.stream_accessibility
        AudioStream.MEDIA -> R.string.stream_media
        AudioStream.ALARM -> R.string.stream_alarm
    }

@Composable
fun SpeechRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpeechViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SpeechScreen(
        state = state,
        onBack = onBack,
        onEngineSelect = viewModel::setEngine,
        onChange = viewModel::apply,
        onTest = viewModel::test,
        modifier = modifier,
    )
}

@Composable
fun SpeechScreen(
    state: SpeechUiState,
    onBack: () -> Unit,
    onEngineSelect: (String?) -> Unit,
    onChange: ((SwitcherSettings) -> SwitcherSettings) -> Unit,
    onTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    val streams = AudioStream.entries.map { Choice(it, stringResource(it.label())) }
    SettingsScaffold(title = stringResource(R.string.section_speech), onBack = onBack, modifier = modifier) {
        item {
            ChoiceRow(stringResource(R.string.speech_engine), state.engines, state.engine, onEngineSelect)
        }
        item {
            ChoiceRow(stringResource(R.string.speech_voice), state.voices, state.voice, { voice ->
                onChange { it.copy(ttsVoice = voice) }
            })
        }
        items(SpeechSlider.entries) { slider ->
            SliderRow(
                title = stringResource(slider.title),
                value = slider.value(state),
                spec = slider.spec,
                valueText = { resources.getString(R.string.percent, it.roundToInt()) },
                onValueChangeFinished = { value -> onChange { slider.apply(it, value) } },
            )
        }
        item {
            ChoiceRow(stringResource(R.string.speech_stream), streams, state.stream, { stream ->
                onChange { it.copy(audioStream = stream) }
            })
        }
        item { ActionButton(R.string.speech_test, onTest) }
    }
}
