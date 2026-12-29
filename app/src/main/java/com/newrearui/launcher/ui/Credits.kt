package com.newrearui.launcher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.LinearLayout
import com.newrearui.launcher.data.AppLang

/**
 * Transparente Credits & Herkunftsnachweise fuer Backdisplay (MIT-Lizenz).
 */
object Credits {

    data class Credit(
        val name: String,
        val url: String,
        val whyDe: String,
        val whyEn: String,
    ) {
        val why: String
            get() = AppLang.t(whyDe, whyEn)
    }

    val PEOPLE = listOf(
        Credit(
            "micv389 · Backdisplay",
            "https://github.com/micv389/Backdisplay",
            "Zusammenführung, Web-/Server-Manager-Integration, DE/EN-Lokalisierung & Pflege (MIT).",
            "Integration, Web/Server manager, German/English localization & maintenance (MIT).",
        ),
        Credit(
            "DanielZhely / 896kb · TergoUI",
            "https://github.com/DanielZhely/new-rear-ui",
            "Basis-Launcher: Liquid Glass, 9 Uhren, 7 Widgets, Control Center, App Drawer, 1 Hz AOD & Xiaomi 17/18 Geräte-Erkennung (MIT).",
            "Core rear launcher: Liquid Glass, 9 clock faces, 7 widgets, Control Center, App Drawer, 1 Hz AOD & Xiaomi 17/18 device detection (MIT).",
        ),
        Credit(
            "Dustnator · rückdisplay",
            "https://github.com/Dustnator/rueckdisplay",
            "Ursprung der interaktiven Offline-HTML-Szenen und des Rückdisplay-Konzepts (MIT).",
            "Origin of the offline interactive HTML scenes and rear display concept (MIT).",
        ),
        Credit(
            "u/Over_Squash3318",
            "https://www.reddit.com/user/Over_Squash3318/",
            "Feedback und Tests für das Pro Max.",
            "Shared feedback and testing for the Pro Max.",
        ),
    )

    fun show(context: Context) {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 20), dp(context, 4), dp(context, 20), 0)
        }
        for (person in PEOPLE) {
            SettingsRows.navigation(box, person.name, link = true) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(person.url)))
            }
            SettingsRows.note(box, person.why)
        }
        Modal.show(Modal.builder(context)
            .setTitle(AppLang.t("Credits & Herkunft", "Credits & Attribution"))
            .setView(box)
            .setPositiveButton(AppLang.t("Schließen", AppLang.t("Schließen", "Close")), null))
    }

    private fun dp(context: Context, value: Int) =
        (value * context.resources.displayMetrics.density).toInt()
}
