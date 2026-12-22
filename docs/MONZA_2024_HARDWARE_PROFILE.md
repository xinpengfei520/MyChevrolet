# 2024 款雪佛兰科鲁泽（Chevrolet MONZA）实车硬件与系统档案

> 本档案由实车工程模式实拍信息与首次 WiFi ADB 实机探测数据整理脱敏而成（已剔除 VIN 码、序列号、MAC 地址及人像信息），作为本仓库长期硬件适配参考依据。详细实车调试排障与踩坑记录另见 [MONZA_2024_REAL_CAR_DEBUG_NOTES.md](./MONZA_2024_REAL_CAR_DEBUG_NOTES.md)。

---

## 1. 系统与固件基线

| 项目 | 实车参数 |
|---|---|
| 车型与形态 | 2024 款雪佛兰科鲁泽，双 10.25 英寸双联屏（左全彩液晶仪表 + 右中控触控屏） |
| 设备型号（Model） | `eemc21ap1_64_car`（64 位 ARM64 Android Automotive 平台） |
| Android 版本 | **Android 10（API 29）** |
| 安全补丁级别 | `2021-09-05` |
| Linux 内核 | `4.14.141+ #1 Wed Aug 24 08:25:07 UTC 2022` |
| Build 版本号 | `QP1A.190711.020 test-keys` |
| SOC 软件版本 | `4.66_20220824_3I521_OS` |
| MCU 软件版本 | `1.63_20220823_3I521_R_MB` |
| 屏端 TFT 硬件 / 软件版本 | 硬件 `v1.2` / 软件 `v2.12` |
| 主机硬件版本 | `v1.2` |
| 开发者选项状态 | 已开启；桌面备份密码未设置 |
| 内置 AOSP 10 系统组件 | `Dynamic System Updates`、`电话和短信存储`、`Messenger`（均为 Version 10 / Code 29）及 `边角刘海屏`、`双刘海屏` 等覆盖层 |

---

## 2. 硬件与性能红线

- **SoC 平台**：联发科 MediaTek 8 核 ARM64（`6 + 2` 架构）
  - `cpu0 ~ cpu5`：`1700000 kHz`（1.7 GHz）
  - `cpu6 ~ cpu7`：2 颗大核（实拍空闲/降频态 `909000 kHz`）
- **电源管理芯片（PMIC）**：`MT6358`（温控通道含 `mt6358tsbuck1~3`、`mtktsAP`、`mtktscpu`、`mtktspmic`、`mtktswmt`、`mtktspa` 等；实拍常态 CPU 约 50°C、AP 约 47°C、PMIC 约 45°C）
- **内存（核心约束）**：
  - **总 RAM：`3.0 GB`**（系统可见 `2827 MB`）
  - **原厂常态占用**：约 `1.65 ~ 2.2 GB`（可用余量约 `800 ~ 1180 MB`）；原厂桌面 `com.jsbd.launcher` 单进程即占约 `111 MB` PSS，本桌面控制在 `28 ~ 55 MB` PSS 以内。
  - **存储空间**：`/data` 分区总计 `12 GB`（实测可用约 `8.9 GB`）。
  - 开发结论：自定义桌面必须严控常驻内存，禁止加载高分辨率静态位图背景，图标必须降采样并放入有界 LRU 缓存。

---

## 3. 双联屏 UI 布局与系统常驻区域（ADB 实测值）

- **显示屏架构**：安卓侧 `DisplayManager` 仅暴露 **1 块物理屏**（中控屏 `Display#0`：`1920 × 720 px`，`160 dpi`，`density = 1.0`，`58.7 Hz`）；`InstrumentClusterService` 未绑定渲染器，左侧 10.25 寸全彩液晶仪表由独立 MCU/RTOS 域直接驱动。
- **右侧中控触控屏常驻区域（`WindowInsets` 实测）**：
  - 左侧常驻原厂垂直 5 图标 Dock 栏 `LeftCarNavigationBar`：**精确宽 `164 px`**（`[0, 0][164, 720]`），由 `com.android.systemui` + `com.jsbd.systemui.plugin` 承载；
  - 顶部状态栏 `StatusBar`：**精确高 `60 px`**（`[0, 0][1920, 60]`）；
  - **App 实际可用视口：`1756 × 660 dp`**（`sw556dp`）。
