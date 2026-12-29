# Verlauf / Changelog

## v1.0.5 (29.12.2026)
- **Kompilierfehler in `UpdateCard.kt` behoben:** Fehlenden Import `com.newrearui.launcher.data.AppLang` ergänzt (`Unresolved reference 'AppLang'`).

## v1.0.4 (29.12.2026)
- **Dynamischer APK-Dateiname & saubere Release-Doku:** `build-release.yml` erzeugt dynamisch `Backdisplay_v<Version>.apk` (bzw. `-debug.apk`), fängt Test-Fehler ohne rote Exit-Code-1-Annotation ab und `README.md` / `README.en.md` verweisen nicht mehr fest auf `Rueckdisplay_20261229_155455.apk`.

## v1.0.3 (29.12.2026)
- **Deutsch als Standard & erweiterte UI-Übersetzung:** Suchfeld, Update-Buttons, Einrichtungs-/Sicherheitsbereiche, UpdateCard und Dialoge auf `AppLang.t(de, en)` umgestellt (Deutsch bleibt Standard).

## v1.0.2 (29.12.2026)
- **Update-Check mit Push & Banner:** Automatischer und manueller GitHub-Update-Check mit Android-Push-Benachrichtigung (`POST_NOTIFICATIONS` + Channel `backdisplay_updates`), wegdrückbarem Top-Banner in den Einstellungen und `Ausblenden`-Option pro Release-Tag.

# Verlauf / Changelog

## v1.0.1 (29.12.2026)
- **Kotlin-Kompilierfehler behoben:** `WebScenesManagerCard` sauber als `@Composable` gekapselt (statt `MiuixSectionCard` direkt im `LazyListScope`-`item`-Block) und `Credits.Credit.why` für `MiuixDialogs.kt` ergänzt.
- **GitHub-Actions-Workflow modernisiert:** `actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, `actions/upload-artifact@v5` und `softprops/action-gh-release@v2` (Node.js-20-Warnungen behoben).

## v1.0 (29.12.2026)
- **Erstes Kombirelease von Backdisplay (`de.micv.backdisplay`):** Vereint TergoUI (`DanielZhely/new-rear-ui`, inkl. vollständiger Xiaomi 17 Pro / 17 Pro Max / 18 Pro / 18 Pro Max Geräte-Erkennung) mit dem Web-/Server-Manager und 14 Offline-HTML-Szenen aus Rückdisplay-Mod (`Dustnator/rueckdisplay` & `micv389/Rueckdisplay-Mod`).
