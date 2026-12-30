package com.newrearui.launcher.ui

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import com.newrearui.launcher.Panel
import com.newrearui.launcher.data.AppLang
import com.newrearui.launcher.rear.ShizukuBridge

/**
 * What has to be true before the panel works, and whether it is.
 */
object Setup {

    data class Step(
        val title: String,
        val why: String,
        val satisfied: Boolean?,
        val open: (() -> Intent)?,
        val kind: Kind = Kind.OPEN,
        val access: Privacy.Access? = null,
        val next: String? = null,
        val isDeviceCheck: Boolean = false,
        val optional: Boolean = false,
    ) {
        val checkable get() = satisfied != null
    }

    enum class Kind {
        OPEN,
        SHIZUKU,
        XIAOMI_APP,
        NOTIFICATIONS,
        AUTOSTART,
    }

    private fun shizukuIntent(context: Context): Intent =
        context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE)
            ?: Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://shizuku.rikka.app/"))
    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
    private const val PREF_CONTROL = "panel_control"
    private const val KEY_PANEL_DISABLED = "panel_disabled"
    private const val KEY_AUTOSTART_CONFIRMED = "autostart_confirmed"
    private const val MIUI_OP_AUTO_START = 10008

    fun isPanelDisabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_CONTROL, Context.MODE_PRIVATE)
            .getBoolean(KEY_PANEL_DISABLED, false)

    fun setPanelDisabled(context: Context, disabled: Boolean) {
        context.getSharedPreferences(PREF_CONTROL, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PANEL_DISABLED, disabled)
            .commit()
    }

    fun isAutostartConfirmed(context: Context): Boolean =
        context.getSharedPreferences(PREF_CONTROL, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTOSTART_CONFIRMED, false)

    fun setAutostartConfirmed(context: Context, confirmed: Boolean) {
        context.getSharedPreferences(PREF_CONTROL, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTOSTART_CONFIRMED, confirmed)
            .apply()
    }

    /**
     * Checks Xiaomi/HyperOS hidden AppOp OP_AUTO_START (10008) when readable.
     * Only trusts MODE_ALLOWED as true; otherwise falls back to local confirmation
     * or null (never false), so it never blocks Setup.allDone() on HyperOS versions
     * that restrict or ignore this op code.
     */
    fun autostartState(context: Context): Boolean? {
        val allowedByOp = runCatching {
            val ops = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return@runCatching false
            val method = ops.javaClass.getMethod(
                "checkOpNoThrow",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                String::class.java,
            )
            val mode = method.invoke(ops, MIUI_OP_AUTO_START, android.os.Process.myUid(), context.packageName) as? Int
            mode == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
        if (allowedByOp) return true
        return if (isAutostartConfirmed(context)) true else null
    }

    fun xiaomiRearAppInstalled(context: Context): Boolean? {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val onPhone = runCatching {
            pm.getApplicationInfo(Panel.XIAOMI_REAR_APP, PackageManager.MATCH_UNINSTALLED_PACKAGES)
        }.isSuccess
        if (!onPhone) return null
        @Suppress("DEPRECATION")
        val info = runCatching { pm.getApplicationInfo(Panel.XIAOMI_REAR_APP, 0) }.getOrNull()
            ?: return false
        return info.flags and android.content.pm.ApplicationInfo.FLAG_SUSPENDED == 0
    }

    fun steps(context: Context, shizukuGranted: Boolean, shizukuRunning: Boolean): List<Step> =
        listOfNotNull(
            Step(
                title = AppLang.t("Shizuku läuft", "Shizuku running"),
                why = AppLang.t(
                    "Das Rückdisplay verweigert normalen Apps den Zugriff. Shizuku verleiht dieser App " +
                        "die nötigen Rechte, um Fenster dorthin zu legen. Starte Shizuku in seiner eigenen App – " +
                        "über Kabelloses Debugging klappt es auch ohne PC.",
                    "The rear display refuses an ordinary app. Shizuku lends this one " +
                        "the privilege to move a window there. Start it from its own app — " +
                        "Wireless debugging is the way without a computer.",
                ),
                satisfied = shizukuRunning,
                open = { shizukuIntent(context) },
                kind = Kind.OPEN,
                access = Privacy.Access.SHIZUKU,
                next = AppLang.t(
                    "Als Nächstes öffnet sich die Shizuku-App oder die Website (shizuku.rikka.app), falls sie noch nicht installiert ist.",
                    "Next: Shizuku's own app, or its site (shizuku.rikka.app) while it is not installed.",
                ),
            ),
            Step(
                title = AppLang.t("Diese App in Shizuku erlauben", "Allow this app in Shizuku"),
                why = AppLang.t(
                    "Shizuku fragt einmalig, ob diese App es nutzen darf. Ohne diese Freigabe " +
                        "kann nichts auf dem Rückdisplay angezeigt werden. Tippen fragt erneut.",
                    "Shizuku asks once whether this app may use it. Until you allow it, " +
                        "nothing here can reach the rear display. This row asks again.",
                ),
                satisfied = shizukuRunning && shizukuGranted,
                open = null,
                kind = Kind.SHIZUKU,
                access = Privacy.Access.SHIZUKU,
                next = AppLang.t(
                    "Als Nächstes fragt Shizuku, ob diese App es verwenden darf.",
                    "Next: Shizuku asks whether this app may use it.",
                ),
            ),
            Step(
                title = AppLang.t("Benachrichtigungszugriff (optional)", "Notification access (optional)"),
                why = AppLang.t(
                    "Für Benachrichtigungen, Mediensteuerung sowie synchronisierte Timer & Wecker. " +
                        "Sobald Shizuku freigegeben ist, wird dies automatisch oder mit einem Tippen aktiviert.",
                    "For notifications, media controls, and synced timers & alarms. " +
                        "Once Shizuku is granted, this is enabled automatically or with one tap.",
                ),
                satisfied = notificationAccess(context),
                open = { notificationAccessIntent() },
                kind = Kind.NOTIFICATIONS,
                access = Privacy.Access.NOTIFICATIONS,
                next = AppLang.t(
                    "Wenn Shizuku aktiv ist, aktiviert Backdisplay den Zugriff automatisch (inkl. Freigabe eingeschränkter Einstellungen).",
                    "When Shizuku is active, Backdisplay grants access automatically (including lifting restricted settings).",
                ),
                optional = true,
            ),
            Step(
                title = AppLang.t("Keine Akku-Beschränkungen", "No battery restrictions"),
                why = AppLang.t(
                    "Mit Beschränkung beendet das System den Hintergrunddienst und das Rückdisplay " +
                        "friert beim letzten Stand ein – alte Werte bleiben stehen.",
                    "Restricted, the poll service is stopped and the panel freezes on " +
                        "its last reading — showing old numbers as though they were current.",
                ),
                satisfied = (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
                    .isIgnoringBatteryOptimizations(context.packageName),
                access = Privacy.Access.BATTERY,
                next = AppLang.t(
                    "Als Nächstes öffnen sich die Android-App-Einstellungen. Stelle den Akkuverbrauch auf „Keine Beschränkungen“.",
                    "Next: this app's page in Android's settings. Set its battery use to no restrictions.",
                ),
                open = {
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .setData(Uri.fromParts("package", context.packageName, null))
                },
            ),
            Step(
                title = AppLang.t("Autostart", "Autostart"),
                why = AppLang.t(
                    "HyperOS lässt diese App sonst nicht von selbst starten. Falls der Status im System " +
                        "nicht automatisch lesbar ist, genügt ein kurzes Prüfen über diese Zeile – sie bleibt jederzeit antippbar.",
                    "HyperOS blocks background restarts without Autostart. If HyperOS hides this toggle from apps, " +
                        "tapping this row marks it checked and lets you verify it anytime.",
                ),
                satisfied = autostartState(context),
                kind = Kind.AUTOSTART,
                access = Privacy.Access.AUTOSTART,
                next = AppLang.t(
                    "Als Nächstes öffnet sich die HyperOS-Autostart-Liste. Prüfe bzw. aktiviere dort Backdisplay.",
                    "Next: HyperOS's Autostart list. Verify or enable Autostart for this app.",
                ),
                open = {
                    Intent().setClassName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity",
                    )
                },
                optional = true,
            ),
            Step(
                title = AppLang.t("Rückdisplay", "Rear display"),
                why = AppLang.t(
                    "Vom System erkannt. Fehlt dieser Eintrag, unterstützt das Gerät kein Rückdisplay.",
                    "Found by the system. If this is missing, the phone is not one this app can drive.",
                ),
                satisfied = (context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager)
                    .getDisplay(Panel.DISPLAY_ID) != null,
                open = null,
                isDeviceCheck = true,
            ),
            Step(
                title = AppLang.t("App in den letzten Apps sperren", "Lock the app in recents"),
                why = AppLang.t(
                    "Sperre diese App in der App-Übersicht (Recents) – Übersicht öffnen, App lange drücken, " +
                        "Schloss-Symbol tippen. Sonst beendet „Alle schließen“ den Dienst und das Rückdisplay verschwindet.",
                    "Lock this app in recents — open recents, long-press it, tap the " +
                        "padlock. Otherwise \"close all\" kills the poll service and takes " +
                        "the panel down with it.",
                ),
                satisfied = null,
                open = null,
            ),
        )

    fun notificationAccess(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    fun notificationAccessIntent(): Intent = Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")

    fun allDone(steps: List<Step>): Boolean =
        steps.filter { it.satisfied != null && !it.optional && (it.open != null || !it.isDeviceCheck) }.all { it.satisfied == true }

    fun panelAllowed(context: Context, status: ShizukuBridge.Status): Boolean =
        !isPanelDisabled(context) && allDone(steps(context, status.granted, status.running)) && !shownByXiaomi(context)

    fun shownByXiaomi(context: Context): Boolean = xiaomiRearAppInstalled(context) == true
}
