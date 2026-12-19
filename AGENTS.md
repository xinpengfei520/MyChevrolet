# AGENTS.md

本文件是 **MyChevrolet** 仓库面向所有 AI 编码代理（Claude Code、Codex、Cursor、Antigravity 等）的**唯一可信源（Single Source of Truth）**。`CLAUDE.md` 仅通过 `@AGENTS.md` 引用本文件；后续新增或变更任何项目规范时，请**只修改 `AGENTS.md`**。

---

## 1. 项目概览

- **项目定位**：面向雪佛兰科鲁泽（Chevrolet MONZA）车机的 Android Automotive OS（AAOS）自定义桌面应用（Custom Launcher）。
- **核心能力**：
  - 本地已安装桌面应用的 6 列网格展示与点击启动。
  - 基于 Android Car API（`CarPropertyManager`）监听车辆换挡事件（`VehiclePropertyIds.CURRENT_GEAR`）并弹出挡位浮层提示。
- **规划方向**（见 `README.md`）：CarPlay 风格应用列表页面、完善换挡显示功能。
- **模块结构**：单应用模块 `:automotive`，包名 / `namespace` / `applicationId` 均为 `com.vance.xin.my.chevrolet`。

---

## 2. 技术栈与构建环境

| 项 | 当前配置 | 来源 |
|---|---|---|
| Gradle Wrapper | `8.0` | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin | `8.0.2` | `build.gradle.kts` |
| Kotlin | `1.8.0`（`kotlin.code.style=official`） | `build.gradle.kts`、`gradle.properties` |
| JDK | **Java 17**（`sourceCompatibility` / `targetCompatibility` / `jvmTarget = 17`） | `automotive/build.gradle.kts`、`.github/workflows/android.yml` |
| Android SDK | `minSdk = 28`、`compileSdk = 33`、`targetSdk = 33` | `automotive/build.gradle.kts` |
| 车载库 | `useLibrary("android.car")` | `automotive/build.gradle.kts` |
| UI 方案 | XML + ViewBinding + `BRV 1.5.2` + `XWidget 4.0.1`（非 Compose） | `automotive/build.gradle.kts` |
| 异步与架构 | Kotlin Coroutines `1.7.1` + `ViewModel` + `SharedFlow` | `automotive/build.gradle.kts` |

关键构建特性：
- `settings.gradle.kts` 启用了 `RepositoriesMode.FAIL_ON_PROJECT_REPOS`，已配置 `google()`、`mavenCentral()`、`https://jitpack.io`（`BRV` 依赖来源）；不要在子模块中声明 `repositories {}`。
- `gradle.properties` 启用了 `android.useAndroidX=true` 与 `android.nonTransitiveRClass=true`。
- `automotive/build.gradle.kts` 开启了 `viewBinding`、`buildConfig`、`packaging.dex.useLegacyPackaging = true`，`lint.abortOnError = false`，且 `debug` / `release` 均关闭混淆（`isMinifyEnabled = false`）并共用 `automotive/automotive.jks` 签名。
- 根工程声明了 KSP（`1.8.0-1.0.9`），但 `:automotive` 模块中当前处于注释未启用状态。

---

## 3. 常用命令与发布流程

执行 Gradle 前请确保使用 **JDK 17**，且已配置 Android SDK（`ANDROID_HOME` 或本地未入库的 `local.properties`）。

