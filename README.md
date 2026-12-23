# AuraTV

**Universal Android TV Launcher, Wireless Companion Studio & Live IPTV Player** — built for fast, clean, living-room-first TVs (even on 475 MB RAM) with **30 safe TV brand profiles**, **10 curated wallpaper sets**, **live weather & holiday theming**, and a **fast R8-optimized IPTV Player**.

<p align="center">
  <img src="assets/home.png" alt="AuraTV Home 1.0.1" width="900"/>
</p>

## Downloads
| App | Version | Release Asset | Details |
| :--- | :--- | :--- | :--- |
| **TV Launcher** | `1.0.1` | [`AuraTV-Launcher-v1.0.1.apk`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1.0.2) | `AuraTV Home` (`tv.auratv.launcher`, `717 KB`, Release) |
| **Companion App** | `1.0.2` | [`AuraTV-v1.0.2.apk`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1.0.2) | Android phone app (`tv.auratv.app`) with Apps store, live Remote & 30 TV profiles |
| **Live TV Player** | `1.0.2` | [`AuraTV-Player-v1.0.2.apk`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/player-v1.0.2) | Lightweight IPTV player (`tv.auratv.player`, `5.46 MB`, TV + Mobile) |

---

## Optional TV Apps — [`apps-v1`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/apps-v1)
On-demand APKs hosted cleanly in GitHub Releases (machine-readable manifest: [`apps/catalog.json`](apps/catalog.json)) so the companion app can download and push any app to your TV when online:

| App | Category | APK | Size |
| :--- | :--- | :--- | :--- |
| **AuraTV Player** | Live TV | `AuraTV-Player-v1.0.2.apk` | `5.2 MB` |
| **SmartTube** | Video | `SmartTube-arm32.apk` | `24.5 MB` |
| **MovieBox TV** | Movies & Shows | `MovieBoxTV-arm32.apk` | `38.6 MB` |
| **NetMirror TV** | Movies & Shows | `NetMirror-StreamHub-arm32.apk` | `53.1 MB` |
| **Cloud TV Channels** | Live TV | `CloudTVChannels.apk` | `18.2 MB` |
| **TV Bro** | Utility | `TVBro-arm32.apk` | `3.9 MB` |
| **Cx File Explorer** | Utility | `CxFileExplorer-arm32.apk` | `11.0 MB` |
| **LocalSend** | Utility | `LocalSend-arm32.apk` | `37.8 MB` |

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

### AuraTV Companion App `1.0.2` (Android Phone)
- **3-tab Studio / Remote / Backups UI** with TV-framed prism **"A"** adaptive icon (round-safe), icon-matched dark aurora wallpaper, and minimal seasonal particles.
- **30 Validated Universal TV Profiles (`companion-app/app/src/main/assets/profiles/`):**
  Foxsky, Sony Bravia, TCL, Hisense, Xiaomi / Redmi / Mi Box / TV Stick, OnePlus, Realme, Philips, Kodak / Thomson, Onn Google TV, Amazon Fire TV, NVIDIA Shield, Chromecast with Google TV / Streamer, Skyworth / Coocaa / Metz, Haier, Sharp Aquos, Panasonic, Toshiba, Acer, Vu, Sansui / BPL, Blaupunkt / SPPL, Motorola / Nokia / MarQ, iFFALCON, Infinix / Itel, CloudWalker / CVTE, Smart Projectors (XGIMI / BenQ / JMGO / Epson / Nebula / Wanbo), AOSP TV Boxes (MeCool / Minix / Beelink / Tanix / Amlogic / Rockchip / Allwinner), and Generic Safe Mode.
- **150-second Home-switch safety watchdog**, local restore points, manual bloat package picker, and auto-reconnecting live Remote D-pad tab.

### AuraTV Player `1.0.2` (Live IPTV — TV & Mobile)
<p align="center">
  <img src="assets/player-banner.png" alt="AuraTV Live Player Banner" width="320"/>
</p>

