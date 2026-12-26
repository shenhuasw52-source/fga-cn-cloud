package io.github.fate_grand_automata.util

import android.accessibilityservice.AccessibilityService
import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import dagger.hilt.android.scopes.ServiceScoped
import io.github.fate_grand_automata.accessibility.TapperService
import io.github.fate_grand_automata.di.service.ServiceCoroutineScope
import io.github.fate_grand_automata.runner.ScriptRunnerServiceController
import io.github.fate_grand_automata.scripts.IGameRestarter
import io.github.fate_grand_automata.scripts.enums.GameServers
import io.github.fate_grand_automata.scripts.prefs.IPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Restarts the game without root or ADB: send it to the background with the accessibility HOME
 * action, reap its background process with [ActivityManager.killBackgroundProcesses] (a normal
 * install-time permission), then relaunch it through its launch intent.
 */
@ServiceScoped
class GameRestarter @Inject constructor(
    service: Service,
    private val prefs: IPreferences,
    private val controller: ScriptRunnerServiceController,
    @param:ServiceCoroutineScope private val scope: CoroutineScope,
) : IGameRestarter {
    private val context: Context = service

    override fun restartGame(): Boolean {
        val accessibility = TapperService.instance ?: return false
        val packageManager = context.packageManager
        val target = GameServers.packageNames
            .filterValues { it == prefs.gameServer }
            .keys
            .firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
            ?: return false

        val launchIntent = packageManager.getLaunchIntentForPackage(target) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        // HOME shows the portrait launcher, which would otherwise auto-pause the script.
        controller.beginGameRestart()

        // The game must be in the background before killBackgroundProcesses may reap it.
        if (!accessibility.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)) {
            controller.endGameRestart()
            return false
        }
        Thread.sleep(HOME_SETTLE_MS)

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.killBackgroundProcesses(target)
        Thread.sleep(KILL_SETTLE_MS)

        context.startActivity(launchIntent)

        // Resume from another thread: the script thread may be parked in the pause gate.
        scope.launch {
            delay(RESUME_SETTLE_MS)
            controller.endGameRestart()
        }
        return true
    }

    private companion object {
        const val HOME_SETTLE_MS = 1000L
        const val KILL_SETTLE_MS = 1000L
        const val RESUME_SETTLE_MS = 6000L
    }
}
