package org.gozaltech.a11yswitcher.a11y

import org.gozaltech.a11yswitcher.data.SettingsRepository
import javax.inject.Inject

public class DefaultSelection
    @Inject
    constructor(
        private val catalog: ServiceCatalog,
        private val repo: SettingsRepository,
    ) {
        public fun reconcile() {
            val readers =
                catalog
                    .installed()
                    .filter(A11yService::isScreenReader)
                    .sortedWith(
                        compareBy<A11yService> { KnownScreenReaders.rank(it.component.packageName) }
                            .thenBy { it.label },
                    ).map(A11yService::component)

            repo.settings.update { it.withScreenReaders(readers) }
        }
    }
