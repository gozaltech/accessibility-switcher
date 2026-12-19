package org.gozaltech.a11yswitcher.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.gozaltech.a11yswitcher.R

@Composable
fun NavRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    LabeledText(
        title = title,
        subtitle = subtitle,
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp),
    )
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    LabeledText(
        title = label,
        subtitle = value,
        modifier =
            modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .padding(vertical = 4.dp),
    )
}

@Composable
fun StatusRow(
    @StringRes label: Int,
    on: Boolean,
    modifier: Modifier = Modifier,
    @StringRes onText: Int = R.string.status_on,
    @StringRes offText: Int = R.string.status_off,
) {
    InfoRow(stringResource(label), stringResource(if (on) onText else offText), modifier)
}

@Composable
fun PermissionRow(
    granted: Boolean,
    modifier: Modifier = Modifier,
) {
    StatusRow(R.string.permission_title, granted, modifier, R.string.permission_granted, R.string.permission_missing)
}
