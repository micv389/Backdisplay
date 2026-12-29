# Backdisplay

[Deutsche Version](README.md)

All-in-one rear display launcher for the **Xiaomi 17 Pro**, **Xiaomi 17 Pro Max**, **Xiaomi 18 Pro**, and **Xiaomi 18 Pro Max** (Android 14+ / HyperOS, no root required).

**Backdisplay** combines the full feature set of [**TergoUI (`DanielZhely/new-rear-ui`)**](https://github.com/DanielZhely/new-rear-ui) with the **built-in Web/Server Manager** and **14 interactive offline HTML scenes** from [**Rueckdisplay-Mod (`micv389/Rueckdisplay-Mod`)**](https://github.com/micv389/Rueckdisplay-Mod) / [**`Dustnator/rueckdisplay`**](https://github.com/Dustnator/rueckdisplay) into a single app (`de.micv.backdisplay`) — defaulting to **German** and switchable to **English** directly inside the app.

> **Note:** Unofficial open-source hobby project (MIT License), not affiliated with Xiaomi. Use at your own risk. Uses `INTERNET` (`usesCleartextTraffic="true"`) so local server IPs (`http://192.168.x.x:port`), smart home dashboards, weather, and GitHub update checks work seamlessly.

---

## Supported Devices (Auto-Detected)

The complete hardware & camera-lens detection (`XiaomiDevice.kt`) from TergoUI is preserved untouched:

| Device | Codename / Model Prefix | Status |
| :--- | :--- | :--- |
| **Xiaomi 17 Pro** | `pandora` · `25098PN5A*` | Supported (dedicated 17 Pro lens preview & layout) |
| **Xiaomi 17 Pro Max** | `popsicle` · `2509FPN0B*` | Supported (dedicated 17 Pro Max lens preview & ring layout) |
| **Xiaomi 18 Pro** | `hongkong` · `2609BPN61*` | Auto-detected |
| **Xiaomi 18 Pro Max** | `madrid` · `2611FPNFA*` | Auto-detected (dedicated 18 Pro Max lens preview & ring layout) |

---

## Key Features

### From TergoUI (`DanielZhely/new-rear-ui`, MIT)
* **Liquid Glass, Material You & HyperOS Themes** with real-time AGSL refraction, live shaders (`Silk`, `Color bends`, `Metal`, `Liquid`), video/image wallpapers, and animated weather effects.
* **9 Clock Faces & Profiles** with per-element sizing, offset, and rotation.
* **Main Screens & 7 Widgets:** Clock, Mi Fitness step tracker, Weather, Live Charging Data (wattage/temp), Clock Timer, System Monitor, Note/Countdown, and Focus Timer.
* **Quick Settings, Notifications, Rear Moments & Rear App Drawer** (run any Android app on the rear screen with per-app DPI and rotation).
* **1 Hz LTPO Always-On Display (AOD), Flip-to-Peek, Pocket Mode, BackLock & optional Rear Face Unlock.**
* **Media Player** with square/vinyl artwork, camera-ring gauges, and synced lyrics.

### Integrated from Rueckdisplay-Mod (`Dustnator/rueckdisplay` & `micv389/Rueckdisplay-Mod`, MIT)
* **Built-in Web / Server Manager (*Screens → Web / Server & HTML Scenes*):** Add, edit, and launch local server IPs (`http://192.168.x.x:port`) and web dashboards with Auto-Zoom, Soft/Focus/Off layout modes, auto-reload, and camera safe area.
* **14 Offline Interactive HTML Scenes:** Fox, Galaxy, Aurora, Fireworks, Jellyfish, Snow, Whale, Fireflies, Meteors, Neon, Silk, Stars, Countdown, and Lava Lamp.
* **German & English UI Switch:** Defaults to German; switchable to English anytime under *General → Language*.
* **Independent Package ID (`de.micv.backdisplay`):** Installs cleanly alongside other rear-display apps.

---

## Installation & Setup

1. Install [**Shizuku**](https://shizuku.rikka.app/) and start it via Wireless Debugging or ADB (no root needed).
2. Download and install **`Backdisplay_v1.0.apk`** from [Releases](https://github.com/micv389/Backdisplay/releases) (or build locally with `./build-apk.sh` / `build-apk.bat`).
3. Open **Backdisplay**, complete the built-in Setup Checklist (grant Shizuku, set Battery to *No restrictions*, enable HyperOS *Autostart*, optionally grant Notification Access & Physical Activity).
4. Tap **Show on rear display** — and optionally pick a custom server URL or HTML scene under **Screens**.

---

## Credits & Licenses

Both upstream projects are licensed under the **MIT License** (see [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.txt](THIRD_PARTY_NOTICES.txt)):
* **TergoUI / New Rear UI** – [DanielZhely/new-rear-ui](https://github.com/DanielZhely/new-rear-ui) (`896kb`, MIT License)
* **Rückdisplay** – [Dustnator/rueckdisplay](https://github.com/Dustnator/rueckdisplay) (MIT License) & [micv389/Rueckdisplay-Mod](https://github.com/micv389/Rueckdisplay-Mod)
* **Integration, Web Overlay & DE/EN Localization:** [micv389](https://github.com/micv389)
