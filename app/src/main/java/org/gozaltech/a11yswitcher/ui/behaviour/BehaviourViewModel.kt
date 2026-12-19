package org.gozaltech.a11yswitcher.ui.behaviour

import dagger.hilt.android.lifecycle.HiltViewModel
import org.gozaltech.a11yswitcher.data.SettingsRepository
import org.gozaltech.a11yswitcher.ui.AppViewModel
import javax.inject.Inject

@HiltViewModel
class BehaviourViewModel
    @Inject
    constructor(
        repo: SettingsRepository,
    ) : AppViewModel(repo)
