package io.github.fate_grand_automata.scripts

import io.github.fate_grand_automata.scripts.modules.BattleEntryStallRecovery
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.TestTimeSource

class BattleEntryStallRecoveryTest {
    @OptIn(ExperimentalTime::class)
    @Test
    fun `taps after the stall threshold and repeats until stopped`() {
        val time = TestTimeSource()
        val recovery = BattleEntryStallRecovery(15.seconds) { time.markNow() }

        assertFalse(recovery.shouldTap())

        recovery.startWaiting()
        time += 14.seconds
        assertFalse(recovery.shouldTap())
        time += 1.seconds
        assertTrue(recovery.shouldTap())
        assertFalse(recovery.shouldTap())

        time += 15.seconds
        assertTrue(recovery.shouldTap())

        recovery.stopWaiting()
        time += 30.seconds
        assertFalse(recovery.shouldTap())
    }
}
