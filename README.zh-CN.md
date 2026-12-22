# MyChevrolet

**面向 2024 款雪佛兰科鲁泽双联屏车机的 CarPlay 风格自定义桌面与安全可逆 ADB 诊断调优工具集。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="MyChevrolet 系统架构图" width="100%" />
</p>

<p align="center">
  <sub>MyChevrolet 分层架构：CarPlay 风格双栏座舱 UI、3 GB 内存有界图标缓存、带异常隔离的 Android Car API / VHAL 探针以及安全可逆的科鲁泽 ADB 工具集。</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/MyChevrolet/releases/latest">
    <img src="https://img.shields.io/badge/Download_v1.0.1-success?style=for-the-badge" alt="下载 MyChevrolet" />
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

2024 款雪佛兰科鲁泽搭载双 10.25 英寸宽屏双联屏，底层为 64 位 Android 10 车机系统（`eemc21ap1_64_car`、联发科 8 核、3.0 GB RAM）。由于原厂系统在常态下已占用约 2.2 GB 内存（可用仅约 800 MB），且中控屏左侧常驻原厂 5 图标垂直 Dock 栏，通用手机桌面装上车机后往往会出现左侧被遮挡、大背景图内存飙升、以及调用车载接口闪退等问题。

**MyChevrolet** 完全围绕科鲁泽的真实硬件与系统约束设计：采用零位图背景的 CarPlay 风格双栏宽屏桌面、具备完备权限与空安全隔离的 `android.car` 车控与内置 VHAL/双屏探针，并配套不触碰 `/system` 分区的安全可逆 ADB 调优脚本。

## 功能特性

- ✅ **CarPlay 风格双栏宽屏座舱** — 左侧集成时钟日期、实时挡位与车速、3 GB 内存水位监控、10–255 屏幕亮度滑块与 4 格快捷置顶入口；右侧采用横向分页应用网格（支持 `4×2` / `5×2`）。
- ✅ **3.0 GB 低内存极致优化** — 彻底摒弃高分辨率位图背景（纯 XML 深色座舱渐变与圆角玻璃卡片），并通过 `96×96 px` / `4 MB` 有界 LRU 图标缓存（`AppIconCache`）配合 `onTrimMemory` / `onLowMemory` 自动回收。
- ✅ **原厂左侧常驻 Dock 避让适配** — 自动监听系统 `WindowInsets`，并提供实时生效且持久化的左侧额外留白滑块（`0–160 dp`），防止界面内容与原厂 5 图标垂直 Dock 重叠。
- ✅ **安全车控与防并发换挡 HUD** — `CarVehicleController` 隔离空指针与 `SecurityException`，支持监听 `CURRENT_GEAR` 与 `PERF_VEHICLE_SPEED`，内置防竞态居中换挡大字浮层与点击循环演示（`P/R/N/D`）。
- ✅ **内置车机实机诊断探针** — `DiagnosticsActivity` 一键扫描全量 `DisplayManager` 屏幕、实测 `WindowInsets`、实时 RAM 与进程 PSS、完整 VHAL 与厂商自定义 Vendor 属性以及原厂包名，支持一键复制与导出 `monza_probe_report.txt`。
- ✅ **App 四语国际化与专属座舱图标** — 与 README 保持一致的 `English`、`简体中文`、`日本語`、`한국어` 四套原生界面文案，支持 `distractionOptimized` 行驶防锁屏显示与定制深色座舱 Adaptive Icon。
- ✅ **安全可逆 ADB 探测与调优脚本** — 提供纯只读硬件探测脚本（[monza_adb_probe.sh](scripts/monza_adb_probe.sh)）和可逆调优脚本（[monza_adb_tune.sh](scripts/monza_adb_tune.sh)），切换默认桌面时自动备份原厂 `HOME` 支持一键回滚，冻结进程内置核心系统包白名单保护。

## 界面预览

以下截图均采自按 2024 款雪佛兰科鲁泽参数（`1920 × 720`、`213 dpi`、`3 GB RAM`）配置的 Android Automotive OS 车机模拟器：

