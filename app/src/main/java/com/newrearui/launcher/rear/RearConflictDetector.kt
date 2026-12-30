package com.newrearui.launcher.rear

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/**
 * Detects other rear-display launchers/mods (e.g. Magic Rear, TergoUI, Rueckdisplay-Mod)
 * that may re-claim display 1 after Backdisplay is disabled.
 */
object RearConflictDetector {

    data class RivalApp(
        val packageName: String,
        val label: String,
        val running: Boolean,
    )

    private data class Candidate(
        val packageName: String,
        val fallbackLabel: String,
    )

    private val CANDIDATES = listOf(
        Candidate("com.newrearui.launcher", "TergoUI / New Rear UI"),
        Candidate("com.newrearui.launcher.dev", "TergoUI (dev)"),
        Candidate("com.dustnator.rueckdisplay", "Rückdisplay"),
        Candidate("de.micv.rueckdisplay", "Rückdisplay-Mod"),
        Candidate("com.magicrear.launcher", "Magic Rear"),
        Candidate("com.xiaomi.magicrear", "Magic Rear"),
    )

    fun detect(context: Context): List<RivalApp> {
        val pm = context.packageManager
        val ownPkg = context.packageName
        val runningPkgs = runningPackages(context)
        val found = mutableListOf<RivalApp>()

        for (cand in CANDIDATES) {
            if (cand.packageName == ownPkg) continue
            val appInfo = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(cand.packageName, PackageManager.ApplicationInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(cand.packageName, 0)
                }
            }.getOrNull() ?: continue

            val label = runCatching {
                pm.getApplicationLabel(appInfo).toString().trim()
            }.getOrDefault("").ifEmpty { cand.fallbackLabel }

            val isRunning = cand.packageName in runningPkgs ||
                runningPkgs.any { it.startsWith("${cand.packageName}:") }

            found.add(
                RivalApp(
                    packageName = cand.packageName,
                    label = label,
                    running = isRunning,
                ),
            )
        }
        return found
    }

    private fun runningPackages(context: Context): Set<String> {
        val am = runCatching { context.getSystemService(ActivityManager::class.java) }.getOrNull()
            ?: return emptySet()
        val out = mutableSetOf<String>()
        runCatching {
            @Suppress("DEPRECATION")
            am.runningAppProcesses?.forEach { proc ->
                proc.processName?.let { out.add(it) }
                proc.pkgList?.forEach { out.add(it) }
            }
        }
        runCatching {
            @Suppress("DEPRECATION")
            am.getRunningServices(100)?.forEach { svc ->
                svc.service?.packageName?.let { out.add(it) }
            }
        }
        return out
    }
}
