# AGENTS.md

本文件是 **MyChevrolet** 仓库面向所有 AI 编码代理（Claude Code、Codex、Cursor、Antigravity 等）的**唯一可信源（Single Source of Truth）**。`CLAUDE.md` 仅通过 `@AGENTS.md` 引用本文件；后续新增或变更任何项目规范时，请**只修改 `AGENTS.md`**。

---

## 1. 项目概览与目标实车画像

- **项目定位**：面向 **2024 款雪佛兰科鲁泽（Chevrolet MONZA）双联屏车机** 的自定义桌面（Custom Launcher）及配套安全可逆 ADB 调优工具集。
- **目标车机实拍硬件与系统画像**：
  - **车型与屏幕**：双 10.25 英寸宽屏双联屏（左全彩仪表 + 右中控触控屏），中控屏**左侧常驻原厂 5 图标垂直 Dock 栏**、右上角常驻状态栏。
  - **系统环境**：机型代号 `eemc21ap1_64_car`，**Android 10（API 29）**，64 位 ARM64，Linux 内核 `4.14.141+`，版本号 `QP1A.190711.020 test-keys`。
  - **硬件约束**：联发科 MTK 8 核（6×1.7GHz + 2 大核，PMIC `MT6358`）；**总 RAM 仅 3.0 GB，原厂系统常态已占约 2.2 GB（可用仅 ~800 MB）**。因此本应用必须严控内存与位图占用。
  - **工程模式与调试**：车机拨号盘输入 `*#111#*` 按拨号键可进入工程模式（含 `WIFI ADB`、`ADB模式切换`、`原生设置入口`、`工厂设置` 等；支持亮度 10–255 与档位/车速/车门/灯光/空调等信号回调；完整脱敏硬件与固件参数见 `docs/MONZA_2024_HARDWARE_PROFILE.md`）。
- **模块结构**：单应用模块 `:automotive`，包名 / `namespace` / `applicationId` 均为 `com.vance.xin.my.chevrolet`。

---

## 2. 技术栈与构建环境

| 项 | 当前配置 | 来源 |
|---|---|---|
| Gradle Wrapper | `8.0` | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin | `8.0.2` | `build.gradle.kts` |
| Kotlin | `1.8.0`（`kotlin.code.style=official`） | `build.gradle.kts`、`gradle.properties` |
| JDK | **Java 17**（`sourceCompatibility` / `targetCompatibility` / `jvmTarget = 17`） | `automotive/build.gradle.kts`、`.github/workflows/android.yml` |
| Android SDK | `minSdk = 28`、`compileSdk = 33`、`targetSdk = 33`（目标实车为 **API 29**） | `automotive/build.gradle.kts` |
| 车载库 | `useLibrary("android.car")` | `automotive/build.gradle.kts` |
| UI 方案 | XML + ViewBinding + `RecyclerView` (`PagerSnapHelper`) + `XWidget 4.0.1` + `BRV 1.5.2`（非 Compose） | `automotive/build.gradle.kts` |
| 异步与架构 | Kotlin Coroutines `1.7.1` + `ViewModel` + `StateFlow` / `SharedFlow` | `automotive/build.gradle.kts` |

关键构建特性：
- `settings.gradle.kts` 启用了 `RepositoriesMode.FAIL_ON_PROJECT_REPOS`，已配置 `google()`、`mavenCentral()`、`https://jitpack.io`；不要在子模块中声明 `repositories {}`。
- `gradle.properties` 启用了 `android.useAndroidX=true` 与 `android.nonTransitiveRClass=true`。
- `automotive/build.gradle.kts` 开启了 `viewBinding`、`buildConfig`、`packaging.dex.useLegacyPackaging = true`，`lint.abortOnError = false`，且 `debug` / `release` 均关闭混淆（`isMinifyEnabled = false`）并共用 `automotive/automotive.jks` 签名。
- 根工程声明了 KSP（`1.8.0-1.0.9`），但 `:automotive` 模块中当前未启用。

---

## 3. 常用命令、ADB 脚本与发布流程

执行 Gradle 前请确保使用 **JDK 17**，且已配置 Android SDK（`ANDROID_HOME` 或本地未入库的 `local.properties`）。

