# Verlauf / Changelog

## v1.0.33 (31.12.2026)

### Deutsch
- **1-Klick-In-App-APK-Update (`UpdateCheck.kt`, `MainActivity.kt`, `MiuixSettingsScreen.kt`, `AndroidManifest.xml`):**
  - Erkennt im GitHub-Release automatisch die passende Edition (`Backdisplay_Standard_v*.apk` bzw. `Backdisplay_Full_v*.apk`), lädt die APK mit Fortschrittsanzeige direkt in die App herunter und startet sofort den nativen Android-Installer (`FileProvider` + `REQUEST_INSTALL_PACKAGES`) — auch direkt über **Jetzt updaten** in der Push-Benachrichtigung.
- **Einheitliche Fork-Fußzeile & Workflow-Pflege:**
  - Dezente zweite Fußzeile `Fork von 896kb/TergoUI & Dustnator/rueckdisplay (MIT)` unter der Versionszeile ergänzt.
  - `.github/workflows/build-release.yml` auf `actions/setup-java@v5` und `timeout-minutes: 25` aktualisiert.

### English
- **1-Click In-App APK Self-Updater (`UpdateCheck.kt`, `MainActivity.kt`, `MiuixSettingsScreen.kt`, `AndroidManifest.xml`):**
  - Automatically matches the installed edition (`Standard` vs. `Full`) from GitHub Releases, downloads the APK with live progress directly inside the app, and launches Android's PackageInstaller via `FileProvider` + `REQUEST_INSTALL_PACKAGES` (also directly from push notifications).
- **Unified fork attribution & CI maintenance:** Added subtle fork footer line and updated GitHub Actions to `actions/setup-java@v5` with job timeout.

## v1.0.32 (30.12.2026)

### Deutsch
- **Ladeanimation beim Anstecken repariert (`RearDialView.kt`, `RearActivity.kt`, `RearPanelService.kt`):**
  - **Ursache behoben:** `powerReceiver` für den System-Broadcast `ACTION_POWER_CONNECTED` war mit `RECEIVER_NOT_EXPORTED` registriert — unter Android 14/15/16 (`targetSdk 36`) blockiert das System den Broadcast dadurch komplett. Jetzt korrekt als `RECEIVER_EXPORTED` registriert.
  - **Dreifach abgesichert ohne Doppel-Start:** Zusätzlich leitet `RearPanelService` beim Anstecken `ACTION_CHARGE` nach dem Aufwecken an `RearActivity` weiter und `RearActivity` erkennt den Wechsel `nicht ladend → ladend` auch direkt über `ACTION_BATTERY_CHANGED` (mit 1,2-Sekunden-Deduplizierung gegen Stottern).
  - **Sichtbar auch über aktiven Web-Szenen:** Während die 5-Sekunden-Ladeanimation läuft, blendet `RearActivity` ein darüberliegendes `WebSceneOverlayView` kurz aus und direkt danach sauber wieder ein.
- **Einheitlicher 30-Minuten-Auto-Update-Check mit Push & ETag (`UpdateCheck.kt`, `RearPanelService.kt`):** Prüft jetzt alle 30 Minuten automatisch im Hintergrund sowie beim App-Start per GitHub-ETag (`If-None-Match` / `304`, verbraucht kein API-Limit), sendet einmal pro neuer Version eine Android-Push-Benachrichtigung und zeigt das wegdrückbare Update-Banner (manueller Check blendet es wieder ein).
- **Konflikt-Erkennung & Google Play AAB (`RearConflictDetector.kt`, Workflow):** Erkennt jetzt zusätzlich die Paket-ID `de.rueckdisplay.app`; GitHub Actions baut neben den APKs jetzt auch signierte `.aab`-Bundles für Google Play (`Backdisplay-Play-AABs` ausschließlich als Actions-Artifact, nicht im öffentlichen Release).

### English
- **Fixed charging animation on charger plug-in (`RearDialView.kt`, `RearActivity.kt`, `RearPanelService.kt`):**
  - **Root cause fixed:** `powerReceiver` for `ACTION_POWER_CONNECTED` used `RECEIVER_NOT_EXPORTED`, causing Android 14+ (`targetSdk 36`) to silently drop the system broadcast. Switched to `RECEIVER_EXPORTED`.
  - **Triple fallback with deduplication:** `RearPanelService` now forwards `ACTION_CHARGE` on plug-in after waking the rear screen, and `RearActivity` also catches `not charging → charging` edges via `ACTION_BATTERY_CHANGED` (deduplicated within 1.2s).
  - **Visible over active WebScenes:** Temporarily hides `WebSceneOverlayView` while the 5-second charging animation plays, restoring it immediately afterwards.
- **Unified 30-minute auto-update check with push & ETag (`UpdateCheck.kt`, `RearPanelService.kt`):** Automatically checks GitHub Releases every 30 minutes in the background and on app resume using ETag (`304 Not Modified`, zero rate-limit burn), sends an Android push notification once per version, and keeps the dismissible banner in sync.
- **Conflict detector & Google Play AAB (`RearConflictDetector.kt`, workflow):** Added `de.rueckdisplay.app` to conflict detection and added signed `.aab` Google Play bundle builds as a dedicated GitHub Actions artifact (kept out of public releases).

## v1.0.31 (30.12.2026)

### Deutsch
- **Build-Fix (`RearUserService.kt`):** Kotlin-Syntaxfehler beim Beenden des `:rear`-UI-Prozesses aus `v1.0.30` behoben — die `/proc`-Erkennung läuft jetzt komplett in sauberem Kotlin (ohne Shell-Anführungszeichen oder ungültige `\0`-Escapes).
- **Autostart-Erkennung & Einrichtungs-Dialog verbessert (`Setup.kt`, `MiuixDialogs.kt`, `MainActivity.kt`):**
  - Liest auf Xiaomi/HyperOS zusätzlich die versteckte System-Berechtigung `OP_AUTO_START (10008)` aus und zeigt bei aktivem Autostart direkt einen Haken (`✓`) an.
  - Falls HyperOS das direkte Auslesen sperrt, blockiert der Eintrag nie den **Fertig**-Button, merkt sich das Öffnen/Prüfen lokal mit Haken und bleibt jederzeit antippbar.
  - Bei bewusst deaktiviertem Backdisplay öffnet sich die Einrichtung beim App-Start nicht mehr automatisch.

