package org.gozaltech.a11yswitcher.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.stringResource

data class LabeledCommand(
    @field:StringRes val title: Int,
    val command: String,
)

fun LazyListScope.commandRows(commands: List<LabeledCommand>) =
    items(commands) { CopyRow(label = stringResource(it.title), value = it.command) }
