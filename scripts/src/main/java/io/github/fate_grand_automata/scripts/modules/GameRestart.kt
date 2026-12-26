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
 * button (进入) resumes the battle. Both taps are safe on every intermediate screen, so no extra
 * template is needed: loop until the battle (or the quest menu) is recognised again.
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
            locations.middleOfScreenClick.click(times = 2)
            1.seconds.wait()
            locations.resumeEnterClick.click()
            2.seconds.wait()

            if (battle.isIdle() || images[Images.Menu] in locations.menuScreenRegion) return
        }
    }

    private companion object {
        const val MAX_RESUME_ATTEMPTS = 30
    }
}
