# Backdisplay

[English version](README.en.md)

Umfassende Rückdisplay-Oberfläche für das **Xiaomi 17 Pro**, **Xiaomi 17 Pro Max**, **Xiaomi 18 Pro** und **Xiaomi 18 Pro Max** (Android 14+ / HyperOS, ohne Root).

**Backdisplay** vereint den kompletten Funktionsumfang von [**TergoUI (`DanielZhely/new-rear-ui`)**](https://github.com/DanielZhely/new-rear-ui) mit dem **Web-/Server-Manager** und den **14 interaktiven Offline-HTML-Szenen** aus [**Rückdisplay-Mod (`micv389/Rueckdisplay-Mod`)**](https://github.com/micv389/Rueckdisplay-Mod) bzw. [**`Dustnator/rueckdisplay`**](https://github.com/Dustnator/rueckdisplay) in einer gemeinsamen App (`de.micv.backdisplay`) – standardmäßig auf **Deutsch** und direkt in der App auf **Englisch** umschaltbar.

> **Hinweis:** Beta-Hobbyprojekt unter MIT-Lizenz, nicht mit Xiaomi verbunden. Nutzung auf eigene Gefahr. Die App nutzt `INTERNET` (`usesCleartextTraffic="true"`), damit lokale Server-IPs (z. B. `http://192.168.x.x:Port`), Smart-Home-Dashboards, Wetterdaten und der GitHub-Update-Check funktionieren.

---

## Unterstützte Geräte (automatische Erkennung)

Die Hardware- und Kamera-Linsen-Erkennung (`XiaomiDevice.kt`) aus TergoUI bleibt vollständig erhalten und erkennt dein Gerät automatisch:

| Gerät | Codename / Modell-Präfix | Status |
| :--- | :--- | :--- |
| **Xiaomi 17 Pro** | `pandora` · `25098PN5A*` | Unterstützt (inkl. 17-Pro-Linsen-Vorschau & Layout) |
| **Xiaomi 17 Pro Max** | `popsicle` · `2509FPN0B*` | Unterstützt (inkl. 17-Pro-Max-Linsen-Vorschau & Ring-Layout) |
| **Xiaomi 18 Pro** | `hongkong` · `2609BPN61*` | Unterstützt (automatisch erkannt) |
| **Xiaomi 18 Pro Max** | `madrid` · `2611FPNFA*` | Unterstützt (inkl. 18-Pro-Max-Linsen-Vorschau & Ring-Layout) |

---

## Funktionsumfang im Überblick

### Aus TergoUI (`DanielZhely/new-rear-ui`, MIT)
* **Liquid Glass, Material You & HyperOS Themes:** Echtzeit-AGSL-Glasbrechung (5 Presets, Blur, Tönung, Kantenlicht) plus Bild-, Video- und Live-Shader-Hintergründe (`Silk`, `Color bends`, `Metal`, `Liquid`) sowie animierte Wetter-Effekte (Regen, Sturm, Schnee).
* **9 Uhren-Designs & Profile:** Freie Skalierung, Positionierung und Drehung für Uhr, Datum und Akku.
* **Hauptscreens & 7 interaktive Widgets:** Uhr, Mi Fitness (Schrittzähler), Wetter, Ladedaten (Live-Watt/Temperatur), Timer, System-Monitor, Notiz/Countdown & Fokus-Timer (Pomodoro).
* **Control Center, Benachrichtigungen & Rear App Drawer:** Schnellschalter, Helligkeitsregler, Rear-Screenshots/Aufnahme, Benachrichtigungs-Sync, Rear Moments und beliebige Android-Apps direkt auf dem Rückdisplay (inkl. DPI & Drehung pro App).
* **1 Hz LTPO Always-On Display (AOD) & Sicherheit:** Flex Mode (AON), Flip-to-Peek, Pocket-Schutz, BackLock (PIN/Muster/Passwort) und optionales Rear Face Unlock.
* **Media Player:** Cover- oder Vinyl-Ansicht, Kamera-Ring-Anzeigen und synchronisierte Songtexte.

### Neu integriert aus Rückdisplay-Mod (`Dustnator/rueckdisplay` & `micv389/Rueckdisplay-Mod`, MIT)
* **Eingebauter Web-/Server-Manager (*Screens → Web / Server & HTML-Szenen*):** Beliebig viele lokale Server-IPs (`http://192.168.x.x:Port`) und Webseiten direkt in der App verwalten – mit Auto-Zoom, Darstellungsmodi (*Sanft*, *Fokus*, *Aus*), Auto-Reload und Kamera-Safe-Area.
* **14 interaktive Offline-HTML-Szenen:** *Fuchs*, *Galaxie*, *Nordlicht*, *Feuerwerk*, *Quallen*, *Schnee*, *Wal*, *Glühwürmchen*, *Meteore*, *Neon*, *Seide*, *Sterne*, *Countdown* und *Lavalampe* direkt offline nutzbar.
* **Deutsch & Englisch in der App:** Standardmäßig auf **Deutsch**, unter *Allgemein → Sprache* jederzeit live auf **Englisch** umschaltbar.
* **Eigenständige Package-ID (`de.micv.backdisplay`):** Lässt sich sauber parallel neben anderen Rückdisplay-Apps installieren und nutzt deinen eigenen GitHub-Update-Check (`micv389/Backdisplay`).

---

## Installation & Einrichtung

### Voraussetzungen
* **Gerät:** Xiaomi 17 Pro / 17 Pro Max / 18 Pro / 18 Pro Max (Android 14+ / HyperOS)
* [**Shizuku**](https://shizuku.rikka.app/) (per *Kabellosem Debugging* oder ADB – **kein Root nötig**)

### Schritt-für-Schritt
1. Signierte **`Backdisplay_v1.0.apk`** aus den [Releases](https://github.com/micv389/Backdisplay/releases) herunterladen und installieren (oder lokal mit `./build-apk.sh` / `build-apk.bat` selbst bauen).
2. **Shizuku** starten (z. B. über *Entwickleroptionen → Kabelloses Debugging*) und **Backdisplay** in Shizuku freigeben.
3. **Backdisplay** öffnen und die eingebaute **Setup-Checkliste** durchgehen:
   * Shizuku-Zugriff erlauben
   * In den HyperOS-App-Einstellungen unter **Akku → Keine Beschränkungen**, **Autostart** aktivieren und App in den letzten Apps sperren
   * Optional: *Benachrichtigungszugriff* (für Mitteilungen & Media-Steuerung) und *Körperliche Aktivität* (für Mi Fitness Schritte) freigeben
4. Auf **Auf Rückdisplay anzeigen** tippen – fertig. Unter **Screens → Web / Server & HTML-Szenen** kannst du jederzeit eigene Server-IPs oder Offline-HTML-Szenen zuschalten.

---

## Selber bauen (PC / Linux / GitHub Actions)

Benötigt **JDK 17** und das Android SDK (API 36). Im Projektordner einfach ausführen:
* **Linux / macOS:** `./build-apk.sh`
* **Windows:** `build-apk.bat`
* Die fertige APK liegt danach direkt im Hauptordner als `Backdisplay_v1.0.apk`.

---

## Herkunft, Credits & Lizenzen

Alle beteiligten Ursprungsprojekte stehen unter der **MIT-Lizenz** (Details in [LICENSE](LICENSE) und [THIRD_PARTY_NOTICES.txt](THIRD_PARTY_NOTICES.txt)):
* **TergoUI / New Rear UI** – [DanielZhely/new-rear-ui](https://github.com/DanielZhely/new-rear-ui) (`896kb`, MIT-Lizenz)
* **Rückdisplay** – [Dustnator/rueckdisplay](https://github.com/Dustnator/rueckdisplay) (MIT-Lizenz) & [micv389/Rueckdisplay-Mod](https://github.com/micv389/Rueckdisplay-Mod)
* **Zusammenführung, Web-Overlay & DE/EN-Anpassung:** [micv389](https://github.com/micv389)


> Aktueller Release-Stand: **v1.0.1** – Backdisplay v1.0.1 (29.12.2026)