### English
- **Build fix (`RearUserService.kt`):** Fixed the Kotlin syntax error introduced in `v1.0.30` while terminating the `:rear` UI process — `/proc` scanning now runs in clean Kotlin without fragile shell quoting or invalid `\0` escapes.
- **Improved Autostart detection & setup dialog (`Setup.kt`, `MiuixDialogs.kt`, `MainActivity.kt`):**
  - Reads Xiaomi/HyperOS's hidden `OP_AUTO_START (10008)` op when accessible and displays a checkmark (`✓`) automatically if allowed.
  - If HyperOS blocks reading the state, Autostart never blocks the **Done** button, remembers once checked/opened, and stays tappable anytime.
  - Setup checklist no longer auto-opens while Backdisplay is intentionally disabled.

## v1.0.30 (30.12.2026)

### Deutsch
- **Kritischer Fix für „Backdisplay deaktivieren“ (bleibt jetzt wirklich dauerhaft aus!):**
  - Ursache behoben: `RearUserService` lief ebenfalls unter dem Prozess-Suffix `:rear` und hat sich in `v1.0.28`/`v1.0.29` per `pkill` selbst beendet, worauf `ShizukuBridge.onServiceDisconnected()` den Shizuku-Dienst sofort frisch neu gestartet hat (inkl. aktivem App-Drawer-Wisch und Watchdog).
  - `RearUserService.hide()` entfernt jetzt nur noch den eigenen `RearActivity`-Task und beendet gezielt ausschließlich den App-UI-Prozess (niemals die eigene Shizuku-PID/UID). Danach trennt und beendet `ShizukuBridge.disconnectUserService()` den Shizuku-Dienst sauber (`unbindUserService(..., remove = true)`), sodass kein `getevent`/Touch-Watcher, App-Drawer oder Watchdog mehr aktiv bleibt.
  - Zusätzliche Sperren in `ShizukuBridge` (`onServiceConnected`, `onServiceDisconnected`, `wake`, `bindWhenReachable`), `RearPanelService` (`onCreate`, `safeSupervise`), `MainActivity.onResume()` und `NotificationRelay` garantieren, dass Backdisplay aus bleibt, bis du wieder **Backdisplay aktivieren** tippst.
- **Erweiterte Konflikt-Erkennung (bekannte Mods + Heuristik + Live-Check auf Display 1):**
  - Prüft neben der erweiterten Liste bekannter Rückdisplay-Mods (*TergoUI*, *New Rear UI*, *Magic Rear*, *Rückdisplay-Mod*) zusätzlich installierte Nutzer-Launcher-Apps per Stichwort-Heuristik (ohne `QUERY_ALL_PACKAGES`) **und** prüft nach dem Deaktivieren live per Shizuku (`rearTopPackage` auf Display 1), ob irgendeine fremde App das Rückdisplay sofort wieder übernimmt.

### English
- **Critical fix for "Disable Backdisplay" (now stays completely off until re-enabled):**
  - Fixed the root cause where `RearUserService` (which also uses the `:rear` process suffix) killed itself via `pkill` during `hide()`, causing `ShizukuBridge.onServiceDisconnected()` to immediately respawn a fresh shell service with active touch watchers and App Drawer gestures.
  - `RearUserService.hide()` now only removes `RearActivity` tasks and targets strictly the non-shell `:rear` app PID; afterwards `ShizukuBridge.disconnectUserService()` cleanly tears down the Shizuku UserService (`unbindUserService(..., remove = true)`).
  - Added disabled-state guards across `ShizukuBridge`, `RearPanelService.onCreate()`, `MainActivity.onResume()`, and `NotificationRelay` so nothing restarts until you tap **Enable Backdisplay**.
- **Upgraded conflict detection (known mods + launcher heuristics + live Display-1 check):**
  - Combines an expanded known-mod list, a permission-free keyword scan of installed user launcher apps, and a live Shizuku Display-1 top-package check (`rearTopPackage`) right after disabling to catch even unknown competing apps.

## v1.0.29 (30.12.2026)

### Deutsch
- **Konflikt-Erkennung & Warnhinweis für andere Rückdisplay-Apps:** Erkennt beim Start und beim Deaktivieren installierte/aktive Alternativen (z. B. *Magic Rear*, *TergoUI / New Rear UI*, *Rückdisplay-Mod*) und zeigt direkt über dem Hauptbutton einen Hinweis mit Direkt-Link zur App-Info (zum Beenden oder Deinstallieren), damit Nutzer sofort sehen, falls eine andere App das Rückdisplay wieder übernimmt.

### English
- **Rival rear-display app detection & warning:** Detects installed or active alternatives (e.g. *Magic Rear*, *TergoUI / New Rear UI*, *Rueckdisplay-Mod*) on resume and disable, showing a notice above the toggle button with a shortcut to App Info.

## v1.0.28 (30.12.2026)

### Deutsch
- **Echter „Backdisplay aktivieren / deaktivieren“-Schalter (komplettes Abschalten + Original-Rückdisplay sofort zurück):**
  - Der Hauptbutton heißt jetzt eindeutig **Backdisplay deaktivieren** / **Backdisplay aktivieren** und speichert den Zustand dauerhaft (`Setup.isPanelDisabled`), sodass auch nach App-Wechsel oder Neustart (`BootReceiver` / `RearPanelService`) nichts heimlich wieder startet.
  - Beim Deaktivieren wird zuerst der Vordergrunddienst (`RearPanelService`) gestoppt; `RearUserService.hide()` beendet zusätzlich *Magic Snap* (`frontSwipe` / 3-Finger-Wisch), AOD-Hold, alle Shell-Overlays, entfernt den `RearActivity`-Task über `am stack remove` vom Rückdisplay und beendet den isolierten `:rear`-Prozess sauber (`finishAndRemoveTask()` + `pkill`).
  - `restoreXiaomiRearApp()` erkennt auch ein vorher nur suspendiertes `com.xiaomi.subscreencenter` (HyperOS 4) zuverlässig als wiederhergestellt und weckt Xiaomis Original-Rückdisplay direkt wieder auf Display 1 auf.
- **Mobile-freundliche README (`README.md` / `README.en.md`):** Breite Tabellen oben im Download-Bereich, bei der Editions-Übersicht und der Geräteliste durch sauber umbrechende Listen ersetzt, damit auf dem Handy nichts mehr abgeschnitten wird.

