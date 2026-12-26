package io.github.fate_grand_automata.scripts

import io.github.fate_grand_automata.scripts.modules.PeriodicRestart
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PeriodicRestartTest {
    @Test
    fun `restarts on the 100th run while in battle on CN`() {
        val policy = PeriodicRestart()
        assertTrue(policy.shouldRestart(runsCompleted = 99, inBattle = true, isCn = true))
    }

    @Test
    fun `does not restart twice for the same run`() {
        val policy = PeriodicRestart()
        assertTrue(policy.shouldRestart(99, inBattle = true, isCn = true))
        assertFalse(policy.shouldRestart(99, inBattle = true, isCn = true))
    }

    @Test
    fun `restarts again on the 200th run`() {
        val policy = PeriodicRestart()
        assertTrue(policy.shouldRestart(99, inBattle = true, isCn = true))
        assertTrue(policy.shouldRestart(199, inBattle = true, isCn = true))
    }

    @Test
    fun `skips other servers, out-of-battle moments and non-boundary runs`() {
        val policy = PeriodicRestart()
        assertFalse(policy.shouldRestart(99, inBattle = true, isCn = false))
        assertFalse(policy.shouldRestart(99, inBattle = false, isCn = true))
        assertFalse(policy.shouldRestart(50, inBattle = true, isCn = true))
    }
}
