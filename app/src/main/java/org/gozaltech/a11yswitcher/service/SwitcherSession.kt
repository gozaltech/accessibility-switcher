package org.gozaltech.a11yswitcher.service

import android.content.ComponentName

class SwitcherSession(
    private val items: List<SwitcherItem>,
    lastUsed: ComponentName?,
) {
    var index: Int = startIndex(lastUsed)
        private set

    val current: SwitcherItem? get() = items.getOrNull(index)

    var action: ReaderAction? = current?.actions?.firstOrNull()
        private set

    val size: Int get() = items.size

    fun move(delta: Int): Boolean {
        val target = index + delta
        index = Math.floorMod(target, items.size)
        action = current?.actions?.firstOrNull()
        return target !in items.indices
    }

    fun moveAction(delta: Int): ReaderAction? {
        val actions = current?.actions.orEmpty()
        if (actions.isEmpty()) return null
        return actions[Math.floorMod(actions.indexOf(action) + delta, actions.size)].also { action = it }
    }

    private fun startIndex(lastUsed: ComponentName?): Int {
        val next = items.indexOfFirst { it is SwitcherItem.Reader && it.service.component == lastUsed } + 1
        return if (items.getOrNull(next) is SwitcherItem.Reader) next else 0
    }

    companion object {
        val EMPTY = SwitcherSession(emptyList(), null)
    }
}