### English
- **True "Enable / Disable Backdisplay" toggle (complete shutdown + immediate stock Xiaomi rear display restore):**
  - Renamed the primary toggle to **Disable Backdisplay** / **Enable Backdisplay** backed by a persistent state (`Setup.isPanelDisabled`), preventing `RearPanelService` and `BootReceiver` from restarting while disabled.
  - Disabling now stops `RearPanelService` first, shuts down *Magic Snap* (`frontSwipe` 3-finger watch), AOD holds, and shell overlays in `RearUserService.hide()`, removes the `RearActivity` task from display 1 (`am stack remove` + `finishAndRemoveTask()`), and terminates any lingering `:rear` process.
  - `restoreXiaomiRearApp()` now reliably recognizes unsuspended `com.xiaomi.subscreencenter` packages on HyperOS 4 and nudges/wakes Xiaomi's stock rear display back onto display 1 immediately.
- **Mobile-friendly README (`README.md` / `README.en.md`):** Replaced wide Markdown tables in the download header, edition comparison, and device list with responsive lists so nothing overflows on smartphone screens.

## v1.0.27 (30.12.2026)

### Deutsch
- **Dual-APK-Build (Standard + Full) gegen Google-Play-Protect-Blockierung:** Ab sofort baut GitHub Actions automatisch zwei signierte APKs pro Release mit identischer Paket-ID (Wechsel jederzeit per Drüberinstallieren ohne Datenverlust):
  - **`Backdisplay_Standard_v*.apk`:** Entfernt den `NotificationListenerService` komplett aus dem Manifest (`app/src/standard/AndroidManifest.xml`), damit Google Play Protect das Sideloading aus Telegram/Browsern nicht blockiert. Alle Kernfunktionen (Liquid Glass, 9 Uhren, 14 HTML-Szenen, Countdown-Manager, Wetter, App-Drawer, Kontrollzentrum, 1 Hz AOD, lokaler Timer/Fokus-Timer, Rear Moments & alle 7 Gesten) laufen vollständig; lediglich gespiegelte Benachrichtigungen, Mediaplayer und synchronisierte System-Wecker/-Timer entfallen.
  - **`Backdisplay_Full_v*.apk`:** Voller Funktionsumfang inklusive Benachrichtigungen, Mediaplayer und synchronisierten System-Weckern/-Timern.
- **Saubere Standard-Edition-UX:** Einrichtungsassistent überspringt in der Standard-Edition automatisch den Benachrichtigungszugriff; die Bereiche *Benachrichtigungen* und *Medien* zeigen einen klaren Hinweis mit Direktlink zu den Releases, und der Footer zeigt die installierte Edition (`Standard` / `Full`).
- **Enthält ebenfalls den Fix aus `v1.0.26`:** *„Rückdisplay ausblenden“* beendet Backdisplay sauber und stellt Xiaomis Original-Rückdisplay sofort wieder her.

### English
- **Dual-APK Build (Standard + Full) to avoid Google Play Protect blocks:** GitHub Actions now automatically builds two signed APKs per release sharing the same package ID (switch in place anytime without losing settings):
  - **`Backdisplay_Standard_v*.apk`:** Strips `NotificationListenerService` completely from the merged manifest (`app/src/standard/AndroidManifest.xml`) so Play Protect does not block sideloading from Telegram/browsers. Keeps all core features (Liquid Glass, 9 clocks, 14 HTML scenes, Countdown Manager, Weather, App Drawer, Control Center, 1Hz AOD, local Timer/Focus Timer, Rear Moments & all 7 gestures), omitting only mirrored notifications, media player controls, and synced system alarms/timers.
  - **`Backdisplay_Full_v*.apk`:** Complete feature set including mirrored notifications, media player, and synced system alarms/timers.
- **Clean Standard Edition UX:** Setup checklist automatically skips Notification Access on Standard builds; Notifications & Media cards explain the difference with a direct Releases link, and the footer displays the active edition (`Standard` / `Full`).
- **Also includes `v1.0.26` fix:** *Hide rear display* now cleanly closes Backdisplay and immediately restores Xiaomi's stock rear display.

## v1.0.26 (30.12.2026)

### Deutsch
- **„Rückdisplay ausblenden“ korrigiert:** Beim Wiederherstellen von Xiaomis Original-Rückdisplay (`com.xiaomi.subscreencenter`) wird Backdisplay jetzt vorher sauber beendet und ausgeblendet (`bridge.hide()` + `ACTION_FINISH`), statt sich direkt danach wieder über Xiaomis Anzeige zu legen. Auch die Status-Meldungen wurden auf Deutsch umgestellt.
- **Installations-Hinweis zu Google Play Protect ergänzt:** Klare Schritt-für-Schritt-Anleitung in `README.md` / `README.en.md` für die Installation per ADB/Shizuku-Installer oder kurz pausiertem Play-Protect-Scan.

### English
- **Fixed "Hide rear display":** Restoring Xiaomi's stock rear display (`com.xiaomi.subscreencenter`) now cleanly hides and finishes Backdisplay (`bridge.hide()` + `ACTION_FINISH`) instead of immediately re-launching Backdisplay on top of it.
- **Added Google Play Protect installation note:** Added clear instructions in `README.md` / `README.en.md` for installing via ADB/Shizuku installer or temporarily pausing Play Protect scanning.

## v1.0.25 (30.12.2026)

### Deutsch
- **Einheitliche Standort-Auswahl (Manuell | Auto-Standort) fürs Wetter:** Sowohl direkt unter **Screens → Wetter** als auch unter **System → Wetter & Standort** gibt es jetzt denselben klaren **Manuell | Auto-Standort**-Umschalter.
  - **Manuell (ohne Standort-Freigabe):** Direktes Ortsnamen-Feld mit Open-Meteo-Suche und sofortiger Live-Aktualisierung von Vorschau & Rückdisplay, ohne jemals nach einer Standort-Berechtigung zu fragen.
  - **Auto-Standort (optional mit Erlaubnis):** Klare Freigabe-Karte mit *Erlauben / Aktualisieren* und Anzeige des aufgelösten Ortsnamens in der aktiven App-Sprache (Deutsch/Englisch).
  - **Kein Zwangs-Popup mehr:** Beim Antippen des Hauptscreens **Wetter** springt kein automatischer Standort-Dialog mehr auf — du entscheidest direkt darunter selbst zwischen *Manuell* und *Auto-Standort*.
- **Deutschsprachige Ortsnamen & Vorschau-Sync:** `WeatherApi` fragt Ortsnamen jetzt passend zur App-Sprache (`de`/`en`) ab; beim Tippen eines manuellen Orts oder beim Wechsel zurück auf *Manuell* aktualisieren sich Vorschau und Rückdisplay sofort.

