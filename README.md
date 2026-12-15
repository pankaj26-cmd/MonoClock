# MonoClock v3.3.1 — AMOLED Live Clock & Low-Battery Screensaver

**MonoClock** is a pure-AMOLED (`#000000`) Android live clock gallery, Always-On Lock Screensaver (AOD), System Screen Saver (`DreamService`), and Home/Lock Live Wallpaper (`WallpaperService`) featuring **370 real-time animated clock faces** engineered for minimal battery drain.

---

## Key Features

- **2.5s Animated Launch Splash** — Custom animated MonoClock orbital ring, red 12-o'clock dot, and sweeping clock hands transitioning smoothly into the gallery.
- **370 Live AMOLED Clock Faces** across **20 categories** (with live Search, Category filtering, and per-face accent color customization):
  - **Nothing UI Style (20 faces)** — Glyph bars, essential circle, Phone (3) matrix, red dot counter, radar sweep, waveform & diagonal glyph widgets across 5 distinct clock layouts.
  - **Black Holes (20 faces)** — Gargantua disk, Kerr singularity, Hawking halo, Quasar twin jets, photon ring, wormhole, Schwarzschild grid & Doppler flare.
  - **Rocket Escape vs Black Hole (20 faces)** — Spacecraft & three-stage heavy rockets firing Mach-diamond afterburners, straining at liftoff and orbital slingshot to escape a devouring Black Hole's gravitational pull.
  - **Godzilla Kaiju (20 faces)** — Towering Godzilla silhouette with glowing atomic dorsal fins, heat-breath plasma beam & city skyline variants.
  - **Dragon (20 faces)** — 5 distinct dragon archetypes across variants: Bat-Winged Fire Wyvern, Wingless Celestial Eastern Lung Serpent with Floating Pearl, Frost Ice Wyrm, Two-Headed Imperial Storm Hydra, and Orbital Twin Dragons.
  - **Wild Animals (20 faces)** — Realistic anatomical wildlife silhouettes: Howling Wolf, Roaring Lion, Bengal Tiger, Royal Stag, Sprinting Cheetah, Great White Shark, Breaching Orca, Hooded King Cobra, Galloping Mustang & Royal Peacock.
  - **Nothing Dot Animals (24 faces)** — Animated dot-matrix sprites: Cat, Fox, Wolf, Owl, Deer, Rabbit, Panda, Lion, Bear, Penguin, Dolphin, Turtle, Butterfly, Koala, Tiger, Hedgehog, Frog, Whale, Squirrel, Horse, Peacock, Shark, Cobra & Flamingo.
  - **Clouds & Sky (20 faces)** — Cumulus drift, nimbus storm with lightning, sunset cirrus, moonlit stratus, aurora cloud & golden nimbus.
  - **Water Flowing (20 faces)** — Ocean tide waves, river cascade, expanding pond ripples, waterfall mist & bioluminescent surf.
  - **Birds (20 faces)** — Flapping flock at dawn, soaring eagle, dot owl, hummingbird hover & phoenix rising.
  - **Elephants (20 faces)** — Walking tusker, swinging trunk with water spray, baby calf, royal tusker & savanna herd.
  - **Girl Dancing (20 faces)** — Ballet pointe, classical Kathak, ribbon dance, moonlight waltz & stage spotlight silhouettes.
  - **Sports (20 faces)** — Football pitch, cricket crease, basketball hoop, F1 telemetry, archery bullseye, swim lanes & tennis court.
  - **Running (20 faces)** & **Walking (20 faces)** — Articulated animated stride cycles, speed trails, evening strolls & mountain hikes.
  - **Cosmos & Space (27 faces)** — *Bal Hanuman*, *Solar Horizon*, *Warp Charge*, *Solar Spiral*, *Earth & Moon*, *Red Planet*, *Ice Giant*, *Neptune Deep*, *Pluto & Charon*, *Saturn Chronos*, *Planetary Orbit*, *Event Horizon*, *Binary Pulsar*, *Comet Sweep*, *Spiral Galaxy*, *Galilean Moons*, *Lunar Phase*, *Astrolabe Dial*, and more.
  - **Dot Matrix & Retro (4)**, **Analog (11)**, **Digital (14)**, and **Typography (10)**.
- **Full-Screen Live Preview & Customization** — Preview any face at full phone scale, switch accent colors, toggle `12H/24H`, `Seconds`, `Eco Saver`, and `Battery %`, then apply directly.
- **4 Ways to Apply**:
  1. **Always-On Lock Screensaver (AOD)** (`AodTriggerService`) — Automatically displays your applied clock on `#000000` AMOLED black whenever the screen locks (double-tap to exit, configurable auto-off timer).
  2. **Home & Lock Live Wallpaper** (`ClockLiveWallpaperService`) — Native `WallpaperService` drawing directly onto `SurfaceHolder`.
  3. **Charging System Screen Saver** (`StandbyDreamService`) — Native Android `DreamService`.
  4. **Instant StandBy Mode** (`StandbyClockActivity`) — One-tap fullscreen desk/nightstand clock.
- **Interactive Lock-Screen & Shake Physics**:
  - **Single-Tap / Lock-Screen Wake (`lockScreenTapToShow`)** — Tapping the live wallpaper or waking the lock screen (`ACTION_SCREEN_ON`) opens your live screensaver clock face for **10 seconds** (configurable `5s/10s/20s/30s`) and then auto-closes to save battery (double-tap to exit early).
  - **Shake-to-Move Clock & Spatial Parallax (`ShakeMotionController`)** — Shaking your phone glides and bounces the clock face around the screen with elastic physics, plus subtle tilt parallax (`0fps` auto-sleep when resting still).
  - **Pocket Guard & Call-Safe Auto-Dismiss (`PocketProximityGuard`, `CallGuard`)** — Hardware proximity interrupt puts AOD to sleep if covered > 1.5s, and zero-permission call/ringtone detection automatically yields the screen to incoming & active calls.
