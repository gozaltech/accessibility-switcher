package org.gozaltech.a11yswitcher.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

@Composable
fun StatusText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text, modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite })
}
