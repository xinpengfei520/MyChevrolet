# MyChevrolet

**面向 2024 款雪佛兰科鲁泽双联屏车机实车标定开发的 CarPlay 风格自定义桌面与安全可逆 ADB 诊断调优工具集。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MyChevrolet 系统架构图" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet 分层架构：CarPlay 风格双栏座舱 UI、双通道媒体控制、78dp 全局悬浮返回圆点、3 GB 内存有界图标缓存、内置 VHAL 探针与安全可逆的科鲁泽 ADB 工具集。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.2-success?style=for-the-badge" alt="下载 MyChevrolet v1.0.2" />
  </a>
</p>

---

## 目录

- [为什么选择这个项目](#为什么选择这个项目)
- [功能特性](#功能特性)
- [界面预览](#界面预览)
- [架构](#架构)
- [环境要求](#环境要求)
- [安装集成](#安装集成)
- [快速开始](#快速开始)
- [使用方法](#使用方法)
- [项目结构](#项目结构)
- [兼容性与已知限制](#兼容性与已知限制)
- [常见问题](#常见问题)
- [路线图](#路线图)
- [贡献指南](#贡献指南)
- [作者](#作者)
- [许可证](#许可证)
- [致谢](#致谢)
- [Star History](#star-history)

## 为什么选择这个项目

2024 款雪佛兰科鲁泽搭载双 10.25 英寸宽屏双联屏，底层为 64 位 Android 10 车机系统（`eemc21ap1_64_car`、联发科 8 核、3.0 GB RAM、实测 `1920 × 720 @ 160 dpi`）。由于原厂系统在常态下已占用约 2.2 GB 内存，中控屏左侧常驻精确 `164 px` 的 5 图标垂直 Dock（App 可用视口 `1756 × 660 dp`），且许多第三方页面缺少系统返回键，通用手机桌面装上车机后往往出现字号图标过小、左侧被遮挡、内存飙升和无法返回等问题。

**MyChevrolet** 已在 2024 款科鲁泽实车上完成全流程适配与标定：采用零位图背景的 CarPlay 风格双栏宽屏桌面，集成双通道音乐媒体控制卡、可自定义的高德地图/CarPlay 双大磁贴、全局可拖动悬浮返回圆点、内置实机诊断探针，并配套不触碰 `/system` 分区的安全可逆 ADB 调优与预装瘦身脚本。

## 功能特性

- ✅ **实车标定的 CarPlay 双栏宽屏座舱** — 左侧集成单行日期大时钟、双通道 **CarPlay 音乐媒体控制卡**（优先 `MediaSessionManager` 实时歌名/歌手/封面，未授权时自动回退零权限 `AudioManager` 媒体键）、**高德地图 & Apple CarPlay 双大磁贴**（长按可自定义任意应用）与大号易拖拽 `10–255` 亮度条；右侧为清爽 **`4×2` 大图标横向分页网格**与底部居中金胶囊指示器（`values-h600dp` 专为 `160 dpi` 大屏调优）。
- ✅ **全局可拖动侧边悬浮返回圆点** — 内置 `78dp` 暗金外环全局悬浮返回按钮（`FloatingBackAccessibilityService`，基于 `TYPE_ACCESSIBILITY_OVERLAY`），自动吸附屏幕左右边缘并记忆位置，单击触发 `GLOBAL_ACTION_BACK`，彻底解决第三方页面无法返回的痛点，且与原厂 `AppWatcherService` 安全共存。
- ✅ **3.0 GB 低内存极致优化** — 彻底摒弃大尺寸位图背景（纯 XML 深色座舱渐变与圆角玻璃卡片），`144×144 px` / `4 MB` 有界 LRU 图标缓存（`AppIconCache`）配合 `onTrimMemory` / `onLowMemory` 自动回收，专辑封面降采样 `<= 160 px`。
- ✅ **原厂左侧常驻 Dock 精确避让** — 按实车 `164 px` 左侧 Dock 与 `60 px` 顶部状态栏标定 `WindowInsets`，并提供 `0–160 dp` 实时可调额外留白滑块。
- ✅ **内置实机诊断探针与应用内 4 语言切换** — `DiagnosticsActivity` 支持应用内一键切换 `English`、`简体中文`、`日本語`、`한국어`，实时扫描全量屏幕、真实 `WindowInsets`、RAM/PSS、VHAL 与倒车广播通道及原厂包名，支持一键复制与导出 `monza_probe_report.txt`。
- ✅ **安全可逆 ADB 探测与一键预装瘦身脚本** — 提供纯只读探测脚本（[monza_adb_probe.sh](scripts/monza_adb_probe.sh)）与安全调优脚本（[monza_adb_tune.sh](scripts/monza_adb_tune.sh)），支持原厂 `HOME` 自动备份回滚、安全追加无障碍与媒体监听权限、核心系统包白名单保护，以及一键冻结/恢复 4 个实车核验预装影音应用（`freeze-bloat` / `unfreeze-bloat`，约释放 58+ MB 内存）。

## 界面预览

以下截图采自 **2024 款雪佛兰科鲁泽实车（`1920 × 720 @ 160 dpi`）** 及同规格 `1920 × 720 @ 160 dpi`（`3 GB RAM`）AAOS 车机模拟器：

| CarPlay 风格双栏座舱与悬浮返回圆点（简体中文） | 2024 款科鲁泽实车实拍截屏（`160 dpi` + 原厂左侧 Dock） |
| :---: | :---: |
| ![简体中文座舱首页](docs/images/screenshot_dashboard_zh.webp) | ![2024 科鲁泽实车界面](docs/images/screenshot_real_monza.webp) |
| **内置 VHAL 实机探针与双联屏设置页** | **AAOS 应用抽屉中的自定义专属图标** |
| ![实机探针与设置](docs/images/screenshot_diagnostics.webp) | ![自定义应用图标](docs/images/screenshot_app_drawer.webp) |

<details>
<summary><b>展开查看其他内置多语言界面效果（English · 日本語 · 한국어）</b></summary>

| English | 日本語 | 한국어 |
| :---: | :---: | :---: |
| ![英文界面](docs/images/screenshot_dashboard.webp) | ![日文界面](docs/images/screenshot_dashboard_ja.webp) | ![韩文界面](docs/images/screenshot_dashboard_ko.webp) |

</details>

## 架构

```mermaid
graph TB
    UI[座舱 UI 层<br/>MainActivity · AppPageAdapter · DiagnosticsActivity]
    MEDIA[媒体控制与全局服务层<br/>MediaCockpitController · CockpitMediaListenerService · FloatingBackAccessibilityService]
    STATE[状态、缓存与偏好层<br/>AppListViewModel · AppPaginationHelper · CockpitShortcutResolver · AppIconCache · LauncherPrefs]
    DIAG[实机探针与工具层<br/>CarVehicleController · MonzaDiagnosticsCollector · BrightnessHelper · LocaleHelper]
    SYS[2024 科鲁泽 AAOS 与 ADB 工具集<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow 与 Intent| STATE
    UI -->|切歌控制与悬浮返回| MEDIA
    UI -->|探针与亮度调节| DIAG
    STATE -->|PackageManager 与 SharedPrefs| SYS
    MEDIA -->|MediaSession 与 Accessibility| SYS
    DIAG -->|android.car 与系统服务| SYS
```

- **座舱 UI 层**（`ui/`、`base/`）：继承 `BaseBindingActivity<VB>`，严格按 `initView() → initObserver() → initData()` 顺序初始化，使用 `values-h600dp/dimens.xml` 专项适配实车 `160 dpi` 大屏，并保留 `WindowInsets` 安全区。
- **媒体控制与全局服务层**（`media/`、`service/`）：双通道音乐控制（`MediaSessionManager` + `AudioManager` 媒体键兜底）及边缘吸附 `FloatingBackAccessibilityService`。
- **状态、缓存与偏好层**（`vm/`、`data/`、`utils/`）：在 `Dispatchers.IO` 下通过 `Mutex.withLock` 扫描桌面应用并预降采样图标至 `4 MB` LRU 缓存，智能匹配高德/CarPlay/音乐应用，并持久化应用内语言与布局偏好。
- **延伸文档**：详见 [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md)、[docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md)、[docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)、[docs/MONZA_2024_APPS_AND_TOOLS.md](docs/MONZA_2024_APPS_AND_TOOLS.md) 与 [AGENTS.md](AGENTS.md)。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 目标实车车机 | 2024 款雪佛兰科鲁泽（`eemc21ap1_64_car`，Android 10 / API 29，ARM64，3.0 GB RAM，`1920 × 720 @ 160 dpi`） |
| Android SDK 兼容 | `minSdk = 28`、`compileSdk = 34`、`targetSdk = 33`、`useLibrary("android.car")` |
| 编译工具链 | JDK 17、Gradle Wrapper `9.6.0`、Android Gradle Plugin `9.5.3`、Kotlin `2.2.10` |
| 主机调试工具 | `adb`（`Android platform-tools`），用于 WiFi ADB 安装、授权与实机探测 |

## 安装集成

### 方式一：安装预编译版本

从 [GitHub Releases (`v1.0.2`)](https://github.com/xinpengfei520/MyChevrolet/releases/tag/v1.0.2) 下载最新 Release APK（`versionCode = 3`），或直接使用直链下载：[`automotive-release.apk`](https://github.com/xinpengfei520/MyChevrolet/releases/latest/download/automotive-release.apk)。

通过 WiFi ADB 安装：

```bash
adb install -r automotive-release.apk
```

### 方式二：从源码构建

请先确保本机已配置 **JDK 17** 与 **Android SDK（Platform 34）**（通过 `JAVA_HOME`、`ANDROID_HOME` 或 `local.properties`）：

```bash
git clone https://github.com/xinpengfei520/MyChevrolet.git
cd MyChevrolet

# 运行本地单元测试
./gradlew :automotive:testDebugUnitTest

# 构建 Debug APK -> automotive/build/outputs/apk/debug/automotive-debug.apk
./gradlew :automotive:assembleDebug

# 构建 Release APK -> automotive/build/outputs/apk/release/*.apk
./gradlew assembleRelease
```

## 快速开始

完整实车开锁、踩坑与上车指南见 [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) 与 [docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)：

1. 在车机原厂电话拨号盘输入 `*#111#*` 并按**拨号键** → 点击 **`WIFI ADB`**（车机自动重启一次）。
2. 再次拨号 `*#111#*` → **`原生设置入口`** → 连点版本号 8 次开启开发者选项 → 打开 **`模拟辅助显示设备` → `480P (安全)`**。
3. 电脑与车机连入同一手机热点，执行 `adb connect <车机IP>:5555`，随后在车机屏幕**双指缩放 480P 模拟小窗**即可顶出「允许 USB 调试吗？」授权弹窗。
4. 执行安装、一键安全授权，并按需冻结 4 个原厂预装影音应用：

```bash
# 1. 安装最新构建的 APK
./scripts/monza_adb_tune.sh -s <车机IP>:5555 install

# 2. 一键安全授权（亮度 + 悬浮窗 + 悬浮返回无障碍服务 + 实时歌名监听，保留原厂服务不覆盖）
#    注意：grant 后切勿执行 am force-stop，否则 Android 10 会移除该包的无障碍服务
./scripts/monza_adb_tune.sh -s <车机IP>:5555 grant

# 3. 可选：一键安全冻结酷我/优酷/唱吧/麦克风伴侣 4 个预装应用（100% 可逆，释放约 58+ MB RAM）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 freeze-bloat

# 4. 采集只读硬件、双联屏、内存大户与 VHAL 信息（保存至 diagnostics_output/）
./scripts/monza_adb_probe.sh <车机IP>:5555
```

5. 在车机屏幕确认界面与交互正常后，可按需设为默认桌面（自动备份原厂 `HOME` 桌面，随时一条命令回滚）：

```bash
# 设为默认桌面 (HOME)
./scripts/monza_adb_tune.sh -s <车机IP>:5555 set-home

# 随时一键恢复原厂桌面
./scripts/monza_adb_tune.sh -s <车机IP>:5555 restore-home
```

## 使用方法

### 桌面交互说明

- **左侧座舱主控区**：
  - **单行日期与大号时钟**：清晰展示当前年月日、星期与时间。
  - **CarPlay 音乐媒体控制卡**：授权通知监听后自动展示当前播放歌名、歌手与封面；支持**上一首 / 播放暂停 / 下一首**切歌控制（兼容酷我、原厂蓝牙等），点击卡片顶部直接进入音乐应用。
  - **高德地图 & Apple CarPlay 双大磁贴**：自动智能匹配导航与手机互联/电话应用，**长按**任意大磁贴可自定义绑定已安装的任意 App。
  - **大号易拖拽亮度滑块**：对应科鲁泽原生 `10–255` 亮度区间，带大号 `-` / `+` 按钮与粗圆点滑块（授权 `WRITE_SETTINGS` 后直接调系统亮度，未授权时平滑回退到窗口亮度）。
- **右侧横向分页应用网格**：默认 **`4×2` 超大图标**，左右滑动翻页，底部居中展示金色胶囊页码指示器（支持切换 `5×2`）；**长按**任意应用图标可查看原生应用详情或从桌面隐藏。
- **全局悬浮返回圆点**：常驻屏幕侧边，支持自由拖动并自动吸附左右边缘与记忆坐标，单击即可在任意第三方应用内触发系统返回。
- **实机诊断与设置页（`DiagnosticsActivity`）**：支持应用内 4 语言即时切换、左侧原厂 Dock 安全留白调节（`0–160 dp`）、`4×2` / `5×2` 列数切换、悬浮返回圆点开关、实时歌名权限引导、隐藏应用恢复以及一键复制/导出 `monza_probe_report.txt`。

### ADB 工具脚本参考

| 脚本 / 子命令 | 说明 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | 纯只读采集 `getprop`、`wm size`/`density`、`dumpsys display`/窗口、`meminfo`、`HOME` 候选、`car_service` 及 App 导出报告，写入已忽略的 `diagnostics_output/`。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | 安装 Debug / Release APK（`adb install -r -d`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | 授予 `WRITE_SETTINGS` 与 `SYSTEM_ALERT_WINDOW`，安全追加 `FloatingBackAccessibilityService` 与 `CockpitMediaListenerService`（保留原厂 `AppWatcherService` 不覆盖），并探测车控权限。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 自动备份原厂默认 `HOME` 组件并将默认桌面切换为 `MyChevrolet`。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | 一键恢复已备份的原厂默认桌面。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze-bloat` | 一键安全停用（`pm disable-user --user 0`，100% 可逆）4 个实车核验原厂预装影音/K 歌应用：酷我（`cn.kuwo.kwmusiccar`）、优酷（`com.youku.car`）、唱吧（`com.changba.sd`）、麦克风伴侣（`com.loostone.puremic`）；不影响蓝牙音乐、收音机、CarPlay、高德与倒车影像。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze-bloat` | 一键全部恢复上述 4 个原厂预装应用（`pm enable`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | 使用可逆命令 `pm disable-user --user 0 <pkg>` 停用指定非核心包（内置白名单，禁止冻结 SystemUI / Car / Settings / Phone 等核心系统包）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <pkg>` | 重新启用之前停用的指定应用（`pm enable <pkg>`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] status` | 查看当前默认桌面、已停用包列表、系统剩余内存与 `MyChevrolet` 内存 PSS 占用。 |

## 项目结构

```text
MyChevrolet/
├── automotive/                                  # 单模块 Android Automotive 应用
│   ├── build.gradle.kts                         # SDK 28–33、Java 17、android.car、ViewBinding
│   ├── automotive.jks                           # 车机覆盖安装依赖的固定签名文件
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # HOME 桌面、distractionOptimized、无障碍与媒体监听声明
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # 全局 Application 与 onTrimMemory 缓存收缩
│       │   │   ├── base/BaseBindingActivity.kt  # 泛型反射 ViewBinding 基类与 Insets 适配
│       │   │   ├── car/                         # VehicleState、GearMapper、CarVehicleController（VHAL + 倒车广播）
│       │   │   ├── data/LauncherPrefs.kt        # 语言、Dock 留白、列数、悬浮返回、双磁贴与隐藏应用存储
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector 实机采集器
│       │   │   ├── entity/AppInfoEntity.kt      # 轻量化应用信息实体
│       │   │   ├── ext/ViewExt.kt               # 显隐与节流点击扩展
│       │   │   ├── media/MediaCockpitController.kt # 双通道 MediaSession + AudioManager 媒体控制
│       │   │   ├── service/                     # FloatingBackAccessibilityService、CockpitMediaListenerService
│       │   │   ├── ui/                          # MainActivity、AppPageAdapter、DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache、BrightnessHelper、LocaleHelper、LogUtils、ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel、AppPaginationHelper、CockpitShortcutResolver
│       │   └── res/                             # 零位图 XML 资源、values-h600dp 实车尺寸与 4 语文案
│       └── test/                                # JVM 单元测试（GearMapperTest、AppPaginationHelperTest、CockpitShortcutResolverTest）
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 2024 款科鲁泽实车核验硬件、屏幕与系统档案
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 上车安装、探测与 4 应用一键冻结指南
│   ├── MONZA_2024_REAL_CAR_DEBUG_NOTES.md       # 实车调试踩坑手册、ADB 授权弹窗秘籍与 DNS 修复
│   ├── MONZA_2024_APPS_AND_TOOLS.md             # 核验可用的车机横屏软件与调试工具下载清单
│   └── images/                                  # 架构图与最新实车 / 160 dpi 模拟器多语言截图
├── scripts/
│   ├── monza_adb_probe.sh                       # 纯只读车机实机探测脚本
│   └── monza_adb_tune.sh                        # 安全可逆 ADB 安装、授权、桌面切换与一键冻结脚本
├── .github/workflows/android.yml                # 推送 v* 标签自动构建 Release APK 的 CI
├── AGENTS.md                                    # AI 编码代理唯一可信源
└── CLAUDE.md                                    # 引用 @AGENTS.md
```

## 兼容性与已知限制

| 范围 | 状态 |
| --- | --- |
| Android 10（API 29）AAOS | 核心目标平台（`eemc21ap1_64_car`，已在实车 `1920 × 720 @ 160 dpi` 验证）；所有 API 30+/33+ 调用均做好 API 29 兼容分支。 |
| 3.0 GB RAM 内存约束 | 原厂系统常态可用约 `800–1180 MB` 内存，请避免引入大尺寸位图背景；可配合 `freeze-bloat` 一键释放约 58+ MB 后台常驻内存。 |
| 双联屏仪表与 VHAL 实测真相 | 实车验证：左侧液晶仪表运行在独立 MCU/RTOS 域（安卓侧仅暴露 `Display#0`），标准 AAOS 挡位/车速属性为 `Toy Vehicle` 模拟桩，真实 MCU 属性 `0x2870xxxx` 受系统签名保护。因此首页聚焦媒体控制 + 高德/CarPlay，不再接入模拟挡位与车速。 |
| 手机热点第三方 App 联网故障 | 连接 iPhone 热点时，其下发的 IPv6 链路本地 DNS（`fe80::...`）会触发 Android 10 `dnsresolver` 故障锁定导致 `UnknownHostException`，启用系统原生私人 DNS（`dns.alidns.com`）即可彻底解决，详见 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)。 |
| 签名文件（`automotive/automotive.jks`） | Debug 与 Release 共用固定签名以保证车机原地覆盖安装，请勿替换或重新生成。 |
| ProGuard / R8 代码混淆 | 当前关闭（`isMinifyEnabled = false`）；后续若开启需为 `BaseBindingActivity` 与 `ViewBindingUtil` 的 ViewBinding 反射补充 keep 规则。 |

## 常见问题

<details>
<summary><b>23–25 款科鲁泽连上 WIFI ADB 一直显示 unauthorized、不弹授权框怎么办？</b></summary>

先拨号 `*#111#*` 点 **`WIFI ADB`** 等车机重启，再拨号 `*#111#*` 进入 **`原生设置入口`** 开启开发者选项，打开 **`模拟辅助显示设备` → `480P (安全)`**。连同一热点执行 `adb connect <车机IP>:5555` 后，在车机屏幕**双指缩放 480P 模拟小窗**即可顶出「允许 USB 调试吗？」弹窗。完整步骤与排障见 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](docs/MONZA_2024_REAL_CAR_DEBUG_NOTES.md)。
</details>

<details>
<summary><b>切换默认桌面或冻结预装应用后，如何一键恢复原厂状态？</b></summary>

运行 `./scripts/monza_adb_tune.sh -s <车机IP>:5555 restore-home` 即可一键切回备份的原厂 `HOME` 桌面；运行 `./scripts/monza_adb_tune.sh -s <车机IP>:5555 unfreeze-bloat` 可秒级恢复酷我、优酷、唱吧与麦克风伴侣。
</details>

<details>
<summary><b>桌面最左侧被原厂 5 图标垂直 Dock 遮挡怎么办？</b></summary>

点击首页右上角 **「诊断与设置」**，拖动左侧的 **「原厂左侧常驻 Dock 避让留白」** 滑块（`0–160 dp`）即可实时微调安全区并持久化保存。
</details>

<details>
<summary><b>第三方 App 连 iPhone 热点提示「网络不佳 / 无法发送验证码」是车机封网吗？</b></summary>

实车排查确认车机**并未封禁**第三方 App 的 Wi-Fi 联网，根因是 iPhone 热点 IPv6 DNS 导致 Android 10 `dnsresolver` 报 `BROKEN`。执行两条原生加密 DNS 命令即可彻底解决（内置 4G 与 Wi-Fi 热点均可用）：

```bash
adb -s <车机IP>:5555 shell settings put global private_dns_mode hostname
adb -s <车机IP>:5555 shell settings put global private_dns_specifier dns.alidns.com
```
</details>

## 路线图

- [x] 2024 款科鲁泽实车标定（`1920 × 720 @ 160 dpi`、`164 px` 左侧原厂 Dock、`60 px` 状态栏、`values-h600dp` 实车大字号大图标）
- [x] CarPlay 风格双栏宽屏座舱：双通道音乐媒体控制卡（`MediaSessionManager` + `AudioManager` 兜底）、可自定义高德/CarPlay 双大磁贴、大号 `10–255` 亮度条、`4×2` / `5×2` 分页网格
- [x] 内置 `78dp` 全局可拖动悬浮返回圆点（`FloatingBackAccessibilityService`），与原厂 `AppWatcherService` 安全共存
- [x] 3.0 GB RAM 极致瘦身（零位图 XML UI + `4 MB` 有界 LRU 图标缓存 + 4 个原厂预装应用一键 `freeze-bloat` / `unfreeze-bloat`）
- [x] 应用内 4 语言即时切换（`English` / `简体中文` / `日本語` / `한국어`）、`distractionOptimized` 行车显示、专属座舱图标与 `DiagnosticsActivity` 探针
- [x] 完整实车踩坑手册、iPhone 热点 DNS 修复方案与核验可用的车机横屏软件下载清单
- [ ] 可选应用列表拖拽排序与低内存主题配色切换
- [ ] 根据亮度或日落时段自动切换昼夜座舱主题

## 贡献指南

欢迎参与贡献。提交改动前请先阅读 [AGENTS.md](AGENTS.md) 了解项目约定与实车约束：

1. Fork 本仓库。
2. 创建功能分支：`git checkout -b feat/my-feature`。
3. 使用 JDK 17 执行 `./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug` 完成校验。
4. 使用 [Conventional Commits](https://www.conventionalcommits.org/) 规范提交，切勿提交包含真实 VIN 码或序列号的实拍照片与探测报告（`images/` 与 `diagnostics_output/` 已配置忽略）。
5. 提交 Pull Request 并说明改动与验证情况。

## 作者

**Xin Vance** ([@xinpengfei520](https://github.com/xinpengfei520))

## 许可证

本项目基于 **MIT License** 开源，完整条款请参见 [LICENSE](LICENSE)。

```text
MIT License
Copyright (c) 2024-2026 Xin Vance
```

## 致谢

- [android/car-samples](https://github.com/android/car-samples) — Android Automotive OS 车载 API 参考示例
- [BRV](https://github.com/liangjingkanji/BRV) 与 [XWidget](https://gitee.com/pichs/xwidget) — Android UI 辅助组件库
- [Apple CarPlay](https://developer.apple.com/cn/carplay/) — 座舱人机交互与界面布局灵感

---

如果这个项目对你有帮助，欢迎点一颗 ⭐ 支持。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/MyChevrolet&type=Date)](https://star-history.com/#xinpengfei520/MyChevrolet&Date)
