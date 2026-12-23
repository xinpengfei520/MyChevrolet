# MyChevrolet

**Custom CarPlay-style Android Automotive launcher and reversible ADB diagnostics toolkit built and real-car verified for the 2024 Chevrolet Monza dual-screen head unit.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-v1.0.2-blue.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2)
[![Platform](https://img.shields.io/badge/Platform-Android%20Automotive%2010%2B-3DDC84.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Gradle](https://img.shields.io/badge/Gradle-9.6.0-02303A.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.0.2-success.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MyChevrolet.svg)](https://github.com/xinpengfei520/MyChevrolet/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MyChevrolet/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MyChevrolet architecture diagram" width="100%" />
</p>

<p align="center">
  <sub>Layered architecture of MyChevrolet: CarPlay-inspired cockpit UI, dual-channel media control, 78dp floating Back overlay, 3 GB RAM icon cache, on-device VHAL probe, and reversible Monza ADB toolkit.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.2-success?style=for-the-badge" alt="Download MyChevrolet v1.0.2" />
  </a>
</p>

---

## Table of contents

- [Why this project](#why-this-project)
- [Features](#features)
- [Screenshots](#screenshots)
- [Architecture](#architecture)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Usage](#usage)
- [Project structure](#project-structure)
- [Compatibility and known limitations](#compatibility-and-known-limitations)
- [FAQ](#faq)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Author](#author)
- [License](#license)
- [Acknowledgements](#acknowledgements)
- [Star History](#star-history)

## Why this project

The 2024 Chevrolet Monza ships with dual 10.25-inch widescreen displays powered by a 64-bit Android 10 Automotive head unit (`eemc21ap1_64_car`, MediaTek octa-core, 3.0 GB RAM, `1920 × 720 @ 160 dpi`). Because the stock system already consumes roughly 2.2 GB of RAM at idle, pins a `164 px` 5-icon vertical OEM dock along the left edge (`1756 × 660 dp` usable viewport), and omits a system Back button on many third-party screens, generic Android phone launchers suffer from tiny UI elements, edge clipping, high memory usage, and awkward navigation.

**MyChevrolet** is built and real-car calibrated specifically for the 2024 Monza hardware. It pairs a zero-bitmap-background CarPlay-style dual-pane cockpit with dual-channel music controls, customizable Navigation/CarPlay hero tiles, a global draggable floating Back button, an on-device diagnostics probe, and 100% reversible user-space ADB scripts that never touch `/system`.

## Features

- ✅ **Real-car calibrated CarPlay dual-pane cockpit** — Left column combines a single-row date & large clock, dual-channel **Now Playing media control card** (live title/artist/cover via `MediaSessionManager` with zero-permission `AudioManager` media-key fallback), **dual hero shortcut tiles** (Amap Navigation & Apple CarPlay / Phone, long-press to customize), and a chunky `10–255` brightness slider. Right column presents a clean **`4×2` large-icon paginated app deck** with a centered bottom pill indicator (`values-h600dp` responsive sizing for `160 dpi`).
- ✅ **Global draggable floating Back button** — Built-in `78dp` golden-ringed side Back dot (`FloatingBackAccessibilityService` via `TYPE_ACCESSIBILITY_OVERLAY`) that snaps to screen edges, remembers its position, and sends `GLOBAL_ACTION_BACK` from any third-party app without breaking the stock OEM `AppWatcherService`.
- ✅ **Engineered for 3.0 GB RAM** — Zero large background bitmaps (pure XML dark cockpit gradients and glass cards), bounded `144×144 px` / `4 MB` LRU icon cache (`AppIconCache`) with automatic `onTrimMemory` / `onLowMemory` eviction, and cover art downsampling (`<= 160 px`).
- ✅ **Exact OEM left dock adaptation** — Calibrated to the real Monza `164 px` left dock and `60 px` top status bar via `WindowInsets`, plus a live-adjustable extra left safe-area slider (`0–160 dp`).
- ✅ **Built-in on-device diagnostics & 4-language UI** — `DiagnosticsActivity` provides instant in-app switching across `English`, `简体中文`, `日本語`, and `한국어`, scans displays, real `WindowInsets`, RAM / app PSS, VHAL & reverse broadcast channels, and OEM packages, and exports `monza_probe_report.txt` in one tap.
- ✅ **Reversible ADB probe & bloat-freeze toolkit** — Read-only probe ([monza_adb_probe.sh](scripts/monza_adb_probe.sh)) and safe tuning helper ([monza_adb_tune.sh](scripts/monza_adb_tune.sh)) with automatic OEM `HOME` backup/rollback, safe Accessibility & MediaListener append, protected core package allowlist, and one-click `freeze-bloat` / `unfreeze-bloat` for 4 verified preinstalled media apps (~58 MB RAM saved).

## Screenshots

Captured on a **real 2024 Chevrolet Monza (`1920 × 720 @ 160 dpi`)** and an AAOS emulator matching the same `1920 × 720 @ 160 dpi` (`3 GB RAM`) cockpit profile:

| CarPlay Dual-Pane Cockpit & Floating Back Dot (English) | Real 2024 Monza Head Unit Live Capture (`160 dpi` + OEM Dock) |
| :---: | :---: |
| ![Cockpit Dashboard](docs/images/screenshot_dashboard.webp) | ![Real 2024 Monza Live Capture](docs/images/screenshot_real_monza.webp) |
| **On-Device VHAL Probe & Dual-Screen Settings** | **Custom Adaptive App Icon in AAOS Drawer** |
| ![Diagnostics & Settings](docs/images/screenshot_diagnostics.webp) | ![Custom App Icon](docs/images/screenshot_app_drawer.webp) |

<details>
<summary><b>Preview other built-in app languages (简体中文 · 日本語 · 한국어)</b></summary>

| 简体中文 | 日本語 | 한국어 |
| :---: | :---: | :---: |
| ![Chinese UI](docs/images/screenshot_dashboard_zh.webp) | ![Japanese UI](docs/images/screenshot_dashboard_ja.webp) | ![Korean UI](docs/images/screenshot_dashboard_ko.webp) |

</details>

## Architecture

```mermaid
graph TB
    UI[Cockpit UI Layer<br/>MainActivity · AppPageAdapter · DiagnosticsActivity]
    MEDIA[Media & Global Services<br/>MediaCockpitController · CockpitMediaListenerService · FloatingBackAccessibilityService]
    STATE[State, Cache & Prefs<br/>AppListViewModel · AppPaginationHelper · CockpitShortcutResolver · AppIconCache · LauncherPrefs]
    DIAG[Vehicle Probe & Utilities<br/>CarVehicleController · MonzaDiagnosticsCollector · BrightnessHelper · LocaleHelper]
    SYS[2024 Monza AAOS & ADB Toolkit<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow & Intents| STATE
    UI -->|Media Controls & Back Dot| MEDIA
    UI -->|Probe & Brightness| DIAG
    STATE -->|PackageManager & SharedPrefs| SYS
    MEDIA -->|MediaSession & Accessibility| SYS
    DIAG -->|android.car & System Services| SYS
```

- **Cockpit UI Layer** (`ui/`, `base/`): Extends `BaseBindingActivity<VB>` with strict `initView() → initObserver() → initData()` ordering, `values-h600dp/dimens.xml` real-car sizing, and transparent bars preserving `WindowInsets`.
- **Media & Global Services** (`media/`, `service/`): Dual-channel music control (`MediaSessionManager` with `AudioManager` media-key fallback) and edge-snapping `FloatingBackAccessibilityService`.
- **State, Cache & Prefs** (`vm/`, `data/`, `utils/`): Scans launchable apps on `Dispatchers.IO` under `Mutex.withLock`, downsamples icons into the `4 MB` LRU cache, smart-resolves Amap / CarPlay / music apps, and persists user preferences and in-app language.
- **Documentation**: See [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md), [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md), [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md), [docs/MONZA_2024_APPS_AND_TOOLS.md](docs/MONZA_2024_APPS_AND_TOOLS.md), and [AGENTS.md](AGENTS.md).

## Requirements

| Item | Requirement |
| --- | --- |
| Target vehicle head unit | 2024 Chevrolet Monza (`eemc21ap1_64_car`, Android 10 / API 29, ARM64, 3.0 GB RAM, `1920 × 720 @ 160 dpi`) |
| Android SDK compatibility | `minSdk = 28`, `compileSdk = 34`, `targetSdk = 33`, `useLibrary("android.car")` |
| Build toolchain | JDK 17, Gradle Wrapper `9.6.0`, Android Gradle Plugin `9.5.3`, Kotlin `2.2.10` |
| Host debugging tools | `adb` (`Android platform-tools`) for WiFi ADB installation, authorization, and probing |

## Installation

### Option 1: Install the prebuilt release

Download the latest release APK (**`v1.0.2`**, `versionCode = 3`) from
[GitHub Releases](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2) or use the direct download link:
[`automotive-release.apk`](https://github.com/xinpengfei520/MyChevrolet/releases/latest/download/automotive-release.apk).

Install over WiFi ADB:

```bash
adb install -r automotive-release.apk
```

### Option 2: Build from source

Ensure **JDK 17** and **Android SDK (Platform 34)** are configured (`JAVA_HOME` and `ANDROID_HOME` or `local.properties`):

```bash
git clone https://github.com/xinpengfei520/MyChevrolet.git
cd MyChevrolet

# Run local unit tests
./gradlew :automotive:testDebugUnitTest

# Build Debug APK -> automotive/build/outputs/apk/debug/automotive-debug.apk
./gradlew :automotive:assembleDebug

# Build Release APK -> automotive/build/outputs/apk/release/*.apk
./gradlew assembleRelease
```

## Quick start

Follow the full real-car walkthrough in [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) and [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md):

1. Open the head unit dialer, enter `*#111#*`, and press **Call** → tap **`WIFI ADB`** (the unit reboots once).
2. Re-enter `*#111#*` → **Native Settings** → enable **Developer Options** (tap Build Number 8×) → enable **Simulate secondary displays → 480P (secure)** so the RSA prompt can be triggered cleanly.
3. Connect your laptop and head unit to the same mobile hotspot, run `adb connect <HEAD_UNIT_IP>:5555`, and **two-finger pinch-zoom** the 480P overlay window on the head unit to surface the "Allow USB debugging?" dialog.
4. Install, safely grant permissions/services, and optionally freeze the 4 preinstalled media apps:

```bash
# 1. Install the freshly built APK
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 install

# 2. Safely grant brightness, overlay, floating Back Accessibility & MediaListener (appends without overwriting OEM services)
#    Note: do NOT run `am force-stop` after `grant`, or Android 10 will unregister the AccessibilityService
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 grant

# 3. Optional: one-click reversible freeze of 4 verified preinstalled media/karaoke apps (~58 MB RAM saved)
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 freeze-bloat

# 4. Collect read-only hardware, display, RAM, and VHAL diagnostics (saved to diagnostics_output/)
./scripts/monza_adb_probe.sh <HEAD_UNIT_IP>:5555
```

5. Once verified on screen, optionally set `MyChevrolet` as the default `HOME` launcher (your stock launcher is automatically backed up so you can revert in one command):

```bash
# Set as default HOME launcher
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 set-home

# Roll back to the factory launcher at any time
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 restore-home
```

## Usage

### Launcher interactions

- **Left cockpit column**:
  - **Single-row date & clock** at the top.
  - **CarPlay media card**: Shows active song title, artist, and album artwork when notification listener access is enabled; tap **Previous / Play-Pause / Next** to control Kuwo, Bluetooth music, or other players, or tap the card header to open your music app.
  - **Dual hero shortcut tiles**: Smart-matched to **Amap Auto** (Navigation) and **Apple CarPlay / HiCar / CarLife / Phone**; **long-press** either tile to bind any installed app.
  - **Chunky brightness slider**: Adjusts brightness across the Monza's native `10–255` range with large `-` / `+` buttons and draggable thumb (`WRITE_SETTINGS` with window-level fallback).
- **Right paginated app deck**: Swipe left/right across large **`4×2`** app pages with a centered gold capsule page indicator at the bottom (optional `5×2` mode). **Long-press** any app icon to open native App Info or hide it from the grid.
- **Global floating Back dot**: Drag to either side of the screen (position persists across reboots) and tap once to trigger system Back from any screen or third-party app.
- **Diagnostics & Settings (`DiagnosticsActivity`)**: Switch app language (`System` / `English` / `简体中文` / `日本語` / `한국어`), adjust left OEM dock safe padding (`0–160 dp`), toggle `4×2` / `5×2`, toggle the floating Back dot, grant live song title access, restore hidden apps, and copy or export `monza_probe_report.txt`.

### ADB toolkit reference

| Script / Subcommand | Description |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | Read-only collection of `getprop`, `wm size`/`density`, `dumpsys display`/windows, `meminfo`, `HOME` candidates, `car_service`, and exported app probe report into gitignored `diagnostics_output/`. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Installs the Debug/Release APK (`adb install -r -d`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | Grants `WRITE_SETTINGS` & `SYSTEM_ALERT_WINDOW`, safely appends `FloatingBackAccessibilityService` and `CockpitMediaListenerService` (preserving OEM `AppWatcherService`), and checks Car API permissions. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | Records current factory `HOME` activity and switches default launcher to `MyChevrolet`. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | Restores the backed-up factory `HOME` launcher. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze-bloat` | One-click reversible disable (`pm disable-user --user 0`) of 4 verified preinstalled media/karaoke apps: Kuwo (`cn.kuwo.kwmusiccar`), Youku (`com.youku.car`), Changba (`com.changba.sd`), and PureMic (`com.loostone.puremic`). Does not affect Bluetooth audio, FM radio, CarPlay, Amap, or reverse camera. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze-bloat` | One-click restore (`pm enable`) of all 4 preinstalled apps above. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | Reversible `pm disable-user --user 0 <pkg>` with built-in protection refusing core system/SystemUI/Car/Phone packages. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <pkg>` | Re-enables a previously disabled package (`pm enable <pkg>`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] status` | Prints active default `HOME`, disabled packages, free RAM, and `MyChevrolet` PSS memory usage. |

## Project structure

```text
MyChevrolet/
├── automotive/                                  # Single Android Automotive app module
│   ├── build.gradle.kts                         # SDK 28–33, Java 17, android.car, ViewBinding
│   ├── automotive.jks                           # Fixed signing keystore for in-place head unit updates
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # HOME launcher, distractionOptimized, Accessibility & MediaListener
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # Global Application & onTrimMemory icon eviction
│       │   │   ├── base/BaseBindingActivity.kt  # Reflective ViewBinding base & Insets setup
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController (VHAL + RVC broadcast)
│       │   │   ├── data/LauncherPrefs.kt        # Language, dock margin, grid cols, floating Back, custom tiles, hidden apps
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # Lightweight app metadata model
│       │   │   ├── ext/ViewExt.kt               # Visibility & throttled click extensions
│       │   │   ├── media/MediaCockpitController.kt # Dual-channel MediaSession + AudioManager media key controller
│       │   │   ├── service/                     # FloatingBackAccessibilityService, CockpitMediaListenerService
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LocaleHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper, CockpitShortcutResolver
│       │   └── res/                             # Zero-bitmap XML drawables, values-h600dp real-car dimens, 4-language strings
│       └── test/                                # JVM unit tests (GearMapperTest, AppPaginationHelperTest, CockpitShortcutResolverTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # Verified 2024 Monza real hardware, display & firmware profile
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # Step-by-step in-car installation, probing & bloat-freeze guide
│   ├── MONZA_2024_REAL_CAR_DEBUG_NOTES.md       # Real-car debugging notes, ADB unlock trick & DNS fix
│   ├── MONZA_2024_APPS_AND_TOOLS.md             # Verified landscape automotive apps & ADB tools download directory
│   └── images/                                  # Architecture diagram & refreshed 160 dpi cockpit screenshots
├── scripts/
│   ├── monza_adb_probe.sh                       # Read-only head unit diagnostic dumper
│   └── monza_adb_tune.sh                        # Reversible ADB install, grant, HOME switch & freeze-bloat script
├── .github/workflows/android.yml                # Tag-triggered (v*) Release APK GitHub Actions CI
├── AGENTS.md                                    # Single source of truth for AI coding agents
└── CLAUDE.md                                    # Imports @AGENTS.md
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| Android 10 (API 29) AAOS | Primary target (`eemc21ap1_64_car`, real-car verified at `1920 × 720 @ 160 dpi`); all API 30+/33+ calls are guarded for API 29. |
| 3.0 GB RAM constraint | Stock Monza firmware leaves ~800–1180 MB free. Keep launcher lightweight, avoid large bitmaps, and optionally run `freeze-bloat` (~58 MB saved). |
| Dual-screen cluster & VHAL | Real-car verified: the left instrument cluster runs on an independent MCU/RTOS domain (Android exposes only `Display#0`), and standard AAOS gear/speed VHAL properties are `Toy Vehicle` stubs while real MCU signals live under privileged `0x2870xxxx`. The home screen therefore focuses on Media + Navigation/CarPlay instead of mock gear/speed. |
| Mobile hotspot DNS lockup | On iPhone personal hotspots, Android 10 `dnsresolver` can trip over link-local IPv6 DNS (`fe80::...`) and cause `UnknownHostException` in third-party apps. Fix permanently with native Private DNS (`dns.alidns.com`); see [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md). |
| Signing keystore (`automotive/automotive.jks`) | Fixed signing key shared across debug/release builds so APKs can upgrade in place on the head unit—do not regenerate it. |
| ProGuard / R8 minification | Currently disabled (`isMinifyEnabled = false`). Enabling it later requires ViewBinding keep rules for `BaseBindingActivity` and `ViewBindingUtil`. |

## FAQ

<details>
<summary><b>How do I trigger the "Allow USB debugging?" dialog on a 2023–2025 Chevrolet Monza?</b></summary>

Dial `*#111#*` → tap **`WIFI ADB`** (wait for reboot) → dial `*#111#*` → **Native Settings** → enable Developer Options → turn on **Simulate secondary displays → 480P (secure)**. Connect to the same phone hotspot, run `adb connect <HEAD_UNIT_IP>:5555`, then **pinch-zoom the 480P overlay window** on the car screen to force SystemUI to display the RSA authorization prompt. Full walkthrough: [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md).
</details>

<details>
<summary><b>How do I revert to the original Chevrolet launcher or unfreeze preinstalled apps?</b></summary>

Run `./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 restore-home` to restore the factory `HOME` launcher, and `./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 unfreeze-bloat` to re-enable Kuwo, Youku, Changba, and PureMic immediately.
</details>

<details>
<summary><b>The left edge of the launcher overlaps with the factory 5-icon vertical dock. How do I fix it?</b></summary>

Open **Diagnostics & Settings** from the top-right button on the home screen and drag the **Left OEM Dock Safe Padding** slider (`0–160 dp`). The layout updates immediately and persists across reboots.
</details>

<details>
<summary><b>Why do third-party apps show "network error" when connected to an iPhone hotspot?</b></summary>

The Monza does not block Wi-Fi access for third-party apps—iPhone hotspots advertise an IPv6 link-local DNS (`fe80::...`) that breaks Android 10 `dnsresolver`. Enabling native Private DNS resolves it cleanly on both 4G and Wi-Fi hotspots:

```bash
adb -s <HEAD_UNIT_IP>:5555 shell settings put global private_dns_mode hostname
adb -s <HEAD_UNIT_IP>:5555 shell settings put global private_dns_specifier dns.alidns.com
```
</details>

## Roadmap

- [x] Real-car calibration for 2024 Monza (`1920 × 720 @ 160 dpi`, `164 px` left OEM dock, `60 px` status bar, `values-h600dp` large-touch sizing)
- [x] CarPlay-style dual-pane cockpit with dual-channel media control card (`MediaSessionManager` + `AudioManager` fallback), customizable Amap/CarPlay hero tiles, chunky `10–255` brightness slider, and `4×2` / `5×2` paginated app deck
- [x] Built-in `78dp` global draggable floating Back button (`FloatingBackAccessibilityService`) safely coexisting with stock `AppWatcherService`
- [x] 3.0 GB RAM optimization (zero-bitmap XML UI + `4 MB` LRU icon cache + verified 4-app `freeze-bloat` / `unfreeze-bloat` preset)
- [x] Full 4-language in-app switcher (`English`, `简体中文`, `日本語`, `한국어`), `distractionOptimized` driving support, custom cockpit icon, and `DiagnosticsActivity` probe
- [x] Real-car debugging playbook, iPhone hotspot DNS fix, and verified automotive apps download directory
- [ ] Optional drag-to-reorder app deck and custom wallpaper accent themes within the 3.0 GB RAM budget
- [ ] Automatic day/night cockpit palette switching synchronized with head unit brightness or sunset schedule

## Contributing

Contributions are welcome. Please read [AGENTS.md](AGENTS.md) for project conventions and hardware constraints before making changes:

1. Fork the repository.
2. Create a branch: `git checkout -b feat/my-feature`.
3. Run `./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug` with JDK 17.
4. Commit with [Conventional Commits](https://www.conventionalcommits.org/) and never commit vehicle photos or diagnostic dumps containing VIN/serial data (`images/` and `diagnostics_output/` are gitignored).
5. Open a pull request describing what you changed and tested.

## Author

**Xin Vance** ([@xinpengfei520](https://github.com/xinpengfei520))

## License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for full details.

```text
MIT License
Copyright (c) 2024-2026 Xin Vance
```

## Acknowledgements

- [android/car-samples](https://github.com/android/car-samples) — Android Automotive OS Car API reference
- [BRV](https://github.com/liangjingkanji/BRV) & [XWidget](https://gitee.com/pichs/xwidget) — Android UI helper libraries
- [Apple CarPlay](https://developer.apple.com/carplay/) — Cockpit ergonomics and dashboard inspiration

---

If this project helps you, please consider giving it a ⭐.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MyChevrolet&type=Date)](https://star-history.com/#xinpengfei520/MyChevrolet&Date)
