package org.gozaltech.a11yswitcher.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp

@Composable
fun CheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    longClick: LongClick? = null,
    actions: List<CustomAccessibilityAction> = emptyList(),
) {
    ToggleRow(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        role = Role.Checkbox,
        modifier = modifier,
        subtitle = subtitle,
        longClick = longClick,
        actions = actions,
    ) { Checkbox(checked = checked, onCheckedChange = null) }
}

@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    ToggleRow(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        role = Role.Switch,
        modifier = modifier,
        subtitle = subtitle,
    ) { Switch(checked = checked, onCheckedChange = null) }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    role: Role,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    longClick: LongClick? = null,
    actions: List<CustomAccessibilityAction> = emptyList(),
    control: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            modifier
                .fillMaxWidth()
                .combinedClickable(
                    role = role,
                    onLongClickLabel = longClick?.label,
                    onLongClick = longClick?.onClick,
                    onClick = { onCheckedChange(!checked) },
                ).semantics {
                    toggleableState = ToggleableState(checked)
                    if (actions.isNotEmpty()) customActions = actions
                }.padding(vertical = 8.dp),
    ) {
        control()
        LabeledText(title = title, subtitle = subtitle, modifier = Modifier.padding(start = 12.dp).weight(1f))
    }
}

class LongClick(
    val label: String,
    val onClick: () -> Unit,
)