```bash
# 构建 Debug APK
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

CI 与发布（`.github/workflows/android.yml`）：
- 推送 `v*` 格式标签（如 `v1.0.2`）时自动在 `ubuntu-latest` + Temurin JDK 17 上执行 `./gradlew assembleRelease`，并将 Release APK 上传到 GitHub Release。
- 发版打 tag 前需先在 `automotive/build.gradle.kts` 中同步递增 `versionCode` 和 `versionName`。

---

## 4. 目录与架构地图

源码根目录：`automotive/src/main/java/com/vance/xin/my/chevrolet/`

- `App.kt`：自定义 `Application`，提供全局静态 `App.application`。
- `base/BaseBindingActivity.kt`：基于反射的泛型 ViewBinding 基类，负责沉浸式全屏（`StatusBar` + Sticky Immersive）、防连点（`isFastClick`），并在 `onCreate` 中按顺序调用 `initObserver()` → `initData()`。
- `ui/MainActivity.kt`：桌面入口 Activity（`MAIN` + `LAUNCHER`，`Theme.AppCompat.NoActionBar`）：
  - 使用 `BRV` 初始化 6 列应用网格，点击后以 `Intent.FLAG_ACTIVITY_NEW_TASK` 拉起目标应用。
  - 初始化 `Car.createCar(this)` 与 `CarPropertyManager`，注册 `VehiclePropertyIds.CURRENT_GEAR` 回调并在换挡时显示 1.2s 挡位浮层。
- `vm/AppListViewModel.kt`：在 `Dispatchers.IO` 查询所有 `ACTION_MAIN` + `CATEGORY_LAUNCHER` 应用，过滤自身包名后按首次安装时间排序，通过 `appInfoFlow`（`SharedFlow`）发射。
- `entity/AppInfoEntity.kt`：应用信息实体（自定义 `equals`/`hashCode`，不含 `icon`、`isEnable`、`installTime`）。
- `ext/ViewExt.kt`：View 显隐、位移动画与节流点击（`onThrottledClick`）扩展函数。
- `utils/`：
  - `ViewBindingUtil.kt`：泛型反射 `inflate` / `bind` 工具。
  - `StatusBar.kt`：沉浸式状态栏辅助类。
  - `LogUtils.kt`：受 `BuildConfig.DEBUG` 控制的日志封装。
  - `SystemHelper.kt`：应用启用状态/安装时间查询，以及反射调用定位开关与静默卸载等系统私有 API。
  - `OsUtils.java`：遗留 Java 系统参数/屏幕/网络/包管理器工具类。

布局与资源根目录：`automotive/src/main/res/`
- `layout/activity_main.xml`：全屏背景（`@mipmap/icon_automotive_page_bg`）+ `RecyclerView` + 居中挡位浮层 `XRoundTextView`。
- `layout/item_app.xml`：应用宫格项（`96dp` 圆角图标 `XRoundImageView` + `32dp` 应用名 `TextView`）。
- `values/{colors,strings,themes}.xml`：颜色、文案与主题定义。

---

## 5. 开发约定

- **语言规范**：新增业务代码一律使用 Kotlin 并遵循官方代码风格（`kotlin.code.style=official`），除非维护既有代码否则不新增 Java 文件；注释与文档默认使用中文。
- **UI 与车机适配**：
  - 沿用 XML + ViewBinding（继承 `BaseBindingActivity<VB>`）+ `BRV` + `XWidget`，未经用户明确要求不引入 Jetpack Compose 或大规模升级 AGP/Gradle/SDK。
  - 面向车机横屏触控场景，保持大图标、大字号与高可读性，列表点击使用 `onThrottledClick` 或 `isFastClick` 防止误触连点。
- **日志规范**：优先使用 `LogUtils`，避免在生产包输出无门控的裸 `Log.*` 调用。
- **签名与安全**：`automotive/automotive.jks` 为车机覆盖安装依赖的固定签名文件，未经用户明确指示**禁止修改、替换或重新生成**；禁止向仓库提交任何新增密钥、Token 或个人隐私凭证。
- **变更验证**：改动代码后尽量在 JDK 17 + Android SDK 环境下执行 `./gradlew :automotive:assembleDebug` 和 `./gradlew :automotive:testDebugUnitTest`；若当前环境缺少 JDK 17 或 Android SDK，必须如实说明未执行编译验证，不得伪造通过结果。

---

## 6. 已知陷阱与技术债（修改相关代码时务必注意）

1. **`BaseBindingActivity` 生命周期调用顺序**：基类 `onCreate()` 会先调用 `initObserver()` 再调用 `initData()`；当前 `MainActivity.initData()` 中在 `initView()` 后又手动调用了一次 `initObserver()`，导致流被重复订阅。新增页面或重构 `MainActivity` 时，应确保视图初始化先于流收集，且不重复注册订阅。
2. **Car API 容错与资源释放**：`Car.createCar(this)` 在非 AAOS 环境或 Car Service 异常时可能返回 `null`；`onDestroy()` 直接调用 `car.disconnect()` 若未初始化会抛异常，且建议在断开前先 `unregisterCallback`。另外 `showGear()` 连续换挡时，旧的 1200ms 延迟协程未取消，可能提前隐藏新挡位提示。
3. **Android 11+ 包可见性限制**：`targetSdk = 33`，当前 `AndroidManifest.xml` 的 `<queries>` 仅声明了浏览器/相机/图库与自身包名，未包含 `ACTION_MAIN` + `CATEGORY_LAUNCHER` 意图或 `QUERY_ALL_PACKAGES`，在 API 30+ 真实车机上可能影响第三方应用列表完整度。此外 Manifest 中 `CAR_POWERTRAIN` 权限存在重复声明。
4. **混淆与反射风险**：`BaseBindingActivity` 与 `ViewBindingUtil` 依赖泛型反射调用 ViewBinding 的 `inflate`/`bind`；若未来开启 `isMinifyEnabled = true`，必须在 `automotive/proguard-rules.pro` 中补充对应 keep 规则。
5. **现有工具类缺陷**：
   - `BaseBindingActivity.cancelFullScreen()` 未被 `initFullScreen()` 实际读取（内部硬编码 `isFullScreen = true`）。
   - `ViewExt.kt` 中的 `View.visibleOrGone(any: Any?)` 存在逻辑缺陷（仅最后一个 `Int` 分支的表达式生效，前面的 `Collection`/`String` 判断结果被丢弃），不要直接复用该方法。
   - `AppListViewModel.getLocalAppList()` 手动调用 `mutex.lock()` / `mutex.unlock()` 而未使用 `mutex.withLock`，异常时会导致死锁。
   - `SystemHelper.kt` 中的定位开关与静默卸载依赖隐藏私有 API，仅在系统权限 / Device Owner 环境下生效。