- **AMOLED Overlays & 100% Offline Privacy**:
  - **Edge-Glow Charging Rim (`EnhancementOverlays`)** — Neon AMOLED edge glow while charging (zero notification access required).
  - **Custom City, Weather & Personal Note HUD (`EnhancementOverlays`)** — Add your city name, temperature, sky/weather icon (`Sunny`, `Cloudy`, `Rain`, `Storm`, `Snow`, `Night`, or automatic offline solar horizon), and personal label cleanly to any clock face with zero internet or location permissions required.
  - **Warp Charge Telemetry** — Live fast-charge percentage indicator when plugged in.
  - **Play Protect Safe Permissions** — No `NotificationListenerService`, no SMS, no Location, and no `INTERNET` permission.
- **Direct In-App OTA Updates (`AppUpdateManager`)** — Automatically detects new versions from GitHub Releases/manifest when opened in the foreground, displays a **"New Version Available"** banner, downloads with live progress, and installs directly inside the app (`0%` background polling).
- **About & Share APK** (`AboutSheet` + `AppShareHelper`) — View installed app version & build number, check for updates manually, and share `MonoClock-v<version>.apk` directly via WhatsApp, Telegram, Gmail, Drive, or Quick Share using AndroidX `FileProvider`.

---

## Ultra-Low-Battery Architecture

1. **Pure `#000000` AMOLED Pixels** — Background pixels stay completely off on OLED/AMOLED displays.
2. **Adaptive Boundary-Aligned Tick Engine (`ClockTickScheduler`)** —
   - **Ultra Battery Saver ON (default):** Redraws strictly **once per minute** aligned to `:00` (`0.0%` CPU between minute boundaries).
   - **Seconds Mode:** Redraws at **1Hz** when idle.
   - **Foreground Preview Only:** Smooth orbital motion (`~30fps`) runs solely while browsing/previewing inside the app and stops immediately when backgrounded or locked.
3. **Zero Idle Polling** — Battery % updates solely via sticky `ACTION_BATTERY_CHANGED`; wallpaper & screensaver engines unregister all timers when `isVisible == false`.
4. **OLED Burn-In Protection & Night Dimming** — Deterministic minute-by-minute pixel shift plus adjustable screensaver brightness (`12%–100%`) and AOD Auto-Off timer (`5m / 15m / 30m / Always`).

---

## Project Structure

```text
app/src/main/java/com/monoclock/screensaver/
├── MainActivity.kt                        # Navigation, splash, sheets, permission & lifecycle sync
├── data/
│   ├── ClockFaceSpec.kt                   # Catalog of 64 clock faces & accent palette
│   └── ClockPreferences.kt                # SharedPreferences StateFlow + cross-service broadcast sync
├── engine/
│   ├── ClockTickScheduler.kt              # Boundary-aligned 1m / 1Hz / foreground-smooth dispatcher
│   ├── ClockRenderState.kt                # Time, lunar/orbital math, battery & burn-in shift state
│   ├── ShakeMotionController.kt           # Accelerometer shake detection & elastic edge-bounce physics
│   ├── ClockCanvasPrimitives.kt           # Pre-allocated Paint/Path helpers & 5x7 dot-matrix glyphs
│   ├── ClockFaceRenderer.kt               # Shared AMOLED Canvas entry point
│   ├── CosmosPlanetaryRenderers.kt        # Saturn, Event Horizon, Binary Pulsar, Comet, Galaxy, Moons, Lunar, Astrolabe
│   ├── CosmosPlanetaryRenderers2.kt       # Solar Spiral (8 planets) & 10 planetary/cosmic faces
│   ├── BalHanumanRenderer.kt              # Bal Hanuman & Sun custom vector renderer
│   ├── DotAndDigitalRenderers.kt          # Dot-matrix, retro LED & digital faces
│   ├── AnalogRenderers.kt                 # Analog dials & dual-timezone faces
│   └── TypographyAndCosmicRenderers.kt    # Editorial typography, quotes, orbital & eclipse faces
├── service/
│   ├── AodTriggerService.kt               # Zero-CPU ACTION_SCREEN_OFF AOD listener service
│   ├── StandbyDreamService.kt             # Android System Screen Saver (DreamService)
│   ├── ClockLiveWallpaperService.kt       # Android Live Wallpaper Service
│   ├── StandbyClockActivity.kt            # Full-screen StandBy & AOD display activity
│   ├── LiveClockView.kt                   # Shared low-power View
│   ├── SystemApplyHelper.kt               # One-tap apply & permission checks
│   └── AppShareHelper.kt                  # Installed APK FileProvider exporter & version reader
└── ui/
    ├── SplashIntroScreen.kt               # 2.5s animated launch intro
    ├── ClockGalleryScreen.kt              # Category chips, hero card & 2-column live gallery
    ├── ClockPreviewDetailScreen.kt        # Full-screen main-screen preview & quick controls
    ├── SettingsAndApplySheets.kt          # Power/AOD settings & Apply target selector sheets
    └── AboutSheet.kt                      # About MonoClock & Share APK sheet
```

---

## Build & Install

### Requirements
- JDK 17+ (built with Temurin JDK 21)
- Android SDK Platform 35 (`minSdk 26`, `targetSdk 35`)

### Build Signed Release APK
```bash
./gradlew assembleRelease
```
Output APK: `app/build/outputs/apk/release/app-release.apk`

### Install via ADB
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```
