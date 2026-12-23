# AuraTV

**Universal Android TV Launcher & Wireless Companion Studio** — built for fast, clean, living-room-first TVs (even on 475 MB RAM) with **30 safe TV brand profiles**, **10 curated wallpaper sets**, and **live weather & holiday theming**.

<p align="center">
  <img src="assets/home.png" alt="AuraTV Home 1.0.1" width="900"/>
</p>

## Downloads — [`v1.0.1`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1.0.1)
| App | File | Details |
| :--- | :--- | :--- |
| **TV Launcher** | `AuraTV-Launcher-v1.0.1.apk` | `AuraTV Home 1.0.1` (`com.gathin.tvhome`, `717 KB`) |
| **Companion App** | `AuraTV-v1.0.1.apk` | Android phone app (`tv.auratv.app`) with bundled launcher & live Remote |

---

## Features

### AuraTV Home `1.0.1` (TV Launcher)
- **Apple TV-inspired 10-foot UI:** Pixel-aligned clock & top-right pills (`Inputs`, `USB`, `Wi-Fi`, `App Library`, `Settings`), crisp `48sp` hero title, balanced `198dp` dock tiles in a `24dp` glass tray.
- **10 Curated Wallpaper Sets (46 × `1280×720` photos in `theme/sets/`):**
  `Orbital Earth`, `Winter Snow`, `Aurora Nights`, `Misty Mountains`, `Ocean Coasts`, `Desert Dunes`, `Autumn Forest`, `City Lights`, `Deep Space`, `Festive India`.
- **Unified `WALLPAPER & AMBIENT` inside Launcher Settings** (all `◀ Left / Right ▶` D-pad navigable):
  - **Wallpaper set** — cycle all 10 sets or press OK to browse
  - **Wallpaper change** — Every Wake / Lock, 5 / 15 / 30 / 60 min, or Fixed
  - **Live effects** — `Auto (Weather & Holidays)` (Christmas snow, New Year confetti, Holi colors, Diwali sparks, Valentine's petals, Halloween leaves + optional Open-Meteo live weather) or pick any effect manually
  - **Theme tint** — subtle top ambient color wash or `Off`
  - **App glow** — scales `ambient`, `heroArt`, and focus accent cleanly (`Off` = zero color shift)
  - **Low-RAM mode** — disables particles & tint (0% CPU) while keeping all 10 wallpaper sets
- **Synced Lock / Idle Clock Screen:** Shares the active wallpaper set, current photo, and live ambient particles with Home.
- **0 ms Inputs & HDMI-CEC panel**, **Wi-Fi & Network panel** (toggle, Private DNS cycle `Off → Auto → AdGuard`, signal dBm, TCP ping test), **5×2 App Library**, solid **Home hold menu** (`Move`, `Remove from Home`, real `Stop background`), **top-center Volume HUD** with smooth hold-to-ramp, and **auto-hiding true `0%` Mute pill**.
- **Self-healing watchdog:** Keeps both `HomeKeyService` and `InputKeyService` enabled automatically and prompts `ACCESS_FINE_LOCATION` once if ever cleared.

### AuraTV Companion App `1.0.1` (Android Phone)
- **3-tab Studio / Remote / Backups UI** with TV-framed prism **"A"** adaptive icon (round-safe), icon-matched dark aurora wallpaper, and minimal seasonal particles.
- **30 Validated Universal TV Profiles (`companion-app/app/src/main/assets/profiles/`):**
  Foxsky, Sony Bravia, TCL, Hisense, Xiaomi / Redmi / Mi Box / TV Stick, OnePlus, Realme, Philips, Kodak / Thomson, Onn Google TV, Amazon Fire TV, NVIDIA Shield, Chromecast with Google TV / Streamer, Skyworth / Coocaa / Metz, Haier, Sharp Aquos, Panasonic, Toshiba, Acer, Vu, Sansui / BPL, Blaupunkt / SPPL, Motorola / Nokia / MarQ, iFFALCON, Infinix / Itel, CloudWalker / CVTE, Smart Projectors (XGIMI / BenQ / JMGO / Epson / Nebula / Wanbo), AOSP TV Boxes (MeCool / Minix / Beelink / Tanix / Amlogic / Rockchip / Allwinner), and Generic Safe Mode.
- **150-second Home-switch safety watchdog**, local restore points, manual bloat package picker, and auto-reconnecting live Remote D-pad tab.

---

## Screenshots

*(Personal Wi-Fi names, local IPs, and locations are blurred for privacy.)*

| Home (with falling snow) | Launcher Settings (`WALLPAPER & AMBIENT`) |
| :---: | :---: |
| ![Home](assets/home.png) | ![Launcher Settings](assets/launcher-settings.png) |

| Control Center | Wi-Fi & Network Panel |
| :---: | :---: |
| ![Control Center](assets/quicksettings.png) | ![Wi-Fi Panel](assets/wifi-panel.png) |

| Inputs & HDMI-CEC | App Library (5×2) |
| :---: | :---: |
| ![Inputs & CEC](assets/inputs-cec.png) | ![App Library](assets/app-library.png) |

| Volume HUD | Home Hold Menu |
| :---: | :---: |
| ![Volume HUD](assets/volume-hud.png) | ![Home Hold Menu](assets/home-hold-menu.png) |

| Screensaver / Idle Clock | Wallpaper Set Picker (10 Sets) |
| :---: | :---: |
| ![Screensaver](assets/screensaver.png) | ![Wallpaper Set Picker](assets/theme-picker.png) |

---

## Demo Video
[Watch demo.mp4](assets/demo.mp4)

---

## Quick Setup
- **Phone (No PC):** Install `AuraTV-v1.0.1.apk` from [Releases](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1.0.1), connect to your TV over Wi-Fi (`5555`), select your profile/options, and tap Apply.
- **Windows PowerShell (Full Setup):** Run `./install-all.ps1` (supports auto-scanning via `./scripts/connect-tv.ps1`).
- **Wallpaper Sets:** Copy `theme/sets/` to `/sdcard/Android/data/com.gathin.tvhome/files/wallpapers/` on your TV.

---

<p align="center">
  Built with ❤️ by <b>TANUJ DHAMA</b><br/>
  <a href="https://github.com/TANUJDHAMA/AuraTV">GitHub</a> · <a href="https://t.me/hr_dhama">Telegram</a>
</p>