| CarPlay 风格双栏座舱首页（简体中文） | 行驶态实时换挡 HUD（`D 挡 · 59 km/h`） |
| :---: | :---: |
| ![简体中文座舱首页](docs/images/screenshot_dashboard_zh.webp) | ![行驶态换挡 HUD](docs/images/screenshot_gear_hud.webp) |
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
    STATE[状态、缓存与偏好层<br/>AppListViewModel · AppPaginationHelper · AppIconCache · LauncherPrefs]
    CAR[车控遥测与实机探针层<br/>CarVehicleController · GearMapper · MonzaDiagnosticsCollector · BrightnessHelper]
    SYS[2024 科鲁泽 AAOS 与 ADB 工具集<br/>eemc21ap1_64_car API 29 · CarService/VHAL · monza_adb_probe.sh · monza_adb_tune.sh]

    UI -->|StateFlow 与 Intent| STATE
    UI -->|遥测状态与探针| CAR
    STATE -->|PackageManager 与 SharedPrefs| SYS
    CAR -->|android.car 与系统服务| SYS
```

- **座舱 UI 层**（`ui/`、`base/`）：继承 `BaseBindingActivity<VB>`，严格按 `initView() → initObserver() → initData()` 顺序初始化，并保留透明系统栏与 `WindowInsets` 回调。
- **状态、缓存与偏好层**（`vm/`、`data/`、`utils/`）：在 `Dispatchers.IO` 下通过 `Mutex.withLock` 扫描桌面应用并预降采样图标至 `4 MB` LRU 缓存，持久化保存左侧 Dock 留白、网格列数、置顶与隐藏应用。
- **车控遥测与实机探针层**（`car/`、`diagnostics/`）：安全订阅标准 `VehiclePropertyIds`，同时通过 `CarPropertyManager.getPropertyList()` 全量枚举标准与 Vendor（`0x20000000`）属性，支撑后续分阶段深度车控对接。
- **延伸文档**：详见 [docs/MONZA_2024_HARDWARE_PROFILE.md](docs/MONZA_2024_HARDWARE_PROFILE.md)、[docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md) 与 [AGENTS.md](AGENTS.md)。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 目标实车车机 | 2024 款雪佛兰科鲁泽（`eemc21ap1_64_car`，Android 10 / API 29，ARM64，3.0 GB RAM） |
| Android SDK 兼容 | `minSdk = 28`、`compileSdk = 33`、`targetSdk = 33`、`useLibrary("android.car")` |
| 编译工具链 | JDK 17、Gradle Wrapper `8.0`、Android Gradle Plugin `8.0.2`、Kotlin `1.8.0` |
| 主机调试工具 | `adb`（`Android platform-tools`），用于 WiFi ADB / USB ADB 安装与实机探测 |

## 安装集成

### 方式一：安装预编译版本

从 [GitHub Releases](https://github.com/xinpengfei520/MyChevrolet/releases/latest) 下载最新 Release APK（注：已发布标签对应对应时刻的发布快照；如需体验最新的第一阶段双联屏桌面与实机诊断探针，请使用下方源码构建方式）。

通过 WiFi ADB 或 USB ADB 安装：

```bash
adb install -r automotive-release.apk
```

### 方式二：从源码构建

请先确保本机已配置 **JDK 17** 与 **Android SDK（Platform 33）**（通过 `JAVA_HOME`、`ANDROID_HOME` 或 `local.properties`）：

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

完整上车实操指南见 [docs/MONZA_2024_ADAPTATION_GUIDE.md](docs/MONZA_2024_ADAPTATION_GUIDE.md)：

1. 在车机原厂电话拨号盘输入 `*#111#*` 并按**拨号键**进入工程模式。
2. 将电脑与车机连入同一手机热点，点击开启 **`WIFI ADB`**（或通过 **`ADB模式切换`** 使用 USB ADB）。
3. 在电脑端执行安装、安全授权与只读实机探测：

```bash
# 1. 安装最新构建的 APK
./scripts/monza_adb_tune.sh -s <车机IP>:5555 install

# 2. 授予系统亮度写入权限并检测车控权限状态
./scripts/monza_adb_tune.sh -s <车机IP>:5555 grant

# 3. 采集只读硬件、双联屏、内存大户与 VHAL 信息（保存至 diagnostics_output/）
./scripts/monza_adb_probe.sh <车机IP>:5555
```

4. 在车机屏幕确认界面显示与交互正常后，可按需设为默认桌面（脚本会自动备份原厂 `HOME` 桌面，随时支持一条命令回滚）：

```bash
# 设为默认桌面 (HOME)
./scripts/monza_adb_tune.sh -s <车机IP>:5555 set-home

# 随时一键恢复原厂桌面
./scripts/monza_adb_tune.sh -s <车机IP>:5555 restore-home
```

## 使用方法

### 桌面交互说明