### English
- **Unified Weather location toggle (Manual | Auto location):** Added the same **Manual | Auto location** pill selector directly in both **Screens → Weather** and **System → Weather & location**.
  - **Manual (no location permission):** Inline city input via Open-Meteo with instant live preview & rear display updates — never asks for location permission.
  - **Auto location (optional permission):** Dedicated status row with *Allow / Refresh* and live resolved city display in the active app language.
  - **No forced permission prompt:** Selecting the **Weather** main screen no longer auto-triggers the location permission dialog.
- **Localized place names & instant sync:** `WeatherApi` now uses the active UI language (`de`/`en`) for geocoding & reverse geocoding, and manual city resolution or switching back to Manual immediately refreshes the preview.

## v1.0.24 (30.12.2026)

### Deutsch
- **Kein Datum-Überlappen mehr bei hohen Uhrstilen:** `ClockAnchorLayout`, `HyperOsClockFaces`, `RearDialView` und `WebSceneOverlayView` reservieren bei aktivem **Datum (Mit Uhr)** jetzt sauber Platz über/unter der Uhr und skalieren sehr hohe Stile (*Dual, Condensed, Minimal Dial, Bold Stack, Eastern*) sanft ein, damit das Datum nie mehr auf den Ziffern landet.
- **Vorschau-Fixes (Benachrichtigungen, Laden & Widgets → AOD):**
  - Die Test-Benachrichtigung in der Vorschau respektiert jetzt den Hauptschalter **Benachrichtigungen auf Rückdisplay** und blendet aktive HTML-Szenen beim Einblenden nicht mehr flackernd aus.
  - Die Lade-Vorschau wird beim Wechsel auf andere Vorschau-Chips (*AOD, Medien, Widgets* usw.) sofort sauber beendet.
  - Der direkte Tab-Wechsel von **Widgets** zu **AOD** aktualisiert die Vorschau jetzt sofort auf die AOD-Uhr.
- **Aufgeräumte UI & 100 % Deutsch:** Doppelter Regler *Vertikale Uhr-Position* entfernt (alles läuft einheitlich über das globale 3×3-Raster), Zifferblätter **Split** & **Corner** zeigen jetzt deutsche Wochentage/Monate (`DEZ`, `30.12.`), und letzte englische Reste (*Send to back → Ans Rückdisplay*, *Theme default → Standard*, *of 7 active*, *Fast Charging / Discharging / Power*) wurden eingedeutscht.
- **Enthält zusätzlich komplett `v1.0.23` (Countdown-Manager) & Lizenz-Nachweise (`OFL-DepartureMono.txt`, `THIRD_PARTY_NOTICES.txt`).**

### English
- **Zero Date overlap on tall clock faces:** `ClockAnchorLayout`, `HyperOsClockFaces`, `RearDialView`, and `WebSceneOverlayView` now reserve vertical space for **Date (Follow clock)** and smoothly fit tall styles (*Dual, Condensed, Minimal Dial, Bold Stack, Eastern*) so the date never overlaps digits.
- **Live preview fixes (Notifications, Charging & Widgets → AOD):**
  - Notification preview now respects the master **Notifications on rear display** toggle and renders smoothly over active HTML scenes without background flicker.
  - Switching preview chips or tabs immediately clears any active charging preview overlay.
  - Switching directly from the **Widgets** tab to **AOD** now immediately transitions the preview to the AOD clock.
- **Cleaner UI & full German localization:** Removed redundant *Vertical clock position* slider (unified via global 3×3 grid), localized **Split** & **Corner** clock faces, and translated remaining English labels (*Send to back*, *Theme default*, widget counts, and charging states).
- **Also bundles full `v1.0.23` (Countdown manager) & complete license attributions (`OFL-DepartureMono.txt`, `THIRD_PARTY_NOTICES.txt`).**

## v1.0.23 (30.12.2026)

### Deutsch
- **Eigene Countdown-Verwaltung direkt unter der Countdown-Szene:** Sobald im Tab **Screens** die Szene **Countdown** aktiv ist, klappt darunter automatisch die neue Karte **„Countdown-Termine“** auf.
  - **Hinzufügen & Bearbeiten:** Eigener Dialog mit Name, nativem Datums- & Uhrzeit-Picker (inkl. Schnell-Uhrzeiten), **Jährlich wiederholen**-Schalter (ideal für Geburtstage & Feiertage) und 8 Akzentfarben.
  - **Sortieren & Löschen:** Termine lassen sich direkt per **↑ / ↓** untereinander verschieben, per **×** entfernen oder per **Standard** zurücksetzen.
  - **Sofort live:** Jede Änderung aktualisiert die Vorschau oben und das Rückdisplay sofort ohne Neustart.

### English
- **Built-in Countdown manager right below the Countdown scene:** Whenever **Countdown** is active in the **Screens** tab, a new **Countdown Events** section expands directly underneath.
  - **Add & edit events:** Editor dialog with title, native date & time pickers (plus quick time presets), **Repeat yearly** toggle (for birthdays & holidays), and 8 accent colors.
  - **Reorder & delete:** Move events up/down via **↑ / ↓**, delete via **×**, or restore defaults anytime.
  - **Instant live sync:** Updates both the front preview and rear display immediately without restarting.

## v1.0.22 (30.12.2026)

### Deutsch
- **Mediensteuerung entriegelt (kein Feststecken mehr bei Musik):**
  - Auf der Musikplayer-Seite blockiert der untere App-Drawer-Rand das Zurückwischen nicht mehr – jedes Hochwischen (mittig oder von unten) bringt dich sofort zurück auf die Hauptanzeige bzw. deine aktive HTML-Szene.
  - Zusätzlich schließt auch die Zurück-Geste (von rechts nach links) Musikplayer und Widgets sauber zur Startseite.
  - *„Bei Wiedergabe automatisch wechseln“* ist jetzt standardmäßig aus (weiterhin im Medien-Tab einschaltbar; springt auch dann maximal einmal pro Wiedergabe um, damit du danach auf der Startseite bleibst).
- **Mittige Wischgesten jetzt frei belegbar:** Unter **System → Gesten & Kontrollzentrum** stehen jetzt zusätzlich **Mittig nach oben wischen** (Standard: *Widgets öffnen*) und **Mittig nach unten wischen** (Standard: *Musikplayer öffnen*) direkt zur Auswahl – funktionieren auf allen Hauptscreens sowie über HTML-/Web-Szenen.
- **Rear Moments verbessert & verständlicher erklärt:** Verbesserte Erkennung des Front-Touchscreens in `ThreeUp.kt` (unterstützt auch Hex-Achsen `0035`/`0036` aus `getevent -pl`) sowie klare deutsche Beschreibung in den Einstellungen (3 Finger schnell nach **OBEN** wischen – nach unten ist Xiaomis Screenshot – alternativ jederzeit über **Teilen → Rear Moments**).

