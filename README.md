# MyChevrolet

**Custom CarPlay-style Android Automotive launcher and reversible ADB diagnostics toolkit built for the 2024 Chevrolet Monza dual-screen head unit.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-v1.0.1-blue.svg)](https://github.com/xinpengfei520/MyChevrolet/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%20Automotive%2010%2B-3DDC84.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.8.0-7F52FF.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![Gradle](https://img.shields.io/badge/Gradle-8.0-02303A.svg)](https://github.com/xinpengfei520/MyChevrolet)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Download](https://img.shields.io/badge/Download-v1.0.1-success.svg)](https://github.com/xinpengfei520/MyChevrolet/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/MyChevrolet.svg?style=social)](https://github.com/xinpengfei520/MyChevrolet/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/MyChevrolet.svg)](https://github.com/xinpengfei520/MyChevrolet/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](https://github.com/xinpengfei520/MyChevrolet/pulls)

<p align="center">
  <img src="docs/images/architecture.webp" alt="MyChevrolet architecture diagram" width="100%" />
</p>

<p align="center">
  <sub>Layered architecture of MyChevrolet: CarPlay-inspired cockpit UI, 3 GB RAM icon cache, defensive Android Car API / VHAL telemetry probe, and reversible Monza ADB toolkit.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.1-success?style=for-the-badge" alt="Download MyChevrolet" />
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

The 2024 Chevrolet Monza ships with dual 10.25-inch widescreen displays powered by a 64-bit Android 10 Automotive head unit (`eemc21ap1_64_car`, MediaTek octa-core, 3.0 GB RAM). Because the stock system already consumes roughly 2.2 GB of RAM at idle and pins a 5-icon vertical OEM dock along the left edge of the center screen, generic Android phone launchers suffer from clipping, excessive memory usage, and crashes when querying automotive APIs.

**MyChevrolet** is engineered specifically around those real hardware constraints. It provides a lightweight, zero-bitmap-background CarPlay-style dual-pane home screen, defensive `android.car` telemetry with an on-device VHAL/display probe, and reversible user-space ADB scripts that never touch `/system`.

## Features

- ✅ **CarPlay-style dual-pane widescreen cockpit** — Left dashboard column for clock, live gear & speed card, 3 GB RAM monitor, 10–255 brightness slider, and 4 quick-launch slots; right column for a horizontally paginated app deck (`4×2` or `5×2`).
- ✅ **Engineered for 3.0 GB RAM** — Zero large background bitmaps (pure XML dark cockpit gradients and glass cards) plus a bounded `96×96 px` / `4 MB` LRU icon cache (`AppIconCache`) that automatically trims on `onTrimMemory` / `onLowMemory`.
- ✅ **Persistent OEM left dock adaptation** — Listens to Android `WindowInsets` and adds a live-adjustable extra left safe-area slider (`0–160 dp`) so content never collides with the Monza's factory 5-icon vertical sidebar.
- ✅ **Defensive Android Car API & gear HUD** — Wraps `CarPropertyManager` (`CURRENT_GEAR`, `PERF_VEHICLE_SPEED`) with full null/permission isolation, race-free gear shift HUD overlay, and tap-to-demo `P/R/N/D` simulation.
- ✅ **Built-in on-device diagnostics probe** — `DiagnosticsActivity` scans all `DisplayManager` screens, real `WindowInsets`, live RAM / app PSS, full VHAL & vendor property lists, and OEM package names, with one-tap copy and export to `monza_probe_report.txt`.
- ✅ **4-language in-app UI & custom cockpit icon** — Native Android string localization matching the four README languages (`English`, `简体中文`, `日本語`, `한국어`), `distractionOptimized` driving-safe launcher support, and a custom dark-cockpit adaptive icon.
- ✅ **Reversible ADB probe & tuning scripts** — Read-only hardware probe ([monza_adb_probe.sh](scripts/monza_adb_probe.sh)) and safe tuning helper ([monza_adb_tune.sh](scripts/monza_adb_tune.sh)) with automatic OEM `HOME` backup/rollback and a protected core system package blocklist.

## Screenshots

Captured on an Android Automotive OS emulator configured to match the 2024 Chevrolet Monza's `1920 × 720` (`213 dpi`, `3 GB RAM`) widescreen cockpit profile:

| CarPlay Dual-Pane Cockpit (English) | Live Driving Mode & Gear HUD (`D · 59 km/h`) |
| :---: | :---: |
| ![Cockpit Dashboard](docs/images/screenshot_dashboard.webp) | ![Driving Gear HUD](docs/images/screenshot_gear_hud.webp) |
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
    STATE[State, Cache & Prefs<br/>AppListViewModel · AppPaginationHelper · AppIconCache · LauncherPrefs]
    CAR[Vehicle & Diagnostics<br/>CarVehicleController · GearMapper · MonzaDiagnosticsCollector · BrightnessHelper]
    SYS[2024 Monza AAOS & ADB Toolkit<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow & Intents| STATE
    UI -->|Telemetry & Probe| CAR
    STATE -->|PackageManager & SharedPrefs| SYS
    CAR -->|android.car & System Services| SYS
```

- **Cockpit UI Layer** (`ui/`, `base/`): Extends `BaseBindingActivity<VB>` with strict `initView() → initObserver() → initData()` lifecycle ordering and transparent edge-to-edge bars preserving `WindowInsets`.
- **State, Cache & Prefs** (`vm/`, `data/`, `utils/`): Scans launchable apps on `Dispatchers.IO` under `Mutex.withLock`, downsamples icons into the bounded `4 MB` LRU cache, and persists dock margin, grid columns, pinned slots, and hidden packages.
- **Vehicle & Diagnostics** (`car/`, `diagnostics/`): Safely subscribes to standard `VehiclePropertyIds` while exposing full `CarPropertyManager.getPropertyList()` enumeration (standard + vendor `0x20000000` properties) for stage-by-stage vehicle integration.
- **Documentation**: See [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md), [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md), and [AGENTS.md](AGENTS.md).

## Requirements

| Item | Requirement |
| --- | --- |
| Target vehicle head unit | 2024 Chevrolet Monza (`eemc21ap1_64_car`, Android 10 / API 29, ARM64, 3.0 GB RAM) |
| Android SDK compatibility | `minSdk = 28`, `compileSdk = 33`, `targetSdk = 33`, `useLibrary("android.car")` |
| Build toolchain | JDK 17, Gradle Wrapper `8.0`, Android Gradle Plugin `8.0.2`, Kotlin `1.8.0` |
| Host debugging tools | `adb` (`Android platform-tools`) for WiFi ADB / USB ADB installation and probing |

## Installation

### Option 1: Install the prebuilt release

Download the latest release APK from
[GitHub Releases](https://github.com/xinpengfei520/MyChevrolet/releases/latest) (note: prebuilt tags reflect their release snapshot; build from source below to test the newest Phase 1 dual-screen launcher and diagnostics suite).

Install over WiFi ADB or USB ADB:

```bash
adb install -r automotive-release.apk
```

### Option 2: Build from source

Ensure **JDK 17** and **Android SDK (Platform 33)** are configured (`JAVA_HOME` and `ANDROID_HOME` or `local.properties`):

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

Follow the full in-car walkthrough in [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md):

1. Open the head unit dialer, enter `*#111#*`, and press **Call** to open the Monza engineering menu.
2. Connect your laptop and head unit to the same mobile hotspot and enable **`WIFI ADB`** (or switch **`ADB模式切换`** for USB ADB).
3. Install, grant safe brightness permissions, and run the read-only probe from your host machine:

```bash
# 1. Install the freshly built APK
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 install

# 2. Grant WRITE_SETTINGS and check Car API permissions
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 grant

# 3. Collect read-only hardware, display, RAM, and VHAL diagnostics (saved to diagnostics_output/)
./scripts/monza_adb_probe.sh <HEAD_UNIT_IP>:5555
```

4. Once verified on screen, optionally set `MyChevrolet` as the default `HOME` launcher (your stock launcher is automatically backed up so you can revert in one command):

```bash
# Set as default HOME launcher
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 set-home

# Roll back to the factory launcher at any time
./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 restore-home
```

## Usage

### Launcher interactions

- **Left dashboard**: View time/date, live gear and speed telemetry, and available RAM. Tap the **Gear card** to cycle demo gear shift HUD overlays (`P → R → N → D`); tap the **telemetry/RAM panel** or top-right **Diagnostics & Settings** button to open `DiagnosticsActivity`.
- **Brightness slider**: Adjusts brightness across the Monza's native `10–255` range (writes system brightness once `WRITE_SETTINGS` is granted, with instant window-level fallback).
- **Paginated app deck**: Swipe left/right or tap **Previous / Next** buttons for safer operation on bumpy roads. **Long-press** any app icon to pin/unpin it in the left 4-slot quick dock, open native App Info, or hide it from the grid.
- **Diagnostics & Settings (`DiagnosticsActivity`)**: Fine-tune left OEM dock safe padding (`0–160 dp`), switch between `4×2` and `5×2` grids, restore hidden apps, inspect live VHAL/Display/RAM probe output, or export `monza_probe_report.txt`.

### ADB toolkit reference

| Script / Subcommand | Description |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | Read-only collection of `getprop`, `wm size`/`density`, `dumpsys display`/windows, `meminfo`, `HOME` candidates, `car_service`, and exported app probe report into gitignored `diagnostics_output/`. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Installs the Debug/Release APK (`adb install -r -d`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | Grants `WRITE_SETTINGS` via `appops` and checks runtime Car API permission availability. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | Records current factory `HOME` activity and switches default launcher to `MyChevrolet`. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | Restores the backed-up factory `HOME` launcher. |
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
│       │   ├── AndroidManifest.xml              # HOME launcher intent-filter, Car & queries declarations
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # Global Application & onTrimMemory icon eviction
│       │   │   ├── base/BaseBindingActivity.kt  # Reflective ViewBinding base & Insets setup
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # Dock margin, grid columns, pinned/hidden prefs
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # Lightweight app metadata model
│       │   │   ├── ext/ViewExt.kt               # Visibility & throttled click extensions
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper
│       │   └── res/                             # Zero-bitmap XML cockpit drawables & landscape layouts
│       └── test/                                # JVM unit tests (GearMapperTest, AppPaginationHelperTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # Sanitized 2024 Monza real hardware & firmware profile
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # Step-by-step in-car installation & probing guide
│   └── images/architecture.webp                 # Top-level architecture visual
├── scripts/
│   ├── monza_adb_probe.sh                       # Read-only head unit diagnostic dumper
│   └── monza_adb_tune.sh                        # Reversible ADB install, HOME switch, and tuning script
├── .github/workflows/android.yml                # Tag-triggered (v*) Release APK GitHub Actions CI
├── AGENTS.md                                    # Single source of truth for AI coding agents
└── CLAUDE.md                                    # Imports @AGENTS.md
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| Android 10 (API 29) AAOS | Primary target (`eemc21ap1_64_car`); all API 30+/33+ calls are guarded for API 29 compatibility. |
| 3.0 GB RAM constraint | Stock Monza firmware leaves ~800 MB free. Keep launcher lightweight and avoid heavy resident widgets or bitmaps. |
| Vehicle telemetry (`CAR_POWERTRAIN` / `CAR_SPEED`) | On some AAOS builds these permissions are `signature\|privileged`, or OEMs route gear/door/HVAC signals over proprietary MCU services. Run `DiagnosticsActivity` and `monza_adb_probe.sh` on-device to verify available channels. |
| OEM sideloading & 4G network policies | Factory telematics 4G SIM whitelists and firmware-level sideload blocks are enforced by the OEM/carrier. For heavy online media or navigation, pair this launcher with the Monza's built-in Apple CarPlay, Baidu CarLife, or Huawei HiCar. |
| Signing keystore (`automotive/automotive.jks`) | Fixed signing key shared across debug/release builds so APKs can upgrade in place on the head unit—do not regenerate it. |
| ProGuard / R8 minification | Currently disabled (`isMinifyEnabled = false`). Enabling it later requires ViewBinding keep rules for `BaseBindingActivity` and `ViewBindingUtil`. |

## FAQ

<details>
<summary><b>How do I open the engineering menu on a 2024 Chevrolet Monza?</b></summary>

Open the factory phone dialer on the head unit, dial `*#111#*`, and press the call button. From there you can toggle `WIFI ADB`, `ADB模式切换`, native Android Settings, and Factory Settings.
</details>

<details>
<summary><b>How do I revert to the original Chevrolet launcher if something looks off?</b></summary>

Run `./scripts/monza_adb_tune.sh -s <HEAD_UNIT_IP>:5555 restore-home` to immediately restore the backed-up factory `HOME` activity. You can also open **Diagnostics & Settings → Open System Default Launcher Settings (HOME)** directly on the head unit.
</details>

<details>
<summary><b>The left edge of the launcher overlaps with the factory 5-icon vertical dock. How do I fix it?</b></summary>

Open **Diagnostics & Settings** from the top-right button on the home screen and drag the **Left OEM Dock Safe Padding** slider (`0–160 dp`). The layout updates immediately and persists across reboots.
</details>

<details>
<summary><b>Why does the gear or speed indicator show "--" when running on a standard Android emulator?</b></summary>

Standard non-Automotive emulators do not expose `android.car` `CarService` or VHAL properties. `CarVehicleController` safely isolates the error instead of crashing—tap the **Gear card** on the left dashboard to preview the `P / R / N / D` shift HUD overlay.
</details>

## Roadmap

- [x] Dual-pane CarPlay-style landscape launcher with paginated app deck (`4×2` / `5×2`), pinned quick slots, and hide/restore support
- [x] 3.0 GB RAM optimization (zero-bitmap XML cockpit UI + bounded `4 MB` LRU icon cache)
- [x] Defensive `CarPropertyManager` telemetry wrapper, brightness slider (`10–255`), and on-device `DiagnosticsActivity` VHAL/display probe
- [x] Full 4-language in-app localization (`English`, `简体中文`, `日本語`, `한국어`), `distractionOptimized` driving support, and custom adaptive cockpit icon
- [x] Reversible ADB probe and tuning scripts (`monza_adb_probe.sh` / `monza_adb_tune.sh`)
- [ ] Real-vehicle calibration of exact screen resolution, DPI, and OEM left dock width from `monza_adb_probe.sh` output
- [ ] Second-stage vehicle signal binding (door, HVAC, seat heating, lighting) based on verified VHAL / OEM MCU probe results
- [ ] Optional media playback control card (`MediaSessionManager`) and verified safe RAM optimization presets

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