- **原厂软件生态栈**：JSBD（`com.jsbd.launcher` / `multimedia` / `btactivity` / `rvcservice` / `systemui.plugin`）+ Ecarx（`ecarx.settings` / `ecarx.debugtools`）+ MediaTek（含 `com.mediatek.duraspeed` 后台管理）+ 高德车机版（`com.autonavi.amapauto`）+ 酷我车机版（`cn.kuwo.kwmusiccar`）+ 手机互联（`com.njda.carplay` / `carlife` / `hicar`）。
- **开发结论**：所有自定义页面必须监听 `WindowInsets` 并使用 `values-h600dp/dimens.xml` 适配 `160 dpi` 实车大字号与大图标；左侧原厂 Dock 无系统返回键，需通过全局悬浮返回圆点弥补。

---

## 4. 工程模式入口与可用调试能力

- **进入方式**：原厂电话拨号盘输入 **`*#111#*`** 后按**拨号键**。
- **工程模式主界面入口**：
  - 调试与系统：`WIFI ADB`、`ADB模式切换`、`原生设置入口`、`工厂设置`、`打开原生文件管理器`、`打开原生浏览器`、`打开NCM`
  - 信息查询：`MMI主机串号显示`、`主机软件版本信息`、`VIN码显示`、`二维码`、`CPU频率和温度信息`、`版本号查看`、`打开收音机标定`
  - 亮度调节：`显示屏亮度调节` 滑块，有效区间 **`10 ~ 255`**（实拍默认 `204`）
- **工厂设置页扩展能力**：
  - 联发科调试：`MTK LOGGER`、`ENGINEERMODE`
  - 日志与抓包：`开启/关闭日志`、`日志等级`、`拷贝IHU日志`、`拷贝蓝牙日志`、`蓝牙HCI日志`、`拷贝MAP日志`、`获取性能数据`、`音频DUMP`、`截屏`
  - 硬件检测与维护：`屏幕检测`、`触摸屏检测`、`按键检测`、`麦克风音量调节`、`功放静音/解除`、`屏幕MCU升级`、`MCU升级`、`U盘升级`、`AVM数据拷贝/恢复`、`设置语言`、`恢复出厂设置`

---

## 5. 实车车控 VHAL 与 MCU 信号探测结论

经上车运行 `DiagnosticsActivity` 与 `dumpsys car_service` / `VehicleEmulator_v2_0` 实测确认：

- **标准 AAOS VHAL 为模拟桩**：标准 `CURRENT_GEAR (0x11400401)` 与 `PERF_VEHICLE_SPEED (0x11600207)` 返回 AOSP 默认模拟值（`INFO_MAKE = Toy Vehicle`），不会随实车换挡或行驶更新。
- **真实 MCU 信号走私有 Vendor VHAL（`0x2870xxxx`）**：底层通过 `VehicleEmulator_v2_0` 串口帧映射至 `ID_MCU_VEHICLE_RVC (0x2870002b)`、`ID_MCU_VEHICLE_GEAR (0x2870002c)`、`ID_MCU_VEHICLE_SPEED (0x28700029)`、`ID_MCU_VEHICLE_DOOR (0x28700028)` 等属性，均受 `CAR_VENDOR_EXTENSION`（`signature|privileged`）权限保护，普通第三方 APK 无法直接读取。
- **开放倒车广播**：挂入/退出 R 挡时，原厂 `com.jsbd.rvcservice` 会发出开放广播 `vehicle.system.broadcast`（`notification=backcar_view`，`status=valid/invalid`）。
- **工程模式回调面板（供参考）**：档位/车速/车门/灯光/车窗/座椅加热/钥匙/空调/SOS/摄像头输入与 4G/Wi-Fi 通信状态（由原厂系统级应用 `ecarx.debugtools` 读取）。