- **左侧座舱仪表栏**：实时显示时间日期、挡位/车速与 3 GB 内存水位。点击**挡位卡片**可循环演示 `P → R → N → D` 换挡大字浮层；点击**车速/内存区**或右上角**「诊断与设置」**按钮可进入 `DiagnosticsActivity`。
- **屏幕亮度滑块**：对应科鲁泽原生 `10–255` 亮度区间（授予 `WRITE_SETTINGS` 后直接调节全局亮度，未授权时平滑回退到当前窗口亮度）。
- **横向分页应用网格**：支持左右滑动，也提供底部**「上一页 / 下一页」**大按钮便于行车颠簸时点按。**长按**任意应用图标可将其置顶/取消置顶到左侧 4 格快捷栏、打开原生应用详情或从桌面隐藏。
- **实机诊断与设置页（`DiagnosticsActivity`）**：可实时拖动调节左侧原厂 Dock 安全留白（`0–160 dp`）、切换 `4×2` / `5×2` 网格、恢复隐藏应用、浏览 VHAL/双屏/内存探测详情并一键导出 `monza_probe_report.txt`。

### ADB 工具脚本参考

| 脚本 / 子命令 | 说明 |
| --- | --- |
| `./scripts/monza_adb_probe.sh [IP:5555]` | 纯只读采集 `getprop`、`wm size`/`density`、`dumpsys display`/窗口、`meminfo`、`HOME` 候选、`car_service` 及 App 导出报告，写入已忽略的 `diagnostics_output/`。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] install [apk]` | 安装 Debug / Release APK（`adb install -r -d`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] grant` | 通过 `appops` 授予 `WRITE_SETTINGS` 并探测车控运行时权限。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] set-home` | 自动备份原厂默认 `HOME` 组件并将默认桌面切换为 `MyChevrolet`。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] restore-home` | 一键恢复已备份的原厂默认桌面。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] freeze <pkg>` | 使用可逆命令 `pm disable-user --user 0 <pkg>` 停用非核心预装包（内置白名单，禁止冻结 SystemUI / Car / Settings / Phone 等核心系统包）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] unfreeze <pkg>` | 重新启用之前停用的应用（`pm enable <pkg>`）。 |
| `./scripts/monza_adb_tune.sh [-s IP:5555] status` | 查看当前默认桌面、已停用包列表、系统剩余内存与 `MyChevrolet` 内存 PSS 占用。 |

## 项目结构

```text
MyChevrolet/
├── automotive/                                  # 单模块 Android Automotive 应用
│   ├── build.gradle.kts                         # SDK 28–33、Java 17、android.car、ViewBinding
│   ├── automotive.jks                           # 车机覆盖安装依赖的固定签名文件
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml              # HOME 桌面声明、车控权限与 queries
│       │   ├── java/com/vance/xin/my/chevrolet/
│       │   │   ├── App.kt                       # 全局 Application 与 onTrimMemory 缓存收缩
│       │   │   ├── base/BaseBindingActivity.kt  # 泛型反射 ViewBinding 基类与 Insets 适配
│       │   │   ├── car/                         # VehicleState、GearMapper、CarVehicleController
│       │   │   ├── data/LauncherPrefs.kt        # Dock 留白、列数、置顶与隐藏偏好存储
│       │   │   ├── diagnostics/                 # MonzaDiagnosticsCollector 实机采集器
│       │   │   ├── entity/AppInfoEntity.kt      # 轻量化应用信息实体
│       │   │   ├── ext/ViewExt.kt               # 显隐与节流点击扩展
│       │   │   ├── ui/                          # MainActivity、AppPageAdapter、DiagnosticsActivity
│       │   │   ├── utils/                       # AppIconCache、BrightnessHelper、LogUtils、ViewBindingUtil
│       │   │   └── vm/                          # AppListViewModel、AppPaginationHelper
│       │   └── res/                             # 零位图 XML 座舱背景与横屏布局资源
│       └── test/                                # JVM 单元测试（GearMapperTest、AppPaginationHelperTest）
├── docs/
│   ├── MONZA_2024_HARDWARE_PROFILE.md           # 2024 款科鲁泽脱敏硬件与系统档案
│   ├── MONZA_2024_ADAPTATION_GUIDE.md           # 上车安装、探测与安全调优指南
│   └── images/architecture.webp                 # 顶部系统架构图
├── scripts/
│   ├── monza_adb_probe.sh                       # 纯只读车机实机探测脚本
│   └── monza_adb_tune.sh                        # 安全可逆 ADB 安装、桌面切换与调优脚本
├── .github/workflows/android.yml                # 推送 v* 标签自动构建 Release APK 的 CI
├── AGENTS.md                                    # AI 编码代理唯一可信源
└── CLAUDE.md                                    # 引用 @AGENTS.md
```