- **Built for both Android TV (D-pad) & Mobile/Touch** — frosted Apple-glass side rail on TV/tablets, sleek bottom nav bar on portrait phones, native `1.0×` scaling on `1280×720` / `1920×1080` TVs, and edge-to-edge safe insets on phones.
- **Fast R8-optimized Release (`5.46 MB`)** — Media3 ExoPlayer `1.5.1` + bundled FFmpeg audio decoder (`arm64-v8a` & `armeabi-v7a`), static `drawWithCache` aurora backdrop, `RGB_565` downsampled logos (`256×144`), and a **persistent 40 MB disk logo cache** (`respectCacheHeaders(false)`) for instant repeat launches.
- **11 Curated Categories** — automatically collapses 40+ messy M3U `group-title` tags into clean categories (`News`, `Entertainment`, `Movies`, `Sports`, `Music`, `Kids`, `Infotainment`, `Devotional`, `Business`, `General`, `Other`).
- **Live Channel Search** — expandable glass search bar right inside `Channels` filtering live by channel name or category.
- **Direct TV Remote Control (`PlayerKeyBridge`)** — `CH +`/`Up` (next) and `CH -`/`Down` (previous) zap immediately **without pressing OK first**, plus working **Fit → Fill → Stretch** aspect ratio control (`PlayerView` + inner `AspectRatioFrameLayout` relayout) and tap-to-toggle touch controls on mobile.
- **Curated Favorites Config (`favorites.json`)** — bundled **Top 100 Hindi, Haryanvi, Punjabi & English HD channels** (`assets/top100_favorites.json`), plus one-click **Load Top 100**, **Import JSON**, and **Export JSON** inside `Settings → Favorites Config` (no storage permission required).
- **Effortless Favorites** — one-tap star badge on every card, `Menu` / `Yellow` / hold-`OK` on TV remote, and one-tap Favorite in the player control bar.

---

## Screenshots

### AuraTV Home (TV Launcher)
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

### AuraTV Companion App (Android Phone)
| Connect (mDNS & Auto-Scan) | Customize Setup (Root & Profiles) | Live Remote |
| :---: | :---: | :---: |
| <img src="assets/mobile-connect.jpg" alt="AuraTV Companion Connect" width="240"/> | <img src="assets/mobile-setup.jpg" alt="AuraTV Companion Setup" width="240"/> | <img src="assets/mobile-remote.jpg" alt="AuraTV Companion Remote" width="240"/> |

### AuraTV Player (Live IPTV)
| Channels (5-Column Grid) | Curated Categories (11 Clean Groups) |
| :---: | :---: |
| ![Player Channels](assets/player-channels.png) | ![Player Categories](assets/player-categories.png) |

| Live Playback & Remote Hints | Player Control Bar (TV & Touch) |
| :---: | :---: |
| ![Player Playback](assets/player-playback.png) | ![Player Controls](assets/player-controls.png) |

| Branded Loading Screen |
| :---: |
| ![Player Loading](assets/player-loading.png) |

---

## Demo Video
[Watch demo.mp4](assets/demo.mp4)

---

## Quick Setup
- **Phone (No PC):** Install `AuraTV-v1.0.2.apk` from [Releases](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1.0.2), connect to your TV over Wi-Fi (`5555`), select your profile/options, and tap Apply.
- **Live TV Player:** Install [`AuraTV-Player-v1.0.2.apk`](https://github.com/TANUJDHAMA/AuraTV/releases/tag/player-v1.0.2) on your TV or Android phone, then go to **Settings → Favorites Config → Load Top 100** to instantly populate curated Hindi, Haryanvi, Punjabi & English HD channels.
- **Windows PowerShell (Full Setup):** Run `./install-all.ps1` (supports auto-scanning via `./scripts/connect-tv.ps1`).
- **Wallpaper Sets:** Copy `theme/sets/` to `/sdcard/Android/data/tv.auratv.launcher/files/wallpapers/` on your TV.

---

<p align="center">
  Built with ❤️ by <b>TANUJ DHAMA</b><br/>
  <a href="https://github.com/TANUJDHAMA/AuraTV">GitHub</a> · <a href="https://t.me/hr_dhama">Telegram</a>
</p>
