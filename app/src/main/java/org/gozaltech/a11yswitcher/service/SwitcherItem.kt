package org.gozaltech.a11yswitcher.service

import org.gozaltech.a11yswitcher.a11y.A11yService
import org.gozaltech.a11yswitcher.a11y.SwitchController

sealed interface SwitcherItem {
    val label: String

    val actions: List<ReaderAction> get() = emptyList()

    data class Reader(
        val service: A11yService,
    ) : SwitcherItem {
        override val label: String get() = service.label

        override val actions: List<ReaderAction> get() = ReaderAction.entries
    }

    data class TurnOff(
        override val label: String,
    ) : SwitcherItem
}

fun SwitchController.activate(item: SwitcherItem): Boolean =
    when (item) {
        is SwitcherItem.Reader -> activate(listOf(item.service.component))
        is SwitcherItem.TurnOff -> turnOff()
    }
