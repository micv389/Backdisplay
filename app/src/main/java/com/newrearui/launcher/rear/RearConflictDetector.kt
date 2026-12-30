package com.newrearui.launcher.rear

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.newrearui.launcher.Panel

/**
 * Detects other rear-display launchers/mods that may re-claim display 1 after Backdisplay is disabled:
 * 1. Explicit list of known rear-display apps/forks (TergoUI, Magic Rear, Rueckdisplay, etc.)
 * 2. General keyword scan over non-system launcher apps (using the already-declared MAIN/LAUNCHER query —
 *    no QUERY_ALL_PACKAGES permission needed)
 * 3. Live Display-1 package check reported by Shizuku (`am stack list`) right after disabling.
 */
object RearConflictDetector {

    data class RivalApp(
        val packageName: String,
        val label: String,
        val running: Boolean,
        val onRearDisplay: Boolean = false,
    )

    private data class Candidate(
        val packageName: String,
        val fallbackLabel: String,
    )

    private val KNOWN_CANDIDATES = listOf(
        Candidate("com.newrearui.launcher", "TergoUI / New Rear UI"),
        Candidate("com.newrearui.launcher.dev", "TergoUI (dev)"),
        Candidate("com.dustnator.rueckdisplay", "Rückdisplay"),
        Candidate("de.micv.rueckdisplay", "Rückdisplay-Mod"),
        Candidate("de.rueckdisplay.app", "Rückdisplay"),
        Candidate("com.magicrear.launcher", "Magic Rear"),
        Candidate("com.xiaomi.magicrear", "Magic Rear"),
        Candidate("com.magic.rear", "Magic Rear"),
        Candidate("com.magicrear.app", "Magic Rear"),
        Candidate("com.tgwgroup.rearscreen", "RearScreen Mod"),
        Candidate("com.rearscreen.launcher", "RearScreen Launcher"),
    )

    private val HEURISTIC_KEYWORDS = listOf(
        "magicrear",
        "magic rear",
        "magic rea",
        "newrearui",
        "tergoui",
        "rueckdisplay",
        "rückdisplay",
        "backdisplay",
        "rearscreen",
        "rear screen",
        "rear display",
        "rear ui",
        "backscreen",
        "subscreen",
    )

    private val IGNORED_REAR_OWNERS = setOf(
        Panel.XIAOMI_REAR_APP,
        "com.android.systemui",
        "com.xiaomi.misubscreenui",
        "com.android.camera",
        "android",
    )

    fun detect(context: Context, activeDisplayPkg: String? = null): List<RivalApp> {
        val pm = context.packageManager
        val ownPkg = context.packageName
        val runningPkgs = runningPackages(context)
        val found = LinkedHashMap<String, RivalApp>()

        // 1. Live Display-1 owner detected by Shizuku right after disabling
        val livePkg = activeDisplayPkg?.trim().orEmpty()
        if (livePkg.isNotEmpty() && livePkg != ownPkg && livePkg !in IGNORED_REAR_OWNERS) {
            val label = resolveLabel(pm, livePkg) ?: livePkg
            found[livePkg] = RivalApp(
                packageName = livePkg,
                label = label,
                running = true,
                onRearDisplay = true,
            )
        }

        // 2. Known rival packages
        for (cand in KNOWN_CANDIDATES) {
            if (cand.packageName == ownPkg || cand.packageName in found) continue
            val appInfo = getAppInfo(pm, cand.packageName) ?: continue
            val label = runCatching { pm.getApplicationLabel(appInfo).toString().trim() }
                .getOrDefault("").ifEmpty { cand.fallbackLabel }
            val isRunning = cand.packageName in runningPkgs ||
                runningPkgs.any { it.startsWith("${cand.packageName}:") }
            found[cand.packageName] = RivalApp(
                packageName = cand.packageName,
                label = label,
                running = isRunning,
                onRearDisplay = false,
            )
        }

        // 3. General scan of installed user launcher apps (uses existing MAIN/LAUNCHER <queries>)
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, 0)
            }
        }.getOrDefault(emptyList())

        for (ri in resolved) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == ownPkg || pkg in found || pkg in IGNORED_REAR_OWNERS) continue
            val ai = ri.activityInfo?.applicationInfo
            val isSystem = ai != null && (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystem) continue
            val label = runCatching { ri.loadLabel(pm).toString().trim() }.getOrDefault("")
            val hay = (pkg + " " + label).lowercase()
            if (HEURISTIC_KEYWORDS.any { hay.contains(it) }) {
                val isRunning = pkg in runningPkgs || runningPkgs.any { it.startsWith("$pkg:") }
                found[pkg] = RivalApp(
                    packageName = pkg,
                    label = label.ifEmpty { pkg },
                    running = isRunning,
                    onRearDisplay = false,
                )
            }
        }

        return found.values.sortedWith(
            compareByDescending<RivalApp> { it.onRearDisplay }
                .thenByDescending { it.running }
                .thenBy { it.label.lowercase() },
        )
    }

    private fun getAppInfo(pm: PackageManager, pkg: String): ApplicationInfo? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getApplicationInfo(pkg, 0)
        }
    }.getOrNull()

    private fun resolveLabel(pm: PackageManager, pkg: String): String? {
        val ai = getAppInfo(pm, pkg) ?: return null
        return runCatching { pm.getApplicationLabel(ai).toString().trim() }.getOrNull()?.takeIf { it.isNotEmpty() }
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
