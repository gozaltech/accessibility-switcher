package org.gozaltech.a11yswitcher.command

import org.gozaltech.a11yswitcher.a11y.ServiceCatalog
import org.gozaltech.a11yswitcher.a11y.SwitchController
import javax.inject.Inject

class CommandRunner
    @Inject
    constructor(
        private val controller: SwitchController,
        private val catalog: ServiceCatalog,
    ) {
        fun run(command: SwitcherCommand): Boolean =
            when (command) {
                SwitcherCommand.Open -> controller.openSwitcher()
                SwitcherCommand.Cancel -> controller.cancel()
                is SwitcherCommand.SwitchTo -> catalog.find(command.target)?.let(controller::switchTo) ?: false
            }
    }
