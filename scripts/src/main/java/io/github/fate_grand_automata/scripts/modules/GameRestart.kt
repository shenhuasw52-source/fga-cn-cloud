package io.github.fate_grand_automata.scripts.modules

import io.github.fate_grand_automata.scripts.IFgoAutomataApi
import io.github.fate_grand_automata.scripts.IGameRestarter
import io.github.fate_grand_automata.scripts.Images
import io.github.lib_automata.dagger.ScriptScope
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * Restarts the game and drives it back into the battle that was in progress.
 *
 * After a relaunch mid-battle the CN client shows title/loading screens and then the
 * resume-battle dialog. Tapping the centre advances the loading screens; the dialog's right-hand
 * button (进入) resumes the battle. The centre tap is safe on the intermediate screens, but the
 * 进入 position is only safe on the dialog: on the battle screen it lands on a Servant's skills.
 * Wait for the battle (or the quest menu) after each 进入 tap instead of tapping again blindly.
 */
@ScriptScope
class GameRestart @Inject constructor(
    api: IFgoAutomataApi,
    private val restarter: IGameRestarter,
    private val battle: Battle,
) : IFgoAutomataApi by api {
    fun restartAndResume() {
        if (!restarter.restartGame()) return

        repeat(MAX_RESUME_ATTEMPTS) {
            // The battle may have come back while we were waiting for it. Never tap the
            // resume button's position on the battle screen: it sits on a Servant's skills.
            if (isBackInBattle()) return

            locations.middleOfScreenClick.click(times = 2)
            1.seconds.wait()
            locations.resumeEnterClick.click()

            if (waitForBattleToReturn()) return
        }
    }

    private fun isBackInBattle() = useSameSnapIn {
        battle.isIdle() || images[Images.Menu] in locations.menuScreenRegion
    }

    /**
     * Waits for the resumed battle to become playable again after tapping 进入.
     *
     * It does not come back instantly: the client loads it, then replays the attack that was in
     * progress, and slower devices take longer. The resume dialog is already gone during that
     * time, so tapping 进入 again lands on the battle screen and hits a Servant's skill button,
     * opening a dialog that blocks the script. Wait instead of blind-clicking again; only the
     * next [restartAndResume] attempt taps 进入 when the battle did not come back after the wait.
     */
    private fun waitForBattleToReturn(): Boolean {
        repeat(RESUME_WAIT_CHECKS) { check ->
            if (check > 0) 0.5.seconds.wait()
            if (isBackInBattle()) return true
        }

        return false
    }

    private companion object {
        const val MAX_RESUME_ATTEMPTS = 30

        // About 20 seconds of waiting after each tap of 进入.
        const val RESUME_WAIT_CHECKS = 40
    }
}
