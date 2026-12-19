package org.gozaltech.a11yswitcher.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import org.gozaltech.a11yswitcher.R
import org.gozaltech.a11yswitcher.ui.copyToClipboard

@Composable
fun CopyRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        InfoRow(label = label, value = value, modifier = Modifier.weight(1f))
        TextButton(onClick = { context.copyToClipboard(value) }) { Text(stringResource(R.string.copy_value, label)) }
    }
}
