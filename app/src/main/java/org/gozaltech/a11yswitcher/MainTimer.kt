package org.gozaltech.a11yswitcher

import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration

class MainTimer(
    private val action: () -> Unit,
) {
    private val scope = MainScope()
    private var job: Job? = null

    fun schedule(delay: Duration) {
        cancel()
        job =
            scope.launch {
                delay(delay)
                action()
            }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}
