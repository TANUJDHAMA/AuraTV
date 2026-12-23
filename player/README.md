# AuraTV Player

**A fast, light IPTV player for Android TV** — part of the
[AuraTV](https://github.com/TANUJDHAMA/AuraTV) project, wearing the same
prism-"A" logo, charcoal-violet canvas and Coral → Magenta → Violet accent
family as AuraTV Home and the AuraTV companion app.

`tv.auratv.player` · `1.0.2` (code 23) · ~5 MB · minSdk 21 · arm64-v8a + armeabi-v7a

Built with ❤️ by **TANUJ DHAMA** · [GitHub](https://github.com/TANUJDHAMA/AuraTV) · [Telegram](https://t.me/hr_dhama)

---

## Features

- **Live channels** — plays every channel of any M3U playlist (the built-in
  free playlist is [iptv-org](https://github.com/iptv-org/iptv) India);
  channel tiles show the station logo, number and favorite star.
- **Categories** — two-pane browser: category list with gradient indicator on
  the left, its channel grid on the right.
- **Favorites** — long-press OK on any channel (or hold OK while watching) to
  favorite it; favorites survive playlist refreshes.
- **D-pad channel hopping** — Up / Down (and CH+ / CH−) switch channels while
  watching; hold to keep zapping. Auto-retry keeps flaky live streams alive.
- **Aspect ratio button** — press OK while watching for the glass control bar,
  then cycle **Fit → Fill → Stretch** so any channel fills the screen.
  The mode is remembered across restarts.
- **AuraTV ambience** — soft static aura glows (painted once, zero animation
  cost), snappy gradient focus rings, pixel-aligned clock, branded loading
  pulse, glass banners and control tray.

### What's new in 1.0.2

Built from on-TV feedback about the 1.0.1 build:

- **10-foot sizing** — the app now measures the dp canvas the device reports
  and normalizes it to the classic 960dp TV canvas (+12% couch boost), so text
  is big and readable from across the room on *any* box, no matter what
  broken density it reports.
- **Fits its screen** — phones and narrow screens switch to a bottom
  navigation bar and touch-sized grid; TVs and tablets keep the side rail
  and a roomier grid. Touchscreen is not required, leanback not required.
- **D-pad, always alive** — a focusable section host re-claims focus whenever
  nothing owns it (first launch, empty states, after the player closes),
  grids focus their first tile automatically, and the video root is focusable
  so every remote key lands while watching.
- **Buttery navigation** — the aura backdrop is now a one-shot paint instead
  of a 24/7 animation loop, focus rings/scales animate purely in the draw
  phase with 110–180 ms tweens, and screen switches are quick crossfades.
  Low-end boxes keep their frames for actual content.

## Remote map

| Key | Action |
| :-- | :-- |
| Up / Down | Previous / next channel (hold to keep zapping) |
| OK | Open control bar (Aspect · Favorite · Close) |
| Hold OK | Toggle favorite for the current channel |
| Back | Hide controls / exit player |

## Build

```bash
# requirements: JDK 17+, Android SDK 35, Gradle 8.10+ (or ./gradlew)
gradle assembleRelease
# signed with keystore/auratv.jks (keystore/keystore.properties)
```

- **Playback** — Media3 1.5.1 ExoPlayer + HLS, with the FFmpeg audio
  extension (`libffmpegJNI.so`, both ABIs) so exotic audio codecs still play.
- **UI** — Jetpack Compose for TV (Material 3), no icon libraries; the logo is
  a 1:1 vector port of the project's `ic_launcher_foreground.xml`.
- **Storage** — plain SQLite (channels, favorites, meta), OkHttp for the
  playlist fetch, Coil for logos.

## Project layout

```
app/src/main/java/tv/auratv/player/
  MainActivity.kt           single-activity Compose host
  core/                     Db, Models, Http, M3u, SyncEngine, PlayerFactory
  ui/                       Theme, Icons (logo mark), Components, App, screens
app/src/main/java/androidx/media3/decoder/ffmpeg/
  FFmpeg extension shims that bind libffmpegJNI.so
app/src/main/res/
  drawable/ic_launcher_{background,foreground}.xml   official AuraTV vectors
  mipmap-anydpi-v26/ic_launcher{,_round}.xml          adaptive icons
```

## Credits

- Channel data: the [iptv-org](https://github.com/iptv-org/iptv) public project (CC0).
- FFmpeg audio extension: [media3 / AndroidX media](https://github.com/androidx/media) (Apache-2.0).
- Logo & theme: the AuraTV project design system.
