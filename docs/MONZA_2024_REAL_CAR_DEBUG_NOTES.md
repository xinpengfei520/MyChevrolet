# 2024 款雪佛兰科鲁泽（Monza）实车调试经验与踩坑手册

> 本文档完整沉淀 2024 款雪佛兰科鲁泽（`eemc21ap1_64_car`，Android 10 / API 29，MTK 8 核，3.0 GB RAM，双 10.25 英寸双联屏）实车联调过程中的所有**验证结论、开启调试秘籍与踩坑排障方案**，所有车辆隐私信息（VIN、串号、MAC、手机号、个人热点名）均已脱敏。

---

## 一、如何打开调试模式并成功触发 ADB 授权弹窗（适用 23–25 款科鲁泽）

2023–2025 款科鲁泽原厂系统存在一个典型现象：开启 `WIFI ADB` 后电脑或手机连上 `5555` 端口会一直显示 `unauthorized`，但车机屏幕**不弹出「允许 USB 调试吗？」授权框**。

结合 B 站车友实测教程（参考视频：[BV1BpNzzBEHS](https://www.bilibili.com/video/BV1BpNzzBEHS/)）与本次实车验证，**最可靠的触发方法如下**：

### 完整步骤
1. **开启 WIFI ADB**：
   - 打开车机原厂电话拨号盘，输入 **`*#111#*`** 并点击拨号键进入工程模式；
   - 点击 **`WIFI ADB`**，车机系统会短暂卡顿并自动重启。
2. **开启开发者选项与模拟辅助显示窗口（关键触发器）**：
   - 重启后再次拨号 **`*#111#*`** 进入工程模式；
   - 点击 **`原生设置入口`** → `更多` → `系统` → `关于` → 连续点击版本号 **8 次** 开启开发者选项；
   - 返回进入 **`开发者选项`**，确认 **`USB 调试`** 已打开；
   - 下滑找到 **`模拟辅助显示设备`（Simulate secondary displays）**，选择 **`480P (安全)`**（此时屏幕左上角会出现一个可拖动的小窗 `叠加视图 #1`）。
3. **建立同一局域网并发起 ADB 连接**：
   - 手机开启个人热点，将车机 Wi-Fi 与电脑（或另一台装有「甲壳虫 ADB 助手」的安卓手机）连入同一热点；
   - 在电脑终端执行 `adb connect <车机IP>:5555`（或在甲壳虫 ADB 助手中点击搜索并连接车机地址）。
4. **双指缩放小窗，顶出隐藏的 RSA 授权弹窗**：
   - 在车机屏幕上用**双指缩放刚刚开启的「模拟辅助显示」小窗口**，原厂桌面 / SystemUI 会触发一次重载；
   - 重载后屏幕即会弹出「允许 USB 调试吗？」授权弹窗，勾选**一律允许使用这台计算机进行调试**并点击**允许**。
   - 若首次未弹出：在电脑端执行 `adb kill-server && adb start-server`（或甲壳虫右上角点击「重启 ADB 服务」）后重新连接，再重复双指缩放模拟小窗。
5. **授权成功后关闭模拟辅助显示窗口**：
   - 回到步骤 2 将 `模拟辅助显示设备` 改回 `无`，或直接在终端执行一条命令秒关：
     ```bash
     adb -s <车机IP>:5555 shell settings put global overlay_display_devices null
     ```

### 社区常见工具生态参考（按需）
> 经过可用性核验的车机横屏应用、GitHub 官方 Releases 与调试工具完整下载清单，见独立文档：[MONZA_2024_APPS_AND_TOOLS.md](./MONZA_2024_APPS_AND_TOOLS.md)。

车友社区常配合 ADB 使用的工具包括：
- **悬浮返回**：简悬浮 Pro（需配合权限狗 + MacroDroid 授权）——**本项目 `MyChevrolet` 已原生内置 78dp 全局侧边可拖动悬浮返回圆点**，通过 `./scripts/monza_adb_tune.sh grant` 一键安全启用，无需再叠装多款第三方工具。
- **高级权限与调优**：Shizuku（`adb shell sh /storage/emulated/0/Android/data/moe.shizuku.privileged.api/start.sh`）、MacroDroid（`WRITE_SECURE_SETTINGS`）、权限狗、系统界面调节器、Wavelet（开启传统模式调音与低音增强）。
- **第三方应用兼容性提示**：车友反馈百度地图 v21 最新版在部分版本车机上可能闪退（需回退旧版）；手机版竖屏 App（如 DeepSeek）虽可正常运行联网，但在宽屏车机上会以居中竖窗显示。

---

## 二、实车联调踩坑清单与已验证解决方案

### 1. macOS Sequoia：`ping` / `nc` 均通，但 `adb connect` 报 `No route to host`
- **现象**：车机与 Mac 在同一手机热点下，`ping <车机IP>` 和 `nc -z <车机IP> 5555` 均正常，但 `adb connect` 报错 `No route to host (65)`。
- **根因**：macOS Sequoia（15+）加强了「本地网络（Local Network）」权限管控，长期驻留的旧 `adb` 守护进程未继承新的网络访问权限。
- **解法**：重启本机 ADB 服务后再连：
  ```bash
  adb kill-server && adb start-server && adb connect <车机IP>:5555
  ```

### 2. USB 线直连、原生浏览器下载与蓝牙传包均不可用
- **实测结论**：
  - 普通 USB-A 转 Type-C 手机充电线无法在车机 USB Device 模式下与 Mac 完成主机-从机握手（有线调试需双公头 USB-A 线且依赖车机 OTG 口）；
  - 原厂原生浏览器拦截 APK 下载（Mac 局域网起静态页点击下载直接触发 `BrokenPipeError` 断连）；
  - 车机蓝牙屏蔽了 OPP 文件传输。
- **结论**：**WiFi ADB（`adb install -r`）是唯一稳定高效的安装与调试通路**。另外注意：车机切换到 Apple CarPlay 时可能临时接管 Wi-Fi 导致 WiFi ADB 断开，切回桌面重连热点即可。

### 3. 1920×720 @ 160dpi 实车屏幕与模拟器比例差异巨大
- **实车精确参数（`dumpsys display` + `WindowInsets` 实测）**：
  - 物理主屏 `Display#0`：**`1920 × 720 px`，`160 dpi`（`density = 1.0`，`1dp = 1px`），`58.7 Hz`**；
  - 左侧原厂常驻栏 `LeftCarNavigationBar`：精确 **`[0, 0][164, 720]`（宽 164 px）**；
  - 顶部状态栏 `StatusBar`：精确 **`[0, 0][1920, 60]`（高 60 px）**；
  - App 实际可用视口：**`1756 × 660 dp`**（`sw556dp`）。
- **踩坑**：213 dpi 模拟器视口高度仅约 `~380 dp`，而实车 `160 dpi` 视口高度高达 `660 dp`，导致常规 `14sp` 字体在实车仅 14 物理像素（极小），4×2 小图标会显得非常稀疏。
- **解法**：建立 `values-h600dp/dimens.xml` 专门面向实车大屏（`>= 600dp` 高度）放大全套字号、图标框（`136dp`）、滑块手柄（`42dp`）与悬浮返回圆点（`78dp`），同时在默认 `values/dimens.xml` 保留紧凑模拟器兼容。

### 4. `screencap` 截屏顶部 60px 呈“白条”的假象
- **现象**：用 `adb exec-out screencap -p` 抓取的 PNG 在白底图片查看器中顶部 60px 看起来像一条纯白横条。
- **根因**：经像素分析顶部 60px 实际为 `#00000000`（全透明 Alpha=0），在实车物理黑底 LCD 上叠加系统白色状态图标显示为正常黑底状态栏。
- **最佳实践**：Activity 统一使用 `Theme.AppCompat.NoActionBar` + `WindowCompat.setDecorFitsSystemWindows(window, true)` + 暗色状态栏底色，与原厂 `com.jsbd.launcher` 保持一致，避免内容顶入状态栏或左侧 Dock。

### 5. AAOS 行车模式锁屏拦截（`You can't use this feature while driving`）
- **根因**：未声明驾驶防分心优化标签的 Activity 在 AAOS 挂挡行车时会被 `CarPackageManagerService` 强制黑屏拦截。
- **解法**：在 `AndroidManifest.xml` 的 `MainActivity` 内显式添加：
  ```xml
  <meta-data
      android:name="distractionOptimized"
      android:value="true" />
  ```

### 6. 双联屏仪表盘架构 & 换挡/车速 VHAL 实测真相
- **左仪表盘架构实锤**：
  - `DisplayManager` 在安卓侧仅暴露 **1 块物理屏**（中控屏 `1920×720`），`InstrumentClusterService` 未绑定任何渲染器；
  - 左侧 10.25 寸液晶仪表运行在**独立的 MCU/RTOS 域**，直连整车 CAN 总线负责车速、转速、挡位与故障灯（满足车规功能安全 ASIL-B），安卓侧无法直接向仪表安装或绘制界面。
- **为什么换挡时安卓桌面挡位不动**：
  - 标准 AAOS `CURRENT_GEAR (0x11400401)` 与 `PERF_VEHICLE_SPEED (0x11600207)` 在本车上是 **AOSP 默认模拟桩**（实测 `INFO_MAKE = Toy Vehicle`、`INFO_FUEL_CAPACITY = 15000.0`），数值永驻 `P (4)` 和 `0.0`；
  - 真实 MCU 串口帧（`VehicleEmulator_v2_0`：`55 aa ...`）映射到了厂家私有 Vendor 属性 `0x2870xxxx`（受 `android.car.permission.CAR_VENDOR_EXTENSION` 的 `signature|privileged` 权限保护，普通第三方 APK 无法读取）；
  - 实车挂挡全过程串口抓包显示，MCU 仅向安卓侧实时推送了倒车信号 `0x2870002b (ID_MCU_VEHICLE_RVC)`，且由 `com.jsbd.rvcservice` 发出开放广播 `vehicle.system.broadcast`（`notification=backcar_view`, `status=valid/invalid`）。
- **产品决策**：既然左侧原厂仪表已原生 0 延迟展示真实挡位与车速，中控自定义桌面首页不再强接模拟挡位/车速，改为更实用的 **CarPlay 音乐媒体控制卡 + 高德地图/Apple CarPlay 双大磁贴**。

### 7. 全局悬浮返回圆点（`AccessibilityService`）的三个隐藏坑
1. **切勿覆盖 `enabled_accessibility_services`**：原厂已默认启用 `com.jsbd.systemui.plugin/.navigationbar.AppWatcherService`，通过 ADB 启用自研无障碍服务时必须以 `:` **追加**，绝不能覆盖清掉原厂服务！
2. **禁止在 `grant` 授权后执行 `am force-stop`**：Android 10 对某包执行 `am force-stop` 会顺带从 `enabled_accessibility_services` 移除该包的无障碍服务；覆盖安装请按 **`install -r` → `grant` → `am start`** 顺序执行。
3. **`TYPE_ACCESSIBILITY_OVERLAY` 坐标空间**：在本车上 WindowManager 为 `ty=2032` 分配的 `containing frame` 为 `[164, 60][1920, 720]`（与 `resources.displayMetrics` 的 `1756×660` 一致），若用 `getRealSize (1920×720)` 计算贴边 X 坐标会导致圆点超出右侧边距被轻微裁切；应统一基于 `resources.displayMetrics` 计算边距与吸附。

### 8. 第三方 App（如 DeepSeek）连 iPhone 热点提示「网络不佳 / `UnknownHostException`」
- **误区澄清**：经实机排查，**车机并未封禁第三方 App 的 Wi-Fi 联网，也不是缺少 `INTERNET` 权限**（`dumpsys network_management` 显示 `Firewall enabled: false`，`UID firewall rule: []`，`ping 223.5.5.5` 畅通无丢包）。
- **真实根因**：iPhone 个人热点向车机下发了两个 DNS——第一顺位是 IPv6 链路本地地址 `fe80::...`（Android 10 `dnsresolver` 64/64 全部报内部错误），第二顺位 `172.20.10.1` 一旦因热点抖动超时、成功率跌破 25%，就会被 `dnsresolver` 标为 **`BROKEN`** 锁定 30 分钟，导致所有域名解析直接抛出 `UnknownHostException`（甚至未标 `BROKEN` 时也会因反复先试 `fe80::` 导致每次请求卡顿 5~10 秒）。
- **已验证标准解法（零风险、双网通用、可随时还原）**：
  启用 Android 10 原生私人 DNS（DNS-over-TLS）指向阿里云公共 DNS：
  ```bash
  # 启用阿里云加密 DNS（实测车机内置 4G 与 iPhone 热点 Wi-Fi 均为 status{success}，延迟 ~60ms）
  adb -s <车机IP>:5555 shell settings put global private_dns_mode hostname
  adb -s <车机IP>:5555 shell settings put global private_dns_specifier dns.alidns.com

  # 如需随时恢复系统默认 DNS 策略
  adb -s <车机IP>:5555 shell settings put global private_dns_mode opportunistic
  adb -s <车机IP>:5555 shell settings delete global private_dns_specifier
  ```

### 9. 第三方竖屏手机 App 的 UI 适配问题
- **现象**：以官方原版 **DeepSeek（`com.deepseek.chat` v2.10.4）** 为例，下载自官网直链（`https://download.deepseek.com/apk/deepseek.apk`，22 MB，`arm64-v8a`，`minSdk 24`）后可顺利安装、收验证码并登录联网，但由于其声明锁定竖屏，在 `1920×720` 宽屏 AAOS 上会被系统居中以窄竖条显示，触控与阅读体验欠佳。
- **后续方向**：优先选择原生车载横屏版 App（如高德车机版、酷我/QQ 音乐车载版、哔哩哔哩车机版），或通过 CarPlay 使用手机端生态；若确需在车机原生运行 AI 助手，后续可考虑独立适配横屏大字的 WebView/轻量客户端或横屏旋转控制方案。

---

## 三、实车常用 ADB 调试速查命令

```bash
# 1. 重启本机 ADB（解决 macOS No route to host）并连接车机
adb kill-server && adb start-server && adb connect <车机IP>:5555

# 2. 编译、安装并一键安全授权（亮度 + 悬浮返回圆点 + 实时歌名监听）
JAVA_HOME="/Users/vancexin/Library/Java/JavaVirtualMachines/corretto-17.0.14/Contents/Home" \
ANDROID_HOME="$HOME/Library/Android/sdk" \
./gradlew :automotive:testDebugUnitTest :automotive:assembleDebug
./scripts/monza_adb_tune.sh -s <车机IP>:5555 install
./scripts/monza_adb_tune.sh -s <车机IP>:5555 grant
adb -s <车机IP>:5555 shell am start -n com.vance.xin.my.chevrolet/.ui.MainActivity

# 3. 关闭开发者选项「模拟辅助显示」小窗
adb -s <车机IP>:5555 shell settings put global overlay_display_devices null

# 4. 一键冻结 / 恢复 4 个原厂预装影音应用（酷我/优酷/唱吧/麦克风伴侣，约释放 58+ MB 内存）
./scripts/monza_adb_tune.sh -s <车机IP>:5555 freeze-bloat
./scripts/monza_adb_tune.sh -s <车机IP>:5555 unfreeze-bloat

# 5. 核验后台服务与内存水位（确保未覆盖原厂 BDSystemUIPlugin）
adb -s <车机IP>:5555 shell settings get secure enabled_accessibility_services
adb -s <车机IP>:5555 shell settings get secure enabled_notification_listeners
./scripts/monza_adb_tune.sh -s <车机IP>:5555 status

# 6. 核验 DNS 状态（排查连热点“网络不佳”）
adb -s <车机IP>:5555 shell dumpsys dnsresolver | grep -A 16 'NetId:'
```
