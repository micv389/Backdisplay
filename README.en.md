<div align="center">

![Backdisplay Header Banner](assets/banner-backdisplay-en.jpg)

# Backdisplay — Rear Display Launcher for Xiaomi

**[Deutsch](README.md)** · **[English](README.en.md)**

### Full-Featured 120Hz Rear Display Launcher for Xiaomi 17 Pro, 17 Pro Max, 18 Pro & 18 Pro Max
#### Liquid Glass UI · 9 Clock Faces (3×3) · 7 Widgets · App Drawer · Quick Settings · 14 HTML Scenes · Web/Server Manager · 1-Click In-App Updater

[![Release](https://img.shields.io/github/v/release/micv389/Backdisplay?include_prereleases&style=flat-square&color=3b82f6&label=Release)](https://github.com/micv389/Backdisplay/releases)
[![Downloads](https://img.shields.io/github/downloads/micv389/Backdisplay/total?style=flat-square&color=8b5cf6&label=Downloads)](https://github.com/micv389/Backdisplay/releases)
[![Editions](https://img.shields.io/badge/2%20APKs-Standard%20%7C%20Full-14b8a6?style=flat-square)](#step-2--choose-your-apk-edition-standard-vs-full)
[![License](https://img.shields.io/github/license/micv389/Backdisplay?style=flat-square&color=10b981&label=License)](LICENSE)
[![Android](https://img.shields.io/badge/Android-14%2B%20%7C%20HyperOS-ff6900?style=flat-square&logo=android&logoColor=white)](https://github.com/micv389/Backdisplay/releases)
[![Shizuku](https://img.shields.io/badge/Requires-Shizuku%20(No%20Root)-6366f1?style=flat-square)](https://github.com/RikkaApps/Shizuku/releases)
[![Languages](https://img.shields.io/badge/Languages-Deutsch%20%7C%20English-0ea5e9?style=flat-square)](README.md)

<br>

[![Download](https://img.shields.io/badge/Download-Releases%20%26%20APKs-2563eb?style=for-the-badge&logo=github&logoColor=white)](https://github.com/micv389/Backdisplay/releases)

</div>

### Which APK edition should I download?

- **`Backdisplay_Standard`** — **1-click install** without Google Play Protect block *(omits notifications, media player & synced system alarms)*
- **`Backdisplay_Full`** — **Complete feature set** incl. notifications, media player & synced system alarms *(install via Shizuku/ADB or briefly paused Play Protect scan)*

<sub>Both editions share the same signing key — switch or update in place anytime without losing settings. · <a href="#step-2--choose-your-apk-edition-standard-vs-full">Full comparison & setup</a></sub>

---

**Backdisplay** combines the full system power of **TergoUI** (*New Rear UI / Magic Rear*) with the **14 interactive offline HTML scenes** and **Web/Server Manager** from **Rueckdisplay-Mod** — completely bilingual (**German & English**) and **without root** (powered by Shizuku).

> Prefer a lightweight app **without Shizuku**? Check out [**Rueckdisplay-Mod**](https://github.com/micv389/Rueckdisplay-Mod).

<p align="center">
  <img src="assets/rear-showcase.gif" alt="Backdisplay live showcase on the rear display" width="480">
</p>

---

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="assets/rear-clock-glass.png" alt="Dual Liquid Glass clock over Silk shader" width="260"><br><sub><b>Dual Liquid Glass Clock</b></sub></td>
    <td align="center"><img src="assets/rear-notifs-glass.png" alt="Liquid Glass notifications" width="260"><br><sub><b>Notifications</b></sub></td>
    <td align="center"><img src="assets/rear-qs-glass.png" alt="Liquid Glass Control Center" width="260"><br><sub><b>Control Center (QS)</b></sub></td>
  </tr>
</table>

<details>
<summary><b>Show more app screenshots & settings</b></summary>
<br>
<table align="center">
  <tr>
    <td align="center"><img src="assets/ui-general.png" alt="General & Updater" width="180"><br><sub><b>General & Updater</b></sub></td>
    <td align="center"><img src="assets/ui-screens.png" alt="Screens, HTML & Web Server" width="180"><br><sub><b>Screens & HTML</b></sub></td>
    <td align="center"><img src="assets/ui-clock.png" alt="9 Clock Faces & Dual Glass" width="180"><br><sub><b>9 Clock Faces & 3×3</b></sub></td>
    <td align="center"><img src="assets/ui-glass-qs.png" alt="Liquid Glass Engine" width="180"><br><sub><b>Liquid Glass Engine</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/ui-media.png" alt="Media Player & Vinyl" width="180"><br><sub><b>Media Player & Vinyl</b></sub></td>
    <td align="center"><img src="assets/ui-apps.png" alt="App Drawer & DPI" width="180"><br><sub><b>App Drawer & DPI</b></sub></td>
    <td align="center"><img src="assets/ui-aod.png" alt="1Hz LTPO AOD" width="180"><br><sub><b>1Hz LTPO AOD</b></sub></td>
    <td align="center"><img src="assets/ui-widgets.png" alt="Widgets & Mi Fitness" width="180"><br><sub><b>Widgets & Mi Fitness</b></sub></td>
  </tr>
</table>
</details>

---

## Supported Devices

Backdisplay automatically detects your model (`RearGeometry` + `XiaomiDevice`) and adapts camera cutout geometry, lens rings, preview artwork, clock margins, and HTML scenes dynamically:

- **Xiaomi 17 Pro** (`pandora`) — 904×572 px · round lens layout & preview
- **Xiaomi 17 Pro Max** (`popsicle`) — 976×596 px · Pro Max layout & preview
- **Xiaomi 18 Pro** (`hongkong`) — Automatic cutout & lens detection
- **Xiaomi 18 Pro Max** (`madrid`) — Automatic Pro Max geometry & 18 Pro Max lenses

---

## Features (v1.0.33)

- **1-Click In-App APK Update & Push Notification:** Checks GitHub Releases automatically, matches your installed edition (`Standard` vs. `Full`), downloads the APK with live progress inside the app, and launches Android's native PackageInstaller (`FileProvider` + `REQUEST_INSTALL_PACKAGES`) — including directly from push notifications.

- **Themes, Liquid Glass & Backdrops:** 3 themes (*Glass, Material You, HyperOS*), real-time Liquid Glass engine (5 presets + per-element overrides), solid colors, photo cropper, video loops (Linear/Yoyo/Ping-Pong), 4 live AGSL shaders (*Silk, Color bends, Metal, Liquid*), gyroscope parallax, glass weather effects (*Rain, Storm, Snow*), and custom `.ttf`/`.otf` font import.
- **Main Screens, 14 HTML Scenes & Web/Server Manager:**
  - **3 Main Screens:** *Clock*, *Mi Fitness* (hardware step counter + dot-matrix chart), and *Weather* (dynamic sky + 4-hour forecast).
  - **Weather & Location (Manual | Auto location):** Unified toggle directly under *Screens → Weather* and *System → Weather & location* — manual Open-Meteo city search with zero location permission, or optional coarse device location (`ACCESS_COARSE_LOCATION`).
  - **14 Offline HTML Scenes + Countdown Manager:** *Fox, Galaxy, Northern lights, Fireworks, Jellyfish, Snow, Whale, Fireflies, Meteors, Neon, Silk, Stars, Lava lamp,* and **Countdown** (responsive across all 4 models + built-in **Countdown Manager** right below the scene: add, edit via native date/time pickers, yearly repeat, 8 colors, reorder `↑/↓`, delete).
  - **Web/Server Manager:** Local LAN server IPs (Home Assistant, ZimaOS, etc.) & web pages with Auto-Zoom, Soft/Focus/Off modes, Auto-Reload, and dynamic camera safe-area.
- **Unified Edge-Safe 3×3 Clock Engine & 9 HyperOS Faces:** *Digital, Magazine, Minimal Dial, Bold Stack, Condensed, Eastern, Split, Corner,* and *Dual* — with saved clock profiles, unified edge-safe **3×3 positioning** across both the Clock screen **and** all HTML scenes, automatic **Follow clock** date placement with zero overlap, plus per-element scale & rotation.
- **7 Rear Widgets, Timers & Alarms:** Fullscreen carousel or grid for *Mi Fitness, Weather card, Charging stats (live watts/current/voltage), Rear Timer, System Monitor, Custom Note/Countdown,* and *Focus Timer* — plus automatic alarm overlay with Snooze/Dismiss.
- **Media Controls, Quick Settings & Notifications:**
  - **Media Player:** Square cover or spinning Vinyl, artwork color glow, scrub bar, optional synced lyrics (`lrclib.net`), easy exit via swipe-up or right-edge Back.
  - **Control Center (QS):** Liquid brightness bar, Auto-brightness, 4 tiles (*Silent / DND / Flashlight, Bluetooth, Mobile data, Wi-Fi*), plus rear **Screenshot** & **Screen Recording**.
  - **Notifications & Rear Moments:** Global **master switch** to disable rear notifications completely (keeping media, timers & alarms active), two-way sync, pop-up banners, and **Rear Moments** (3-finger swipe up on front screen or Android Share Sheet).
- **Rear App Drawer:** Run any Android app on the back (grid or 3D sphere) with **per-app DPI (`72–600`)**, width, camera-area avoidance, rotation (`0°/90°/180°/270°`), and a front *Send to back* QS tile.
- **1Hz LTPO AOD, Security & Updates:** Hardware 1Hz AOD with OLED burn-in drift, Flex Mode, Flip-to-Peek, Pocket mode, quiet hours, low-battery cutoff, BackLock (PIN/Pattern/Password + optional local face unlock), **7 customizable gestures** working everywhere (including over HTML scenes), JSON backup, and built-in GitHub updater.

---

## Rear Display Gestures (Customizable)

All 5 edges plus both middle vertical swipes can be freely configured under **System → Gestures & Control Center** and work **everywhere** (including over HTML scenes):

| Gesture | Default Action |
| :--- | :--- |
| **Middle swipe up / down** | Open Widgets / Open Media Player *(swipe back to return)* |
| **Swipe from left (camera side) → right** | Open Camera *(live preview drag)* |
| **Swipe from right → left** | Rear Moments *(on launcher)* · Back *(in apps, camera, media & widgets)* |
| **Pull down top-left / top-right** | Notifications / Control Center *(swipe sideways to switch between them)* |
| **Pull up from bottom** | Open App Drawer *(inside guest apps: pull further for DPI & rotation)* |
| **Hold 0.4s** | Screen Switcher (*Main screens, HTML scenes & websites*) |
| **Double-tap** | Sleep display *(in AOD: show wake slider)* |
| **3-finger swipe UP (front screen)** | Rear Moments: crop & send region to the rear display |

---

## Installation & Setup (incl. Shizuku)

### Step 1 — Install & Start Shizuku (No Root Required)

**Why does Backdisplay need Shizuku?**  
Android restricts regular apps from directly controlling the secondary display. **Shizuku** grants these system permissions safely **without root** via Android's built-in *Wireless Debugging* — enabling rear placement, guest apps, Control Center toggles, brightness, screen recording, and automatic notification access.

1. Download and install the latest **Shizuku APK** directly from GitHub:  
   👉 [**Download Shizuku on GitHub (`RikkaApps/Shizuku/releases`)**](https://github.com/RikkaApps/Shizuku/releases) *(official docs: [shizuku.rikka.app](https://shizuku.rikka.app/))*
2. Enable **Developer options** on your Xiaomi phone: **Settings → About phone → tap "OS version" 7 times**.
3. Open **Settings → Additional settings → Developer options** and turn on **USB debugging**, **USB debugging (Security settings)** *(if available)*, and **Wireless debugging**.
4. Open **Shizuku** → under *Start via Wireless debugging* tap **Pairing** → open *Wireless debugging* in Android Settings → **Pair device with pairing code** and enter the 6-digit code in Shizuku's notification.
5. Return to **Shizuku** and tap **Start** — once *"Shizuku is running"* appears, you are ready. *(After a reboot, simply restart Shizuku via Wireless debugging.)*

### Step 2 — Choose Your APK Edition (Standard vs. Full)

Google Play Protect's sideloading fraud protection automatically blocks APKs installed directly from Telegram, WhatsApp, or browsers if their manifest declares `BIND_NOTIFICATION_LISTENER_SERVICE`. Starting with **v1.0.31**, every release ships **two signed APKs** sharing the exact same package ID & signing key (so you can switch between them or update in place without losing any settings):

#### Option A: `Backdisplay_Standard_v*.apk` *(no Play Protect block)*
- **Best for:** Instant 1-click installation directly from a browser or Telegram.
- **Included:** Liquid Glass, 9 clock faces (3×3), 14 HTML scenes, Countdown Manager, Web/Server Manager, Weather (Manual & Auto), Mi Fitness, local Timer & Focus Timer, Charging stats, System Monitor, Note widget, App Drawer (DPI & rotation), Control Center, Camera, Screenshot/Recording, 1Hz LTPO AOD, BackLock, Face Unlock, Rear Moments & all 7 gestures.
- **Limitation:** **No** mirrored notifications, **no** Media Player controls, and **no** synced system alarms/timers *(Android strictly requires `BIND_NOTIFICATION_LISTENER_SERVICE` in the manifest)*.

#### Option B: `Backdisplay_Full_v*.apk` *(complete feature set)*
- **Best for:** Users who also want mirrored notifications, Media Player (Vinyl/Cover/Lyrics), and synced system alarms/timers on the rear screen.
- **Install note:** If Google Play Protect blocks tapping the APK, install via a **Shizuku installer** (*Install with Options*), **ADB** (`adb install`), or with Play Protect scanning briefly paused.

### Step 3 — Install & Set Up Backdisplay

1. Download **`Backdisplay_Standard_v*.apk`** *(no Play Protect block)* or **`Backdisplay_Full_v*.apk`** *(with Notifications & Media Player)* from [**GitHub Releases**](https://github.com/micv389/Backdisplay/releases) *(both share the same signing key, so switching & updating preserves all settings)*.
2. Choose **Deutsch** or **English** on first launch.
3. Follow the built-in **Setup Checklist**:
   - Grant **Shizuku** permission to Backdisplay
   - Set **Battery** to *No restrictions*
   - Enable HyperOS **Autostart** and lock Backdisplay in *Recents*
4. Tap **Enable Backdisplay** — tap **Disable Backdisplay** anytime to cleanly restore Xiaomi's stock rear screen.

> **Google Play Protect note ("App blocked to protect your device"):**  
> Play Protect sideloading fraud protection automatically blocks APKs installed from browsers or Telegram if they declare **Notification Access** (`BIND_NOTIFICATION_LISTENER_SERVICE` — needed for mirrored notifications, media controls, and timer/alarm sync). Install via **ADB** (`adb install Backdisplay_v*.apk`) or a **Shizuku installer** (e.g. *Install with Options*), or briefly pause **Play Store → Profile → Play Protect → Gear → Scan apps with Play Protect**, install the APK, and turn it right back on.

> **Restricted settings tip:** With Shizuku active, Backdisplay grants Notification Access automatically. If Android still greys it out: **Settings → Apps → Backdisplay → ⋮ (top right) → Allow restricted settings**.

---

## FAQ

- **Does Backdisplay require root?** No — everything runs without root via Shizuku.
- **Can I revert to Xiaomi's stock rear screen anytime?** Yes — tapping **Disable Backdisplay** restores `com.xiaomi.subscreencenter` immediately.
- **Are my settings preserved across updates?** Yes, all releases share a fixed signing key and install directly over older versions.
- **Does Weather require location permission?** No — **Manual** mode works with just a city name via Open-Meteo; **Auto location** is completely optional.

---

## Credits & License

- **Maintainer:** **Backdisplay** ([micv389/Backdisplay](https://github.com/micv389/Backdisplay))
- **Built upon:**
  - **TergoUI — For Xiaomi's Rear Screen** *(formerly New Rear UI / Magic Rear)* by [DanielZhely](https://github.com/DanielZhely/new-rear-ui)
  - **Rückdisplay / Rueckdisplay-Mod** *(HTML scenes & Web/Server Manager)* by [Dustnator/rueckdisplay](https://github.com/Dustnator/rueckdisplay) & [micv389/Rueckdisplay-Mod](https://github.com/micv389/Rueckdisplay-Mod)
- **Code License:** [MIT](LICENSE)
- **Bundled Fonts:** [SIL Open Font License 1.1](https://scripts.sil.org/OFL) — **Outfit** ([`OFL-Outfit.txt`](app/src/main/assets/licenses/OFL-Outfit.txt)) & **Departure Mono** by Helena Zhang ([`OFL-DepartureMono.txt`](app/src/main/assets/licenses/OFL-DepartureMono.txt))
- **Models, Icons & Libraries:** ONNX Runtime (MIT), SFace & MiniFASNet (Apache-2.0), Material Symbols (Apache-2.0), Shizuku, MiuiX Compose, Kyant Backdrop, HiddenApiBypass, OkHttp, AndroidX/Media3/CameraX & ML Kit · see [`THIRD_PARTY_NOTICES.txt`](THIRD_PARTY_NOTICES.txt) for full details
