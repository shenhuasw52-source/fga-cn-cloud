package io.github.fate_grand_automata.scripts

/**
 * Platform hook for restarting the game process itself.
 *
 * Used by the periodic CN restart: long farming sessions grow the game's memory until the
 * device kills everything, so the script proactively relaunches the game and resumes the battle.
 */
interface IGameRestarter {
    /**
     * Kills and relaunches the game. Returns false when the platform cannot do it
     * (accessibility service not connected, or the game package is not installed).
     */
    fun restartGame(): Boolean
}