## 兼容性与已知限制

| 范围 | 状态 |
| --- | --- |
| Android 10（API 29）AAOS | 核心目标平台（`eemc21ap1_64_car`）；所有 API 30+/33+ 调用均已做好 API 29 兼容分支。 |
| 3.0 GB RAM 内存约束 | 原厂系统常态仅余约 800 MB 可用内存，请保持桌面轻量化，避免引入高分辨率位图背景或常驻重型组件。 |
| 车控遥测（`CAR_POWERTRAIN` / `CAR_SPEED`） | 部分 AAOS 车机将其设为 `signature\|privileged` 权限，或通过厂家私有 MCU 服务下发挡位/车门/空调信号；需上车运行 `DiagnosticsActivity` 与 `monza_adb_probe.sh` 实测确认。 |
| 原厂侧载与自带 4G 白名单策略 | 原厂定向车联网 4G 流量白名单与系统级侧载策略由车厂/运营商控制。重度在线导航与影音建议优先搭配原厂内置 Apple CarPlay、百度 CarLife 或华为 HiCar 使用。 |
| 签名文件（`automotive/automotive.jks`） | Debug 与 Release 共用固定签名以保证车机原地覆盖安装，请勿替换或重新生成。 |
| ProGuard / R8 代码混淆 | 当前关闭（`isMinifyEnabled = false`）；后续若开启需为 `BaseBindingActivity` 与 `ViewBindingUtil` 的 ViewBinding 反射补充 keep 规则。 |

## 常见问题

<details>
<summary><b>如何在 2024 款雪佛兰科鲁泽车机上进入工程模式？</b></summary>

打开车机原厂电话拨号盘，输入 `*#111#*` 后按拨号键即可进入工程模式，内部提供 `WIFI ADB`、`ADB模式切换`、`原生设置入口` 与 `工厂设置` 等选项。
</details>

<details>
<summary><b>切换默认桌面后如何一键恢复原厂雪佛兰桌面？</b></summary>

运行 `./scripts/monza_adb_tune.sh -s <车机IP>:5555 restore-home` 即可一键切回备份的原厂 `HOME` 桌面；也可以直接在车机进入 **「诊断与设置 → 打开系统默认桌面设置 (HOME)」** 手动切回。
</details>

<details>
<summary><b>桌面最左侧被原厂 5 图标垂直 Dock 遮挡怎么办？</b></summary>

点击首页右上角 **「诊断与设置」**，拖动左侧的 **「原厂左侧常驻 Dock 避让留白」** 滑块（`0–160 dp`）即可实时微调安全区并持久化保存。
</details>

<details>
<summary><b>在普通 Android 模拟器上运行为什么挡位和车速显示 "--"？</b></summary>

普通非 Automotive 模拟器没有 `android.car` `CarService` 与 VHAL 属性。`CarVehicleController` 会安全降级而不闪退；点击左侧**挡位卡片**即可循环演示 `P / R / N / D` 换挡大字浮层。
</details>

## 路线图

- [x] CarPlay 风格双栏宽屏桌面、横向分页网格（`4×2` / `5×2`）、快捷置顶与应用隐藏/恢复
- [x] 3.0 GB RAM 内存优化（零位图 XML 座舱主题 + `4 MB` 有界 LRU 图标缓存）
- [x] 容错隔离的 `CarPropertyManager` 车控封装、亮度滑块（`10–255`）与内置 `DiagnosticsActivity` VHAL/双屏探针
- [x] 完整英/中/日/韩四语应用内国际化、`distractionOptimized` 行车显示支持与自定义座舱图标
- [x] 安全可逆的 ADB 探测与调优脚本（`monza_adb_probe.sh` / `monza_adb_tune.sh`）
- [ ] 根据实车 `monza_adb_probe.sh` 数据精准标定分辨率、DPI 与原厂左侧 Dock 像素宽度
- [ ] 第二阶段基于实测 VHAL / MCU 通道接入更多车身状态（车门、空调、座椅加热、灯光）
- [ ] 可选媒体播放控制卡片（`MediaSessionManager`）与实测验证的安全内存瘦身方案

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
