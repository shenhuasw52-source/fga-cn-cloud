package io.github.fate_grand_automata.scripts

import io.github.fate_grand_automata.scripts.modules.PeriodicRestart
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PeriodicRestartTest {
    @Test
    fun `restarts after 100 completed runs while in battle on CN`() {
        val policy = PeriodicRestart(every = 100)
        assertTrue(policy.shouldRestart(runsCompleted = 100, inBattle = true, isCn = true))
    }

    @Test
    fun `does not restart twice for the same run`() {
        val policy = PeriodicRestart(every = 100)
        assertTrue(policy.shouldRestart(100, inBattle = true, isCn = true))
        assertFalse(policy.shouldRestart(100, inBattle = true, isCn = true))
    }

    @Test
    fun `consumed boundary never re-triggers after the counter advances`() {
        val policy = PeriodicRestart(every = 100)
        assertTrue(policy.shouldRestart(100, inBattle = true, isCn = true))
        assertFalse(policy.shouldRestart(101, inBattle = true, isCn = true))
        assertFalse(policy.shouldRestart(101, inBattle = true, isCn = true))
    }

    @Test
    fun `restarts again on the 200th run`() {
        val policy = PeriodicRestart(every = 100)
        assertTrue(policy.shouldRestart(100, inBattle = true, isCn = true))
        assertTrue(policy.shouldRestart(200, inBattle = true, isCn = true))
    }

    @Test
    fun `skips other servers, out-of-battle moments and non-boundary runs`() {
        val policy = PeriodicRestart(every = 100)
        assertFalse(policy.shouldRestart(100, inBattle = true, isCn = false))
        assertFalse(policy.shouldRestart(100, inBattle = false, isCn = true))
        assertFalse(policy.shouldRestart(50, inBattle = true, isCn = true))
        assertFalse(policy.shouldRestart(0, inBattle = true, isCn = true))
    }
}
