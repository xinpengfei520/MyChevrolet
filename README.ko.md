# MyChevrolet

**2024년형 Chevrolet Monza 듀얼 스크린 헤드유닛을 위해 설계된 CarPlay 스타일 Android Automotive 커스텀 런처 및 안전·가역 ADB 진단/튜닝 도구 모음.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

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
  <img src="docs/images/architecture.webp" alt="MyChevrolet 아키텍처 다이어그램" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet 계층 아키텍처: CarPlay 스타일 콕핏 UI, 3 GB RAM 제한 아이콘 캐시, 방어적 Android Car API / VHAL 텔레메트리 프로브, 가역적 Monza ADB 툴킷.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.1-success?style=for-the-badge" alt="MyChevrolet 다운로드" />
  </a>
</p>

---

## 목차

- [이 프로젝트 소개](#이-프로젝트-소개)
- [기능](#기능)
- [스크린샷](#스크린샷)
- [아키텍처](#아키텍처)
- [요구 사항](#요구-사항)
- [설치](#설치)
- [빠른 시작](#빠른-시작)
- [사용 방법](#사용-방법)
- [프로젝트 구조](#프로젝트-구조)
- [호환성 및 알려진 제한](#호환성-및-알려진-제한)
- [FAQ](#faq)
- [로드맵](#로드맵)
- [기여하기](#기여하기)
- [작성자](#작성자)
- [라이선스](#라이선스)
- [감사의 글](#감사의-글)
- [Star History](#star-history)

## 이 프로젝트 소개

2024년형 Chevrolet Monza는 64비트 Android 10 Automotive 헤드유닛(`eemc21ap1_64_car`, MediaTek 옥타코어, 3.0 GB RAM)으로 구동되는 10.25인치 듀얼 와이드스크린을 탑재하고 있습니다. 순정 시스템만으로도 대기 상태에서 약 2.2 GB RAM을 점유하고(가용 메모리 약 800 MB), 센터 디스플레이 왼쪽 가장자리에 5개 아이콘의 순정 세로 독(Dock)이 항상 고정되어 있기 때문에 일반 스마트폰용 런처는 화면 겹침, 메모리 부족, 차량 API 호출 시 크래시가 발생하기 쉽습니다.

**MyChevrolet**는 이러한 실제 차량 하드웨어 제약에 맞춰 설계되었습니다. 비트맵 배경이 없는 초경량 CarPlay 스타일 2분할 홈 화면, 권한·예외 격리가 완비된 `android.car` 텔레메트리 및 내장 VHAL/디스플레이 진단 프로브, 그리고 `/system` 파티션을 건드리지 않는 가역적 ADB 스크립트를 제공합니다.

## 기능

- ✅ **CarPlay 스타일 2분할 와이드 콕핏** — 좌측 대시보드에 시계/날짜, 실시간 기어·속도 카드, 3 GB RAM 모니터, 10–255 밝기 슬라이더, 4개 빠른 실행 고정 슬롯을 배치하고 우측은 가로 페이징 앱 그리드(`4×2` / `5×2`)를 제공합니다.
- ✅ **3.0 GB RAM 환경 최적화** — 대용량 배경 비트맵을 제거(순수 XML 다크 콕핏 그라데이션 및 글래스 카드)하고, `onTrimMemory` / `onLowMemory` 시 자동 회수되는 `96×96 px` / `4 MB` 한도 LRU 아이콘 캐시(`AppIconCache`)를 사용합니다.
- ✅ **순정 좌측 고정 독 안전 영역 대응** — Android `WindowInsets`를 자동 반영하는 동시에 실시간 조절 및 영구 저장이 가능한 좌측 추가 여백 슬라이더(`0–160 dp`)를 제공해 순정 5아이콘 독과의 충돌을 방지합니다.
- ✅ **방어적 Android Car API 및 기어 HUD** — `CarPropertyManager`(`CURRENT_GEAR`, `PERF_VEHICLE_SPEED`)를 null 및 `SecurityException`으로부터 안전하게 격리하며, 연속 변속 시 경합을 막는 중앙 기어 HUD와 탭으로 순환하는 `P/R/N/D` 데모 기능을 지원합니다.
- ✅ **내장 실차 진단 프로브** — `DiagnosticsActivity`가 모든 `DisplayManager` 디스플레이, 실측 `WindowInsets`, 실시간 RAM/앱 PSS, 전체 VHAL·벤더(Vendor) 속성 목록, 순정 차량 관련 패키지를 스캔하고 복사 및 `monza_probe_report.txt` 내보내기를 지원합니다.
- ✅ **4개 언어 앱 내 현지화 및 전용 콕핏 아이콘** — README와 동일한 `English`·`简体中文`·`日本語`·`한국어` 4개 언어 UI 리소스, 주행 중 표시를 보장하는 `distractionOptimized` 설정, 전용 다크 콕핏 Adaptive Icon을 제공합니다.
- ✅ **가역적 ADB 진단 및 튜닝 스크립트** — 읽기 전용 진단 스크립트([monza_adb_probe.sh](scripts/monza_adb_probe.sh))와 순정 `HOME` 자동 백업/복원 및 핵심 시스템 패키지 보호 목록이 내장된 튜닝 스크립트([monza_adb_tune.sh](scripts/monza_adb_tune.sh))를 제공합니다.

## 스크린샷

2024년형 Chevrolet Monza 화면 비율(`1920 × 720`, `213 dpi`, `3 GB RAM`)에 맞춰 구성한 Android Automotive OS 에뮬레이터 실행 화면입니다:

| CarPlay 스타일 2분할 콕핏 (한국어) | 주행 중 실시간 기어 HUD (`D · 59 km/h`) |
| :---: | :---: |
| ![한국어 콕핏 화면](docs/images/screenshot_dashboard_ko.webp) | ![주행 기어 HUD](docs/images/screenshot_gear_hud.webp) |
| **내장 VHAL 프로브 및 듀얼 스크린 설정** | **AAOS 앱 서랍의 커스텀 전용 아이콘** |
| ![실차 진단 및 설정 화면](docs/images/screenshot_diagnostics.webp) | ![커스텀 앱 아이콘](docs/images/screenshot_app_drawer.webp) |

<details>
<summary><b>기타 내장 다국어 UI 미리보기 (English · 简体中文 · 日本語)</b></summary>

| English | 简体中文 | 日本語 |
| :---: | :---: | :---: |
| ![English UI](docs/images/screenshot_dashboard.webp) | ![중국어 UI](docs/images/screenshot_dashboard_zh.webp) | ![일본어 UI](docs/images/screenshot_dashboard_ja.webp) |

</details>

## 아키텍처

```mermaid
graph TB
    UI[콕핏 UI 계층<br/>MainActivity · AppPageAdapter · DiagnosticsActivity]
    STATE[상태·캐시·설정 계층<br/>AppListViewModel · AppPaginationHelper · AppIconCache · LauncherPrefs]
    CAR[차량 텔레메트리 및 프로브 계층<br/>CarVehicleController · GearMapper · MonzaDiagnosticsCollector · BrightnessHelper]
    SYS[2024 Monza AAOS 및 ADB 툴킷<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow / Intent| STATE
    UI -->|텔레메트리 및 프로브| CAR
    STATE -->|PackageManager / SharedPrefs| SYS
    CAR -->|android.car / System Services| SYS
```

- **콕핏 UI 계층**(`ui/`, `base/`): `BaseBindingActivity<VB>`를 상속하며 `initView() → initObserver() → initData()` 생명주기 순서를 보장하고, 투명 시스템 바와 `WindowInsets` 콜백을 유지합니다.
- **상태·캐시·설정 계층**(`vm/`, `data/`, `utils/`): `Dispatchers.IO`에서 `Mutex.withLock`으로 런처 앱을 스캔해 `4 MB` LRU 캐시에 축소 아이콘을 저장하고, 독 여백·열 수·고정/숨김 앱 설정을 영구 저장합니다.
- **차량 텔레메트리 및 프로브 계층**(`car/`, `diagnostics/`): 표준 `VehiclePropertyIds`를 안전하게 구독하고, `CarPropertyManager.getPropertyList()`로 표준 및 Vendor(`0x20000000`) 속성을 전수 열거합니다.
- **추가 문서**: [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md), [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md), [AGENTS.md](AGENTS.md)를 참고하세요.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| 대상 차량 헤드유닛 | 2024년형 Chevrolet Monza (`eemc21ap1_64_car`, Android 10 / API 29, ARM64, 3.0 GB RAM) |
| Android SDK 호환성 | `minSdk = 28`, `compileSdk = 33`, `targetSdk = 33`, `useLibrary("android.car")` |
| 빌드 툴체인 | JDK 17, Gradle Wrapper `8.0`, Android Gradle Plugin `8.0.2`, Kotlin `1.8.0` |
| 호스트 디버깅 도구 | WiFi ADB / USB ADB 설치 및 진단용 `adb` (`Android platform-tools`) |

## 설치

### 방법 1: 빌드된 버전 설치

[GitHub Releases](https://github.com/xinpengfei520/MyChevrolet/releases/latest)에서 최신 릴리스 APK를 다운로드합니다(참고: 기존 릴리스 태그는 해당 시점의 스냅샷입니다. 최신 1단계 듀얼 스크린 런처와 내장 진단 프로브를 사용하려면 아래 소스 빌드를 이용하세요).

WiFi ADB 또는 USB ADB로 설치합니다:

```bash
adb install -r automotive-release.apk
```

### 방법 2: 소스에서 빌드

**JDK 17**과 **Android SDK(Platform 33)**(`JAVA_HOME`, `ANDROID_HOME` 또는 `local.properties`)가 설정되어 있어야 합니다:

```bash
git clone https://github.com/xinpengfei520/MyChevrolet.git
cd MyChevrolet

# 로컬 단위 테스트 실행
./gradlew :automotive:testDebugUnitTest

# Debug APK 빌드 -> automotive/build/outputs/apk/debug/automotive-debug.apk
./gradlew :automotive:assembleDebug

# Release APK 빌드 -> automotive/build/outputs/apk/release/*.apk
./gradlew assembleRelease
```

## 빠른 시작

상세한 실차 적용 절차는 [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md)를 참고하세요:

1. 차량 순정 전화 다이얼러에서 `*#111#*`를 입력하고 **통화 버튼**을 눌러 엔지니어링 메뉴로 진입합니다.
2. 노트북과 헤드유닛을 동일한 모바일 핫스팟에 연결하고 **`WIFI ADB`**를 켭니다(USB 연결 시 **`ADB模式切换`** 사용).
3. 호스트 PC에서 설치, 안전 권한 부여, 읽기 전용 진단을 순서대로 실행합니다:

```bash
# 1. 빌드된 APK 설치
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 install

# 2. 시스템 밝기 쓰기 권한(WRITE_SETTINGS) 부여 및 Car API 권한 확인
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 grant

# 3. 읽기 전용으로 하드웨어·화면·RAM·VHAL 정보 수집 (diagnostics_output/에 저장)
./scripts/monza_adb_probe.sh <헤드유닛IP>:5555
```

4. 차량 화면에서 정상 표시와 터치를 확인한 뒤 필요에 따라 기본 `HOME` 런처로 설정합니다(순정 런처가 자동 백업되므로 명령 한 줄로 언제든 복원할 수 있습니다):

```bash
# 기본 HOME 런처로 설정
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 set-home

# 언제든 순정 런처로 복원
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 restore-home
```

## 사용 방법

### 런처 조작 안내

- **좌측 대시보드**: 시간/날짜, 실시간 기어·속도, 가용 RAM을 표시합니다. **기어 카드**를 탭하면 `P → R → N → D` 변속 HUD 데모를 순환 확인할 수 있으며, **텔레메트리/RAM 영역** 또는 우측 상단 **「诊断与设置」** 버튼으로 `DiagnosticsActivity`를 열 수 있습니다.
- **밝기 슬라이더**: Monza 순정과 동일한 `10–255` 범위로 화면 밝기를 조절합니다(`WRITE_SETTINGS` 허용 시 시스템 전역 밝기 적용, 미허용 시 현재 창 밝기로 자동 폴백).
- **가로 페이징 앱 그리드**: 좌우 스와이프는 물론 노면 진동이 있을 때도 안전하게 누를 수 있는 하단 **이전/다음 페이지 버튼**을 제공합니다. 앱 아이콘을 **길게 누르면** 좌측 4칸 빠른 실행 고정/해제, 기본 앱 정보 열기, 그리드 숨기기를 선택할 수 있습니다.
- **실차 진단 및 설정(`DiagnosticsActivity`)**: 좌측 순정 독 여백(`0–160 dp`) 실시간 조절, `4×2` / `5×2` 열 전환, 숨김 앱 복원, VHAL/디스플레이/RAM 프로브 결과 조회 및 `monza_probe_report.txt` 내보내기를 지원합니다.

### ADB 툴킷 레퍼런스

| 메서드 / 명령 | 설명 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | `getprop`, `wm size`/`density`, `dumpsys display`/windows, `meminfo`, `HOME` 후보, `car_service`, 앱 내보내기 리포트를 읽기 전용으로 수집해 Git 무시 경로인 `diagnostics_output/`에 저장합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Debug/Release APK를 설치합니다(`adb install -r -d`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | `appops`로 `WRITE_SETTINGS`를 부여하고 Car API 런타임 권한 가능 여부를 확인합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 현재 순정 `HOME` 컴포넌트를 백업한 뒤 기본 런처를 `MyChevrolet`로 전환합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | 백업해 둔 순정 `HOME` 런처를 즉시 복원합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | 핵심 시스템 보호 목록(SystemUI / Car / Settings / Phone 등 차단) 하에 가역적인 `pm disable-user --user 0 <pkg>`를 실행합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <pkg>` | 비활성화했던 패키지를 다시 활성화합니다(`pm enable <pkg>`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] status` | 현재 기본 `HOME`, 비활성화 패키지 목록, 가용 RAM, `MyChevrolet` PSS 메모리 사용량을 출력합니다. |

## 프로젝트 구조

```text
MyChevrolet/
├── automotive/                                  # 단일 Android Automotive 앱 모듈
│   ├── build.gradle.kts                         # SDK 28–33, Java 17, android.car, ViewBinding
│   ├── automotive.jks                           # 차량 헤드유닛 덮어쓰기 업데이트용 고정 서명 키스토어
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # HOME 인텐트 필터, Car 권한 및 queries 선언
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # 전역 Application 및 onTrimMemory 캐시 회수
│       │   │   ├── base/BaseBindingActivity.kt  # 리플렉션 ViewBinding 베이스 및 Insets 처리
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # 독 여백, 열 수, 고정/숨김 앱 설정
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # 경량 앱 메타데이터 모델
│       │   │   ├── ext/ViewExt.kt               # 가시성 및 중복 클릭 방지 확장 함수
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper
│       │   └── res/                             # 제로 비트맵 XML 콕핏 드로어블 및 가로 레이아웃
│       └── test/                                # JVM 단위 테스트 (GearMapperTest, AppPaginationHelperTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 비식별화된 2024 Monza 실차 하드웨어·펌웨어 프로필
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 실차 설치·진단·안전 튜닝 단계별 가이드
│   └── images/architecture.webp                 # 상단 아키텍처 다이어그램
├── scripts/
│   ├── monza_adb_probe.sh                       # 읽기 전용 헤드유닛 진단 수집 스크립트
│   └── monza_adb_tune.sh                        # 가역적 ADB 설치, HOME 전환 및 튜닝 스크립트
├── .github/workflows/android.yml                # v* 태그 푸시 시 Release APK 빌드 CI
├── AGENTS.md                                    # AI 코딩 에이전트용 단일 진실 공급원
└── CLAUDE.md                                    # @AGENTS.md 참조 파일
```

## 호환성 및 알려진 제한

| 영역 | 상태 |
| --- | --- |
| Android 10(API 29) AAOS | 주 대상 플랫폼(`eemc21ap1_64_car`). 모든 API 30+/33+ 호출은 API 29 호환 분기 처리가 되어 있습니다. |
| 3.0 GB RAM 제약 | 순정 Monza 펌웨어의 여유 메모리는 약 800 MB입니다. 대용량 배경 비트맵이나 무거운 상주 위젯 추가를 피하세요. |
| 차량 텔레메트리(`CAR_POWERTRAIN` / `CAR_SPEED`) | 일부 AAOS 빌드에서는 `signature\|privileged` 권한이 필요하거나, 제조사가 기어/도어/공조 신호를 전용 MCU 서비스로 라우팅할 수 있습니다. 실차에서 `DiagnosticsActivity`와 `monza_adb_probe.sh`를 실행해 지원 채널을 확인하세요. |
| 순정 사이드로딩 및 4G 화이트리스트 정책 | 차량 내장 SIM의 4G 화이트리스트와 펌웨어 수준의 사이드로딩 제한은 제조사/통신사 정책에 의해 강제됩니다. 대용량 온라인 내비게이션·스트리밍에는 Monza 기본 지원 Apple CarPlay, Baidu CarLife 또는 Huawei HiCar 병행을 권장합니다. |
| 서명 키스토어(`automotive/automotive.jks`) | 헤드유닛에서 덮어쓰기 업데이트를 유지하기 위해 debug/release 공통 고정 서명을 사용합니다. 재생성하지 마세요. |
| ProGuard / R8 난독화 | 현재 비활성화(`isMinifyEnabled = false`) 상태입니다. 추후 활성화 시 `BaseBindingActivity`와 `ViewBindingUtil`의 ViewBinding 리플렉션용 keep 규칙을 추가해야 합니다. |

## FAQ

<details>
<summary><b>2024년형 Chevrolet Monza에서 엔지니어링 메뉴는 어떻게 여나요?</b></summary>

헤드유닛의 순정 전화 다이얼러에서 `*#111#*`를 입력하고 통화 버튼을 누르면 엔지니어링 메뉴가 열립니다. 여기에서 `WIFI ADB`, `ADB模式切换`, 기본 Android 설정 및 팩토리 설정에 접근할 수 있습니다.
</details>

<details>
<summary><b>순정 Chevrolet 런처로 되돌리려면 어떻게 하나요?</b></summary>

`./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 restore-home`을 실행하면 백업해 둔 순정 `HOME` 런처로 즉시 복원됩니다. 차량 화면의 **「诊断与设置 → 打开系统默认桌面设置 (HOME)」**에서도 직접 전환할 수 있습니다.
</details>

<details>
<summary><b>런처 왼쪽 가장자리가 순정 5아이콘 세로 독과 겹칩니다. 어떻게 해결하나요?</b></summary>

홈 화면 우측 상단의 **「诊断与设置」**를 열고 **「原厂左侧常驻 Dock 避让留白」** 슬라이더(`0–160 dp`)를 조절하세요. 레이아웃에 즉시 반영되며 재부팅 후에도 유지됩니다.
</details>

<details>
<summary><b>일반 Android 에뮬레이터에서 기어와 속도가 "--"로 표시되는 이유는 무엇인가요?</b></summary>

일반 비차량용 에뮬레이터에는 `android.car`의 `CarService`와 VHAL 속성이 없기 때문입니다. `CarVehicleController`는 크래시 없이 안전하게 폴백하며, 좌측 **기어 카드**를 탭해 `P / R / N / D` 변속 HUD 오버레이를 미리 확인할 수 있습니다.
</details>

## 로드맵

- [x] CarPlay 스타일 2분할 가로 런처, 페이징 앱 그리드(`4×2` / `5×2`), 빠른 실행 고정 및 앱 숨김/복원
- [x] 3.0 GB RAM 최적화(제로 비트맵 XML 콕핏 UI + `4 MB` 한도 LRU 아이콘 캐시)
- [x] 방어적 `CarPropertyManager` 래퍼, 밝기 슬라이더(`10–255`), 내장 `DiagnosticsActivity` VHAL/디스플레이 프로브
- [x] 영어/중국어/일본어/한국어 4개 언어 앱 내 현지화, `distractionOptimized` 주행 표시 지원 및 커스텀 콕핏 아이콘
- [x] 가역적 ADB 진단 및 튜닝 스크립트(`monza_adb_probe.sh` / `monza_adb_tune.sh`)
- [ ] 실차 `monza_adb_probe.sh` 결과 기반 정확한 해상도·DPI·순정 좌측 독 너비 보정
- [ ] 검증된 VHAL / OEM MCU 채널 기반 2단계 차량 신호 연동(도어, 공조, 열선 시트, 조명)
- [ ] 선택형 미디어 재생 제어 카드(`MediaSessionManager`) 및 검증된 안전 메모리 최적화 프리셋

## 기여하기

기여를 환영합니다. 변경 전에 [AGENTS.md](AGENTS.md)에서 프로젝트 규칙과 하드웨어 제약을 먼저 확인해 주세요:

1. 저장소를 포크합니다.
2. 브랜치를 생성합니다: `git checkout -b feat/my-feature`.
3. JDK 17 환경에서 `./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug`를 실행해 검증합니다.
4. [Conventional Commits](https://www.conventionalcommits.org/) 규칙으로 커밋합니다. VIN 코드나 일련번호가 포함된 차량 사진이나 진단 덤프는 절대 커밋하지 마세요(`images/`와 `diagnostics_output/`은 `.gitignore`에 등록되어 있습니다).
5. 변경 내용과 테스트 결과를 작성해 Pull Request를 열어 주세요.

## 작성자

**Xin Vance** ([@xinpengfei520](https://github.com/xinpengfei520))

## 라이선스

이 프로젝트는 **MIT License**에 따라 배포됩니다. 전문은 [LICENSE](LICENSE) 파일을 확인하세요.

```text
MIT License
Copyright (c) 2024-2026 Xin Vance
```

## 감사의 글

- [android/car-samples](https://github.com/android/car-samples) — Android Automotive OS Car API 레퍼런스
- [BRV](https://github.com/liangjingkanji/BRV) & [XWidget](https://gitee.com/pichs/xwidget) — Android UI 보조 라이브러리
- [Apple CarPlay](https://developer.apple.com/carplay/) — 차량용 콕핏 UI/UX 영감

---

이 프로젝트가 도움이 되었다면 ⭐를 눌러 응원해 주세요.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MyChevrolet&type=Date)](https://star-history.com/#xinpengfei520/MyChevrolet&Date)