```bash
# 构建 Debug APK（产物：automotive/build/outputs/apk/debug/automotive-debug.apk）
./gradlew :automotive:assembleDebug

# 构建 Release APK（与 CI 一致，产物位于 automotive/build/outputs/apk/release/*.apk）
./gradlew assembleRelease

# 运行本地单元测试
./gradlew :automotive:testDebugUnitTest

# 运行车机/模拟器仪器测试
./gradlew :automotive:connectedDebugAndroidTest

# 运行 Lint 检查
./gradlew :automotive:lintDebug
```

配套实机 ADB 脚本与指南（详见 `docs/MONZA_2024_ADAPTATION_GUIDE.md`）：
- `scripts/monza_adb_probe.sh [IP:5555]`：纯只读实机探测，将分辨率/双屏 Display/Dock 窗口/3GB 内存大户/VHAL/原厂包名导出到 `diagnostics_output/`（已忽略提交）。
- `scripts/monza_adb_tune.sh [-s IP:5555] <install|grant|set-home|restore-home|freeze|unfreeze|status>`：安全可逆调优脚本（切换默认桌面自动备份原厂桌面，冻结进程内置核心系统包保护白名单）。

CI 与发布（`.github/workflows/android.yml`）：
- 推送 `v*` 格式标签（如 `v1.0.2`）时自动在 `ubuntu-latest` + Temurin JDK 17 上执行 `./gradlew assembleRelease`，并将 Release APK 上传到 GitHub Release。
- 发版打 tag 前需先在 `automotive/build.gradle.kts` 中同步递增 `versionCode` 和 `versionName`。

---

## 4. 目录与架构地图

源码根目录：`automotive/src/main/java/com/vance/xin/my/chevrolet/`

- `App.kt`：自定义 `Application`，提供全局 `App.application`，并在 `onTrimMemory` / `onLowMemory` 时自动收缩/清空图标 LRU 缓存。
- `base/BaseBindingActivity.kt`：泛型反射 ViewBinding 基类，生命周期严格按 `initView()` → `initObserver()` → `initData()` 顺序执行；保留透明系统栏与 `WindowInsets` 回调以适配原厂左侧常驻 Dock。
- `ui/`：
  - `MainActivity.kt`：支持设为默认桌面（`MAIN` + `HOME` + `DEFAULT` + `LAUNCHER`，`singleTask`）的 CarPlay 风格双栏首页：左侧为时间/挡位/车速/内存监控/亮度调节/4 格置顶快捷入口，右侧为 `PagerSnapHelper` 横向分页应用网格（支持长按置顶/详情/隐藏、动态包变更监听与防并发换挡大字浮层）。
  - `AppPageAdapter.kt`：固定 2 行 × 4/5 列等权 `GridLayout` 分页适配器，自适应超宽矮屏。
  - `DiagnosticsActivity.kt`：内置车机实机探针与双联屏偏好设置页（左侧 Dock 避让留白实时调节、网格列数、隐藏应用恢复、报告一键复制/导出）。
- `car/`：
  - `VehicleState.kt`：`CarConnectionStatus`、`GearPosition`、AOSP `VehicleGear` 与车速换算器 `GearMapper`、`CarPropertyProbeItem`。
  - `CarVehicleController.kt`：完整空安全与 `SecurityException` 隔离的 `CarPropertyManager` 封装，订阅 `CURRENT_GEAR` / `PERF_VEHICLE_SPEED` 并提供 `probeAllCarProperties()` 全量枚举标准与 Vendor VHAL 属性及模拟换挡演示。
- `diagnostics/MonzaDiagnosticsCollector.kt`：采集系统固件、全量 `DisplayManager` 屏幕与 Insets、3GB 内存水位、VHAL 枚举和原厂车载相关包名，支持导出至应用外部存储目录 `diagnostics/monza_probe_report.txt`。
- `data/LauncherPrefs.kt`：`SharedPreferences` 偏好存储（左侧 Dock 避让、网格列数、换挡浮层开关、置顶与隐藏应用）。
- `vm/`：
  - `AppListViewModel.kt`：使用 `Mutex.withLock` 在 `Dispatchers.IO` 扫描桌面应用并预降采样缓存图标，通过 `StateFlow<AppListUiState>` 发布。
  - `AppPaginationHelper.kt`：纯 Kotlin 应用过滤、车机场景智能推荐置顶与分页逻辑（已配单元测试）。
