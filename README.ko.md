# MyChevrolet

**2024년형 Chevrolet Monza 듀얼 스크린 헤드유닛 실차 검증 및 보정을 완료한 CarPlay 스타일 Android Automotive 커스텀 런처와 안전·가역 ADB 진단/튜닝 도구 모음.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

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
  <img src="docs/images/architecture.webp" alt="MyChevrolet 아키텍처 다이어그램" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet 계층 아키텍처: CarPlay 스타일 콕핏 UI, 듀얼 채널 미디어 제어, 78dp 플로팅 뒤로가기 버튼, 3 GB RAM 제한 아이콘 캐시, 실차 VHAL 프로브 및 가역적 Monza ADB 툴킷.</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.2-success?style=for-the-badge" alt="MyChevrolet v1.0.2 다운로드" />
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

2024년형 Chevrolet Monza는 64비트 Android 10 Automotive 헤드유닛(`eemc21ap1_64_car`, MediaTek 옥타코어, 3.0 GB RAM, 실측 `1920 × 720 @ 160 dpi`)으로 구동되는 10.25인치 듀얼 와이드스크린을 탑재하고 있습니다. 순정 시스템만으로도 대기 시 약 2.2 GB RAM을 점유하고, 센터 디스플레이 왼쪽에 정확한 `164 px` 순정 5아이콘 독(가용 뷰포트 `1756 × 660 dp`)이 고정되어 있으며, 서드파티 앱 화면에서는 뒤로가기 버튼이 없어 조작이 불편합니다.

**MyChevrolet**는 2024년형 Monza 실차 데이터를 기반으로 보정·최적화되었습니다. 비트맵 배경 없는 초경량 CarPlay 스타일 2분할 홈 화면, 듀얼 채널 음악 제어 카드, 커스텀 가능한 내비/CarPlay 대형 타일, 드래그형 전역 플로팅 뒤로가기 버튼, 내장 진단 프로브, 그리고 `/system` 파티션을 건드리지 않는 100% 가역 ADB 스크립트를 제공합니다.

## 기능

- ✅ **실차 보정 CarPlay 2분할 와이드 콕핏** — 좌측에 한 줄 날짜/대형 시계, 듀얼 채널 **음악 재생 제어 카드**(`MediaSessionManager` 실시간 곡명·아티스트·앨범 아트 + 무권한 `AudioManager` 미디어 키 폴백), **내비게이션 & Apple CarPlay 대형 타일**(길게 눌러 임의 앱 지정 가능), 조작하기 편한 대형 `10–255` 밝기 슬라이더를 배치하고 우측은 하단 중앙 캡슐 인디케이터가 있는 **`4×2` 대형 아이콘 페이징 그리드**(`160 dpi` 전용 `values-h600dp` 최적화)를 제공합니다.
- ✅ **드래그형 전역 플로팅 뒤로가기 버튼** — 화면 양쪽 가장자리에 자동 흡착하고 좌표를 기억하는 `78dp` 골드 링 뒤로가기 버튼(`FloatingBackAccessibilityService` / `TYPE_ACCESSIBILITY_OVERLAY`). 순정 `AppWatcherService`를 덮어쓰지 않고 안전하게 공존하며 모든 서드파티 앱에서 원탭으로 `GLOBAL_ACTION_BACK`을 실행합니다.
- ✅ **3.0 GB RAM 환경 최적화** — 대용량 배경 비트맵 제거(순수 XML 다크 콕핏 그라데이션 및 글래스 카드), `onTrimMemory` / `onLowMemory` 자동 회수를 지원하는 `144×144 px` / `4 MB` LRU 아이콘 캐시(`AppIconCache`), 앨범 커버 다운샘플링(`<= 160 px`)을 적용했습니다.
- ✅ **순정 좌측 고정 독 정밀 회피** — 실차 `164 px` 좌측 독 및 `60 px` 상단 상태바에 맞춰 `WindowInsets`를 반영하며, 실시간 조절 가능한 추가 여백 슬라이더(`0–160 dp`)를 제공합니다.
- ✅ **내장 실차 진단 프로브 및 앱 내 4개 언어 즉시 전환** — `DiagnosticsActivity`에서 `English`·`简体中文`·`日本語`·`한국어`를 즉시 전환하고 디스플레이·`WindowInsets`·RAM/PSS·VHAL 및 후방 신호·순정 패키지를 스캔해 `monza_probe_report.txt`로 원탭 내보내기 할 수 있습니다.
- ✅ **가역적 ADB 진단 및 기본 앱 일괄 동결 툴킷** — 읽기 전용 프로브([monza_adb_probe.sh](scripts/monza_adb_probe.sh))와 순정 `HOME` 자동 백업/복원, 접근성/알림 리스너 안전 추가, 핵심 패키지 보호 목록, 검증된 기본 미디어 앱 4종 원클릭 동결/복원(`freeze-bloat` / `unfreeze-bloat`, 약 58 MB RAM 확보)을 지원하는 [monza_adb_tune.sh](scripts/monza_adb_tune.sh)를 제공합니다.

