package io.github.fate_grand_automata.scripts.modules

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/** Tracks a pending battle transition and spaces out the recovery taps used on the CN server. */
internal class BattleEntryStallRecovery(
    private val stallThreshold: Duration = 15.seconds,
    private val now: () -> TimeMark = { TimeSource.Monotonic.markNow() },
) {
    private var nextTapAt: TimeMark? = null

    fun startWaiting() {
        nextTapAt = now() + stallThreshold
    }

    fun stopWaiting() {
        nextTapAt = null
    }

    fun shouldTap(): Boolean {
        val tapAt = nextTapAt ?: return false
        if (tapAt.hasNotPassedNow()) return false

        nextTapAt = now() + stallThreshold
        return true
    }
}
