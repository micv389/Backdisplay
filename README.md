<div align="center">

![Backdisplay Titelbanner](assets/banner-backdisplay.jpg)

# Backdisplay — Rückdisplay-Launcher für Xiaomi

**[Deutsch](README.md)** · **[English](README.en.md)**

### Vollwertiger 120-Hz-Rückdisplay-Launcher für Xiaomi 17 Pro, 17 Pro Max, 18 Pro & 18 Pro Max
#### Liquid Glass UI · 9 Uhrstile (3×3) · 7 Widgets · App-Drawer · Kontrollzentrum · 14 HTML-Szenen · Web-/Server-Manager · 1-Klick-In-App-Updater

[![Release](https://img.shields.io/github/v/release/micv389/Backdisplay?include_prereleases&style=flat-square&color=3b82f6&label=Version)](https://github.com/micv389/Backdisplay/releases)
[![Downloads](https://img.shields.io/github/downloads/micv389/Backdisplay/total?style=flat-square&color=8b5cf6&label=Downloads)](https://github.com/micv389/Backdisplay/releases)
[![Editionen](https://img.shields.io/badge/2%20APKs-Standard%20%7C%20Full-14b8a6?style=flat-square)](#schritt-2--welche-apk-version-soll-ich-wählen-standard-vs-full)
[![Lizenz](https://img.shields.io/github/license/micv389/Backdisplay?style=flat-square&color=10b981&label=Lizenz)](LICENSE)
[![Android](https://img.shields.io/badge/Android-14%2B%20%7C%20HyperOS-ff6900?style=flat-square&logo=android&logoColor=white)](https://github.com/micv389/Backdisplay/releases)
[![Shizuku](https://img.shields.io/badge/Ben%C3%B6tigt-Shizuku%20(Ohne%20Root)-6366f1?style=flat-square)](https://github.com/RikkaApps/Shizuku/releases)
[![Sprachen](https://img.shields.io/badge/Sprachen-Deutsch%20%7C%20English-0ea5e9?style=flat-square)](README.en.md)

<br>

[![Download](https://img.shields.io/badge/Download-Releases%20%26%20APKs-2563eb?style=for-the-badge&logo=github&logoColor=white)](https://github.com/micv389/Backdisplay/releases)

</div>

### Welche APK-Version soll ich laden?

- **`Backdisplay_Standard`** — **1-Klick-Installation** ohne Google-Play-Protect-Block *(ohne Benachrichtigungen, Mediaplayer & synchronisierte System-Wecker)*
- **`Backdisplay_Full`** — **Voller Funktionsumfang** inkl. Benachrichtigungen, Mediaplayer & System-Wecker *(Installation per Shizuku/ADB oder kurz pausiertem Play-Protect-Scan)*

<sub>Beide Versionen nutzen dieselbe Signatur — Wechsel & Updates gehen jederzeit direkt drüber. · <a href="#schritt-2--welche-apk-version-soll-ich-wählen-standard-vs-full">Ausführlicher Vergleich & Einrichtung</a></sub>

---

**Backdisplay** kombiniert die komplette System-Power von **TergoUI** (*New Rear UI / Magic Rear*) mit den **14 interaktiven Offline-HTML-Szenen** und dem **Web-/Server-Manager** aus **Rückdisplay-Mod** — vollständig zweisprachig (**Deutsch & Englisch**) und **ohne Root** (über Shizuku).

> Du möchtest lieber eine schlanke Lösung **ganz ohne Shizuku**? Schau dir [**Rueckdisplay-Mod**](https://github.com/micv389/Rueckdisplay-Mod) an.

<p align="center">
  <img src="assets/rear-showcase.gif" alt="Backdisplay Live-Vorschau auf dem Rückdisplay" width="480">
</p>

---

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="assets/rear-clock-glass.png" alt="Dual Liquid Glass Uhr über Silk-Shader" width="260"><br><sub><b>Dual Liquid Glass Uhr</b></sub></td>
    <td align="center"><img src="assets/rear-notifs-glass.png" alt="Liquid Glass Benachrichtigungen" width="260"><br><sub><b>Benachrichtigungen</b></sub></td>
    <td align="center"><img src="assets/rear-qs-glass.png" alt="Liquid Glass Kontrollzentrum" width="260"><br><sub><b>Kontrollzentrum (QS)</b></sub></td>
  </tr>
</table>

<details>
<summary><b>Weitere App-Screenshots & Einstellungen anzeigen</b></summary>
<br>
<table align="center">
  <tr>
    <td align="center"><img src="assets/ui-general.png" alt="Allgemein & Updater" width="180"><br><sub><b>Allgemein & Updater</b></sub></td>
    <td align="center"><img src="assets/ui-screens.png" alt="Screens, HTML & Web-Server" width="180"><br><sub><b>Screens & HTML</b></sub></td>
    <td align="center"><img src="assets/ui-clock.png" alt="9 Uhrstile & Dual Glass" width="180"><br><sub><b>9 Uhrstile & 3×3</b></sub></td>
    <td align="center"><img src="assets/ui-glass-qs.png" alt="Liquid Glass Engine" width="180"><br><sub><b>Liquid Glass Engine</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/ui-media.png" alt="Mediaplayer & Vinyl" width="180"><br><sub><b>Mediaplayer & Vinyl</b></sub></td>
    <td align="center"><img src="assets/ui-apps.png" alt="App-Drawer & DPI" width="180"><br><sub><b>App-Drawer & DPI</b></sub></td>
    <td align="center"><img src="assets/ui-aod.png" alt="1 Hz LTPO AOD" width="180"><br><sub><b>1 Hz LTPO AOD</b></sub></td>
    <td align="center"><img src="assets/ui-widgets.png" alt="Widgets & Mi Fitness" width="180"><br><sub><b>Widgets & Mi Fitness</b></sub></td>
  </tr>
</table>
</details>

---

## Unterstützte Geräte

Backdisplay erkennt dein Modell automatisch (`RearGeometry` + `XiaomiDevice`) und passt Kamera-Cutout, Ring-Geometrie, Vorschaulinsen, Uhr-Ränder und HTML-Szenen dynamisch an:

- **Xiaomi 17 Pro** (`pandora`) — 904×572 px · Rundlinsen-Layout & Vorschau
- **Xiaomi 17 Pro Max** (`popsicle`) — 976×596 px · Pro-Max-Layout & Vorschau
- **Xiaomi 18 Pro** (`hongkong`) — Automatische Cutout- & Linsen-Erkennung
- **Xiaomi 18 Pro Max** (`madrid`) — Automatische Pro-Max-Geometrie & 18-Pro-Max-Linsen

---

## Funktionsumfang (Stand v1.0.33)

- **1-Klick-In-App-APK-Update & Push-Meldung:** Prüft automatisch GitHub Releases, erkennt selbstständig deine installierte Edition (`Standard` vs. `Full`), lädt die passende APK mit Fortschritt direkt in die App und öffnet den Android-Installer (`FileProvider` + `REQUEST_INSTALL_PACKAGES`) — auch direkt über **Jetzt updaten** in der Push-Benachrichtigung.

- **Designs, Liquid Glass & Hintergründe:** 3 Designs (*Glass, Material You, HyperOS*), Echtzeit-Liquid-Glass-Engine (5 Presets + Einzel-Element-Feintuning), Volltonfarbe, Bild-Zuschnitt, Video-Loop (Linear/Yoyo/Ping-Pong), 4 Live-AGSL-Shader (*Silk, Color bends, Metal, Liquid*), Gyroskop-Parallaxe, Glas-Wettereffekte (*Regen, Sturm, Schnee*) sowie eigene `.ttf`/`.otf`-Schriften.
- **Hauptscreens, 14 HTML-Szenen & Web-/Server-Manager:**
  - **3 Hauptscreens:** *Uhr*, *Mi Fitness* (Hardware-Schrittzähler + Punktmatrix) und *Wetter* (dynamischer Himmel + 4h-Vorhersage).
  - **Wetter & Standort (Manuell | Auto-Standort):** Einheitlicher Umschalter direkt unter *Screens → Wetter* und *System → Wetter & Standort* — manuelle Open-Meteo-Ortssuche ganz ohne Standort-Freigabe oder optional automatischer Standort (`ACCESS_COARSE_LOCATION`).
  - **14 Offline-HTML-Szenen + Countdown-Manager:** *Fuchs, Galaxie, Nordlicht, Feuerwerk, Quallen, Schnee, Wal, Glühwürmchen, Meteore, Neon, Seide, Sterne, Lavalampe* und **Countdown** (voll responsiv für alle 4 Displays + eingebauter **Countdown-Manager** direkt unter der Szene: Termine anlegen, per Datums-/Uhrzeit-Picker bearbeiten, Jährlich-Schalter, 8 Farben, Sortieren `↑/↓`, Löschen).
  - **Web-/Server-Manager:** Lokale Server-IPs (Home Assistant, ZimaOS usw.) & Webseiten mit Auto-Zoom, Sanft-/Fokus-Modus, Auto-Reload und dynamischer Kamera-Safe-Area.
- **Einheitliche 3×3-Uhr-Engine & 9 HyperOS-Stile:** *Digital, Magazine, Minimal Dial, Bold Stack, Condensed, Eastern, Split, Corner* und *Dual* — inklusive Uhr-Profilen, einheitlichem randgenauen **3×3-Positionsraster** über Hauptscreen **und** allen HTML-Szenen, automatischer **Datum-Ankopplung („Mit Uhr“)** ohne Überlappungen sowie Einzel-Skalierung & Drehung.
- **7 Rückdisplay-Widgets, Timer & Wecker:** Vollbild-Karussell oder Raster für *Mi Fitness, Wetterkarte, Ladedaten (Live-Watt/Strom/Spannung), Rückdisplay-Timer, Systemmonitor, Notiz/Countdown* und *Fokus-Timer* — plus automatische Wecker-Anzeige mit Schlummern/Stopp.
- **Mediaplayer, Kontrollzentrum & Benachrichtigungen:**
  - **Mediaplayer:** Quadrat-Cover oder drehende Vinyl, Cover-Farbglühen, Scrub-Leiste, optional synchronisierte Songtexte (`lrclib.net`), jederzeit per Gegenwisch oder Zurück-Wisch schließbar.
  - **Kontrollzentrum (QS):** Flüssigkeits-Helligkeitsregler, Auto-Helligkeit, 4 Kacheln (*Lautlos / Bitte nicht stören / Taschenlampe, Bluetooth, Mobile Daten, WLAN*) sowie Rückdisplay-**Screenshot** & **Bildschirmaufnahme**.
  - **Benachrichtigungen & Rear Moments:** Eigener **Hauptschalter** zum kompletten Abschalten von Benachrichtigungen auf dem Rückdisplay (Medien, Timer & Wecker bleiben aktiv), Zwei-Wege-Sync, Pop-up-Banner sowie **Rear Moments** (3-Finger-Wisch nach oben auf dem Frontdisplay oder Android-Teilen-Menü).
- **Rückdisplay-App-Drawer:** Jede Android-App auf der Rückseite starten (Raster oder 3D-Sphäre), inkl. **Per-App-DPI (`72–600`)**, Breite, Kamerabereich-Schutz, Drehung (`0°/90°/180°/270°`) und Front-QS-Kachel *Nach hinten senden*.
- **1 Hz LTPO AOD, Sicherheit & Updates:** Hardware-1-Hz-AOD mit Burn-In-Pixelshift, Flex-Modus, Flip-to-Peek, Taschenmodus, Ruhezeiten, Akku-Abschaltung, BackLock (PIN/Muster/Passwort + optionale lokale Gesichtsentsperrung), **7 frei konfigurierbare Gesten** (funktionieren überall, auch über HTML-Szenen), JSON-Backup und In-App-Updater.

---

## Gesten auf dem Rückdisplay (frei konfigurierbar)

Alle 5 Ränder sowie die beiden mittigen Wischrichtungen lassen sich unter **System → Gesten & Kontrollzentrum** frei belegen und funktionieren **überall** (auch über aktiven HTML-Szenen):

| Geste | Standard-Aktion |
| :--- | :--- |
| **Mittig nach oben / unten wischen** | Widgets öffnen / Musikplayer öffnen *(Gegenwisch führt zurück)* |
| **Von links (Kameraseite) nach rechts** | Kamera öffnen *(Live-Vorschau hereinziehen)* |
| **Von rechts nach links** | Rear Moments *(im Launcher)* · Zurück *(in Apps, Kamera, Medien & Widgets)* |
| **Oben links / oben rechts herunterziehen** | Benachrichtigungen / Kontrollzentrum *(horizontaler Wechsel zwischen beiden)* |
| **Von unten nach oben ziehen** | App-Drawer öffnen *(in Gast-Apps: weiterziehen für DPI & Drehung)* |
| **0,4 s gedrückt halten** | Screen-Wechsler (*Hauptscreens, HTML-Szenen & Webseiten*) |
| **Doppeltippen** | Display ausschalten *(im AOD: Entsperr-Regler zeigen)* |
| **3 Finger schnell nach oben (Frontdisplay)** | Rear Moments: Ausschnitt zuschneiden & aufs Rückdisplay senden |

---

## Installation & Einrichtung (inkl. Shizuku)

### Schritt 1 — Shizuku installieren & starten (kein Root nötig)

**Wofür wird Shizuku benötigt?**  
Android blockiert normalen Apps den direkten Zugriff auf das Zweitdisplay. **Shizuku** stellt diese System-Schnittstelle sicher und **ohne Root** über Androids eigenes *Kabelloses Debugging* bereit — damit funktionieren Rückdisplay-Steuerung, Gast-Apps, Kontrollzentrum, Helligkeit, Bildschirmaufnahme und die automatische Freigabe des Benachrichtigungszugriffs.

1. Lade die aktuelle **Shizuku-APK** direkt von GitHub herunter und installiere sie:  
   👉 [**Shizuku auf GitHub herunterladen (`RikkaApps/Shizuku/releases`)**](https://github.com/RikkaApps/Shizuku/releases) *(offizielle Hilfe: [shizuku.rikka.app](https://shizuku.rikka.app/))*
2. Aktiviere die **Entwickleroptionen** am Xiaomi-Handy: **Einstellungen → Über das Telefon → 7× auf „OS-Version“ tippen**.
3. Öffne **Einstellungen → Weitere Einstellungen → Entwickleroptionen** und aktiviere **USB-Debugging**, **USB-Debugging (Sicherheitseinstellungen)** *(falls vorhanden)* und **Kabelloses Debugging**.
4. Öffne **Shizuku** → tippe unter *Start via Wireless Debugging* auf **Koppeln** → öffne im Handy-Menü *Kabelloses Debugging* → **Gerät mit Kopplungscode koppeln** und gib den 6-stelligen Code in der Shizuku-Benachrichtigung ein.
5. Gehe zurück in **Shizuku** und tippe auf **Starten** — sobald *„Shizuku läuft“* erscheint, bist du bereit. *(Nach einem Handy-Neustart muss Shizuku einmal kurz über Kabelloses Debugging neu gestartet werden.)*

### Schritt 2 — Welche APK-Version soll ich wählen? (Standard vs. Full)

Google Play Protect blockiert beim Sideloading (z. B. direkt aus Telegram, WhatsApp oder dem Browser) automatisch APKs, die Androids `NotificationListenerService` (`BIND_NOTIFICATION_LISTENER_SERVICE`) im Manifest enthalten. Deshalb gibt es ab **v1.0.31** in jedem Release **zwei fertige APKs** mit identischer Signatur & Paket-ID (du kannst jederzeit direkt drüberinstallieren, alle Einstellungen bleiben erhalten):

#### Option A: `Backdisplay_Standard_v*.apk` *(ohne Play-Protect-Block)*
- **Empfohlen für:** Einfache 1-Klick-Installation direkt aus Browser oder Telegram.
- **Enthalten:** Liquid Glass, 9 Uhrstile (3×3), 14 HTML-Szenen, Countdown-Manager, Web-/Server-Manager, Wetter (Manuell & Auto), Mi Fitness, lokaler Timer & Fokus-Timer, Ladedaten, Systemmonitor, Notiz-Widget, App-Drawer (DPI & Drehung), Kontrollzentrum, Kamera, Screenshots/Aufnahme, 1 Hz LTPO AOD, BackLock, Gesichtsentsperrung, Rear Moments & alle 7 Gesten.
- **Einschränkung:** **Ohne** gespiegelte Benachrichtigungen, **ohne** Mediaplayer-Steuerung und **ohne** synchronisierte System-Wecker/-Timer *(Android verlangt dafür zwingend `BIND_NOTIFICATION_LISTENER_SERVICE` im Manifest)*.

#### Option B: `Backdisplay_Full_v*.apk` *(voller Funktionsumfang)*
- **Empfohlen für:** Alle, die zusätzlich Benachrichtigungen, Mediaplayer (Vinyl/Cover/Lyrics) und synchronisierte System-Wecker/-Timer auf dem Rückdisplay nutzen wollen.
- **Installation:** Falls Google Play Protect beim Antippen blockiert, einfach über **Shizuku-Installer** (*Install with Options*), **ADB** (`adb install`) oder mit kurz pausiertem Play-Protect-Scan installieren.

### Schritt 3 — Backdisplay installieren & einrichten

1. Lade **`Backdisplay_Standard_v*.apk`** *(ohne Play-Protect-Block)* oder **`Backdisplay_Full_v*.apk`** *(inkl. Benachrichtigungen & Mediaplayer)* aus den [**GitHub Releases**](https://github.com/micv389/Backdisplay/releases) herunter und installiere sie *(beide teilen sich dieselbe Signatur — Wechsel & Updates funktionieren direkt drüber ohne Datenverlust)*.
2. Wähle beim ersten Start **Deutsch** oder **English**.
3. Folge dem eingebauten **Einrichtungsassistenten**:
   - **Shizuku** für Backdisplay freigeben
   - **Akku-Einstellung** auf *Keine Beschränkungen* setzen
   - HyperOS-**Autostart** aktivieren und Backdisplay in den *Letzten Apps* sperren
4. Tippe auf **Auf Rückdisplay anzeigen** — mit **Ausblenden** kehrst du jederzeit sauber zu Xiaomis Original-Rückdisplay zurück.

> **Hinweis zu Google Play Protect („App wurde zum Schutz deines Geräts blockiert“):**  
> Google Play Protect blockiert beim Sideloading aus Browsern oder Telegram automatisch APKs, die den **Benachrichtigungszugriff** (`BIND_NOTIFICATION_LISTENER_SERVICE` – nötig für Benachrichtigungen, Mediaplayer & Timer-Sync) anfordern. Da Backdisplay Open Source ist, kannst du die APK sauber über **ADB** (`adb install Backdisplay_v*.apk`) oder einen **Shizuku-Installer** (z. B. *Install with Options*) installieren — alternativ im **Play Store → Profilbild → Play Protect → Zahnrad → „Apps mit Play Protect scannen“** kurz deaktivieren, APK installieren und danach sofort wieder einschalten.

> **Hinweis zu „Eingeschränkte Einstellungen“:** Mit aktivem Shizuku schaltet Backdisplay den Benachrichtigungszugriff automatisch frei. Falls Android ihn dennoch sperrt: **Einstellungen → Apps → Backdisplay → ⋮ (oben rechts) → Eingeschränkte Einstellungen zulassen**.

---

## Häufige Fragen (FAQ)

- **Braucht Backdisplay Root?** Nein, alles läuft ohne Root über Shizuku.
- **Kann ich jederzeit zurück zu Xiaomis Standard-Rückdisplay?** Ja — ein Tipp auf **Backdisplay deaktivieren** stellt Xiaomis `com.xiaomi.subscreencenter` sofort wieder her.
- **Bleiben meine Einstellungen bei Updates erhalten?** Ja, alle Releases sind fest signiert und können direkt drüberinstalliert werden.
- **Braucht das Wetter eine Standort-Freigabe?** Nein — im Modus **Manuell** reicht ein Ortsname über Open-Meteo; **Auto-Standort** ist komplett optional.

---

## Credits, Herkunft & Lizenz

- **Projekt & Pflege:** **Backdisplay** ([micv389/Backdisplay](https://github.com/micv389/Backdisplay))
- **Basiert auf:**
  - **TergoUI — For Xiaomi's Rear Screen** *(ehemals New Rear UI / Magic Rear)* von [DanielZhely](https://github.com/DanielZhely/new-rear-ui)
  - **Rückdisplay / Rückdisplay-Mod** *(HTML-Szenen & Web-/Server-Manager)* von [Dustnator/rueckdisplay](https://github.com/Dustnator/rueckdisplay) & [micv389/Rueckdisplay-Mod](https://github.com/micv389/Rueckdisplay-Mod)
- **Code-Lizenz:** [MIT](LICENSE)
- **Schriften:** [SIL Open Font License 1.1](https://scripts.sil.org/OFL) — **Outfit** ([`OFL-Outfit.txt`](app/src/main/assets/licenses/OFL-Outfit.txt)) & **Departure Mono** von Helena Zhang ([`OFL-DepartureMono.txt`](app/src/main/assets/licenses/OFL-DepartureMono.txt))
- **KI-Modelle, Icons & Bibliotheken:** ONNX Runtime (MIT), SFace & MiniFASNet (Apache-2.0), Material Symbols (Apache-2.0), Shizuku, MiuiX Compose, Kyant Backdrop, HiddenApiBypass, OkHttp, AndroidX/Media3/CameraX & ML Kit · alle Details siehe [`THIRD_PARTY_NOTICES.txt`](THIRD_PARTY_NOTICES.txt)
