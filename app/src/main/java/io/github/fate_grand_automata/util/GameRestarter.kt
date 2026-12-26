package io.github.fate_grand_automata.util

import android.accessibilityservice.AccessibilityService
import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import dagger.hilt.android.scopes.ServiceScoped
import io.github.fate_grand_automata.accessibility.TapperService
import io.github.fate_grand_automata.scripts.IGameRestarter
import io.github.fate_grand_automata.scripts.enums.GameServers
import io.github.fate_grand_automata.scripts.prefs.IPreferences
import javax.inject.Inject

/**
 * Restarts the game without root or ADB: send it to the background with the accessibility HOME
 * action, reap its background process with [ActivityManager.killBackgroundProcesses] (a normal
 * install-time permission), then relaunch it through its launch intent.
 */
@ServiceScoped
class GameRestarter @Inject constructor(service: Service, private val prefs: IPreferences) : IGameRestarter {
    private val context: Context = service

    override fun restartGame(): Boolean {
        val accessibility = TapperService.instance ?: return false
        val packageManager = context.packageManager
        val target = GameServers.packageNames
            .filterValues { it == prefs.gameServer }
            .keys
            .firstOrNull { packageManager.getLaunchIntentForPackage(it) != null }
            ?: return false

        // The game must be in the background before killBackgroundProcesses may reap it.
        if (!accessibility.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)) return false
        Thread.sleep(HOME_SETTLE_MS)

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.killBackgroundProcesses(target)
        Thread.sleep(KILL_SETTLE_MS)

        val launchIntent = packageManager.getLaunchIntentForPackage(target) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        return true
    }

    private companion object {
        const val HOME_SETTLE_MS = 1000L
        const val KILL_SETTLE_MS = 1000L
    }
}