## 스크린샷

**2024년형 Chevrolet Monza 실차(`1920 × 720 @ 160 dpi`)** 및 동일 규격 `1920 × 720 @ 160 dpi`(`3 GB RAM`) AAOS 에뮬레이터 캡처 화면입니다:

| CarPlay 2분할 콕핏 & 플로팅 뒤로가기 (한국어) | 2024 Monza 실차 라이브 화면 (`160 dpi` + 순정 좌측 독) |
| :---: | :---: |
| ![한국어 콕핏 화면](docs/images/screenshot_dashboard_ko.webp) | ![2024 Monza 실차 화면](docs/images/screenshot_real_monza.webp) |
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
    MEDIA[미디어 제어 및 전역 서비스 계층<br/>MediaCockpitController · CockpitMediaListenerService · FloatingBackAccessibilityService]
    STATE[상태·캐시·설정 계층<br/>AppListViewModel · AppPaginationHelper · CockpitShortcutResolver · AppIconCache · LauncherPrefs]
    DIAG[차량 프로브 및 유틸리티 계층<br/>CarVehicleController · MonzaDiagnosticsCollector · BrightnessHelper · LocaleHelper]
    SYS[2024 Monza AAOS 및 ADB 툴킷<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow / Intent| STATE
    UI -->|미디어 제어 및 뒤로가기| MEDIA
    UI -->|프로브 및 밝기 조절| DIAG
    STATE -->|PackageManager / SharedPrefs| SYS
    MEDIA -->|MediaSession / Accessibility| SYS
    DIAG -->|android.car / System Services| SYS
```

- **콕핏 UI 계층**(`ui/`, `base/`): `BaseBindingActivity<VB>`를 상속하며 `initView() → initObserver() → initData()` 순서를 엄격히 유지하고 `values-h600dp/dimens.xml`로 실차 `160 dpi` 화면을 최적화합니다.
- **미디어 제어 및 전역 서비스 계층**(`media/`, `service/`): `MediaSessionManager` + `AudioManager` 폴백 기반 듀얼 채널 음악 제어 및 가장자리 흡착형 `FloatingBackAccessibilityService`.
- **상태·캐시·설정 계층**(`vm/`, `data/`, `utils/`): `Dispatchers.IO`에서 `Mutex.withLock`으로 런처 앱을 스캔해 `4 MB` LRU 캐시에 축소 저장하고 내비/CarPlay/음악 앱을 자동 매칭하며 언어와 레이아웃 설정을 영구 저장합니다.
- **추가 문서**: [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md), [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md), [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md), [docs/MONZA_2024_APPS_AND_TOOLS.md](docs/MONZA_2024_APPS_AND_TOOLS.md), [AGENTS.md](AGENTS.md)를 참고하세요.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| 대상 차량 헤드유닛 | 2024년형 Chevrolet Monza (`eemc21ap1_64_car`, Android 10 / API 29, ARM64, 3.0 GB RAM, `1920 × 720 @ 160 dpi`) |
| Android SDK 호환성 | `minSdk = 28`, `compileSdk = 34`, `targetSdk = 33`, `useLibrary("android.car")` |
| 빌드 툴체인 | JDK 17, Gradle Wrapper `9.6.0`, Android Gradle Plugin `9.5.3`, Kotlin `2.2.10` |
| 호스트 디버깅 도구 | WiFi ADB 설치, 권한 부여 및 진단용 `adb` (`Android platform-tools`) |

## 설치

### 방법 1: 빌드된 버전 설치

[GitHub Releases (`v1.0.2`)](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2)에서 최신 릴리스 APK(`versionCode = 3`)를 다운로드하거나 직접 링크 [`automotive-release.apk`](https://github.com/xinpengfei520/MyChevrolet/releases/latest/download/automotive-release.apk)를 사용하세요.

WiFi ADB로 설치합니다:

```bash
adb install -r automotive-release.apk
```

### 방법 2: 소스에서 빌드

**JDK 17**과 **Android SDK(Platform 34)**(`JAVA_HOME`, `ANDROID_HOME` 또는 `local.properties`)가 설정되어 있어야 합니다:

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

상세한 실차 적용 절차와 트러블슈팅은 [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) 및 [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)를 참고하세요:

1. 차량 순정 전화 다이얼러에서 `*#111#*`를 입력하고 통화 → **`WIFI ADB`**를 탭합니다(헤드유닛 자동 재부팅).
2. 다시 `*#111#*` → **기본 설정 진입** → 빌드 번호 8회 탭으로 개발자 옵션 활성화 → **보조 디스플레이 시뮬레이션 → `480P (보안)`**을 켭니다.
3. PC와 차량을 동일한 핫스팟에 연결하고 `adb connect <헤드유닛IP>:5555`를 실행한 뒤, 차량 화면의 **480P 보조 창을 두 손가락으로 핀치 줌**하면 USB 디버깅 허용 팝업이 나타납니다.
4. 설치, 안전 권한 부여 및 필요 시 기본 미디어 앱 4종 일괄 동결을 실행합니다:

```bash
# 1. 빌드된 APK 설치
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 install

# 2. 밝기·오버레이·플로팅 뒤로가기 접근성·알림 리스너 안전 부여 (순정 서비스 유지)
#    주의: grant 후 am force-stop 실행 금지 (Android 10에서 접근성 서비스가 해제됩니다)
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 grant

# 3. 선택: 검증된 기본 미디어/노래방 앱 4종 일괄 동결 (100% 가역, 약 58 MB RAM 확보)
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 freeze-bloat

# 4. 읽기 전용 하드웨어·화면·RAM·VHAL 진단 수집 (diagnostics_output/에 저장)
./scripts/monza_adb_probe.sh <헤드유닛IP>:5555
```

5. 차량 화면에서 정상 표시와 터치를 확인한 뒤 필요에 따라 기본 `HOME` 런처로 설정합니다(순정 런처가 자동 백업되므로 명령 한 줄로 언제든 복원 가능):

```bash
# 기본 HOME 런처로 설정
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 set-home

# 언제든 순정 런처로 복원
./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 restore-home
```

## 사용 방법

### 런처 조작 안내

- **좌측 콕핏 영역**:
  - 상단 **한 줄 날짜 및 대형 시계**.
  - **CarPlay 미디어 카드**: 알림 리스너 권한 허용 시 현재 재생 중인 곡명·아티스트·앨범 아트를 표시하며 **이전/재생·일시정지/다음** 버튼으로 음악 앱 및 블루투스 오디오를 제어합니다.
  - **내비게이션 & Apple CarPlay 대형 타일**: 내비게이션과 CarPlay/전화를 자동 매칭하며 **길게 눌러** 원하는 앱으로 커스텀 지정할 수 있습니다.
  - **대형 밝기 슬라이더**: Monza 순정 `10–255` 범위를 큰 `-` / `+` 버튼과 두꺼운 슬라이더로 쉽게 조절합니다(`WRITE_SETTINGS` 허용 시 시스템 밝기, 미허용 시 창 밝기 폴백).
- **우측 가로 페이징 앱 그리드**: 대형 **`4×2`** 아이콘 페이지를 좌우 스와이프로 전환하며 하단 중앙 골드 캡슐 인디케이터를 표시합니다(`5×2` 전환 가능). 아이콘을 **길게 누르면** 앱 정보 열기 또는 그리드 숨기기를 선택할 수 있습니다.
- **전역 플로팅 뒤로가기 버튼**: 좌우 가장자리로 드래그해 배치(위치 영구 저장)하고 원탭으로 모든 화면에서 뒤로가기를 실행합니다.
- **실차 진단 및 설정(`DiagnosticsActivity`)**: 4개 언어 즉시 전환, 좌측 순정 독 여백(`0–160 dp`) 조절, `4×2` / `5×2` 열 전환, 플로팅 뒤로가기 토글, 실시간 곡명 권한, 숨김 앱 복원, 진단 리포트 복사 및 `monza_probe_report.txt` 내보내기를 지원합니다.

### ADB 툴킷 레퍼런스

| 메서드 / 명령 | 설명 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | `getprop`, `wm size`/`density`, `dumpsys display`/windows, `meminfo`, `HOME` 후보, `car_service`, 앱 내보내기 리포트를 읽기 전용으로 수집해 `diagnostics_output/`에 저장합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | Debug/Release APK를 설치합니다(`adb install -r -d`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | `WRITE_SETTINGS` 및 `SYSTEM_ALERT_WINDOW`를 부여하고 순정 `AppWatcherService`를 유지한 채 `FloatingBackAccessibilityService`와 `CockpitMediaListenerService`를 안전하게 추가합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 현재 순정 `HOME` 컴포넌트를 백업한 뒤 기본 런처를 `MyChevrolet`로 전환합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | 백업해 둔 순정 `HOME` 런처를 즉시 복원합니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze-bloat` | 실차 검증된 기본 미디어/노래방 앱 4종(Kuwo `cn.kuwo.kwmusiccar`, Youku `com.youku.car`, Changba `com.changba.sd`, PureMic `com.loostone.puremic`)을 가역 비활성화(`pm disable-user --user 0`)합니다. 블루투스 음악·FM·CarPlay·내비·후방 카메라에 영향 없습니다. |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze-bloat` | 위 4종 앱을 원클릭으로 다시 활성화합니다(`pm enable`). |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | 핵심 시스템 보호 목록 하에 지정 패키지를 가역 비활성화합니다. |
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
│       │   ├── AndroidManifest.xml              # HOME, distractionOptimized, 접근성 및 미디어 리스너 선언
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # 전역 Application 및 onTrimMemory 캐시 회수
│       │   │   ├── base/BaseBindingActivity.kt  # 리플렉션 ViewBinding 베이스 및 Insets 처리
│       │   │   ├── car/                         # VehicleState, GearMapper, CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # 언어, 독 여백, 열 수, 플로팅 뒤로가기, 커스텀 타일, 숨김 앱 설정
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector
│       │   │   ├── entity/AppInfoEntity.kt      # 경량 앱 메타데이터 모델
│       │   │   ├── ext/ViewExt.kt               # 가시성 및 중복 클릭 방지 확장 함수
│       │   │   ├── media/MediaCockpitController.kt # 듀얼 채널 MediaSession + AudioManager 제어
│       │   │   ├── service/                     # FloatingBackAccessibilityService, CockpitMediaListenerService
│       │   │   ├── ui/                          # MainActivity, AppPageAdapter, DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache, BrightnessHelper, LocaleHelper, LogUtils, ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel, AppPaginationHelper, CockpitShortcutResolver
│       │   └── res/                             # 제로 비트맵 XML, values-h600dp 실차 치수 및 4개 언어 리소스
│       └── test/                                # JVM 단위 테스트 (GearMapperTest, AppPaginationHelperTest, CockpitShortcutResolverTest)
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 실차 검증된 2024 Monza 하드웨어·펌웨어 프로필
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 실차 설치·진단·4종 앱 원클릭 동결 가이드
│   ├── MONZA_2024_REAL_CAR_DEBUG_NOTES.md       # 실차 디버깅 노트, ADB 팝업 트리거 및 DNS 수정 가이드
│   ├── MONZA_2024_APPS_AND_TOOLS.md             # 검증된 차량용 가로 앱 및 ADB 툴 다운로드 목록
│   └── images/                                  # 아키텍처 다이어그램 및 최신 160 dpi 스크린샷
├── scripts/
│   ├── monza_adb_probe.sh                       # 읽기 전용 헤드유닛 진단 수집 스크립트
│   └── monza_adb_tune.sh                        # 가역적 ADB 설치, 권한 부여, HOME 전환 및 일괄 동결 스크립트
├── .github/workflows/android.yml                # v* 태그 푸시 시 Release APK 빌드 CI
├── AGENTS.md                                    # AI 코딩 에이전트용 단일 진실 공급원
└── CLAUDE.md                                    # @AGENTS.md 참조 파일
```

## 호환성 및 알려진 제한

| 영역 | 상태 |
| --- | --- |
| Android 10(API 29) AAOS | 주 대상 플랫폼(`eemc21ap1_64_car`, 실차 `1920 × 720 @ 160 dpi` 검증 완료). 모든 API 30+/33+ 호출은 API 29 호환 분기 처리되어 있습니다. |
| 3.0 GB RAM 제약 | 순정 Monza 여유 메모리는 약 800–1180 MB입니다. 대용량 비트맵을 피하고 `freeze-bloat`로 약 58 MB 메모리를 추가 확보할 수 있습니다. |
| 듀얼 스크린 계기판 & VHAL | 실차 확인 완료: 좌측 계기판은 독립 MCU/RTOS 도메인(Android는 `Display#0`만 노출)이며, 표준 AAOS 기어/속도 VHAL은 `Toy Vehicle` 스텁이고 실제 MCU 신호는 시스템 권한 `0x2870xxxx`로 보호됩니다. 따라서 홈 화면은 실용적인 미디어 제어 + 내비/CarPlay에 집중합니다. |
| 핫스팟 연결 시 DNS 장애 | iPhone 핫스팟의 IPv6 링크 로컬 DNS(`fe80::...`)로 인해 Android 10 `dnsresolver`가 `UnknownHostException`을 일으킬 수 있습니다. 기본 프라이빗 DNS(`dns.alidns.com`) 설정으로 완벽히 해결됩니다([MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)). |
| 서명 키스토어(`automotive/automotive.jks`) | 헤드유닛에서 덮어쓰기 업데이트를 유지하기 위해 debug/release 공통 고정 서명을 사용합니다. 재생성하지 마세요. |
| ProGuard / R8 난독화 | 현재 비활성화(`isMinifyEnabled = false`) 상태입니다. 추후 활성화 시 `BaseBindingActivity`와 `ViewBindingUtil`의 ViewBinding 리플렉션용 keep 규칙을 추가해야 합니다. |

## FAQ

<details>
<summary><b>2023–2025년형 Chevrolet Monza에서 USB 디버깅 허용 팝업이 뜨지 않을 때는?</b></summary>

`*#111#*` → **`WIFI ADB`**(재부팅) → 다시 `*#111#*` → **기본 설정 진입** → 개발자 옵션 활성화 후 **보조 디스플레이 시뮬레이션 → `480P (보안)`**을 켭니다. 핫스팟 연결 후 `adb connect <헤드유닛IP>:5555`를 실행하고 차량 화면의 **480P 창을 두 손가락으로 줌**하면 RSA 승인 창이 표시됩니다. 상세 가이드: [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md).
</details>

<details>
<summary><b>순정 Chevrolet 런처나 동결한 기본 앱을 원복하려면 어떻게 하나요?</b></summary>

`./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 restore-home`으로 순정 `HOME` 런처를, `./scripts/monza_adb_tune.sh -s <헤드유닛IP>:5555 unfreeze-bloat`로 4종 기본 앱을 즉시 복원할 수 있습니다.
</details>

<details>
<summary><b>런처 왼쪽 가장자리가 순정 5아이콘 세로 독과 겹칩니다. 어떻게 해결하나요?</b></summary>

홈 화면 우측 상단의 **「진단 및 설정」**을 열고 **「순정 좌측 독 안전 여백」** 슬라이더(`0–160 dp`)를 조절하세요. 레이아웃에 즉시 반영되며 재부팅 후에도 유지됩니다.
</details>

<details>
<summary><b>iPhone 핫스팟 연결 시 서드파티 앱에서 네트워크 오류가 발생하는 이유는?</b></summary>

차량이 서드파티 앱의 Wi-Fi 통신을 차단한 것이 아니라, iPhone 핫스팟 IPv6 DNS로 인한 Android 10 `dnsresolver` 오류입니다. 아래 프라이빗 DNS 설정으로 4G 및 핫스팟 모두 정상 동작합니다:

```bash
adb -s <헤드유닛IP>:5555 shell settings put global private_dns_mode hostname
adb -s <헤드유닛IP>:5555 shell settings put global private_dns_specifier dns.alidns.com
```
</details>

## 로드맵

- [x] 2024 Monza 실차 보정(`1920 × 720 @ 160 dpi`, `164 px` 좌측 순정 독, `60 px` 상태바, `values-h600dp` 대형 터치 최적화)
- [x] CarPlay 스타일 2분할 콕핏(듀얼 채널 미디어 카드, 커스텀 내비/CarPlay 대형 타일, 대형 `10–255` 밝기 슬라이더, `4×2` / `5×2` 그리드)
- [x] 순정 `AppWatcherService`와 안전 공존하는 `78dp` 드래그형 전역 플로팅 뒤로가기 버튼
- [x] 3.0 GB RAM 최적화(제로 비트맵 XML UI + `4 MB` LRU 아이콘 캐시 + 4종 기본 앱 원클릭 `freeze-bloat` / `unfreeze-bloat`)
- [x] 영어/중국어/일본어/한국어 4개 언어 앱 내 즉시 전환, `distractionOptimized` 지원, 전용 아이콘 및 `DiagnosticsActivity` 프로브
- [x] 실차 디버깅 핸드북, iPhone 핫스팟 DNS 수정법 및 검증된 차량용 앱 다운로드 디렉터리
- [ ] 앱 그리드 드래그 순서 변경 및 저메모리 컬러 테마 선택
- [ ] 화면 밝기 또는 일몰 시간 연동 주간/야간 자동 테마 전환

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
