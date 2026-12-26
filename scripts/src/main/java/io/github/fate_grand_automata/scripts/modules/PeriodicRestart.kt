package io.github.fate_grand_automata.scripts.modules

/**
 * Decides when to proactively restart the game to bound its memory growth.
 *
 * Only the CN server is affected: on long cloud-phone sessions the game's memory grows until
 * the device kills every process around run 200. Restarting once per [every] runs, while a battle
 * is in progress, keeps the growth bounded; the resume-battle dialog then lets the run continue.
 */
class PeriodicRestart(private val every: Int = DEFAULT_EVERY) {
    var lastRestartRun: Int = 0
        private set

    /**
     * [runsCompleted] is the number of finished runs; the run in progress is [runsCompleted] + 1.
     * Returns true at most once per restart boundary.
     */
    fun shouldRestart(runsCompleted: Int, inBattle: Boolean, isCn: Boolean): Boolean {
        if (!isCn || !inBattle || every <= 0) return false

        val currentRun = runsCompleted + 1
        if (currentRun % every != 0 || currentRun == lastRestartRun) return false

        lastRestartRun = currentRun
        return true
    }

    companion object {
        const val DEFAULT_EVERY = 100
    }
}