### English
- **Fixed being trapped on the Media player page:**
  - While on the Media page, the bottom App Drawer pull no longer intercepts upward swipes — swiping up from anywhere cleanly returns to the main screen or active HTML scene.
  - Right-edge Back now also closes both the Media page and Widgets page back to Home.
  - *Auto-switch on playback* now defaults to off (still toggleable in the Media tab, and triggers at most once per playback session so you are never pulled back).
- **Configurable middle swipes:** Added **Middle swipe up** (default: *Open widgets*) and **Middle swipe down** (default: *Open media player*) under **System → Gestures & Control Center**, working across both standard screens and HTML/Web scenes.
- **Improved Rear Moments detection & clarity:** Added hex-code axis fallback (`0035`/`0036`) in `ThreeUp.frontDevice()` and clarified the 3-finger swipe-UP vs Xiaomi screenshot-DOWN distinction and Android Share Sheet entry.

## v1.0.21 (30.12.2026)

### Deutsch
- **Dynamische Display- & Cutout-Geometrie überall vereinheitlicht:** `RearGeometry.cutoutFraction()` und `RearGeometry.cutoutUnitsFor()` liefern jetzt zentral die echte Kamera-Cutout-Breite für alle 4 unterstützten Modelle (**Xiaomi 17 Pro, 17 Pro Max, 18 Pro, 18 Pro Max**). Damit nutzen jetzt auch `RearDialView` (Uhr-, Datum- und AOD-Sicherheitsränder), `RearSceneSwitcherOverlay` (Karten-Wechsler), `RearActivity` (Rand- & Mittel-Wischzonen) und `WebSceneOverlayView` (HTML-Szenen & Web-Dashboards) exakt denselben gerätespezifischen linken Rand – auf den breiteren Pro-Max-Displays steht dadurch links der volle nutzbare Platz bis an die Linsen zur Verfügung.

### English
- **Unified dynamic display & cutout geometry everywhere:** Added centralized `RearGeometry.cutoutFraction()` and `RearGeometry.cutoutUnitsFor()` across all 4 supported models (**Xiaomi 17 Pro, 17 Pro Max, 18 Pro, 18 Pro Max**). `RearDialView` (clock, date, and AOD safe areas), `RearSceneSwitcherOverlay` (card switcher), `RearActivity` (edge & middle gesture zones), and `WebSceneOverlayView` (HTML scenes & web dashboards) now all share the exact same hardware-matched left margin, unlocking the full usable width right up to the camera lenses on Pro Max displays.

## v1.0.20 (30.12.2026)

### Deutsch
- **Einheitliche, randgenaue Uhr- & Datum-Positionierung (Uhr-Screen = HTML-Szenen):** Neue gemeinsame Layout-Engine (`ClockAnchorLayout`) für den Hauptscreen **Uhr** und **alle 14 HTML-Szenen / Web-Dashboards**.
  - **Kein Abschneiden mehr an den Rändern:** Jede der 9 Schnellpositionen (*Oben links* bis *Unten rechts*) richtet sich jetzt an der tatsächlich gemessenen Größe von Uhrzeit und Datum aus (unabhängig von Stil, Schriftart, Sekunden oder Größe) und begrenzt auch die Fein-Schieberegler sauber am sicheren Rand.
  - **Datum folgt der Uhr automatisch („Mit Uhr“):** Standardmäßig wandert das Datum sauber bündig über bzw. unter die Uhr mit – ganz ohne Überlappen oder Nachjustieren. Über das 3×3-Raster bei *Datum* lässt es sich weiterhin jederzeit in eine eigene Ecke legen und per **„Mit Uhr“** wieder ankoppeln.
  - **Identisches Format & Koordinatensystem überall:** Hauptscreen **Uhr** und alle HTML-Szenen nutzen jetzt dasselbe kompakte Datumsformat (`Mi., 30. Dez.` / `Wed, Dec 30`) und dasselbe `904 × 572`-Koordinatensystem – ein Wechsel zwischen *Uhr*, *Neon*, *Quallen* oder *Galaxie* verschiebt nichts mehr.
- **Klarer Button „Szene beenden“:** Im Screens-Tab neben `+ Web / Server` eindeutig benannt (statt „Ausblenden“).

### English
- **Unified, edge-safe Clock & Date positioning (Clock screen = HTML scenes):** Introduced shared `ClockAnchorLayout` across both the main **Clock** screen and **all 14 HTML scenes / web dashboards**.
  - **Zero edge clipping:** All 9 quick-position presets (*Top left* through *Bottom right*) align flush against the safe margins using the actual measured size of the clock and date (across all styles, fonts, seconds, and scales), and fine offset sliders clamp cleanly at every edge.
  - **Date follows Clock automatically ("Follow clock"):** By default, the date aligns cleanly above or below the clock with matching left/center/right alignment and zero overlap, while still allowing independent corner placement or one-tap re-attachment via **"Follow clock"**.
  - **Identical format & coordinate system everywhere:** Both the Clock screen and HTML scenes now share the same crisp date format (`Mi., 30. Dez.` / `Wed, Dec 30`) and `904 × 572` panel coordinates.
- **Clear "Stop scene" button:** Renamed the button next to `+ Web / Server` from ambiguous "Disable" to **"Stop scene"**.

## v1.0.19 (30.12.2026)

### Deutsch
- **Countdown-Szene komplett responsiv & geräteabhängig angepasst:** `Countdown.html` skaliert jetzt dynamisch über Viewport-Einheiten (`vh`/`vw`/`clamp`) und nutzt die automatische Geräte- und Kamera-Cutout-Erkennung (`RearGeometry` + `XiaomiDevice`) für alle 4 Modelle (**Xiaomi 17 Pro, 17 Pro Max, 18 Pro, 18 Pro Max**) sowie die App-Vorschau – nichts wird mehr unten abgeschnitten. Außerdem wird `<meta name="uhr" content="aus">` respektiert, sodass keine doppelte Uhr mehr über den Countdown-Karten liegt; Sprache (DE/EN) und HiDPI-Sternenhimmel passen sich automatisch an.
- **Klarer Button bei HTML-/Web-Szenen:** Der Button neben `+ Web / Server` heißt jetzt eindeutig **„Szene beenden“** statt „Ausblenden“.

