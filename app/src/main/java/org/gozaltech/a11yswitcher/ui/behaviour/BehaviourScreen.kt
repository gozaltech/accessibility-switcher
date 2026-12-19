package org.gozaltech.a11yswitcher.ui.behaviour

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
import org.gozaltech.a11yswitcher.data.SwitcherSettings
import org.gozaltech.a11yswitcher.ui.components.SettingsScaffold
import org.gozaltech.a11yswitcher.ui.components.SliderRow
import org.gozaltech.a11yswitcher.ui.components.SliderSpec
import org.gozaltech.a11yswitcher.ui.components.SwitchRow
import kotlin.math.roundToInt

private enum class BehaviourToggle(
    @field:StringRes val title: Int,
    @field:StringRes val summary: Int,
    val value: (SwitcherSettings) -> Boolean,
    val apply: SwitcherSettings.(Boolean) -> SwitcherSettings,
) {
    TOUCH(R.string.behaviour_touch, R.string.behaviour_touch_summary, { it.touchMode }, { copy(touchMode = it) }),
    POSITION(
        R.string.behaviour_position,
        R.string.behaviour_position_summary,
        { it.announcePosition },
        { copy(announcePosition = it) },
    ),
    VIBRATION(R.string.behaviour_vibration, R.string.behaviour_vibration_summary, {
        it.vibration
    }, { copy(vibration = it) }),
    EARCONS(R.string.behaviour_earcons, R.string.behaviour_earcons_summary, { it.earcons }, { copy(earcons = it) }),
    TURN_OFF(
        R.string.behaviour_turn_off,
        R.string.behaviour_turn_off_summary,
        { it.offerTurnOff },
        { copy(offerTurnOff = it) },
    ),
    TIMEOUT(
        R.string.behaviour_timeout,
        R.string.behaviour_timeout_summary,
        { it.idleTimeoutEnabled },
        { copy(idleTimeoutEnabled = it) },
    ),
}

private val TIMEOUT_SPEC = SliderSpec(10f..120f, 5f)

@Composable
fun BehaviourRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BehaviourViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    BehaviourScreen(settings = settings, onBack = onBack, onChange = viewModel::update, modifier = modifier)
}

@Composable
fun BehaviourScreen(
    settings: SwitcherSettings,
    onBack: () -> Unit,
    onChange: ((SwitcherSettings) -> SwitcherSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current
    SettingsScaffold(title = stringResource(R.string.section_behaviour), onBack = onBack, modifier = modifier) {
        items(BehaviourToggle.entries) { toggle ->
            SwitchRow(
                title = stringResource(toggle.title),
                subtitle = stringResource(toggle.summary),
                checked = toggle.value(settings),
                onCheckedChange = { checked -> onChange { toggle.apply(it, checked) } },
            )
        }
        if (settings.idleTimeoutEnabled) {
            item {
                SliderRow(
                    title = stringResource(R.string.behaviour_timeout_length),
                    value = settings.idleTimeoutSeconds.toFloat(),
                    spec = TIMEOUT_SPEC,
                    valueText = { resources.getQuantityString(R.plurals.seconds, it.roundToInt(), it.roundToInt()) },
                    onValueChangeFinished = { value -> onChange { it.copy(idleTimeoutSeconds = value.roundToInt()) } },
                )
            }
        }
    }
}