- `entity/AppInfoEntity.kt`：轻量化应用信息模型（不直接持有大尺寸 `Drawable`）。
- `utils/`：`AppIconCache.kt`（96×96 px / 4MB 上限有界 LRU 图标缓存）、`BrightnessHelper.kt`（10–255 系统亮度写入与窗口亮度兜底）、`ViewBindingUtil.kt`、`LogUtils.kt`、`StatusBar.kt`、`SystemHelper.kt`、`OsUtils.java`。
- `ext/ViewExt.kt`：View 显隐、位移动画与节流点击（`onThrottledClick`）。

资源根目录：`automotive/src/main/res/`
- `drawable/bg_cockpit_*.xml`、`bg_gear_*.xml`：纯 XML 渐变与圆角玻璃卡片背景（零位图内存占用）。
- `layout/activity_main.xml`、`item_app_page.xml`、`item_app.xml`、`item_pinned_app.xml`、`activity_diagnostics.xml`。

---

## 5. 开发约定

- **语言规范**：新增业务代码一律使用 Kotlin 并遵循官方代码风格（`kotlin.code.style=official`），除非维护既有代码否则不新增 Java 文件；注释与文档默认使用中文。
- **Android 10（API 29）与 3GB 内存红线**：
  - 所有 Android 11+ / 13+ API 调用（如 `PackageManager.ResolveInfoFlags`、`WindowInsetsController`）必须做好 API 29 兼容分支；`android.car` 调用只能使用 API 29 已存在的公开签名并做好 `Throwable` / `SecurityException` 兜底。
  - **禁止**引入超大静态位图背景（如高分辨率 PNG/WebP）；图标与图片资源必须控制解码尺寸并纳入有界缓存。
- **UI 与车机适配**：
  - 沿用 XML + ViewBinding（继承 `BaseBindingActivity<VB>`）+ `XWidget` / `RecyclerView`，未经用户明确要求不引入 Jetpack Compose 或大规模升级 AGP/Gradle/SDK。
  - 面向车机横屏触控场景，保持大触控区域与高可读性，列表点击使用 `onThrottledClick` 或 `isFastClick` 防止误触连点，并始终保留左侧原厂常驻 Dock 安全区适配。
- **日志、签名与隐私安全**：
  - 优先使用 `LogUtils`，避免在生产包输出无门控的裸 `Log.*` 调用。
  - `automotive/automotive.jks` 为车机覆盖安装依赖的固定签名文件，未经用户明确指示**禁止修改、替换或重新生成**。
  - `images/` 与 `diagnostics_output/` 包含真实车辆 VIN 码、序列号或实拍人像，已在 `.gitignore` 中忽略，**严禁**强制提交入库。
- **变更验证**：改动代码后尽量在 JDK 17 + Android SDK 环境下执行 `./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug`；若当前环境缺少 JDK 17 或 Android SDK，必须如实说明未执行编译验证，不得伪造通过结果。

---

## 6. 已知注意项与遗留代码提醒

1. **混淆与反射风险**：`BaseBindingActivity` 与 `ViewBindingUtil` 依赖泛型反射调用 ViewBinding 的 `inflate`/`bind`；若未来开启 `isMinifyEnabled = true`，必须在 `automotive/proguard-rules.pro` 中补充对应 keep 规则。
2. **车控权限与厂家私有通道**：`CAR_POWERTRAIN` / `CAR_SPEED` 在部分 AAOS 车机上属于 `signature|privileged` 权限，且厂家可能将部分信号（车门、空调、座椅加热等）放在私有 MCU 服务或广播中；需待实机运行 `DiagnosticsActivity` 与 `scripts/monza_adb_probe.sh` 后按实测结果做第二阶段精确对接。
3. **遗留工具类注意**：`SystemHelper.kt` 中的定位开关与静默卸载依赖隐藏私有 API，仅在系统权限 / Device Owner 环境下生效；`OsUtils.java` 属于早期遗留工具类，新增功能优先用 Kotlin 实现。