### English
- **Fully responsive & device-aware Countdown scene:** Reworked `Countdown.html` with fluid viewport scaling (`vh`/`vw`/`clamp`) and injected hardware-matched camera cutout ratios (`RearGeometry` + `XiaomiDevice`) across all 4 models (**Xiaomi 17 Pro, 17 Pro Max, 18 Pro, 18 Pro Max**) and the front preview so nothing clips. Also respects `<meta name="uhr" content="aus">` to prevent a duplicate clock overlapping the countdown cards, and auto-syncs DE/EN labels + HiDPI starfield.
- **Clearer Web/HTML scene button:** Renamed the button next to `+ Web / Server` to **"Stop scene"** (*„Szene beenden“*) instead of ambiguous "Disable" (*„Ausblenden“*).

## v1.0.18 (30.12.2026)

### Deutsch
- **Alle Gesten jetzt überall – auch über HTML-Szenen & Web-Dashboards:** Mittig nach oben wischen öffnet jetzt auch über allen 14 HTML-Szenen und nicht-scrollenden Web-Dashboards flüssig die **Widgets**, mittig nach unten wischen den **Musikplayer**, von links nach rechts die **Kamera** (mit geblurter Live-Vorschau der aktiven Szene), von oben **Kontrollzentrum / Benachrichtigungen**, von unten den **App-Drawer** und 0,4 s halten den **Screen-Wechsler**. Beim Zurückwischen erscheint die HTML-Szene sofort wieder.
- **Hauptschalter für Benachrichtigungen auf dem Rückdisplay:** Neuer Schalter ganz oben unter **System → Benachrichtigungen**, um Benachrichtigungen (Banner, Leiste & AOD-Symbole) komplett abzuschalten – Mediensteuerung, synchronisierte Timer und Wecker bleiben dabei weiter aktiv.
- **Frei konfigurierbare Rand-Wischgesten:** Unter **System → Gesten & Kontrollzentrum** lassen sich jetzt alle 5 Ränder (**Links, Rechts, Oben links, Oben rechts, Unten**) frei belegen (*Kamera, Kontrollzentrum, Benachrichtigungen, Widgets, Musikplayer, App-Drawer, Screen-Wechsler, Rear Moments, Display aus/AOD* oder *Aus*).

### English
- **All gestures working everywhere — including over HTML scenes & web dashboards:** Swiping up in the center now smoothly pulls up **Widgets** over all 14 HTML scenes and non-scrolling web dashboards, swiping down opens the **Media player**, swiping from the left opens the **Camera** (with live blurred scene backdrop), top edges open **Control Center / Notifications**, bottom opens **App Drawer**, and holding 0.4s opens the **Screen Switcher**. Swiping back returns immediately to the active HTML scene.
- **Master toggle for rear display notifications:** New switch at the top of **System → Notifications** to disable banners, shade, and AOD badges completely while keeping media controls, synced timers, and alarms active.
- **Customizable edge swipe gestures:** Configure all 5 edges (**Left, Right, Top-left, Top-right, Bottom**) under **System → Gestures & Control Center** (*Camera, Control Center, Notifications, Widgets, Media, App Drawer, Screen Switcher, Rear Moments, Sleep/AOD,* or *Off*).

## v1.0.17 (30.12.2026)

### Deutsch
- **Hauptscreen „Uhr“ wieder sauber sichtbar & einstellbar:** Die 3×3-Schnellposition (`±52 dp` / `±58 dp`) und die Verschiebegrenzen (`±140 dp` / `±120 dp`) wurden exakt an den `PANEL_DP`-Faktor (2,8125 px/dp) angepasst. Dadurch rutscht die Uhr auf dem normalen Uhr-Hauptscreen nicht mehr aus dem Bild, alle 9 Stile, Größe und Verschieberegler reagieren sofort synchron auf dem Uhr-Screen und allen HTML-Szenen (alte `+165/+145 dp`-Werte werden beim Start automatisch korrigiert).
- **Wetter-Standortfreigabe direkt beim Auswählen:** Die Optionen für den gewählten Hauptscreen stehen jetzt direkt unter „Aktiver Hauptscreen“ (über den HTML-Szenen). Beim Auswählen von **Wetter** fragt die App automatisch nach der Standort-Freigabe, zeigt den Standort-Status direkt an und lädt Live-Wetter sofort in die Vorschau (statt „Sample“).

### English
- **Fixed invisible Clock on main Clock screen:** Calibrated 3×3 quick-position offsets (`±52 dp` / `±58 dp`) and slider bounds (`±140 dp` / `±120 dp`) to match `PANEL_DP` (2.8125 px/dp), keeping the clock cleanly inside every corner on both the standard Clock screen and HTML/Web scenes (automatically recovering legacy `+165/+145 dp` values on startup).
- **Direct Weather location prompt & live preview fetch:** Moved selected-screen options right under "Active Main Screen" (above HTML scenes), automatically prompt for location access when picking **Weather**, display clear location status with a one-tap Allow/Refresh row, and fetch live weather directly into the front preview.

## v1.0.16 (30.12.2026)

### Deutsch
- **ADB-Shizuku-Hilfsbefehl korrigiert:** Der kopierbare Notfall-Grant-Befehl nutzt jetzt dynamisch die echte Paket-ID (`de.micv.backdisplay`) statt der alten Paket-ID.
- **Prozessübergreifender Live-Sprachwechsel (`:rear` & Benachrichtigung):** Ein Sprachwechsel zwischen Deutsch und Englisch greift jetzt sofort auch im Rückdisplay-Prozess (Screen-Wechsler & Datumsformat über HTML-Szenen) sowie in der dauerhaften Statusleisten-Benachrichtigung.
- **Vorschau-WebView im Hintergrund pausiert:** Beim Verlassen der App wird die obere Vorschau-WebView sauber pausiert und beim Zurückkehren fortgesetzt – spart CPU und Akku bei animierten HTML-Szenen.
- **Speicher- & Such-Optimierungen:** `SimpleDateFormat`-Formatter im HTML-Uhr-Overlay werden jetzt gecacht (kein sekündlicher GC-Overhead), Vorschaubilder im Rückdisplay-Wechsler werden beim Beenden sauber freigegeben, und die Einstellungs-Suche findet jetzt auch *Web / Server & HTML-Szenen* sowie *Sprache / Language*.
- **README aktualisiert:** Deutsche und englische README auf den aktuellen Stand `v1.0.16` gebracht.

