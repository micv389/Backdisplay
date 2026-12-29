# Verlauf / Changelog

## v1.0.1 (29.12.2026)
- **Kotlin-Kompilierfehler behoben:** `WebScenesManagerCard` sauber als `@Composable` gekapselt (statt `MiuixSectionCard` direkt im `LazyListScope`-`item`-Block) und `Credits.Credit.why` für `MiuixDialogs.kt` ergänzt.
- **GitHub-Actions-Workflow modernisiert:** `actions/checkout@v5`, `actions/setup-java@v5`, `gradle/actions/setup-gradle@v5`, `actions/upload-artifact@v5` und `softprops/action-gh-release@v2` (Node.js-20-Warnungen behoben).

## v1.0 (29.12.2026)
- **Erstes Kombirelease von Backdisplay (`de.micv.backdisplay`):** Vereint TergoUI (`DanielZhely/new-rear-ui`, inkl. vollständiger Xiaomi 17 Pro / 17 Pro Max / 18 Pro / 18 Pro Max Geräte-Erkennung) mit dem Web-/Server-Manager und 14 Offline-HTML-Szenen aus Rückdisplay-Mod (`Dustnator/rueckdisplay` & `micv389/Rueckdisplay-Mod`).
