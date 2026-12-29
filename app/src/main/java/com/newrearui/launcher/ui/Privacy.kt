package com.newrearui.launcher.ui

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.newrearui.launcher.data.AppLang

/**
 * What this app tells the user about their data, in one place (German & English).
 */
object Privacy {

    /** Set this to your own published privacy-policy URL. */
    const val POLICY_URL = ""

    const val NOTICE_VERSION = 2

    private const val NOTICE_DE =
        "Was dein Handy verlässt:\n" +
            "• Nur wenn du es aktivierst: Wetterdaten von Open-Meteo (der eingegebene Ort oder " +
            "dein ungefährer Standort) und Songtexte von lrclib.net (Titel, Interpret, Album und Dauer).\n" +
            "• Bei der Rückseiten-Gesichtsentsperrung kann Google ML Kit Geräte- und Installations-IDs " +
            "sowie Diagnose- und Nutzungsdaten an Google senden.\n\n" +
            "Was lokal bleibt: Benachrichtigungen auf dem Rückdisplay werden niemals gespeichert oder gesendet. " +
            "Die Gesichtserkennung läuft lokal auf dem Gerät. Kamerabilder werden sofort verworfen und das " +
            "verschlüsselte Gesichtsmuster ist von Backups ausgeschlossen. Du kannst es unter System → " +
            "Rückseiten-Gesichtsentsperrung jederzeit löschen."

    private const val NOTICE_EN =
        "What leaves your phone:\n" +
            "• Only if you turn them on: the weather, from Open-Meteo (the place you type, or " +
            "your approximate location), and lyrics, from lrclib.net (the song's name, artist, " +
            "album and length).\n" +
            "• With rear face unlock, Google ML Kit may send device and installation identifiers, " +
            "usage metrics and diagnostics to Google.\n\n" +
            "What stays on it: notifications shown on the back are never stored or sent. " +
            "Face matching happens on this phone. Camera frames are discarded and the " +
            "encrypted face template is excluded from backups. Delete it in System → Rear face unlock."

    val NOTICE: String
        get() = AppLang.t(NOTICE_DE, NOTICE_EN)

    private const val PREFS = "privacy"
    private const val KEY_SEEN = "notice_version_seen"

    fun noticeDue(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_SEEN, 0) < NOTICE_VERSION

    fun showNotice(context: Context, onDone: () -> Unit): AlertDialog {
        val dialog = Modal.show(Modal.builder(context)
            .setTitle(AppLang.t("Datenschutz", "Your privacy"))
            .setMessage(NOTICE)
            .setNeutralButton(AppLang.t("Datenschutzerklärung", "Privacy policy"), null)
            .setPositiveButton("OK", null))
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.setOnClickListener { openPolicy(context) }
        dialog.setOnDismissListener {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt(KEY_SEEN, NOTICE_VERSION).apply()
            onDone()
        }
        return dialog
    }