### English
- **Fixed ADB Shizuku grant command:** The copyable fallback ADB command now dynamically uses the actual application ID (`de.micv.backdisplay`) instead of the legacy package name.
- **Cross-process live language sync (`:rear` & foreground notification):** Switching between German and English now immediately updates the isolated `:rear` process (rear switcher & HTML clock date format) and the ongoing status bar notification.
- **Paused front preview WebView in background:** Pausing `MainActivity` now pauses the live preview WebView and resumes it on return, saving CPU and battery with animated HTML scenes.
- **Memory & search optimizations:** Cached `SimpleDateFormat` instances in `WebSceneOverlayView`, properly recycled `RearSceneSwitcherOverlay` thumbnails on destroy, and added *Web / Server & HTML Scenes* and *App language* to Settings search.
- **Updated READMEs:** Synced both German and English READMEs to `v1.0.16`.

## v1.0.15 (30.12.2026)

### Deutsch
- **Bild-Vorschaukarten & verbesserter Rückdisplay-Wechsler:** Hauptscreens, gespeicherte Web-/Server-Dashboards und alle 14 Offline-HTML-Szenen zeigen jetzt echte Vorschaubilder im Screens-Tab sowie im zentriert einrastenden Rückdisplay-Wechsler.
- **Halten-zum-Wechseln über HTML- & Web-Szenen behoben:** Langes Drücken (~0,4 s) rechts neben den Kameralinsen öffnet den Wechsler jetzt zuverlässig auch über aktiven HTML-Szenen und Server-Dashboards (mit unterdrückter WebView-Textauswahl, größerer Fingertoleranz, Sperrstatus-Abgleich und korrigierten `Handler`/`Looper`-Imports).
- **Uhr-Einstellungen komplett global:** Doppelte Positions-Auswahl pro Szene im Screens-Tab und Web-/Server-Editor entfernt – alle Uhr-Optionen (Stil, Schrift, Farbe, Größe, 3×3-Schnellposition, Feinversatz, Drehung, Datum & Akku) werden zentral im **Uhr**-Tab eingestellt und gelten global für alle Screens und HTML-/Web-Szenen.
- **Automatische Update-Push-Benachrichtigungen im Hintergrund:** Der Hintergrunddienst prüft jetzt alle 6 Stunden automatisch auf neue GitHub-Releases und benachrichtigt auch bei geschlossener App.
- **Eindeutige Buttons auf der Startseite:** Update-Banner nutzt jetzt **„Später“** und der Hauptschalter **„Rückdisplay ausblenden“** / **„Auf Rückdisplay anzeigen“** (kein doppeltes „Ausblenden“ mehr).

### English
- **Visual preview thumbnails & upgraded rear switcher:** Main screens, saved Web/Server dashboards, and all 14 offline HTML scenes now show real preview thumbnails in both the Screens tab and the snapping rear hold-to-switch carousel.
- **Fixed hold-to-switch over HTML & Web scenes:** Long-pressing (~0.4s) right of the camera lenses now reliably opens the rear switcher over active HTML scenes and web dashboards (suppressing WebView text selection, improving touch tolerance, syncing lock state, and fixing missing `Handler`/`Looper` imports).
- **Fully global Clock settings:** Removed duplicate per-scene clock pickers from the Screens tab and Web/Server editor — all clock settings live solely in the **Clock** tab and apply globally across every screen and HTML/Web scene.
- **Background update push notifications:** The background service now checks GitHub Releases every 6 hours and sends push notifications even when the app is closed.
- **Clearer home screen buttons:** Renamed the update banner dismiss button to **"Later"** and the main toggle to **"Hide rear display"** / **"Show on rear display"**.

## v1.0.13 (30.12.2026)

### Deutsch
- **Alle 9 Uhrstile jetzt auch über HTML- & Web-Szenen:** *Digital, Magazine, Minimal Dial (analog), Bold Stack, Condensed, Eastern, Split, Corner* und *Dual* funktionieren jetzt live sowohl in der oberen Vorschau als auch auf dem Rückdisplay über jeder aktiven HTML-Szene und Server-URL.
- **Größerer Verschiebebereich bis an die Ränder:** Die Grenzen für Horizontal- und Vertikal-Versatz von Uhr, Datum und Akku wurden deutlich erweitert (`±340 dp` / `±260 dp`), sodass sich alle Elemente frei bis an jede Displaykante schieben lassen.
- **Externe Sprachdateien (`de.json` / `en.json`) & Komplett-Übersetzung:** Alle Einstellungen, Regler, Widgets, Glas-Optionen, Apps-Tab, Dialoge und Gesichtsentsperrung sind jetzt vollständig auf Deutsch übersetzt und über die JSON-Sprachdateien unter `app/src/main/assets/lang/` direkt in GitHub pflegbar.

### English
- **All 9 clock styles over HTML & Web scenes:** *Digital, Magazine, Minimal Dial (analog), Bold Stack, Condensed, Eastern, Split, Corner,* and *Dual* now render live over every active HTML scene and web dashboard in both the preview and rear display.
- **Wider edge-to-edge offset range:** Expanded horizontal and vertical offset limits for Clock, Date, and Battery (`±340 dp` / `±260 dp`) so elements can be positioned right up to every edge.
- **External JSON language files (`de.json` / `en.json`) & full translation pass:** Completed German localization across all tabs, sliders, widgets, glass overrides, dialogs, and face setup, backed by GitHub-editable language files in `app/src/main/assets/lang/`.

## v1.0.12 (30.12.2026)

### Deutsch
- **Statusleisten-Benachrichtigung bereinigt:** Die dauerhafte Benachrichtigung (und der Benachrichtigungskanal) zeigen jetzt sauber **Backdisplay** mit deutschem/englischem Statustext (*„Rückdisplay ist aktiv“* / *„Running the rear screen“*) statt „TergoUI“; auch letzte Alt-Bezeichnungen in Share- & Snap-Overlays wurden bereinigt.
- **3×3 Schnellposition für Uhr & Datum:** Neues Positions-Raster (*Oben links, Oben Mitte, Oben rechts, Mitte links, Mitte, Mitte rechts, Unten links, Unten Mitte, Unten rechts* + *Aus*) sowohl für aktive HTML-Szenen & Web-/Server-Dashboards als auch direkt im **Uhr**-Tab für Uhrzeit und Datum.

### English
- **Cleaned up status bar notification:** The ongoing foreground notification and channel now show **Backdisplay** with localized status text (*"Running the rear screen"* / *"Rückdisplay ist aktiv"*) instead of "TergoUI", along with remaining fallback labels in Share/Snap views.
- **3×3 quick position grid for Clock & Date:** Added a 9-position preset grid (*Top left* through *Bottom right* + *Off*) for HTML scenes, Web/Server dashboards, and directly in the **Clock** tab for both clock and date placement.

