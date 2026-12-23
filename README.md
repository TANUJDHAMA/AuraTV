# AuraTV (`v1`)

**Make any Android TV feel like an Apple TV — from your phone or PC.**

**AuraTV** is a unified, universal Android TV overhaul pairing:
1. **`AuraTV-Launcher-v1.apk`** — A fast, 10-foot Apple TV-style launcher (`43 MB` PSS RAM on `475 MB` TVs) with dynamic app-color ambient glow, live weather & AQI, top-center Volume HUD, auto-hiding `0%` Mute, 5×2 App Library, Wi-Fi & Private DNS panel with ping test, and instant Inputs & HDMI-CEC.
2. **`AuraTV-v1.apk`** — A sleek OLED **Android phone companion app** (`Android 8+`) with **no laptop or cables needed**: auto-discovers TVs over Wi-Fi, detects `dumpsys tv_input` capabilities, ships **12 TV brand profiles**, lets you pick every single bloat package manually, saves local restore points, and protects Home switching with a **150-second safety watchdog**.

---

## Download (`v1`)

Grab both APKs from the **[`v1` Release](https://github.com/TANUJDHAMA/AuraTV/releases/tag/v1)**:
- **`AuraTV-v1.apk`** — Phone Companion App (bundles `AuraTV-Launcher-v1.apk` offline inside)
- **`AuraTV-Launcher-v1.apk`** — TV Launcher APK

---

## Demo Walkthrough

[Watch full TV walkthrough — `assets/demo.mp4`](assets/demo.mp4)

---

## Screenshots

### Home Screen & Top-Center Volume HUD
| Home Screen (Dynamic App-Color Glow) | Top-Center Volume HUD |
| :---: | :---: |
| ![Home Screen](assets/home.png) | ![Volume HUD](assets/volume-hud.png) |

### 10-Foot System Panels
| Control Center | Inputs & HDMI-CEC | Wi-Fi & Network + Ping Test |
| :---: | :---: | :---: |
| ![Control Center](assets/quicksettings.png) | ![Inputs & CEC](assets/inputs-cec.png) | ![Wi-Fi Panel](assets/wifi-panel.png) |

### App Library & Clean Hold Menu
| 5×2 App Library Grid | Home Hold Menu (`Move` · `Remove` · `Stop background`) |
| :---: | :---: |
| ![App Library](assets/app-library.png) | ![Home Hold Menu](assets/home-hold-menu.png) |

### Screensaver & Boot Experience
| Ambient Clock Screensaver | Google TV Boot Splash | Google Boot Animation |
| :---: | :---: | :---: |
| ![Screensaver](assets/screensaver.png) | ![Boot Splash](bootlogo/google-tv-splash.jpg) | ![Boot Animation](assets/bootanimation.png) |

---

## Supported TVs (12 Built-In Profiles)

| Brand / Family | Mode |
| :--- | :--- |
| **Foxsky / HiSilicon (`Hi3751V350` / `hi352l`)** | Full root/priv-app mode (inputs, CEC, volume overlay, keylayout, boot splash) |
| **TCL**, **Xiaomi / Redmi**, **Hisense**, **Sony Bravia**, **OnePlus**, **Realme**, **Philips**, **onn. Google TV**, **Kodak / Thomson / Blaupunkt** | Standard ADB no-root mode + `config.json` overlay + 150 s watchdog |
| **Amazon Fire TV** | Clean-up only (keeps Fire TV Home safe) |
| **Any other Android TV (`Android 8+`)** | Safe generic fallback profile |

---

## Quick Start

### Option 1 — From Your Android Phone (No Laptop)
1. Install **`AuraTV-v1.apk`** on your phone (`Android 8+`).
2. On your TV, enable **Developer options → Network / USB debugging** (same Wi-Fi).
3. Open **AuraTV**, tap your TV, approve **"Allow USB debugging?"** on the TV, customise options, and tap **Make it clean**.

### Option 2 — From PC (Full Root Setup for Foxsky / HiSilicon)
```powershell
git clone https://github.com/TANUJDHAMA/AuraTV.git
cd AuraTV
.\scripts\connect-tv.ps1 -RunInstall
```

---

## Repository Structure

```text
AuraTV/
├── assets/                  # TV screenshots & demo.mp4 walkthrough
├── bootanimation/           # Google bootvideo.mp4
├── bootlogo/                # Google TV boot splash & flasher
├── companion-app/           # AuraTV Android phone app (Kotlin + Compose, 12 profiles)
├── prebuilt/                # Prebuilt launcher APK & privapp-permissions XML
├── reference/               # Verified TV apps, stock baseline & system-info snapshot
├── scripts/                 # connect-tv.ps1, setup-tv.ps1, remap-remote.ps1, clear_vol_ctrl, restore.ps1
├── theme/                   # Aerial config.json & NASA ISS wallpapers
└── install-all.ps1          # One-command PC installer
```

---

## Credits & Author

**Built with ❤️ by TANUJ DHAMA** — [GitHub](https://github.com/TANUJDHAMA/AuraTV) · [Telegram](https://t.me/hr_dhama)

- Launcher base inspired by [`Gathin23/cleanyourtv`](https://github.com/Gathin23/cleanyourtv) (MIT License).
- Phone companion UX inspired by [`udhaykumarbala/cleanyourtv-app`](https://github.com/udhaykumarbala/cleanyourtv-app).
- Weather & AQI powered by [Open-Meteo](https://open-meteo.com/).