    fun openPolicy(context: Context) {
        if (POLICY_URL.isBlank()) {
            Toast.makeText(
                context,
                AppLang.t("Keine Datenschutzerklärungs-URL hinterlegt", "No privacy policy URL configured"),
                Toast.LENGTH_LONG,
            ).show()
            return
        }
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(POLICY_URL))) }
            .onFailure {
                Toast.makeText(
                    context,
                    AppLang.t("Konnte $POLICY_URL nicht öffnen", "Could not open $POLICY_URL"),
                    Toast.LENGTH_LONG,
                ).show()
            }
    }

    enum class Access(
        val titleDe: String,
        val titleEn: String,
        val textDe: String,
        val textEn: String,
    ) {
        NOTIFICATIONS(
            "Benachrichtigungszugriff erlauben?",
            "Allow notification access?",
            "Mit Benachrichtigungszugriff kann das Rückdisplay Hinweise anderer Apps anzeigen und die " +
                "Medienwiedergabe steuern. Standardmäßig werden nur App-Name und Titel angezeigt – der " +
                "Nachrichtentext nur, wenn du das einschaltest. Bedenke, dass das Rückdisplay nach außen " +
                "zeigt; ist „Mit Front-Benachrichtigungen synchronisieren“ aktiv, löscht das Wegwischen " +
                "hinten die Meldung auch vorn. Benachrichtigungen werden nie gespeichert oder versendet; " +
                "Titelinfos werden nur für Songtexte gesendet, falls du diese aktivierst.",
            "With notification access the back can show other apps' notifications and control " +
                "what is playing. It shows a notification's app and title — the message text " +
                "only if you turn that on — and the back faces away from you, so people behind " +
                "you can read it; with \"Sync with front notifications\" on, swiping a card away " +
                "on the back clears it on the phone too. Notifications are never stored or sent " +
                "off the phone; what is playing leaves it only for lyrics, if you turn them on.",
        ),
        SHIZUKU(
            "Über Shizuku",
            "About Shizuku",
            "Shizuku erlaubt dieser App, einen Hilfsdienst mit Android-Shell-Rechten (ADB) auszuführen, " +
                "die das Rückdisplay benötigt. Der Dienst zeigt das Panel und angepinnte Apps auf der " +
                "Rückseite an, verschiebt oder schließt sie dort, liest Eingaben am Rück-Touchscreen, " +
                "erfasst den Rückbildschirm kurz im Speicher für Übergänge und Kameraleisten-Farben, " +
                "erkennt die aktive App vorn (für „Nach hinten senden“), regelt Helligkeit und DPI, " +
                "schaltet WLAN, Bluetooth und mobile Daten per Tippen um und blendet auf Wunsch Xiaomis " +
                "Rückdisplay-App aus. Der Frontbildschirm wird nie erfasst, nichts wird gespeichert und " +
                "es werden keine Netzwerkverbindungen aufgebaut.",
            "Shizuku lets this app run a helper with Android's shell (adb) rights, which the " +
                "rear display needs. The helper puts the panel and the apps you pin on the " +
                "back and moves or closes them there, reads the rear touchscreen, captures the " +
                "rear screen in memory for the loading cover and the camera strip's color, " +
                "reads which app is in front (for \"Send to back\"), sets the rear's brightness " +
                "and density, turns Wi-Fi, Bluetooth and mobile data on or off when you tap them " +
                "on the back, and hides Xiaomi's rear-screen app if you ask. It never captures " +
                "the front screen, saves no captures and makes no network connections.",
        ),
        BATTERY(
            "Keine Akku-Beschränkungen",
            "No battery restrictions",
            "Ohne Beschränkung wird der Hintergrunddienst nicht vom System beendet. So bleiben " +
                "Rückdisplay, Wetter und Widgets aktuell, solange das Panel wach ist. Die App erhält " +
                "dadurch keinen Zugriff auf andere Daten.",
            "Unrestricted, the service that keeps the panel current is not stopped in the " +
                "background. It keeps the rear display, weather and widgets current while the " +
                "panel is awake. This gives the app no access to anything else.",
        ),
        AUTOSTART(
            "Autostart",
            "Autostart",
            "Mit Autostart darf HyperOS den Dienst nach einem Neustart oder Prozess-Stopp " +
                "automatisch wieder starten, sodass dein Rückdisplay von selbst zurückkehrt. " +
                "Es werden dadurch keine weiteren Rechte erteilt.",
            "Autostart lets HyperOS restart this app's service after a reboot, or after the " +
                "system has stopped it, so the panel comes back on its own. It gives the app " +
                "no access to anything else.",
        ),
        LOCATION(
            "Standort des Handys verwenden?",
            "Use the phone's location?",
            "Für das Wetter wird der ungefähre Standort vor jeder Aktualisierung – alle 5 Minuten, " +
                "solange das Rückdisplay aktiv ist – ausgelesen und für die Vorhersage an Open-Meteo " +
                "gesendet. Er wird nicht gespeichert und ein genauer GPS-Standort wird nie abgefragt.",
            "For the weather, the phone's approximate location is read before each update — " +
                "every 5 minutes while the panel on the back is awake — and sent to Open-Meteo " +
                "for the forecast. It is not saved, and precise location is never asked for.",
        ),
        TILE(
            "Kachel „Nach hinten senden“ hinzufügen?",
            "Add the \"Send to back\" tile?",
            "Über diese Schnelleinstellungs-Kachel verschiebst du die aktuell geöffnete App per " +
                "Shizuku direkt aufs Rückdisplay. Dabei wird nur erkannt, welche App vorn läuft – " +
                "es verlassen keine Daten das Gerät.",
            "Tapped in Quick Settings, the tile moves the app on this screen to the back, " +
                "through Shizuku. It reads only which app is in front, and nothing leaves " +
                "the phone.",
        );

        val title: String get() = AppLang.t(titleDe, titleEn)
        val text: String get() = AppLang.t(textDe, textEn)
    }

    fun disclose(
        context: Context,
        access: Access,
        lead: String? = null,
        next: String? = null,
        onCancel: () -> Unit = {},
        open: () -> Unit,
    ) {
        var went = false
        val text = listOfNotNull(lead, access.text, next).joinToString("\n\n")
        val dialog = Modal.show(Modal.builder(context)
            .setTitle(access.title)
            .setMessage(text)
            .setNegativeButton(AppLang.t("Abbrechen", "Cancel"), null)
            .setPositiveButton(AppLang.t("Weiter", "Continue")) { _, _ -> went = true; open() })
        dialog.setOnDismissListener { if (!went) onCancel() }
    }
}