## v1.0.11 (30.12.2026)

### Deutsch
- **Absturz auf dem Rückdisplay behoben (Multi-Prozess-WebView):** Der `:rear`-Prozess nutzt jetzt ein eigenes WebView-Datenverzeichnis (`BackdisplayApplication` + `WebView.setDataDirectorySuffix("rear")`). Damit bleibt das Rückdisplay stabil und zeigt HTML-Szenen & Webseiten wieder parallel zur App-Vorschau ohne `AwDataDirLock`-Absturz an.
- **Medien- & System-Vorschau korrigiert:** Beim Einschalten von *Mediensteuerung* oder Wechseln in den Medien-Tab erscheint die Mediaplayer-Vorschau (Cover, Vinyl, Ringe) wieder sofort; im System-Tab bleibt eine aktive HTML-/Web-Szene sichtbar.

### English
- **Fixed rear display crash (multi-process WebView):** The `:rear` process now uses its own isolated WebView data directory (`BackdisplayApplication` + `WebView.setDataDirectorySuffix("rear")`), resolving the `AwDataDirLock` crash when both the front preview and rear display show HTML/Web scenes simultaneously.
- **Fixed Media & System tab preview:** Enabling *Media controls* or switching to the Media tab immediately renders the media player preview again, and the System tab preserves active HTML/Web scene previews.

## v1.0.10 (30.12.2026)

### Deutsch
- **Live-Vorschau für HTML-Szenen & Webseiten:** Beim Auswählen einer Offline-HTML-Szene (z. B. Galaxie, Fuchs, Nordlicht) oder einer gespeicherten Server-URL erscheint die Szene jetzt sofort live oben in der App-Vorschau – auch beim Anpassen im Uhr-Tab.
- **Uhr, Datum & Akku über HTML-/Web-Szenen:** Zeigt jetzt eine Live-Uhr (inkl. Datum & Akku) über aktiven HTML-Szenen und Web-Dashboards an, die alle Einstellungen aus dem Uhr-Tab (Schriftart, Farbe, 12h/24h, Sekunden, Größe, Position, Drehung) übernimmt und pro Szene auf *Auto / Oben / Mitte / Unten / Aus* stellbar ist.
- **Rückdisplay-Wechsler beim Halten:** Langes Drücken (~0,45 s) rechts neben den Kameralinsen öffnet jetzt überall – auch über aktiven HTML-Szenen und Webseiten – den wischbaren Screen-Wechsler für Uhr, Mi Fitness, Wetter, eigene Server-URLs und alle 14 HTML-Szenen.
- **Benachrichtigungszugriff automatisch über Shizuku:** Sobald Shizuku freigegeben ist, hebt Backdisplay die Android-Sperre („eingeschränkte Einstellungen“) selbstständig auf und aktiviert den Benachrichtigungszugriff automatisch – zusätzlich direkt als eigener Punkt im Einrichtungsdialog.

### English
- **Live preview for HTML scenes & web pages:** Selecting an offline HTML scene (e.g. Galaxy, Fox, Aurora) or a saved server URL now updates the live preview at the top immediately, including while tuning clock settings.
- **Clock, date & battery HUD over HTML/Web scenes:** Renders a live clock, date, and battery overlay synced to all Clock tab settings (font, color, 12h/24h, seconds, size, offsets, rotation) with per-scene positioning (*Auto / Top / Center / Bottom / Off*).
- **Unified hold-to-switch on rear display:** Holding (~0.45s) right of the camera lenses now opens a swipeable switcher everywhere — including over HTML scenes and web dashboards — covering Clock, Mi Fitness, Weather, custom URLs, and all 14 HTML scenes.
- **Automatic notification access via Shizuku:** Once Shizuku is granted, Backdisplay automatically lifts Android's "restricted settings" lock and enables notification access — also available directly inside the setup checklist.

## v1.0.9 (29.12.2026)

### Deutsch
- **Sprachauswahl beim ersten Start:** Direkt nach der Erstinstallation lässt sich die App-Sprache (Deutsch / English) einmalig auswählen und jederzeit live unter System → Sprache umstellen.
- **Vollständige zweisprachige Oberfläche:** Einrichtung, Datenschutz-Hinweise, Berechtigungsdialoge, Uhr-Profile, Export/Import, Fehlerbehebung, Status-Meldungen und Einstellungen wurden durchgängig auf Deutsch und Englisch lokalisiert.
- **Branding-Feinschliff:** Verbliebene Alt-Bezeichnungen im Update-Dialog, Export und Diagnosebericht auf „Backdisplay“ bereinigt.

### English
- **First-launch language picker:** Choose your preferred language (Deutsch / English) on first install and switch live anytime under System → Language.
- **Complete bilingual localization:** Onboarding setup checklist, privacy notices, permission disclosures, clock profiles, backup/restore, troubleshooting, toasts, and settings localized across German and English.
- **Branding polish:** Cleaned up remaining legacy labels in the release changelog dialog, settings export, and rear-display report to "Backdisplay".

## v1.0.8 (29.12.2026)

### Deutsch
- **Nahtlose App-Updates:** Künftige Updates lassen sich jetzt direkt über die bestehende App installieren, ohne sie vorher deinstallieren zu müssen (Einstellungen bleiben erhalten).

### English
- **Seamless app updates:** Future updates can now be installed directly over the existing app without uninstalling it first (your settings stay intact).

## v1.0.7 (29.12.2026)

### Deutsch
- **Aufgeräumte Startseite:** Deutlich weniger Scrollen – nur noch die wichtigsten täglichen Optionen direkt auf dem Start-Tab.
- **Neue Einstellungsecke „System“:** Updates, Sprache, Sicherheit, Benachrichtigungen, Wetter, Backup und Infos übersichtlich gebündelt (oben rechts und in der Tab-Leiste).

### English
- **Cleaner home screen:** Much less scrolling, keeping only everyday controls on the main tab.
- **New "System" settings section:** Updates, language, security, notifications, weather, backup, and info neatly grouped together (top-right button and tab bar).

## v1.0.6 (29.12.2026)

### Deutsch
- **Deutsch als Standard:** Vollständige deutsche Oberfläche für Einstellungen, Suche, Update-Hinweise und Dialoge.
- **Integrierter Update-Check & Footer:** Automatisches Update-Banner, Push-Benachrichtigung und Versionsanzeige am unteren Rand.

### English
- **German as default:** Complete German and English localization across settings, search, update alerts, and dialogs.
- **Built-in update check & footer:** Automatic update banner, notification support, and version footer.
