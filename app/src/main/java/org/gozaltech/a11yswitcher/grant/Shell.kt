package org.gozaltech.a11yswitcher.grant

import java.io.Closeable

interface Shell : Closeable {
    fun run(command: String): Int

    fun succeeds(command: String): Boolean = run(command) == SUCCESS

    companion object {
        const val SUCCESS = 0
        const val FAILED = -1
    }
}
